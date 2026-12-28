package dev.aaronhowser.mods.critterworks.handler.grappling_octopus

import com.mojang.serialization.Codec
import dev.aaronhowser.mods.aaron.misc.AaronExtensions.furtherThan
import dev.aaronhowser.mods.aaron.misc.AaronExtensions.isClientSide
import dev.aaronhowser.mods.aaron.serialization.AaronExtraStreamCodecs
import dev.aaronhowser.mods.critterworks.Critterworks
import dev.aaronhowser.mods.critterworks.config.ServerConfig
import dev.aaronhowser.mods.critterworks.item.SuspendingSquidItem
import dev.aaronhowser.mods.critterworks.item.SuspendingSquidItem.Companion.squidStamina
import dev.aaronhowser.mods.critterworks.registry.ModAttachmentTypes
import io.netty.buffer.ByteBuf
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.network.codec.StreamCodec
import net.minecraft.resources.ResourceLocation
import net.minecraft.util.Mth
import net.minecraft.world.entity.MoverType
import net.minecraft.world.entity.ai.attributes.AttributeModifier
import net.minecraft.world.entity.player.Player
import net.minecraft.world.phys.Vec3
import net.neoforged.neoforge.common.NeoForgeMod
import net.neoforged.neoforge.event.tick.PlayerTickEvent
import kotlin.math.abs

data class TentacleTethers(
	val points: List<Vec3>
) {

	private var cachedHull: TetherHull? = null
	private var cachedRadius = 0.0

	fun getHull(): TetherHull {
		val radius = if (points.size in 2..3) {
			ServerConfig.CONFIG.tetherFlightRadius.get()
		} else {
			0.0
		}

		val previousHull = cachedHull
		if (previousHull != null && radius == cachedRadius) return previousHull

		val newHull = TetherHull(createHullPoints(radius))
		cachedHull = newHull
		cachedRadius = radius
		return newHull
	}

	fun contains(player: Player): Boolean = contains(getWaistPos(player, 1f))
	fun contains(point: Vec3): Boolean = getHull().contains(point)

	private fun createHullPoints(radius: Double): List<Vec3> {
		return when (points.size) {
			2 -> createSquarePrism(points[0], points[1], radius)
			3 -> createTriangularPrism(radius)
			else -> points
		}
	}

	private fun createSquarePrism(start: Vec3, end: Vec3, radius: Double): List<Vec3> {
		val direction = start.vectorTo(end).normalize()
		if (direction == Vec3.ZERO) return emptyList()

		val reference = if (abs(direction.y) < 0.999) {
			Vec3(0.0, 1.0, 0.0)
		} else {
			Vec3(1.0, 0.0, 0.0)
		}

		val horizontal = direction.cross(reference)
			.normalize()
			.scale(radius)
		val vertical = direction.cross(horizontal)

		val corners = mutableListOf<Vec3>()
		for (center in listOf(start, end)) {
			val right = center.add(horizontal)
			val left = center.subtract(horizontal)
			corners += right.add(vertical)
			corners += left.add(vertical)
			corners += left.subtract(vertical)
			corners += right.subtract(vertical)
		}

		return corners
	}

	private fun createTriangularPrism(radius: Double): List<Vec3> {
		val firstEdge = points[0].vectorTo(points[1])
		val secondEdge = points[0].vectorTo(points[2])

		val normal = firstEdge.cross(secondEdge)
		val length = normal.length()
		if (length <= Mth.EPSILON) {
			val (start, end) = findPrismEndpoints()
			return createSquarePrism(start, end, radius)
		}

		val offset = normal.scale(radius / length)
		val corners = mutableListOf<Vec3>()
		for (point in points) {
			corners += point.add(offset)
			corners += point.subtract(offset)
		}

		return corners
	}

	private fun findPrismEndpoints(): Pair<Vec3, Vec3> {
		var start = points.first()
		var end = points.last()
		for (index in points.indices) {
			val first = points[index]
			val second = points[(index + 1) % points.size]
			if (first.distanceToSqr(second) > start.distanceToSqr(end)) {
				start = first
				end = second
			}
		}

		return Pair(start, end)
	}

	fun tick(player: Player) {
		val stats = SuspendingSquidItem.getSquidStats(player)
		if (stats == null
			|| stats.maxArms <= 0
			|| stats.maxArmLength <= 0.0
		) {
			player.tetherTentacles = null
			return
		}

		if (SuspendingSquidItem.getWornSquid(player).squidStamina <= 0.0) {
			setTetherFlightEnabled(player, enabled = false)
			return
		}

		val waistPosition = getWaistPos(player, 1f)

		val activeTethers = getActiveTethers(player, waistPosition, stats)
		if (activeTethers !== this) {
			player.tetherTentacles = activeTethers
		}

		if (activeTethers == null || hasIndependentFlight(player)) {
			setTetherFlightEnabled(player, enabled = false)
			return
		}

		activeTethers.constrainFlightToTethers(player, waistPosition)
	}

	//TODO: What if it also slightly pulled you towards far ones? Not enough to actually stop you from moving or anything,
	// but to feel like a string that's about to snap
	//TODO: Play a sound, like a snapped string
	private fun getActiveTethers(
		player: Player,
		waistPosition: Vec3,
		stats: SquidStats
	): TentacleTethers? {
		val maximumDistance = stats.maxArmLength * if (player.abilities.flying) 2.1 else 1.2
		val activePoints = points.filter { it.closerThan(waistPosition, maximumDistance) }
			.takeLast(stats.maxArms)

		if (activePoints.isEmpty()) return null
		if (activePoints.size == points.size) return this

		return copy(points = activePoints)
	}

	private fun constrainFlightToTethers(player: Player, waistPosition: Vec3) {
		val closestPoint = getHull().closestPoint(waistPosition)
		if (closestPoint == null) {
			setTetherFlightEnabled(player, enabled = false)
			return
		}

		if (closestPoint == waistPosition) {
			setTetherFlightEnabled(player, enabled = true)
			return
		}

		if (!player.abilities.flying) {
			val snapDistance = ServerConfig.CONFIG.tetherFlightSnapDistance.get()
			val canSnap = points.size in 2..3 && waistPosition.closerThan(closestPoint, snapDistance + Mth.EPSILON)
			setTetherFlightEnabled(player, canSnap)
			return
		}

		if (waistPosition.furtherThan(closestPoint, MAX_CORRECTION_DISTANCE)) {
			setTetherFlightEnabled(player, enabled = false)
			return
		}

		val correction = waistPosition.vectorTo(closestPoint)
		val inward = correction.scale(1.0 / correction.length())
		val movement = player.deltaMovement
		val inwardSpeed = movement.dot(inward)
		player.move(MoverType.SELF, correction)

		if (inwardSpeed < 0.0) {
			player.deltaMovement = movement.subtract(inward.scale(inwardSpeed))
		}

		setTetherFlightEnabled(player, contains(player))
	}

	companion object {
		private const val MAX_CORRECTION_DISTANCE = 2.0

		val CODEC: Codec<TentacleTethers> =
			Vec3.CODEC
				.listOf()
				.xmap(::TentacleTethers, TentacleTethers::points)

		val STREAM_CODEC: StreamCodec<ByteBuf, TentacleTethers> =
			AaronExtraStreamCodecs.VEC3
				.apply(ByteBufCodecs.list())
				.map(::TentacleTethers, TentacleTethers::points)

		val TETHER_FLIGHT_MOD: ResourceLocation =
			Critterworks.modResource("tentacle_tether_flight")

		var Player.tetherTentacles: TentacleTethers?
			get() = getExistingDataOrNull(ModAttachmentTypes.TETHER_TENTACLES)
			set(value) {
				if (isClientSide) return

				if (value == null) {
					removeData(ModAttachmentTypes.TETHER_TENTACLES)
					setTetherFlightEnabled(this, enabled = false)
				} else {
					setData(ModAttachmentTypes.TETHER_TENTACLES, value)
				}
			}

		fun handlePlayerTick(event: PlayerTickEvent.Post) {
			val player = event.entity
			val tethers = player.tetherTentacles

			if (tethers == null) {
				setTetherFlightEnabled(player, enabled = false)
			} else {
				tethers.tick(player)
			}
		}

		fun getWaistPos(player: Player, partialTick: Float): Vec3 {
			val bodyYaw = Mth.rotLerp(partialTick, player.yBodyRotO, player.yBodyRot)
			val forward = Vec3.directionFromRotation(0f, bodyYaw)
			val waistHeight = player.bbHeight * 5.0 / 12.0
			val backOffset = if (player.isCrouching) 7.0 / 16.0 else 2.0 / 16.0

			return player.getPosition(partialTick)
				.add(0.0, waistHeight, 0.0)
				.subtract(forward.scale(backOffset * player.scale))
		}

		// WHY DOESN'T IT USE THE ATTRIBUTE FOR PLAYERS
		@JvmStatic
		fun getTetherFlightSpeed(
			player: Player,
			original: Float
		): Float {
			val flightAttribute = player.getAttribute(NeoForgeMod.CREATIVE_FLIGHT) ?: return original
			if (!flightAttribute.hasModifier(TETHER_FLIGHT_MOD)) return original

			val stats = SuspendingSquidItem.getSquidStats(player) ?: return original
			val multiplier = 1f + stats.flightSpeedMod.toFloat()
			return original * multiplier
		}

		private fun hasIndependentFlight(player: Player): Boolean {
			if (player.isCreative || player.isSpectator) return true

			val flightAttribute = player.getAttribute(NeoForgeMod.CREATIVE_FLIGHT) ?: return false
			if (flightAttribute.baseValue > 0.0) return true

			for (modifier in flightAttribute.modifiers) {
				if (modifier.id() == TETHER_FLIGHT_MOD) continue
				if (modifier.operation() == AttributeModifier.Operation.ADD_VALUE && modifier.amount() > 0.0) return true
			}

			return false
		}

		private fun setTetherFlightEnabled(
			player: Player,
			enabled: Boolean
		) {
			val flightAttribute = player.getAttribute(NeoForgeMod.CREATIVE_FLIGHT) ?: return

			if (!enabled) {
				flightAttribute.removeModifier(TETHER_FLIGHT_MOD)
				return
			}

			if (!flightAttribute.hasModifier(TETHER_FLIGHT_MOD)) {
				flightAttribute.addOrUpdateTransientModifier(
					AttributeModifier(
						TETHER_FLIGHT_MOD,
						1.0,
						AttributeModifier.Operation.ADD_VALUE
					)
				)
			}
		}
	}

}
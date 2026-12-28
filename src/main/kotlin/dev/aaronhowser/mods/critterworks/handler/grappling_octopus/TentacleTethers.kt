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

	val usesFlightPrism: Boolean = points.size in 2..3
	val hullPlanes: List<HullPlane> by lazy(::createPlanes)
	val hullEdges: List<Pair<Vec3, Vec3>> by lazy(::createEdges)

	private var flightPrism: TetherPrism? = null

	fun contains(player: Player): Boolean = contains(getWaistPos(player, 1f))

	fun contains(point: Vec3): Boolean {
		if (usesFlightPrism) {
			val closestPoint = getFlightPrism().closestPoint(point)
			return closestPoint.closerThan(point, Mth.EPSILON.toDouble())
		}

		if (points.size < 4 || hullPlanes.size < 4) return false

		for (plane in hullPlanes) {
			if (plane.distance(point) > 0.01) return false
		}

		return true
	}

	fun getFlightPrism(): TetherPrism {
		val radius = ServerConfig.CONFIG.tetherFlightRadius.get()
		val cachedPrism = flightPrism
		if (cachedPrism != null && cachedPrism.radius == radius) return cachedPrism

		val plane = hullPlanes.firstOrNull()
		val prism = if (plane != null) {
			TetherPrism.triangular(points, plane, radius)
		} else {
			val (start, end) = findPrismEndpoints()
			TetherPrism.square(start, end, radius)
		}

		flightPrism = prism
		return prism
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

		if (activeTethers.usesFlightPrism) {
			activeTethers.constrainFlightToTethers(player, waistPosition)
			return
		}

		var isInBounds = activeTethers.contains(waistPosition)

		if (!isInBounds && player.abilities.flying) {
			activeTethers.keepInsideHull(player, waistPosition)
			isInBounds = activeTethers.contains(getWaistPos(player, 1f))
		}

		setTetherFlightEnabled(player, isInBounds)
	}

	private fun findPrismEndpoints(): Pair<Vec3, Vec3> {
		if (points.size == 2) return Pair(points[0], points[1])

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
		val closestPoint = getFlightPrism().closestPoint(waistPosition)
		val offset = closestPoint.vectorTo(waistPosition)
		val distance = offset.length()

		if (!player.abilities.flying) {
			val withinSnappingDistance = distance <= ServerConfig.CONFIG.tetherFlightSnapDistance.get() + Mth.EPSILON
			setTetherFlightEnabled(player, withinSnappingDistance)
			return
		}

		if (distance <= Mth.EPSILON) {
			setTetherFlightEnabled(player, enabled = true)
			return
		}

		if (distance > MAX_CORRECTION_DISTANCE) {
			setTetherFlightEnabled(player, enabled = false)
			return
		}

		val outward = offset.scale(1.0 / distance)
		val movement = player.deltaMovement
		val outwardSpeed = movement.dot(outward)
		player.move(MoverType.SELF, offset.reverse())

		if (outwardSpeed > 0) {
			player.deltaMovement = movement.subtract(outward.scale(outwardSpeed))
		}

		setTetherFlightEnabled(player, contains(player))
	}

	private fun keepInsideHull(player: Player, waistPosition: Vec3) {
		if (hullPlanes.size < 4) return

		var correctedWaistPosition = waistPosition
		var movement = player.deltaMovement

		for (pass in 1..16) {
			var corrected = false

			for (plane in hullPlanes) {
				val distance = plane.distance(correctedWaistPosition)
				if (distance <= Mth.EPSILON) continue

				val vecFromPlane = plane.normal.scale(distance)
				correctedWaistPosition = correctedWaistPosition.subtract(vecFromPlane)
				corrected = true

				val outwardSpeed = movement.dot(plane.normal)
				if (outwardSpeed > 0) {
					val outwardMovement = plane.normal.scale(outwardSpeed)
					movement = movement.subtract(outwardMovement)
				}
			}

			if (!corrected) break
		}

		if (correctedWaistPosition == waistPosition
			|| waistPosition.furtherThan(correctedWaistPosition, MAX_CORRECTION_DISTANCE)
		) return

		player.move(MoverType.SELF, waistPosition.vectorTo(correctedWaistPosition))
		player.deltaMovement = movement
	}

	private fun createPlanes(): List<HullPlane> {
		val planes = mutableListOf<HullPlane>()

		for (firstIndex in 0 until points.size - 2) {
			val origin = points[firstIndex]

			for (secondIndex in firstIndex + 1 until points.size - 1) {
				val firstEdge = origin.vectorTo(points[secondIndex])

				for (thirdIndex in secondIndex + 1 until points.size) {
					val secondEdge = origin.vectorTo(points[thirdIndex])
					val normal = firstEdge.cross(secondEdge)
					val length = normal.length()
					if (length <= Mth.EPSILON) continue

					addHullPlane(
						HullPlane(
							origin,
							normal = normal.scale(1.0 / length)
						),
						planes
					)
				}
			}
		}

		return planes
	}

	private fun addHullPlane(
		plane: HullPlane,
		planes: MutableList<HullPlane>
	) {
		if (isInteriorPlane(plane)) return

		val outwardPlane = if (isFacingOutside(plane)) {
			plane
		} else {
			val outwardNormal = plane.normal.scale(-1.0)
			plane.copy(normal = outwardNormal)
		}

		for (existingPlane in planes) {
			if (planesMatch(existingPlane, outwardPlane)) return
		}

		planes += outwardPlane
	}

	private fun isInteriorPlane(plane: HullPlane): Boolean {
		var hasPointsAbove = false
		var hasPointsBelow = false

		for (point in points) {
			val distance = plane.distance(point)
			if (distance > Mth.EPSILON) hasPointsAbove = true
			if (distance < -Mth.EPSILON) hasPointsBelow = true
			if (hasPointsAbove && hasPointsBelow) return true
		}

		return false
	}

	private fun isFacingOutside(plane: HullPlane): Boolean {
		for (point in points) {
			val distance = plane.distance(point)
			if (abs(distance) > Mth.EPSILON) return distance < 0
		}

		return true
	}

	private fun planesMatch(
		thisPlane: HullPlane,
		thatPlane: HullPlane
	): Boolean {
		val alignment = thisPlane.normal.dot(thatPlane.normal)

		if (abs(alignment) <= 1.0 - Mth.EPSILON) return false
		if (abs(thisPlane.distance(thatPlane.origin)) >= Mth.EPSILON) return false
		if (alignment > 0) return true

		for (point in points) {
			if (abs(thatPlane.distance(point)) > Mth.EPSILON) return false
		}

		return true
	}

	private fun createEdges(): List<Pair<Vec3, Vec3>> {
		if (hullPlanes.isEmpty()) return emptyList()

		val edges = mutableListOf<Pair<Vec3, Vec3>>()

		for (firstIndex in points.indices) {
			val start = points[firstIndex]

			for (secondIndex in firstIndex + 1 until points.size) {
				val end = points[secondIndex]

				if (isHullEdge(start, end)) {
					edges += Pair(start, end)
				}
			}
		}

		return edges
	}

	private fun isHullEdge(start: Vec3, end: Vec3): Boolean {
		val edge = start.vectorTo(end)
		val direction = edge.normalize()
		if (direction == Vec3.ZERO) return false

		if (hullPlanes.size > 1 && !sharesTwoHullFaces(start, end)) return false
		if (hasPointBetweenEndpoints(start, direction, edge.length())) return false

		return hullPlanes.size > 1 || isFlatHullPerimeterEdge(start, direction)
	}

	private fun sharesTwoHullFaces(start: Vec3, end: Vec3): Boolean {
		var sharedFaces = 0

		for (plane in hullPlanes) {
			if (abs(plane.distance(start)) > Mth.EPSILON) continue
			if (abs(plane.distance(end)) > Mth.EPSILON) continue

			sharedFaces++
			if (sharedFaces == 2) return true
		}

		return false
	}

	private fun hasPointBetweenEndpoints(
		start: Vec3,
		direction: Vec3,
		length: Double
	): Boolean {
		for (point in points) {
			val offset = start.vectorTo(point)
			val projection = offset.dot(direction)
			if (projection <= Mth.EPSILON || projection >= length - Mth.EPSILON) continue

			val perpendicular = offset.cross(direction)
			if (perpendicular.lengthSqr() <= Mth.EPSILON * Mth.EPSILON) return true
		}

		return false
	}

	private fun isFlatHullPerimeterEdge(start: Vec3, direction: Vec3): Boolean {
		val sideNormal = hullPlanes.first()
			.normal
			.cross(direction)

		return !isInteriorPlane(HullPlane(start, sideNormal))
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
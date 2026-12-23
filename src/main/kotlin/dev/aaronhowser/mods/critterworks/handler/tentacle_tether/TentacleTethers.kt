package dev.aaronhowser.mods.critterworks.handler.tentacle_tether

import com.mojang.serialization.Codec
import dev.aaronhowser.mods.aaron.misc.AaronExtensions.status
import dev.aaronhowser.mods.aaron.serialization.AaronExtraStreamCodecs
import dev.aaronhowser.mods.critterworks.Critterworks
import dev.aaronhowser.mods.critterworks.registry.ModAttachmentTypes
import io.netty.buffer.ByteBuf
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.network.codec.StreamCodec
import net.minecraft.resources.ResourceLocation
import net.minecraft.util.Mth
import net.minecraft.world.entity.ai.attributes.AttributeModifier
import net.minecraft.world.entity.player.Player
import net.minecraft.world.phys.Vec3
import net.neoforged.neoforge.common.NeoForgeMod
import net.neoforged.neoforge.event.tick.PlayerTickEvent
import kotlin.math.abs

class TentacleTethers(
	val points: List<Vec3>
) {

	val hullPlanes: List<HullPlane> by lazy(::createPlanes)
	val hullEdges: List<Pair<Vec3, Vec3>> by lazy(::createEdges)

	fun contains(point: Vec3): Boolean {
		if (points.size < 4 || hullPlanes.size < 4) return false

		for (plane in hullPlanes) {
			if (!plane.pointIsBelow(point)) return false
		}

		return true
	}

	fun tick(player: Player) {
		val isInBounds = contains(player.position())
		val flightAttribute = player.getAttribute(NeoForgeMod.CREATIVE_FLIGHT)

		if (isInBounds) {
			player.status("Inside!")
			if (flightAttribute != null && !flightAttribute.hasModifier(TETHER_FLIGHT_MOD)) {
				flightAttribute.addOrUpdateTransientModifier(
					AttributeModifier(
						TETHER_FLIGHT_MOD,
						1.0,
						AttributeModifier.Operation.ADD_VALUE
					)
				)
			}

			if (!player.onGround()) {
				player.abilities.flying = true
			}
		} else {
			player.status("Outside!")
			flightAttribute?.removeModifier(TETHER_FLIGHT_MOD)
		}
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
			plane.copy(normal = plane.normal.scale(-1.0))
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
				if (value == null) {
					removeData(ModAttachmentTypes.TETHER_TENTACLES)
				} else {
					setData(ModAttachmentTypes.TETHER_TENTACLES, value)
				}
			}

		fun handlePlayerTick(event: PlayerTickEvent.Pre) {
			val player = event.entity
			val tethers = player.tetherTentacles

			if (tethers == null) {
				player.getAttribute(NeoForgeMod.CREATIVE_FLIGHT)?.removeModifier(TETHER_FLIGHT_MOD)
			} else {
				tethers.tick(player)
			}
		}
	}

}
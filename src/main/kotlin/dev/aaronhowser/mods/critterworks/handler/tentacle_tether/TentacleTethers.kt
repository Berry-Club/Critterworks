package dev.aaronhowser.mods.critterworks.handler.tentacle_tether

import com.mojang.serialization.Codec
import dev.aaronhowser.mods.aaron.serialization.AaronExtraStreamCodecs
import io.netty.buffer.ByteBuf
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.network.codec.StreamCodec
import net.minecraft.util.Mth
import net.minecraft.world.phys.Vec3
import kotlin.math.abs

class TentacleTethers(
	val points: List<Vec3>
) {

	val hullPlanes: List<HullPlane> by lazy(::createPlanes)

	fun contains(point: Vec3): Boolean {
		if (points.size < 4 || hullPlanes.size < 4) return false

		for (plane in hullPlanes) {
			if (!plane.pointIsBelow(point)) return false
		}

		return true
	}

	fun isHullEdge(start: Vec3, end: Vec3): Boolean {
		if (hullPlanes.isEmpty()) return false

		val edge = start.vectorTo(end)
		val direction = edge.normalize()
		if (direction == Vec3.ZERO) return false

		// A three-dimensional edge belongs to two distinct hull faces.
		if (hullPlanes.size > 1) {
			var sharedFaces = 0
			for (plane in hullPlanes) {
				if (abs(plane.distance(start)) > Mth.EPSILON) continue
				if (abs(plane.distance(end)) > Mth.EPSILON) continue
				sharedFaces++
			}

			if (sharedFaces < 2) return false
		}

		val length = edge.length()
		val sideNormal = hullPlanes.first().normal.cross(direction)
		var hasPositive = false
		var hasNegative = false

		for (point in points) {
			val offset = start.vectorTo(point)
			val projection = offset.dot(direction)
			if (projection > Mth.EPSILON && projection < length - Mth.EPSILON) {
				val perpendicular = offset.cross(direction)
				if (perpendicular.lengthSqr() <= Mth.EPSILON * Mth.EPSILON) return false
			}

			// For a flat hull, perimeter edges have all points on one side.
			if (hullPlanes.size != 1) continue
			val side = offset.dot(sideNormal)
			if (side > Mth.EPSILON) hasPositive = true
			if (side < -Mth.EPSILON) hasNegative = true
			if (hasPositive && hasNegative) return false
		}

		return true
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

					addHullPlane(HullPlane(origin, normal.scale(1.0 / length)), planes)
				}
			}
		}

		return planes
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

	private fun addHullPlane(plane: HullPlane, planes: MutableList<HullPlane>) {
		if (isInteriorPlane(plane)) return

		val outwardPlane = if (isFacingOutside(plane)) {
			plane
		} else {
			plane.copy(normal = plane.normal.scale(-1.0))
		}

		for (existingPlane in planes) {
			if (planesMatch(existingPlane, outwardPlane)) return
		}

		planes.add(outwardPlane)
	}

	private fun planesMatch(existingPlane: HullPlane, candidate: HullPlane): Boolean {
		val alignment = existingPlane.normal.dot(candidate.normal)
		if (abs(alignment) <= 1.0 - Mth.EPSILON) return false
		if (abs(existingPlane.distance(candidate.origin)) >= Mth.EPSILON) return false
		if (alignment > 0) return true

		// Opposite normals describe the same face only for a flat hull.
		for (point in points) {
			if (abs(candidate.distance(point)) > Mth.EPSILON) return false
		}

		return true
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
	}

}
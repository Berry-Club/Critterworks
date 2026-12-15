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

	private fun addHullPlane(plane: HullPlane, planes: MutableList<HullPlane>) {
		var hasPointsAbove = false
		var hasPointsBelow = false

		for (point in points) {
			val distance = plane.distance(point)
			if (distance > Mth.EPSILON) hasPointsAbove = true
			if (distance < -Mth.EPSILON) hasPointsBelow = true
			if (hasPointsAbove && hasPointsBelow) return
		}

		val outwardPlane = if (hasPointsAbove) plane.copy(normal = plane.normal.scale(-1.0)) else plane
		val allPointsOnPlane = !hasPointsAbove && !hasPointsBelow

		for (existingPlane in planes) {
			if (planesMatch(existingPlane, outwardPlane, allPointsOnPlane)) return
		}

		planes.add(outwardPlane)
	}

	private fun planesMatch(existingPlane: HullPlane, candidate: HullPlane, allPointsOnPlane: Boolean): Boolean {
		val alignment = existingPlane.normal.dot(candidate.normal)
		val matchingAlignment = if (allPointsOnPlane) abs(alignment) else alignment

		return matchingAlignment > 1.0 - Mth.EPSILON &&
			abs(existingPlane.distance(candidate.origin)) < Mth.EPSILON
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
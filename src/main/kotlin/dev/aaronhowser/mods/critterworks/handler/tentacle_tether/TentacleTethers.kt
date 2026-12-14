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

	val planes: List<HullPlane> by lazy(::createPlanes)

	fun contains(point: Vec3): Boolean {
		return planes.all { it.pointIsBelow(point) }
	}

	private fun createPlanes(): List<HullPlane> {
		val planes = mutableListOf<HullPlane>()
		val epsilon = Mth.EPSILON.toDouble()

		for (firstIndex in 0 until points.size - 2) {
			val origin = points[firstIndex]

			for (secondIndex in firstIndex + 1 until points.size - 1) {
				val firstEdge = origin.vectorTo(points[secondIndex])

				for (thirdIndex in secondIndex + 1 until points.size) {
					val crossProduct = firstEdge.cross(origin.vectorTo(points[thirdIndex]))
					val length = crossProduct.length()
					if (length <= epsilon) continue

					val plane = HullPlane(origin, crossProduct.scale(1.0 / length))
					var hasPositiveDistance = false
					var hasNegativeDistance = false

					for (point in points) {
						val distance = plane.distance(point)
						if (distance > epsilon) hasPositiveDistance = true
						if (distance < -epsilon) hasNegativeDistance = true
						if (hasPositiveDistance && hasNegativeDistance) break
					}

					if (hasPositiveDistance && hasNegativeDistance) continue

					val outwardPlane =
						if (hasPositiveDistance) HullPlane(origin, plane.normal.scale(-1.0))
						else plane

					val isCoplanar = !hasPositiveDistance && !hasNegativeDistance
					var isDuplicate = false

					for (existingPlane in planes) {
						val alignment = existingPlane.normal.dot(outwardPlane.normal)
						val matchingAlignment = if (isCoplanar) abs(alignment) else alignment

						if (matchingAlignment > 1.0 - epsilon && abs(existingPlane.distance(origin)) < epsilon) {
							isDuplicate = true
							break
						}
					}

					if (!isDuplicate) planes.add(outwardPlane)
				}
			}
		}

		return planes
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
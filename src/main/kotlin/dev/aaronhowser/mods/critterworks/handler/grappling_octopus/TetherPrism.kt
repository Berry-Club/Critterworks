package dev.aaronhowser.mods.critterworks.handler.grappling_octopus

import net.minecraft.world.phys.Vec3
import kotlin.math.abs

class TetherPrism private constructor(
	val base: List<Vec3>,
	private val normal: Vec3,
	private val depth: Double,
	val radius: Double
) {

	val extrusion: Vec3 = normal.scale(depth)

	fun closestPoint(point: Vec3): Vec3 {
		if (depth == 0.0) return base.first()

		val distance = base.first()
			.vectorTo(point)
			.dot(normal)

		val projection = point.subtract(normal.scale(distance))
		val closestOnBase = closestPointOnBase(projection)
		return closestOnBase.add(normal.scale(distance.coerceIn(0.0, depth)))
	}

	private fun closestPointOnBase(point: Vec3): Vec3 {
		var closest: Vec3? = null

		for (index in base.indices) {
			val start = base[index]
			val end = base[(index + 1) % base.size]
			val edge = start.vectorTo(end)
			val offset = start.vectorTo(point)
			val side = edge.cross(offset)
			if (side.dot(normal) >= 0.0) continue

			val progress = (offset.dot(edge) / edge.lengthSqr()).coerceIn(0.0, 1.0)
			val candidate = start.add(edge.scale(progress))
			if (closest == null || candidate.distanceToSqr(point) < closest.distanceToSqr(point)) {
				closest = candidate
			}
		}

		return closest ?: point
	}

	companion object {
		fun square(
			start: Vec3,
			end: Vec3,
			radius: Double
		): TetherPrism {
			val direction = start.vectorTo(end)
			val depth = direction.length()

			val normal = if (depth == 0.0) {
				Vec3.ZERO
			} else {
				direction.scale(1.0 / depth)
			}

			val reference = if (abs(normal.y) < 0.999) {
				Vec3(0.0, 1.0, 0.0)
			} else {
				Vec3(1.0, 0.0, 0.0)
			}

			val horizontal = normal.cross(reference)
				.normalize()
				.scale(radius)

			val vertical = normal.cross(horizontal)

			val right = start.add(horizontal)
			val left = start.subtract(horizontal)

			val base = listOf(
				right.add(vertical),
				left.add(vertical),
				left.subtract(vertical),
				right.subtract(vertical)
			)

			return TetherPrism(base, normal, depth, radius)
		}

		fun triangular(
			points: List<Vec3>,
			plane: HullPlane,
			radius: Double
		): TetherPrism {
			val offset = plane.normal.scale(radius)
			val base = points.map { it.subtract(offset) }
			return TetherPrism(base, plane.normal, radius * 2, radius)
		}
	}

}
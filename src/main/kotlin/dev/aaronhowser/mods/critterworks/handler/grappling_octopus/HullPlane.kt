package dev.aaronhowser.mods.critterworks.handler.grappling_octopus

import net.minecraft.util.Mth
import net.minecraft.world.phys.Vec3

data class HullPlane(
	val origin: Vec3,
	val normal: Vec3
) {

	fun distance(point: Vec3): Double {
		return normal.dot(origin.vectorTo(point))
	}

	fun pointIsBelow(point: Vec3): Boolean {
		return distance(point) <= Mth.EPSILON
	}

}
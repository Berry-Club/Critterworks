package dev.aaronhowser.mods.critterworks.client.suspending_squid

import dev.aaronhowser.mods.critterworks.handler.grappling_octopus.TetherPrism
import net.minecraft.world.phys.Vec3

class TetherDebugMesh(
	val prism: TetherPrism
) {

	val edges = mutableListOf<Pair<Vec3, Vec3>>()
	val faces = mutableListOf<List<Vec3>>()

	init {
		val base = prism.base
		val opposite = mutableListOf<Vec3>()
		for (corner in base) {
			opposite += corner.add(prism.extrusion)
		}

		addCap(base.reversed())
		addCap(opposite)

		for (index in base.indices) {
			val next = (index + 1) % base.size
			edges += Pair(base[index], base[next])
			edges += Pair(opposite[index], opposite[next])
			edges += Pair(base[index], opposite[index])

			faces += listOf(base[index], base[next], opposite[next], opposite[index])
		}
	}

	private fun addCap(corners: List<Vec3>) {
		faces += if (corners.size == 3) {
			corners + corners.last()
		} else {
			corners
		}
	}

}
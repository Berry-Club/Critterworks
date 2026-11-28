package dev.aaronhowser.mods.critterworks.entity.control

import dev.aaronhowser.mods.critterworks.entity.PunchprawnEntity

class PunchprawnMoveControl(
	private val punchprawn: PunchprawnEntity
) : AmphibiousMoveControl(punchprawn) {

	override fun shouldApplyBuoyancy(): Boolean = !punchprawn.isOrderedToSit
}
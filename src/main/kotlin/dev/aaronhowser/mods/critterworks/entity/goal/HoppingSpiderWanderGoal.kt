package dev.aaronhowser.mods.critterworks.entity.goal

import dev.aaronhowser.mods.aaron.misc.AaronExtensions.oneIn
import dev.aaronhowser.mods.critterworks.entity.HoppingSpiderEntity
import net.minecraft.world.entity.ai.goal.Goal
import net.minecraft.world.entity.ai.util.DefaultRandomPos
import net.minecraft.world.phys.Vec3
import java.util.*

class HoppingSpiderWanderGoal(
	private val hoppingSpider: HoppingSpiderEntity
) : Goal() {

	private var destination: Vec3? = null

	init {
		flags = EnumSet.of(Flag.MOVE, Flag.JUMP)
	}

	override fun canUse(): Boolean {
		if (!hoppingSpider.onGround() || hoppingSpider.hasControllingPassenger()) return false
		if (hoppingSpider.noActionTime >= 100) return false
		if (!hoppingSpider.random.oneIn(reducedTickDelay(100))) return false

		destination = DefaultRandomPos.getPos(
			hoppingSpider,
			6,
			2
		)

		return destination != null
	}

	override fun canContinueToUse(): Boolean {
		return !hoppingSpider.hasControllingPassenger()
			&& !hoppingSpider.hoppingMoveControl.isDone()
	}

	override fun start() {
		val destination = this.destination ?: return
		hoppingSpider.hoppingMoveControl.moveTo(destination, 1.0)
	}

	override fun stop() {
		destination = null
		hoppingSpider.hoppingMoveControl.stop()
	}

}
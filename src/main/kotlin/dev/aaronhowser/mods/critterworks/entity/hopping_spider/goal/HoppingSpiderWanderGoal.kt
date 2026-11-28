package dev.aaronhowser.mods.critterworks.entity.hopping_spider.goal

import dev.aaronhowser.mods.critterworks.entity.hopping_spider.HoppingSpiderEntity
import dev.aaronhowser.mods.critterworks.entity.hopping_spider.HoppingSpiderMovement
import net.minecraft.world.entity.ai.goal.Goal
import net.minecraft.world.entity.ai.util.DefaultRandomPos
import net.minecraft.world.phys.Vec3
import java.util.*

class HoppingSpiderWanderGoal(
	private val hoppingSpider: HoppingSpiderEntity
) : Goal() {

	private val movement = HoppingSpiderMovement(hoppingSpider)
	private var destination: Vec3? = null

	init {
		flags = EnumSet.of(Flag.MOVE, Flag.JUMP)
	}

	override fun canUse(): Boolean {
		if (!hoppingSpider.onGround() || hoppingSpider.hasControllingPassenger()) return false
		if (hoppingSpider.noActionTime >= MAXIMUM_NO_ACTION_TIME) return false
		if (hoppingSpider.random.nextInt(reducedTickDelay(WANDER_ATTEMPT_INTERVAL)) != 0) return false

		destination = DefaultRandomPos.getPos(
			hoppingSpider,
			HORIZONTAL_SEARCH_DISTANCE,
			VERTICAL_SEARCH_DISTANCE
		)

		return destination != null
	}

	override fun canContinueToUse(): Boolean {
		return !hoppingSpider.hasControllingPassenger() && !movement.isDone()
	}

	override fun start() {
		val destination = this.destination ?: return
		movement.start(destination, WALKING_SPEED)
	}

	override fun tick() {
		movement.tick()
	}

	override fun stop() {
		destination = null
		movement.stop()
	}

	companion object {
		private const val WALKING_SPEED = 1.0
		private const val WANDER_ATTEMPT_INTERVAL = 100
		private const val MAXIMUM_NO_ACTION_TIME = 100
		private const val HORIZONTAL_SEARCH_DISTANCE = 6
		private const val VERTICAL_SEARCH_DISTANCE = 2
	}
}
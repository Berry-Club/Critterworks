package dev.aaronhowser.mods.critterworks.entity.hopping_spider.goal

import dev.aaronhowser.mods.critterworks.entity.hopping_spider.HoppingSpiderEntity
import dev.aaronhowser.mods.critterworks.entity.hopping_spider.HoppingSpiderMovement
import net.minecraft.world.entity.ai.goal.Goal
import net.minecraft.world.entity.item.ItemEntity
import java.util.*
import kotlin.math.min

class HoppingSpiderInspectItemGoal(
	private val hoppingSpider: HoppingSpiderEntity
) : Goal() {

	private val movement = HoppingSpiderMovement(hoppingSpider)
	private var itemEntity: ItemEntity? = null
	private var shouldApproach = false
	private var remainingInspectTicks = 0

	init {
		flags = EnumSet.of(Flag.MOVE, Flag.LOOK, Flag.JUMP)
	}

	override fun canUse(): Boolean {
		if (!hoppingSpider.onGround()) return false
		if (hoppingSpider.random.nextInt(INSPECT_ATTEMPT_INTERVAL) != 0) return false

		itemEntity = hoppingSpider.chooseInterestingItem(SEARCH_DISTANCE) ?: return false
		shouldApproach = hoppingSpider.random.nextInt(APPROACH_CHANCE) == 0
		remainingInspectTicks = if (shouldApproach) {
			MAXIMUM_APPROACH_TICKS
		} else {
			getLookTicks()
		}

		return true
	}

	override fun canContinueToUse(): Boolean {
		val itemEntity = this.itemEntity ?: return false

		return remainingInspectTicks > 0
			&& itemEntity.isAlive
			&& hoppingSpider.distanceToSqr(itemEntity) <= SEARCH_DISTANCE_SQUARED
	}

	override fun start() {
		val itemEntity = this.itemEntity ?: return

		if (shouldApproach && hoppingSpider.distanceToSqr(itemEntity) > ARRIVAL_DISTANCE_SQUARED) {
			if (movement.start(itemEntity.position(), MOVEMENT_SPEED)) return
		}

		finishApproaching()
	}

	override fun tick() {
		val itemEntity = this.itemEntity ?: return

		hoppingSpider.lookControl.setLookAt(itemEntity, MAXIMUM_HEAD_ROTATION, MAXIMUM_HEAD_PITCH)
		remainingInspectTicks--

		if (!shouldApproach) return

		movement.tick()

		if (hoppingSpider.distanceToSqr(itemEntity) <= ARRIVAL_DISTANCE_SQUARED) {
			finishApproaching()
			return
		}

		if (movement.isDone() && !movement.start(itemEntity.position(), MOVEMENT_SPEED)) {
			finishApproaching()
		}
	}

	override fun stop() {
		itemEntity = null
		shouldApproach = false
		remainingInspectTicks = 0
		movement.stop()
	}

	private fun finishApproaching() {
		shouldApproach = false
		remainingInspectTicks = min(remainingInspectTicks, getLookTicks())
		movement.stop()
	}

	private fun getLookTicks(): Int {
		return MINIMUM_LOOK_TICKS + hoppingSpider.random.nextInt(
			MAXIMUM_LOOK_TICKS - MINIMUM_LOOK_TICKS + 1
		)
	}

	companion object {
		private const val SEARCH_DISTANCE = 10.0
		private const val SEARCH_DISTANCE_SQUARED = SEARCH_DISTANCE * SEARCH_DISTANCE
		private const val ARRIVAL_DISTANCE_SQUARED = 2.25
		private const val INSPECT_ATTEMPT_INTERVAL = 80
		private const val APPROACH_CHANCE = 3
		private const val MAXIMUM_APPROACH_TICKS = 200
		private const val MINIMUM_LOOK_TICKS = 30
		private const val MAXIMUM_LOOK_TICKS = 70
		private const val MOVEMENT_SPEED = 1.0
		private const val MAXIMUM_HEAD_ROTATION = 30f
		private const val MAXIMUM_HEAD_PITCH = 30f
	}
}
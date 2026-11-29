package dev.aaronhowser.mods.critterworks.entity.goal

import dev.aaronhowser.mods.aaron.misc.AaronExtensions.nextRange
import dev.aaronhowser.mods.aaron.misc.AaronExtensions.oneIn
import dev.aaronhowser.mods.critterworks.entity.HoppingSpiderEntity
import net.minecraft.world.entity.ai.goal.Goal
import net.minecraft.world.entity.item.ItemEntity
import java.util.*
import kotlin.math.min

class HoppingSpiderInspectItemGoal(
	private val hoppingSpider: HoppingSpiderEntity
) : Goal() {

	private var itemEntity: ItemEntity? = null
	private var shouldApproach = false
	private var remainingInspectTicks = 0
	private var nextMovementUpdateTick = 0

	init {
		flags = EnumSet.of(Flag.MOVE, Flag.LOOK, Flag.JUMP)
	}

	override fun canUse(): Boolean {
		if (!hoppingSpider.onGround()) return false
		if (!hoppingSpider.random.oneIn(80)) return false

		itemEntity = hoppingSpider.chooseInterestingItem(10.0) ?: return false
		shouldApproach = hoppingSpider.random.oneIn(3)
		remainingInspectTicks = if (shouldApproach) {
			200
		} else {
			getLookTicks()
		}

		return true
	}

	override fun canContinueToUse(): Boolean {
		val itemEntity = this.itemEntity ?: return false

		return remainingInspectTicks > 0
			&& itemEntity.isAlive
			&& hoppingSpider.distanceToSqr(itemEntity) <= 100.0
	}

	override fun start() {
		val itemEntity = this.itemEntity ?: return
		lookAtItem(itemEntity)

		if (shouldApproach && hoppingSpider.distanceToSqr(itemEntity) > ARRIVAL_DISTANCE_SQUARED) {
			if (hoppingSpider.hoppingMoveControl.moveTo(itemEntity.position(), MOVEMENT_SPEED)) {
				nextMovementUpdateTick = hoppingSpider.tickCount + MOVEMENT_UPDATE_INTERVAL
				return
			}
		}

		finishApproaching()
	}

	override fun tick() {
		val itemEntity = this.itemEntity ?: return

		lookAtItem(itemEntity)
		remainingInspectTicks--

		if (!shouldApproach) return

		if (hoppingSpider.distanceToSqr(itemEntity) <= ARRIVAL_DISTANCE_SQUARED) {
			finishApproaching()
			return
		}

		if (hoppingSpider.tickCount < nextMovementUpdateTick) return

		nextMovementUpdateTick = hoppingSpider.tickCount + MOVEMENT_UPDATE_INTERVAL
		if (!hoppingSpider.hoppingMoveControl.moveTo(itemEntity.position(), MOVEMENT_SPEED)) {
			finishApproaching()
		}
	}

	override fun stop() {
		itemEntity = null
		shouldApproach = false
		remainingInspectTicks = 0
		nextMovementUpdateTick = 0
		hoppingSpider.isDancing = false
		hoppingSpider.hoppingMoveControl.stop()
	}

	private fun finishApproaching() {
		shouldApproach = false
		remainingInspectTicks = min(remainingInspectTicks, getLookTicks())
		hoppingSpider.isDancing = true
		hoppingSpider.hoppingMoveControl.stop()
	}

	private fun lookAtItem(itemEntity: ItemEntity) {
		hoppingSpider.lookControl.setLookAt(
			itemEntity,
			90f,
			90f
		)
	}

	private fun getLookTicks(): Int {
		return hoppingSpider.random.nextRange(
			30,
			71
		)
	}

	companion object {
		private const val ARRIVAL_DISTANCE_SQUARED = 2.25
		private const val MOVEMENT_SPEED = 1.0
		private const val MOVEMENT_UPDATE_INTERVAL = 10
	}
}
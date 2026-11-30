package dev.aaronhowser.mods.critterworks.entity.control

import dev.aaronhowser.mods.aaron.misc.AaronExtensions.nextRange
import dev.aaronhowser.mods.aaron.misc.AaronExtensions.toDegrees
import dev.aaronhowser.mods.critterworks.entity.HoppingSpiderEntity
import net.minecraft.util.Mth
import net.minecraft.world.entity.ai.behavior.LongJumpUtil
import net.minecraft.world.entity.ai.control.MoveControl
import net.minecraft.world.level.pathfinder.Path
import net.minecraft.world.phys.Vec3
import kotlin.math.atan2

class HoppingSpiderMoveControl(
	private val hoppingSpider: HoppingSpiderEntity
) : MoveControl(hoppingSpider) {

	private var movementType = MovementType.NONE
	private var destination: Vec3? = null
	private var walkingSpeed = 0.0
	private var preparedLaunchVelocity: Vec3? = null
	private var remainingPreparationTicks = 0
	private var hopTicks = 0
	private var remainingHopCooldownTicks = 0

	fun moveTo(destination: Vec3, walkingSpeed: Double): Boolean {
		this.destination = destination
		this.walkingSpeed = walkingSpeed

		if (movementType == MovementType.PREPARING_HOP) return true
		if (movementType == MovementType.HOPPING) return true

		return startWalking(destination, walkingSpeed)
	}

	override fun tick() {
		when (movementType) {
			MovementType.NONE -> super.tick()
			MovementType.WALKING -> tickWalking()
			MovementType.PREPARING_HOP -> tickPreparingHop()
			MovementType.HOPPING -> tickHopping()
		}
	}

	private fun tickWalking() {
		if (hoppingSpider.navigation.isDone) {
			super.tick()
			return
		}

		if (remainingHopCooldownTicks > 0) {
			remainingHopCooldownTicks--
		}

		if (tryPrepareHop()) return

		super.tick()
	}

	private fun tickPreparingHop() {
		val launchVelocity = preparedLaunchVelocity
		if (launchVelocity == null || !hoppingSpider.onGround()) {
			cancelHopPreparation()
			return
		}

		hoppingSpider.zza = 0f
		faceLaunchDirection(launchVelocity)

		remainingPreparationTicks--
		if (remainingPreparationTicks > 0) return

		startHopping(launchVelocity)
	}

	private fun tickHopping() {
		hopTicks++

		if (hopTicks > 0 && hoppingSpider.onGround()) {
			finishHopping()
			return
		}

		if (hopTicks >= MAXIMUM_HOP_TICKS) stop()
	}

	fun isDone(): Boolean {
		return when (movementType) {
			MovementType.NONE -> true
			MovementType.WALKING -> hoppingSpider.navigation.isDone
			MovementType.PREPARING_HOP -> false
			MovementType.HOPPING -> false
		}
	}

	fun stop() {
		movementType = MovementType.NONE
		destination = null
		walkingSpeed = 0.0
		preparedLaunchVelocity = null
		remainingPreparationTicks = 0
		hopTicks = 0
		operation = Operation.WAIT
		hoppingSpider.setDiscardFriction(false)
		hoppingSpider.navigation.stop()
	}

	private fun tryPrepareHop(): Boolean {
		if (!hoppingSpider.onGround() || remainingHopCooldownTicks > 0) return false

		val path = hoppingSpider.navigation.path ?: return false
		val launchVelocity = findLaunchVelocity(path) ?: return false

		movementType = MovementType.PREPARING_HOP
		preparedLaunchVelocity = launchVelocity
		remainingPreparationTicks = PREPARATION_TICKS
		operation = Operation.WAIT
		hoppingSpider.navigation.stop()
		hoppingSpider.zza = 0f
		return true
	}

	private fun findLaunchVelocity(path: Path): Vec3? {
		val spiderPosition = hoppingSpider.position()
		var nodeIndex = path.nodeCount - 1

		while (nodeIndex >= path.nextNodeIndex) {
			val landingPosition = path.getEntityPosAtNode(hoppingSpider, nodeIndex)
			val horizontalDistance = landingPosition
				.subtract(spiderPosition)
				.horizontalDistance()

			if (horizontalDistance in MINIMUM_HOP_DISTANCE..MAXIMUM_HOP_DISTANCE) {
				val launchVelocity = calculateLaunchVelocity(landingPosition)
				if (launchVelocity != null) return launchVelocity
			}

			nodeIndex--
		}

		return null
	}

	private fun calculateLaunchVelocity(landingPosition: Vec3): Vec3? {
		for (angle in HOP_ANGLES) {
			val launchVelocity = LongJumpUtil.calculateJumpVectorForAngle(
				hoppingSpider,
				landingPosition,
				MAXIMUM_HOP_VELOCITY,
				angle,
				true
			)

			if (launchVelocity.isPresent) return launchVelocity.get()
		}

		return null
	}

	private fun startHopping(launchVelocity: Vec3) {
		movementType = MovementType.HOPPING
		preparedLaunchVelocity = null
		remainingPreparationTicks = 0
		hopTicks = 0

		faceLaunchDirection(launchVelocity)
		hoppingSpider.yBodyRot = hoppingSpider.yRot
		hoppingSpider.setDiscardFriction(true)
		hoppingSpider.deltaMovement = launchVelocity
		hoppingSpider.setOnGround(false)
		hoppingSpider.hasImpulse = true
	}

	private fun finishHopping() {
		movementType = MovementType.NONE
		hopTicks = 0
		hoppingSpider.setDiscardFriction(false)
		hoppingSpider.deltaMovement = hoppingSpider.deltaMovement.multiply(
			0.1,
			1.0,
			0.1
		)
		remainingHopCooldownTicks = hoppingSpider.random.nextRange(
			MINIMUM_HOP_COOLDOWN_TICKS,
			MAXIMUM_HOP_COOLDOWN_TICKS + 1
		)

		val destination = this.destination ?: return
		startWalking(destination, walkingSpeed)
	}

	private fun cancelHopPreparation() {
		movementType = MovementType.NONE
		preparedLaunchVelocity = null
		remainingPreparationTicks = 0

		val destination = this.destination ?: return
		startWalking(destination, walkingSpeed)
	}

	private fun startWalking(destination: Vec3, walkingSpeed: Double): Boolean {
		movementType = MovementType.WALKING
		return hoppingSpider.navigation.moveTo(
			destination.x,
			destination.y,
			destination.z,
			walkingSpeed
		)
	}

	private fun faceLaunchDirection(launchVelocity: Vec3) {
		if (launchVelocity.horizontalDistanceSqr() < Mth.EPSILON) return

		val targetYaw = atan2(launchVelocity.z, launchVelocity.x)
			.toDegrees()
			.toFloat() - 90f

		hoppingSpider.yRot = rotlerp(
			hoppingSpider.yRot,
			targetYaw,
			MAXIMUM_TURN_PER_TICK
		)
	}

	private enum class MovementType {
		NONE,
		WALKING,
		PREPARING_HOP,
		HOPPING
	}

	companion object {
		private const val PREPARATION_TICKS = 5
		private const val MAXIMUM_HOP_TICKS = 100
		private const val MINIMUM_HOP_DISTANCE = 2.0
		private const val MAXIMUM_HOP_DISTANCE = 4.0
		private const val MAXIMUM_HOP_VELOCITY = 0.75f
		private const val MAXIMUM_TURN_PER_TICK = 30f
		private const val MINIMUM_HOP_COOLDOWN_TICKS = 40
		private const val MAXIMUM_HOP_COOLDOWN_TICKS = 120

		private val HOP_ANGLES = listOf(
			55,
			60,
			65
		)
	}
}
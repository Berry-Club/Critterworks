package dev.aaronhowser.mods.critterworks.entity.control

import dev.aaronhowser.mods.aaron.misc.AaronExtensions.nextRange
import dev.aaronhowser.mods.critterworks.entity.HoppingSpiderEntity
import net.minecraft.util.Mth
import net.minecraft.world.entity.ai.control.MoveControl
import net.minecraft.world.phys.Vec3
import kotlin.math.min

class HoppingSpiderMoveControl(
	private val hoppingSpider: HoppingSpiderEntity
) : MoveControl(hoppingSpider) {

	private var movementType = MovementType.NONE
	private var destination: Vec3? = null
	private var walkingSpeed = 0.0
	private var hopTicks = 0
	private var remainingHopCooldownTicks = 0

	fun moveTo(destination: Vec3, walkingSpeed: Double): Boolean {
		this.destination = destination
		this.walkingSpeed = walkingSpeed

		if (movementType == MovementType.HOPPING) return true
		if (tryStartHopping()) return true

		return startWalking(destination, walkingSpeed)
	}

	override fun tick() {
		when (movementType) {
			MovementType.NONE -> super.tick()
			MovementType.WALKING -> {
				tickWalking()
			}

			MovementType.HOPPING -> {
				tickHopping()
			}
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

		if (tryStartHopping()) return

		super.tick()
		val destination = this.destination ?: return
		faceDirection(destination.subtract(hoppingSpider.position()))
	}

	private fun tickHopping() {
		hopTicks++
		faceDirection(hoppingSpider.deltaMovement)

		if (hopTicks > 0 && hoppingSpider.onGround()) {
			finishHopping()
		}
	}

	fun isDone(): Boolean {
		return when (movementType) {
			MovementType.NONE -> true
			MovementType.WALKING -> hoppingSpider.navigation.isDone
			MovementType.HOPPING -> false
		}
	}

	fun stop() {
		movementType = MovementType.NONE
		destination = null
		walkingSpeed = 0.0
		hopTicks = 0
		hoppingSpider.navigation.stop()
	}

	private fun tryStartHopping(): Boolean {
		val destination = this.destination ?: return false
		if (!hoppingSpider.onGround() || remainingHopCooldownTicks > 0) return false

		val direction = destination.subtract(hoppingSpider.position())
		val horizontalDistance = direction.horizontalDistance()
		if (horizontalDistance < MINIMUM_HOP_DISTANCE) return false

		val flightTicks = getFlightTicks(direction.y) ?: return false
		startHopping(direction, horizontalDistance, flightTicks)
		return true
	}

	private fun startHopping(direction: Vec3, horizontalDistance: Double, flightTicks: Double) {
		movementType = MovementType.HOPPING
		hopTicks = 0
		hoppingSpider.navigation.stop()

		val horizontalSpeed = min(horizontalDistance / flightTicks, MAXIMUM_HORIZONTAL_HOP_SPEED)
		val horizontalVelocity = Vec3(direction.x, 0.0, direction.z)
			.normalize()
			.scale(horizontalSpeed)

		hoppingSpider.deltaMovement = Vec3(
			horizontalVelocity.x,
			VERTICAL_HOP_SPEED,
			horizontalVelocity.z
		)
		faceDirection(horizontalVelocity)
		hoppingSpider.setOnGround(false)
		hoppingSpider.hasImpulse = true
	}

	private fun finishHopping() {
		movementType = MovementType.NONE
		hopTicks = 0
		remainingHopCooldownTicks = hoppingSpider.random.nextRange(
			MINIMUM_HOP_COOLDOWN_TICKS,
			MAXIMUM_HOP_COOLDOWN_TICKS + 1
		)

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

	private fun getFlightTicks(verticalDistance: Double): Double? {
		var verticalPosition = 0.0
		var verticalVelocity = VERTICAL_HOP_SPEED
		var reachedTargetHeight = verticalDistance <= 0.0
		var ticks = 0

		while (ticks < MAXIMUM_HOP_TICKS) {
			verticalPosition += verticalVelocity
			ticks++

			if (verticalPosition >= verticalDistance) {
				reachedTargetHeight = true
			}

			verticalVelocity = (verticalVelocity - GRAVITY_PER_TICK) * VERTICAL_AIR_DRAG

			if (reachedTargetHeight && verticalVelocity < 0.0 && verticalPosition <= verticalDistance) {
				return ticks.toDouble()
			}
		}

		return null
	}

	private fun faceDirection(direction: Vec3) {
		if (direction.horizontalDistanceSqr() < MINIMUM_DIRECTION_LENGTH_SQUARED) return

		val yaw = (Mth.atan2(direction.z, direction.x) * Mth.RAD_TO_DEG).toFloat() - 90f
		hoppingSpider.yRot = yaw
		hoppingSpider.yBodyRot = yaw
		hoppingSpider.yHeadRot = yaw
	}

	private enum class MovementType {
		NONE,
		WALKING,
		HOPPING
	}

	companion object {
		private const val MINIMUM_HOP_DISTANCE = 2.0
		private const val VERTICAL_HOP_SPEED = 0.5
		private const val MAXIMUM_HORIZONTAL_HOP_SPEED = 0.5
		private const val GRAVITY_PER_TICK = 0.08
		private const val VERTICAL_AIR_DRAG = 0.98
		private const val MAXIMUM_HOP_TICKS = 30
		private const val MINIMUM_DIRECTION_LENGTH_SQUARED = 1.0e-6
		private const val MINIMUM_HOP_COOLDOWN_TICKS = 40
		private const val MAXIMUM_HOP_COOLDOWN_TICKS = 120
	}
}
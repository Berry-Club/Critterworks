package dev.aaronhowser.mods.critterworks.entity.hopping_spider

import net.minecraft.world.phys.Vec3
import kotlin.math.min

class HoppingSpiderMovement(
	private val hoppingSpider: HoppingSpiderEntity
) {

	private var movementType = MovementType.NONE
	private var hopTicks = 0

	fun start(destination: Vec3, walkingSpeed: Double): Boolean {
		stop()

		val direction = destination.subtract(hoppingSpider.position())
		val horizontalDistance = direction.horizontalDistance()

		if (horizontalDistance < MINIMUM_HOP_DISTANCE) {
			return startWalking(destination, walkingSpeed)
		}

		if (!hoppingSpider.onGround()) return false
		val flightTicks = getFlightTicks(direction.y)
			?: return startWalking(destination, walkingSpeed)

		movementType = MovementType.HOPPING
		hopTicks = 0

		val horizontalSpeed = min(horizontalDistance / flightTicks, MAXIMUM_HORIZONTAL_HOP_SPEED)
		val horizontalVelocity = Vec3(direction.x, 0.0, direction.z)
			.normalize()
			.scale(horizontalSpeed)

		hoppingSpider.deltaMovement = Vec3(
			horizontalVelocity.x,
			VERTICAL_HOP_SPEED,
			horizontalVelocity.z
		)
		hoppingSpider.setOnGround(false)
		hoppingSpider.hasImpulse = true
		return true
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

	fun tick() {
		if (movementType == MovementType.HOPPING) {
			hopTicks++
		}
	}

	fun isDone(): Boolean {
		return when (movementType) {
			MovementType.NONE -> true
			MovementType.WALKING -> hoppingSpider.navigation.isDone
			MovementType.HOPPING -> hopTicks >= MAXIMUM_HOP_TICKS
				|| hopTicks > 0 && hoppingSpider.onGround()
		}
	}

	fun stop() {
		movementType = MovementType.NONE
		hopTicks = 0
		hoppingSpider.navigation.stop()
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
	}
}
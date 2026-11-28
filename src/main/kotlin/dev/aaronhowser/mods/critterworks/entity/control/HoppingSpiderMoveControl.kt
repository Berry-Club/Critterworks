package dev.aaronhowser.mods.critterworks.entity.control

import dev.aaronhowser.mods.aaron.misc.AaronExtensions.nextRange
import dev.aaronhowser.mods.aaron.misc.AaronExtensions.toDegrees
import dev.aaronhowser.mods.critterworks.entity.HoppingSpiderEntity
import net.minecraft.util.Mth
import net.minecraft.world.entity.ai.control.MoveControl
import net.minecraft.world.phys.Vec3
import kotlin.math.abs
import kotlin.math.atan2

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
		if (horizontalDistance < 2.0) return false

		val launchVelocity = calculateLaunchVelocity(direction) ?: return false
		startHopping(launchVelocity)
		return true
	}

	private fun startHopping(launchVelocity: Vec3) {
		movementType = MovementType.HOPPING
		hopTicks = 0
		hoppingSpider.navigation.stop()

		hoppingSpider.deltaMovement = launchVelocity
		faceDirection(launchVelocity)
		hoppingSpider.setOnGround(false)
		hoppingSpider.hasImpulse = true
	}

	private fun finishHopping() {
		movementType = MovementType.NONE
		hopTicks = 0
		remainingHopCooldownTicks = hoppingSpider.random.nextRange(
			40,
			121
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

	private fun calculateLaunchVelocity(direction: Vec3): Vec3? {
		val horizontalDirection = Vec3(direction.x, 0.0, direction.z)
			.normalize()

		val baseLaunchDirection = horizontalDirection
			.add(0.0, 1.0, 0.0)
			.normalize()

		val targetHorizontalDistance = direction.horizontalDistance()

		var minimumScale = 0.1
		var maximumScale = 0.71
		var bestVelocity: Vec3? = null
		var bestLandingError = Double.MAX_VALUE
		var iteration = 0

		while (iteration < 12) {
			val scale = (minimumScale + maximumScale) / 2.0
			val velocity = baseLaunchDirection.scale(scale)
			val landingDistance = predictLandingDistance(velocity, direction.y)

			if (landingDistance == null) {
				minimumScale = scale
				iteration++
				continue
			}

			val landingError = abs(landingDistance - targetHorizontalDistance)
			if (landingError < bestLandingError) {
				bestLandingError = landingError
				bestVelocity = velocity
			}

			if (landingDistance < targetHorizontalDistance) {
				minimumScale = scale
			} else {
				maximumScale = scale
			}

			iteration++
		}

		if (bestLandingError > 0.5) return null
		return bestVelocity
	}

	private fun predictLandingDistance(initialVelocity: Vec3, targetHeight: Double): Double? {
		var position = Vec3.ZERO
		var velocity = initialVelocity
		var reachedTargetHeight = targetHeight <= 0.0
		var ticks = 0

		while (ticks < 30) {
			val previousPosition = position
			position = position.add(velocity)

			if (position.y >= targetHeight) {
				reachedTargetHeight = true
			}

			if (reachedTargetHeight && velocity.y < 0.0 && position.y <= targetHeight) {
				val verticalMovement = position.y - previousPosition.y
				if (abs(verticalMovement) < Mth.EPSILON) {
					return position.horizontalDistance()
				}

				val landingProgress = Mth.clamp(
					(targetHeight - previousPosition.y) / verticalMovement,
					0.0,
					1.0
				)
				return Mth.lerp(
					landingProgress,
					previousPosition.horizontalDistance(),
					position.horizontalDistance()
				)
			}

			velocity = Vec3(
				velocity.x,
				(velocity.y - 0.08) * 0.98,
				velocity.z
			)
			ticks++

		}

		return null
	}

	private fun faceDirection(direction: Vec3) {
		if (direction.horizontalDistanceSqr() < Mth.EPSILON) return

		val yaw = atan2(direction.z, direction.x).toDegrees().toFloat() - 90f
		hoppingSpider.yRot = yaw
		hoppingSpider.yBodyRot = yaw
		hoppingSpider.yHeadRot = yaw
	}

	private enum class MovementType {
		NONE,
		WALKING,
		HOPPING
	}

}
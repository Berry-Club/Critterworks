package dev.aaronhowser.mods.critterworks.handler.grappling_octopus

import dev.aaronhowser.mods.aaron.client.AaronClientUtil
import dev.aaronhowser.mods.aaron.misc.AaronExtensions.getPovResult
import dev.aaronhowser.mods.aaron.misc.AaronExtensions.status
import dev.aaronhowser.mods.critterworks.handler.grappling_octopus.TentacleTethers.Companion.tetherTentacles
import dev.aaronhowser.mods.critterworks.packet.client_to_server.AddOrRemoveTentaclePacket
import net.minecraft.world.entity.player.Player
import net.minecraft.world.phys.HitResult
import net.minecraft.world.phys.Vec3

object ClientTentacleTetherHandler {

	private const val TETHER_SELECTION_ANGLE = 0.9986 // cos(3 deg)

	fun handleKeyPressed() {
		val player = AaronClientUtil.localPlayer ?: return

		val existingTethers = player.tetherTentacles?.points.orEmpty()
		val targetedTether = findTargetedTether(player, existingTethers)

		if (targetedTether != null) {
			AddOrRemoveTentaclePacket(targetedTether, isAdding = false).messageServer()
			return
		}

		val hitResult = player.getPovResult(TentacleTethers.RANGE)
		if (hitResult.type == HitResult.Type.MISS) {
			player.status("Miss!")
			return
		}

		if (existingTethers.count() > TentacleTethers.MAX_COUNT) {
			player.status("Too many!")
			return
		}

		AddOrRemoveTentaclePacket(hitResult.location, isAdding = true).messageServer()
	}

	private fun findTargetedTether(player: Player, points: List<Vec3>): Vec3? {
		val eyePos = player.eyePosition
		val lookVec = player.lookAngle

		var bestAngle = TETHER_SELECTION_ANGLE
		var targetedTether: Vec3? = null

		for (point in points) {
			val direction = eyePos
				.vectorTo(point)
				.normalize()

			val angleTo = lookVec.dot(direction)
			if (angleTo <= bestAngle) continue

			bestAngle = angleTo
			targetedTether = point
		}

		return targetedTether
	}

}
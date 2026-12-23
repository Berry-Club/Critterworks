package dev.aaronhowser.mods.critterworks.handler.tentacle_tether

import dev.aaronhowser.mods.aaron.client.AaronClientUtil
import dev.aaronhowser.mods.aaron.misc.AaronExtensions.getPovResult
import dev.aaronhowser.mods.aaron.misc.AaronExtensions.status
import dev.aaronhowser.mods.critterworks.handler.tentacle_tether.TentacleTethers.Companion.tetherTentacles
import dev.aaronhowser.mods.critterworks.packet.client_to_server.AddOrRemoveTentaclePacket
import dev.aaronhowser.mods.critterworks.registry.ModAttachmentTypes
import net.minecraft.world.phys.HitResult

object ClientTentacleTetherHandler {

	fun handleKeyPressed() {
		val player = AaronClientUtil.localPlayer ?: return

		val range = 32.0
		val hitResult = player.getPovResult(range)
		if (hitResult.type == HitResult.Type.MISS) {
			player.status("Miss!")
			return
		}

		val hitLocation = hitResult.location

		val existingTether = player
			.tetherTentacles
			?.points
			?.firstOrNull { it.closerThan(hitLocation, 1.0) }

		if (existingTether != null) {
			AddOrRemoveTentaclePacket(existingTether, isAdding = false).messageServer()
			return
		}

		AddOrRemoveTentaclePacket(hitLocation, isAdding = true).messageServer()
	}

}
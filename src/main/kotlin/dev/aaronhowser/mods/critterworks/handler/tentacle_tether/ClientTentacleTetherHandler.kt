package dev.aaronhowser.mods.critterworks.handler.tentacle_tether

import dev.aaronhowser.mods.aaron.client.AaronClientUtil
import dev.aaronhowser.mods.aaron.misc.AaronExtensions.getPovResult
import dev.aaronhowser.mods.critterworks.packet.client_to_server.AddOrRemoveTentaclePacket
import dev.aaronhowser.mods.critterworks.registry.ModAttachmentTypes
import net.minecraft.world.phys.HitResult

object ClientTentacleTetherHandler {

	fun handleKeyPressed() {
		val localPlayer = AaronClientUtil.localPlayer ?: return

		val range = 32.0
		val hitResult = localPlayer.getPovResult(range)
		if (hitResult.type == HitResult.Type.MISS) return

		val hitLocation = hitResult.location

		val existingTether = localPlayer
			.getData(ModAttachmentTypes.TETHER_TENTACLES)
			.firstOrNull { it.closerThan(hitLocation, 1.0) }

		if (existingTether != null) {
			AddOrRemoveTentaclePacket(existingTether, isAdding = false).messageServer()
			return
		}

		AddOrRemoveTentaclePacket(hitLocation, isAdding = true).messageServer()
	}

}
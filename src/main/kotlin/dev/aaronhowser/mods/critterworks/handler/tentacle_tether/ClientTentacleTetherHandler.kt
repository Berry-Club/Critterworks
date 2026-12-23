package dev.aaronhowser.mods.critterworks.handler.tentacle_tether

import dev.aaronhowser.mods.aaron.client.AaronClientUtil
import dev.aaronhowser.mods.aaron.misc.AaronExtensions.getPovResult
import dev.aaronhowser.mods.aaron.misc.AaronExtensions.status
import dev.aaronhowser.mods.critterworks.handler.tentacle_tether.TentacleTethers.Companion.tetherTentacles
import dev.aaronhowser.mods.critterworks.packet.client_to_server.AddOrRemoveTentaclePacket
import net.minecraft.world.phys.HitResult

object ClientTentacleTetherHandler {

	fun handleKeyPressed() {
		val player = AaronClientUtil.localPlayer ?: return

		val hitResult = player.getPovResult(TentacleTethers.RANGE)
		if (hitResult.type == HitResult.Type.MISS) {
			player.status("Miss!")
			return
		}

		val hitLocation = hitResult.location

		val existingTethers = player.tetherTentacles?.points.orEmpty()
		val existingTether = existingTethers.firstOrNull { it.closerThan(hitLocation, 1.0) }

		if (existingTether != null) {
			AddOrRemoveTentaclePacket(existingTether, isAdding = false).messageServer()
			return
		}

		if (existingTethers.count() > TentacleTethers.MAX_COUNT) {
			player.status("Too many!")
			return
		}

		AddOrRemoveTentaclePacket(hitLocation, isAdding = true).messageServer()
	}

}
package dev.aaronhowser.mods.critterworks.packet.client_to_server

import dev.aaronhowser.mods.aaron.misc.AaronExtensions.status
import dev.aaronhowser.mods.aaron.packet.AaronPacket
import dev.aaronhowser.mods.aaron.serialization.AaronExtraStreamCodecs
import dev.aaronhowser.mods.critterworks.Critterworks
import dev.aaronhowser.mods.critterworks.handler.grappling_octopus.TentacleTethers
import dev.aaronhowser.mods.critterworks.handler.grappling_octopus.TentacleTethers.Companion.tetherTentacles
import dev.aaronhowser.mods.critterworks.item.GrapplingOctopusItem
import io.netty.buffer.ByteBuf
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.network.codec.StreamCodec
import net.minecraft.network.protocol.common.custom.CustomPacketPayload
import net.minecraft.world.phys.Vec3
import net.neoforged.neoforge.network.handling.IPayloadContext

class AddOrRemoveTentaclePacket(
	val tetherPos: Vec3,
	val isAdding: Boolean
) : AaronPacket() {

	override fun type(): CustomPacketPayload.Type<out CustomPacketPayload?> {
		return TYPE
	}

	override fun handleOnServer(context: IPayloadContext) {
		val player = context.player()
		val stats = GrapplingOctopusItem.getOctopusStats(player)

		if (stats == null) {
			player.tetherTentacles = null
			return
		}

		val oldTethers = player
			.tetherTentacles
			?.points
			.orEmpty()

		val newTethers = if (isAdding) {
			if (stats.maxArms <= 0 || stats.maxArmLength <= 0.0) return
			val distance = player.eyePosition.distanceTo(tetherPos)
			if (!distance.isFinite() || distance > stats.maxArmLength) return
			if (tetherPos in oldTethers) return

			oldTethers + tetherPos
		} else {
			oldTethers - tetherPos
		}.takeLast(stats.maxArms)

		player.tetherTentacles = if (newTethers.isEmpty()) {
			null
		} else {
			TentacleTethers(newTethers)
		}

		player.status("${newTethers.size} tethers")
	}

	companion object {
		val TYPE: CustomPacketPayload.Type<AddOrRemoveTentaclePacket> =
			makeType(Critterworks.MOD_ID, "add_or_remove_tentacle")

		val STREAM_CODEC: StreamCodec<ByteBuf, AddOrRemoveTentaclePacket> =
			StreamCodec.composite(
				AaronExtraStreamCodecs.VEC3, AddOrRemoveTentaclePacket::tetherPos,
				ByteBufCodecs.BOOL, AddOrRemoveTentaclePacket::isAdding,
				::AddOrRemoveTentaclePacket
			)
	}

}
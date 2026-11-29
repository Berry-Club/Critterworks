package dev.aaronhowser.mods.critterworks.packet.server_to_client

import dev.aaronhowser.mods.aaron.packet.AaronPacket
import dev.aaronhowser.mods.critterworks.Critterworks
import dev.aaronhowser.mods.critterworks.item.ScoochwormGpsItem
import io.netty.buffer.ByteBuf
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.network.codec.StreamCodec
import net.minecraft.network.protocol.common.custom.CustomPacketPayload
import net.neoforged.neoforge.network.handling.IPayloadContext

class SyncGpsInstallationsPacket(
	val installedCount: Int
) : AaronPacket() {

	override fun type(): CustomPacketPayload.Type<SyncGpsInstallationsPacket> = TYPE

	override fun handleOnClient(context: IPayloadContext) {
		ScoochwormGpsItem.localInstallCount = installedCount
	}

	companion object {
		val TYPE: CustomPacketPayload.Type<SyncGpsInstallationsPacket> =
			makeType(Critterworks.MOD_ID, "sync_gps_installations")

		val STREAM_CODEC: StreamCodec<ByteBuf, SyncGpsInstallationsPacket> = ByteBufCodecs.VAR_INT
			.map(::SyncGpsInstallationsPacket, SyncGpsInstallationsPacket::installedCount)
	}
}
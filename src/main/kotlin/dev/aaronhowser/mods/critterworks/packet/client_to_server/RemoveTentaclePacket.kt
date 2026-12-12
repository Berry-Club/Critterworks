package dev.aaronhowser.mods.critterworks.packet.client_to_server

import dev.aaronhowser.mods.aaron.packet.AaronPacket
import dev.aaronhowser.mods.aaron.serialization.AaronExtraStreamCodecs
import dev.aaronhowser.mods.critterworks.Critterworks
import io.netty.buffer.ByteBuf
import net.minecraft.network.codec.StreamCodec
import net.minecraft.network.protocol.common.custom.CustomPacketPayload
import net.minecraft.world.phys.Vec3

class RemoveTentaclePacket(
	val pos: Vec3
) : AaronPacket() {

	override fun type(): CustomPacketPayload.Type<out CustomPacketPayload?> {
		return TYPE
	}

	companion object {
		val TYPE: CustomPacketPayload.Type<RemoveTentaclePacket> =
			makeType(Critterworks.MOD_ID, "remove_tentacle")

		val STREAM_CODEC: StreamCodec<ByteBuf, RemoveTentaclePacket> =
			AaronExtraStreamCodecs.VEC3.map(::RemoveTentaclePacket, RemoveTentaclePacket::pos)
	}

}
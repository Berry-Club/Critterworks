package dev.aaronhowser.mods.critterworks.packet

import dev.aaronhowser.mods.aaron.packet.AaronPacketRegistrar
import dev.aaronhowser.mods.critterworks.packet.client_to_server.AddOrRemoveTentaclePacket
import dev.aaronhowser.mods.critterworks.packet.client_to_server.SnailShieldMovedPacket
import dev.aaronhowser.mods.critterworks.packet.client_to_server.UseCageOnEvilSnailPacket
import dev.aaronhowser.mods.critterworks.packet.client_to_server.WebLineInteractPacket
import dev.aaronhowser.mods.critterworks.packet.server_to_client.*
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent

object ModPacketHandler : AaronPacketRegistrar {

	fun registerPayloads(event: RegisterPayloadHandlersEvent) {
		val registrar = event.registrar("1")

		toClient(registrar, AddWebLinesPacket.TYPE, AddWebLinesPacket.STREAM_CODEC)
		toClient(registrar, RemoveArachnodePacket.TYPE, RemoveArachnodePacket.STREAM_CODEC)
		toClient(registrar, RemoveWebLinePacket.TYPE, RemoveWebLinePacket.STREAM_CODEC)
		toClient(registrar, ShowWebPathPacket.TYPE, ShowWebPathPacket.STREAM_CODEC)
		toClient(registrar, SyncEvilSnailsPacket.TYPE, SyncEvilSnailsPacket.STREAM_CODEC)
		toClient(registrar, SyncGpsInstallationsPacket.TYPE, SyncGpsInstallationsPacket.STREAM_CODEC)
		toClient(registrar, SyncItemWebPortsPacket.TYPE, SyncItemWebPortsPacket.STREAM_CODEC)
		toClient(registrar, SyncRedstoneWebPowerPacket.TYPE, SyncRedstoneWebPowerPacket.STREAM_CODEC)

		toServer(registrar, SnailShieldMovedPacket.TYPE, SnailShieldMovedPacket.STREAM_CODEC)
		toServer(registrar, UseCageOnEvilSnailPacket.TYPE, UseCageOnEvilSnailPacket.STREAM_CODEC)
		toServer(registrar, WebLineInteractPacket.TYPE, WebLineInteractPacket.STREAM_CODEC)
		toServer(registrar, AddOrRemoveTentaclePacket.TYPE, AddOrRemoveTentaclePacket.STREAM_CODEC)
	}
}
package dev.aaronhowser.mods.critterworks.handler.chunkloader

import dev.aaronhowser.mods.critterworks.packet.server_to_client.SyncGpsInstallationsPacket
import net.minecraft.core.HolderLookup
import net.minecraft.nbt.CompoundTag
import net.minecraft.server.MinecraftServer
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.level.ChunkPos
import net.minecraft.world.level.saveddata.SavedData
import net.neoforged.neoforge.network.PacketDistributor
import java.util.*

class ChunkLoaderHandler : SavedData() {

	private val recordsByAttachment = mutableMapOf<UUID, ChunkLoaderRecord>()

	fun updateRecord(attachmentUuid: UUID, placerUuid: UUID, headUuid: UUID, headChunk: ChunkPos): Boolean {
		val record = ChunkLoaderRecord(attachmentUuid, placerUuid, headUuid, headChunk)
		val existingRecord = recordsByAttachment[attachmentUuid]
		if (existingRecord == record) return false

		recordsByAttachment[attachmentUuid] = record
		setDirty()
		return existingRecord == null
	}

	fun removeRecord(attachmentUuid: UUID): Boolean {
		if (recordsByAttachment.remove(attachmentUuid) == null) return false

		setDirty()
		return true
	}

	fun getRecords(): Collection<ChunkLoaderRecord> = recordsByAttachment.values

	fun getRecordsForPlayer(placerUuid: UUID): Collection<ChunkLoaderRecord> {
		return recordsByAttachment.values.filter { it.placerUuid == placerUuid }
	}

	fun getPlayerAttachmentCount(placerUuid: UUID): Int {
		return getRecordsForPlayer(placerUuid).size
	}

	override fun save(tag: CompoundTag, registries: HolderLookup.Provider): CompoundTag {
		val attachmentsTag = CompoundTag()

		for ((attachmentUuid, record) in recordsByAttachment) {
			val chunkTag = CompoundTag()
			chunkTag.putUUID(PLACER_UUID_TAG, record.placerUuid)
			chunkTag.putUUID(HEAD_UUID_TAG, record.headUuid)
			chunkTag.putInt(X_TAG, record.headChunk.x)
			chunkTag.putInt(Z_TAG, record.headChunk.z)
			attachmentsTag.put(attachmentUuid.toString(), chunkTag)
		}

		tag.put(ATTACHMENTS_TAG, attachmentsTag)
		return tag
	}

	companion object {
		private const val SAVED_DATA_NAME = "critterworks_chunk_loaders"
		private const val ATTACHMENTS_TAG = "Attachments"
		private const val X_TAG = "X"
		private const val Z_TAG = "Z"
		private const val PLACER_UUID_TAG = "PlacerUuid"
		private const val HEAD_UUID_TAG = "HeadUuid"

		private fun load(tag: CompoundTag, registries: HolderLookup.Provider): ChunkLoaderHandler {
			val savedData = ChunkLoaderHandler()
			val attachmentsTag = tag.getCompound(ATTACHMENTS_TAG)

			for (attachmentUuidString in attachmentsTag.allKeys) {
				val result = runCatching {
					UUID.fromString(attachmentUuidString)
				}

				val attachmentUuid = result.getOrNull() ?: continue
				val chunkTag = attachmentsTag.getCompound(attachmentUuidString)

				val x = chunkTag.getInt(X_TAG)
				val z = chunkTag.getInt(Z_TAG)

				if (!chunkTag.hasUUID(PLACER_UUID_TAG) || !chunkTag.hasUUID(HEAD_UUID_TAG)) continue

				savedData.recordsByAttachment[attachmentUuid] = ChunkLoaderRecord(
					attachmentUuid,
					chunkTag.getUUID(PLACER_UUID_TAG),
					chunkTag.getUUID(HEAD_UUID_TAG),
					ChunkPos(x, z)
				)
			}

			return savedData
		}

		fun get(level: ServerLevel): ChunkLoaderHandler {
			return level.dataStorage
				.computeIfAbsent(
					Factory(
						::ChunkLoaderHandler,
						::load
					),
					SAVED_DATA_NAME
				)
		}

		fun getAllRecords(server: MinecraftServer): List<ChunkLoaderRecord> {
			val allLevels = server.allLevels
			val allRecords = mutableListOf<ChunkLoaderRecord>()

			for (level in allLevels) {
				val data = get(level)
				allRecords += data.getRecords()
			}

			return allRecords
		}

		fun getAllRecords(server: MinecraftServer, playerUuid: UUID): List<ChunkLoaderRecord> {
			val allRecords = getAllRecords(server)
			return allRecords.filter { it.placerUuid == playerUuid }
		}

		fun synchronizePlayer(server: MinecraftServer, playerUuid: UUID) {
			val player = server.playerList.getPlayer(playerUuid) ?: return
			val installedCount = getAllRecords(server, playerUuid).size

			PacketDistributor.sendToPlayer(
				player,
				SyncGpsInstallationsPacket(installedCount)
			)
		}
	}
}
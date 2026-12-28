package dev.aaronhowser.mods.critterworks.entity

import net.minecraft.nbt.CompoundTag
import net.minecraft.network.syncher.SynchedEntityData
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.level.Level

class ItemMagpieFakeEntity(entityType: EntityType<*>, level: Level) : Entity(entityType, level) {

	override fun defineSynchedData(builder: SynchedEntityData.Builder) {
	}

	override fun readAdditionalSaveData(compound: CompoundTag) {
	}

	override fun addAdditionalSaveData(compound: CompoundTag) {
	}
}
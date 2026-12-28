package dev.aaronhowser.mods.critterworks.entity

import dev.aaronhowser.mods.critterworks.item.component.ItemFilterComponent
import net.minecraft.nbt.CompoundTag
import net.minecraft.network.syncher.SynchedEntityData
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.OwnableEntity
import net.minecraft.world.entity.item.ItemEntity
import net.minecraft.world.level.Level
import java.util.*

class ItemMagpieFakeEntity(
	entityType: EntityType<*>,
	level: Level
) : Entity(entityType, level), OwnableEntity {

	private var ownerUuid: UUID? = null
	private var filter: ItemFilterComponent = ItemFilterComponent.ALWAYS_PASS
	private var currentTarget: ItemEntity? = null

	override fun getOwnerUUID(): UUID? = ownerUuid

	override fun defineSynchedData(builder: SynchedEntityData.Builder) {
	}

	override fun readAdditionalSaveData(compound: CompoundTag) {
	}

	override fun addAdditionalSaveData(compound: CompoundTag) {
	}

}
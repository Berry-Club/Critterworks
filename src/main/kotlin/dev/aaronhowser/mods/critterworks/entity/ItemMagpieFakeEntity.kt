package dev.aaronhowser.mods.critterworks.entity

import dev.aaronhowser.mods.aaron.misc.AaronExtensions.isDamageSource
import dev.aaronhowser.mods.critterworks.item.component.ItemFilterComponent
import dev.aaronhowser.mods.critterworks.registry.ModEntityTypes
import net.minecraft.nbt.CompoundTag
import net.minecraft.network.syncher.SynchedEntityData
import net.minecraft.server.level.ServerPlayer
import net.minecraft.tags.DamageTypeTags
import net.minecraft.world.ContainerHelper
import net.minecraft.world.Containers
import net.minecraft.world.SimpleContainer
import net.minecraft.world.damagesource.DamageSource
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.OwnableEntity
import net.minecraft.world.entity.item.ItemEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.level.Level
import java.util.*

class ItemMagpieFakeEntity(
	entityType: EntityType<*>,
	level: Level
) : Entity(entityType, level), OwnableEntity {

	val inventory = SimpleContainer(2)

	private var ownerUuid: UUID? = null
	private var filter: ItemFilterComponent = ItemFilterComponent.ALWAYS_PASS
	private var currentTarget: ItemEntity? = null

	override fun tick() {
		super.tick()

		val owner = owner
		if (owner !is Player) {
			discard()
			return
		}
	}

	override fun getOwnerUUID(): UUID? = ownerUuid

	override fun isInvulnerableTo(source: DamageSource): Boolean {
		return source.isDamageSource(DamageTypeTags.BYPASSES_INVULNERABILITY)
	}

	override fun defineSynchedData(builder: SynchedEntityData.Builder) {}

	override fun readAdditionalSaveData(compound: CompoundTag) {
		ContainerHelper.loadAllItems(compound, inventory.items, registryAccess())
	}

	override fun addAdditionalSaveData(compound: CompoundTag) {
		ContainerHelper.saveAllItems(compound, inventory.items, registryAccess())
	}

	override fun remove(reason: RemovalReason) {
		val level = level()
		if (!level.isClientSide && reason.shouldDestroy()) {
			Containers.dropContents(level, this, inventory)
		}

		super.remove(reason)
	}

	companion object {
		fun spawn(
			owner: ServerPlayer,
			filter: ItemFilterComponent,
			currentTarget: ItemEntity?,
		): ItemMagpieFakeEntity? {
			val level = owner.serverLevel()
			val entity = ModEntityTypes.FAKE_ITEM_MAGPIE.get()
				.create(level)
				?: return null

			entity.filter = filter
			entity.ownerUuid = owner.uuid
			entity.currentTarget = currentTarget

			return entity
		}
	}

}
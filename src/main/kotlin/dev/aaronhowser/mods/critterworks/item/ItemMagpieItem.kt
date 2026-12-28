package dev.aaronhowser.mods.critterworks.item

import dev.aaronhowser.mods.critterworks.entity.ItemMagpieFakeEntity
import dev.aaronhowser.mods.critterworks.item.component.ItemFilterComponent
import dev.aaronhowser.mods.critterworks.registry.ModDataComponents
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import top.theillusivec4.curios.api.SlotContext
import top.theillusivec4.curios.api.type.capability.ICurioItem

class ItemMagpieItem(properties: Properties) : Item(properties), ICurioItem {

	override fun curioTick(slotContext: SlotContext, stack: ItemStack) {
		val player = slotContext.entity as? ServerPlayer ?: return
		val level = player.serverLevel()

		val existingEntityUuid = stack.get(ModDataComponents.MOB_UUID)
		if (existingEntityUuid != null) {
			val entity = level.getEntity(existingEntityUuid)
			if (entity is ItemMagpieFakeEntity) {
				return
			} else {
				stack.remove(ModDataComponents.MOB_UUID)
			}
		}

		val filter = stack.getOrDefault(ModDataComponents.ITEM_FILTER, ItemFilterComponent.ALWAYS_PASS)
		val entity = ItemMagpieFakeEntity.spawn(player, filter) ?: return
		stack.set(ModDataComponents.MOB_UUID, entity.uuid)
	}

}
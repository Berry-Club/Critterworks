package dev.aaronhowser.mods.critterworks.item

import dev.aaronhowser.mods.aaron.misc.AaronExtensions.toComponent
import dev.aaronhowser.mods.aaron.misc.AaronExtensions.toGrayComponent
import dev.aaronhowser.mods.critterworks.datagen.language.ModMenuLang
import dev.aaronhowser.mods.critterworks.entity.ItemMagpieFakeEntity
import dev.aaronhowser.mods.critterworks.item.component.ItemFilterComponent
import dev.aaronhowser.mods.critterworks.item.component.MagpieStatsComponent
import dev.aaronhowser.mods.critterworks.registry.ModDataComponents
import net.minecraft.ChatFormatting
import net.minecraft.network.chat.Component
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.TooltipFlag
import top.theillusivec4.curios.api.SlotContext
import top.theillusivec4.curios.api.type.capability.ICurioItem

class ItemMagpieItem(properties: Properties) : Item(properties), ICurioItem {

	override fun appendHoverText(
		stack: ItemStack,
		context: TooltipContext,
		tooltipComponents: MutableList<Component>,
		tooltipFlag: TooltipFlag
	) {
		if (!tooltipFlag.hasShiftDown()) {
			tooltipComponents += ModMenuLang.SHIFT_FOR_INFO
				.toComponent()
				.withStyle(ChatFormatting.DARK_GRAY)
			return
		}

		val stats = stack.getOrDefault(ModDataComponents.MAGPIE_STATS, MagpieStatsComponent.DEFAULT)
		val speed = "%.2f".format(stats.flightSpeed)
		val radius = "%.2f".format(stats.searchRadius)

		tooltipComponents += ModMenuLang.MAGPIE_FLIGHT_SPEED.toGrayComponent(speed)
		tooltipComponents += ModMenuLang.MAGPIE_SEARCH_RADIUS.toGrayComponent(radius)

		tooltipComponents += if (stats.teleportsItems) {
			ModMenuLang.MAGPIE_TELEPORTS_ITEMS.toGrayComponent()
		} else {
			ModMenuLang.MAGPIE_SLOTS.toGrayComponent(stats.slots)
		}

		if (stats.ghostsThroughBlocks) {
			tooltipComponents += ModMenuLang.MAGPIE_GHOSTS_THROUGH_BLOCKS.toGrayComponent()
		}
	}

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
		val stats = stack.getOrDefault(ModDataComponents.MAGPIE_STATS, MagpieStatsComponent.DEFAULT)
		val entity = ItemMagpieFakeEntity.spawn(player, filter, stats) ?: return
		stack.set(ModDataComponents.MOB_UUID, entity.uuid)
	}

	override fun canEquipFromUse(slotContext: SlotContext, stack: ItemStack): Boolean = true
	override fun canSync(slotContext: SlotContext, stack: ItemStack): Boolean = true

	companion object {
		val DEFAULT_PROPERTIES: () -> Properties = {
			Properties()
				.stacksTo(1)
				.component(ModDataComponents.MAGPIE_STATS.get(), MagpieStatsComponent.DEFAULT)
		}
	}

}
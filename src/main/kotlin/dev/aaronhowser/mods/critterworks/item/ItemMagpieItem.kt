package dev.aaronhowser.mods.critterworks.item

import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import top.theillusivec4.curios.api.SlotContext
import top.theillusivec4.curios.api.type.capability.ICurioItem

class ItemMagpieItem(properties: Properties) : Item(properties), ICurioItem {

	override fun curioTick(slotContext: SlotContext?, stack: ItemStack?) {
		super.curioTick(slotContext, stack)
	}

}
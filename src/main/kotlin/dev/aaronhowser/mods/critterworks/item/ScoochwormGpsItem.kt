package dev.aaronhowser.mods.critterworks.item

import dev.aaronhowser.mods.aaron.misc.AaronExtensions.toGrayComponent
import dev.aaronhowser.mods.critterworks.config.ServerConfig
import dev.aaronhowser.mods.critterworks.datagen.language.ModMenuLang
import net.minecraft.network.chat.Component
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.TooltipFlag

class ScoochwormGpsItem(properties: Properties) : Item(properties) {

	override fun appendHoverText(
		stack: ItemStack,
		context: TooltipContext,
		tooltipComponents: MutableList<Component>,
		tooltipFlag: TooltipFlag
	) {
		tooltipComponents += ModMenuLang.GPS_TOOLTIP.toGrayComponent()
		tooltipComponents += ModMenuLang.GPS_INSTALLED_TOOLTIP.toGrayComponent(
			localInstallCount,
			ServerConfig.CONFIG.maxChunkLoadersPerPlayer.get()
		)
	}

	companion object {
		var localInstallCount = 0
	}
}
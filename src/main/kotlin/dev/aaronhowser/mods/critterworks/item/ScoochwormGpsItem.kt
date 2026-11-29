package dev.aaronhowser.mods.critterworks.item

import dev.aaronhowser.mods.aaron.misc.AaronExtensions.toComponent
import dev.aaronhowser.mods.aaron.misc.AaronExtensions.toGrayComponent
import dev.aaronhowser.mods.critterworks.config.ServerConfig
import dev.aaronhowser.mods.critterworks.datagen.language.ModMenuLang
import net.minecraft.ChatFormatting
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
		tooltipComponents += ModMenuLang.GPS_INSTALLED_TOOLTIP.toGrayComponent(
			localInstallCount,
			ServerConfig.CONFIG.maxChunkLoadersPerPlayer.get()
		)

		if (tooltipFlag.hasShiftDown()) {
			tooltipComponents += ModMenuLang.GPS_TOOLTIP.toGrayComponent()
		} else {
			tooltipComponents += ModMenuLang.SHIFT_FOR_INFO
				.toComponent()
				.withStyle(ChatFormatting.DARK_GRAY)
		}
	}

	companion object {
		var localInstallCount = 0
	}
}
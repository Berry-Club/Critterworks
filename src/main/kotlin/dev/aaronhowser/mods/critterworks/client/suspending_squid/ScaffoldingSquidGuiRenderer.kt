package dev.aaronhowser.mods.critterworks.client.suspending_squid

import dev.aaronhowser.mods.aaron.client.AaronClientUtil
import dev.aaronhowser.mods.critterworks.Critterworks
import dev.aaronhowser.mods.critterworks.item.SuspendingSquidItem
import dev.aaronhowser.mods.critterworks.item.SuspendingSquidItem.Companion.squidStamina
import dev.aaronhowser.mods.critterworks.registry.ModDataComponents
import net.minecraft.client.DeltaTracker
import net.minecraft.client.gui.GuiGraphics

//TODO: Use something different
object ScaffoldingSquidGuiRenderer {

	val LAYER_NAME = Critterworks.modResource("scaffolding_squid_gui_layer")
	private val JUMP_BAR_BACKGROUND = Critterworks.modResource("hud/jump_bar_background")
	private val JUMP_BAR_PROGRESS = Critterworks.modResource("hud/jump_bar_progress")

	fun render(guiGraphics: GuiGraphics, deltaTracker: DeltaTracker) {
		val player = AaronClientUtil.localPlayer ?: return

		val wornSquid = SuspendingSquidItem.getWornSquid(player)
		val stats = wornSquid.get(ModDataComponents.SQUID_STATS) ?: return

		val max = stats.maxStamina
		if (max <= 0) return

		val current = wornSquid.squidStamina

		val fraction = current / max
		val left = guiGraphics.guiWidth() / 2 - 91
		val top = guiGraphics.guiHeight() - 49
		val progressWidth = (fraction * 182).toInt()

		guiGraphics.blitSprite(JUMP_BAR_BACKGROUND, left, top, 182, 5)

		if (progressWidth <= 0) return

		guiGraphics.blitSprite(
			JUMP_BAR_PROGRESS,
			182,
			5,
			0,
			0,
			left,
			top,
			progressWidth,
			5
		)
	}

}
package dev.aaronhowser.mods.critterworks.item

import dev.aaronhowser.mods.aaron.misc.AaronExtensions.isBlock
import dev.aaronhowser.mods.aaron.misc.AaronExtensions.isServerSide
import dev.aaronhowser.mods.aaron.misc.AaronExtensions.status
import dev.aaronhowser.mods.aaron.misc.AaronExtensions.toBlockPos
import dev.aaronhowser.mods.aaron.misc.AaronExtensions.toComponent
import dev.aaronhowser.mods.aaron.misc.AaronExtensions.toGrayComponent
import dev.aaronhowser.mods.critterworks.datagen.language.ModMenuLang
import dev.aaronhowser.mods.critterworks.handler.sparkbug.PollenPointInteractionResult
import dev.aaronhowser.mods.critterworks.registry.ModBlockEntityTypes
import dev.aaronhowser.mods.critterworks.registry.ModBlocks
import dev.aaronhowser.mods.critterworks.registry.ModDataComponents
import net.minecraft.ChatFormatting
import net.minecraft.network.chat.Component
import net.minecraft.world.InteractionHand
import net.minecraft.world.InteractionResult
import net.minecraft.world.InteractionResultHolder
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.TooltipFlag
import net.minecraft.world.item.context.UseOnContext
import net.minecraft.world.level.Level
import kotlin.jvm.optionals.getOrNull

class SparkpollenPouchItem(properties: Properties) : Item(properties) {

	override fun appendHoverText(
		stack: ItemStack,
		context: TooltipContext,
		tooltipComponents: MutableList<Component>,
		tooltipFlag: TooltipFlag
	) {
		if (tooltipFlag.hasShiftDown()) {
			tooltipComponents += ModMenuLang.SPARKPOLLEN_INSTRUCTIONS.toGrayComponent()
			tooltipComponents += ModMenuLang.SPARKPOLLEN_MODE_INSTRUCTIONS.toGrayComponent()
		} else {
			tooltipComponents += ModMenuLang.SHIFT_FOR_INFO
				.toComponent()
				.withStyle(ChatFormatting.DARK_GRAY)
		}
	}

	override fun use(
		level: Level,
		player: Player,
		usedHand: InteractionHand
	): InteractionResultHolder<ItemStack> {
		if (!player.isSecondaryUseActive) return super.use(level, player, usedHand)

		val usedStack = player.getItemInHand(usedHand)
		val wasInput = usedStack.getOrDefault(ModDataComponents.IS_INPUT, true)
		usedStack.set(ModDataComponents.IS_INPUT, !wasInput)

		if (wasInput) {
			player.status("Set to output")
		} else {
			player.status("Set to input")
		}

		return InteractionResultHolder.sidedSuccess(usedStack, level.isClientSide)
	}

	override fun useOn(context: UseOnContext): InteractionResult {
		val level = context.level
		val pos = context.clickedPos

		val stack = context.itemInHand

		val clickedState = level.getBlockState(pos)
		if (clickedState.isBlock(ModBlocks.SPARKBUG_BUSH)) {
			stack.set(ModDataComponents.SPARKBUG_BUSH, pos.asLong())
			return InteractionResult.SUCCESS
		}

		val bushPos = stack.get(ModDataComponents.SPARKBUG_BUSH)
			?.toBlockPos()
			?: return InteractionResult.PASS
		val bushBe = level.getBlockEntity(bushPos, ModBlockEntityTypes.SPARKBUG_BUSH.get())
			.getOrNull()
			?: return InteractionResult.PASS

		if (level.isServerSide) {
			val clickedDirection = context.clickedFace
			val isInput = stack.getOrDefault(ModDataComponents.IS_INPUT, true)

			val player = context.player
			val result = bushBe.togglePollenPoint(level, pos, clickedDirection, isInput)

			if (result is PollenPointInteractionResult.Failed) {
				player?.status(result.message)
			}
		}

		return InteractionResult.SUCCESS
	}

	companion object {
		val DEFAULT_PROPERTIES = {
			Properties()
				.stacksTo(1)
				.component(ModDataComponents.SPARKBUG_BUSH, 0)
				.component(ModDataComponents.IS_INPUT, true)
		}
	}

}
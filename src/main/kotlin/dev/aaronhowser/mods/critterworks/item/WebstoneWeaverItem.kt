package dev.aaronhowser.mods.critterworks.item

import dev.aaronhowser.mods.aaron.misc.AaronExtensions.status
import dev.aaronhowser.mods.aaron.misc.AaronExtensions.toComponent
import dev.aaronhowser.mods.aaron.misc.AaronExtensions.toGrayComponent
import dev.aaronhowser.mods.critterworks.datagen.language.ModMenuLang
import dev.aaronhowser.mods.critterworks.datagen.language.ModMessageLang
import dev.aaronhowser.mods.critterworks.handler.web.common.node.WebBlockAnchor
import dev.aaronhowser.mods.critterworks.handler.web.common.node.WebLineAnchor
import dev.aaronhowser.mods.critterworks.handler.web.common.node.WebNode
import dev.aaronhowser.mods.critterworks.handler.web.redstone.RedstoneWebHandler
import dev.aaronhowser.mods.critterworks.handler.web.redstone.RedstoneWebLine
import dev.aaronhowser.mods.critterworks.handler.web.redstone.interaction.RedstoneWebLineInteractionItem
import dev.aaronhowser.mods.critterworks.handler.web.redstone.interaction.RedstoneWebNodeInteractionItem
import dev.aaronhowser.mods.critterworks.handler.web.redstone.node.ArachnodePort
import dev.aaronhowser.mods.critterworks.item.component.WebNodeDataComponent
import dev.aaronhowser.mods.critterworks.registry.ModDataComponents
import dev.aaronhowser.mods.critterworks.registry.ModItems
import net.minecraft.ChatFormatting
import net.minecraft.network.chat.Component
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.InteractionHand
import net.minecraft.world.InteractionResult
import net.minecraft.world.InteractionResultHolder
import net.minecraft.world.entity.SlotAccess
import net.minecraft.world.entity.player.Player
import net.minecraft.world.inventory.ClickAction
import net.minecraft.world.inventory.Slot
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.TooltipFlag
import net.minecraft.world.item.context.UseOnContext
import net.minecraft.world.level.ClipContext
import net.minecraft.world.level.Level
import net.minecraft.world.phys.HitResult
import java.util.*
import java.util.function.Supplier
import kotlin.math.ceil

class WebstoneWeaverItem(properties: Properties) : Item(properties),
	RedstoneWebNodeInteractionItem,
	RedstoneWebLineInteractionItem {

	override fun useOn(context: UseOnContext): InteractionResult {
		val level = context.level
		if (level !is ServerLevel) return InteractionResult.SUCCESS

		val player = context.player ?: return InteractionResult.PASS
		val selectedAnchor = WebBlockAnchor.create(
			context.clickedPos,
			context.clickedFace,
			context.clickLocation
		)

		handleNodeSelection(level, player, context.itemInHand, selectedAnchor)
		return InteractionResult.CONSUME
	}

	override fun use(
		level: Level,
		player: Player,
		usedHand: InteractionHand
	): InteractionResultHolder<ItemStack> {
		val usedStack = player.getItemInHand(usedHand)
		if (player.isSecondaryUseActive && usedStack.has(ModDataComponents.WEB_NODE)) {
			usedStack.remove(ModDataComponents.WEB_NODE)
			return InteractionResultHolder.sidedSuccess(usedStack, level.isClientSide)
		}

		return super.use(level, player, usedHand)
	}

	override fun isFoil(stack: ItemStack): Boolean {
		return stack.has(ModDataComponents.WEB_NODE)
	}

	override fun overrideOtherStackedOnMe(
		thisStack: ItemStack,
		otherStack: ItemStack,
		slot: Slot,
		action: ClickAction,
		player: Player,
		access: SlotAccess
	): Boolean {
		if (action != ClickAction.PRIMARY || !slot.allowModification(player)) return false
		return insertWebstone(thisStack, otherStack)
	}

	override fun overrideStackedOnOther(
		thisStack: ItemStack,
		slot: Slot,
		action: ClickAction,
		player: Player
	): Boolean {
		if (action != ClickAction.PRIMARY || !slot.allowModification(player)) return false
		return insertWebstone(thisStack, slot.item)
	}

	private fun insertWebstone(weaver: ItemStack, webstoneStack: ItemStack): Boolean {
		if (webstoneStack.item !== ModItems.WEBSTONE.get()) return false

		val storedWebstone = weaver.getOrDefault(ModDataComponents.STORED_WEBSTONE, 0.0)
		val availableCapacity = MAX_STORED_WEBSTONE - storedWebstone

		if (availableCapacity <= 0.0) return false

		val webstoneToInsert = minOf(webstoneStack.count, ceil(availableCapacity).toInt())
		val insertedWebstone = minOf(webstoneToInsert.toDouble(), availableCapacity)

		weaver.set(ModDataComponents.STORED_WEBSTONE, storedWebstone + insertedWebstone)
		webstoneStack.shrink(webstoneToInsert)
		return true
	}

	override fun appendHoverText(
		stack: ItemStack,
		context: TooltipContext,
		tooltipComponents: MutableList<Component>,
		tooltipFlag: TooltipFlag
	) {
		val storedWebstone = stack.getOrDefault(ModDataComponents.STORED_WEBSTONE, 0.0)
		val formattedWebstone = String.format(Locale.ROOT, "%.2f", storedWebstone)

		tooltipComponents += ModMenuLang.WEBSTONE.toGrayComponent(
			formattedWebstone,
			MAX_STORED_WEBSTONE.toInt()
		)

		if (tooltipFlag.hasShiftDown()) {
			tooltipComponents += ModMenuLang.WEBSTONE_REFILL_INSTRUCTIONS.toGrayComponent()
			tooltipComponents += ModMenuLang.WEBSTONE_WEAVER_INSTRUCTIONS.toGrayComponent()
		} else {
			tooltipComponents += ModMenuLang.SHIFT_FOR_INFO
				.toComponent()
				.withStyle(ChatFormatting.DARK_GRAY)
		}
	}

	override fun interactWithRedstoneWebNode(
		level: ServerLevel,
		player: ServerPlayer,
		itemStack: ItemStack,
		node: WebNode
	) {
		handleNodeSelection(level, player, itemStack, node)
	}

	override fun interactWithRedstoneWebLine(
		level: ServerLevel,
		player: ServerPlayer,
		itemStack: ItemStack,
		line: RedstoneWebLine,
		target: WebLineAnchor
	) {
		handleNodeSelection(level, player, itemStack, target)
	}

	fun handleNodeSelection(
		level: ServerLevel,
		player: Player,
		itemStack: ItemStack,
		selectedNode: WebNode
	) {
		val firstNode = itemStack.get(ModDataComponents.WEB_NODE)?.node
		if (firstNode == null) {
			itemStack.set(ModDataComponents.WEB_NODE, WebNodeDataComponent(selectedNode))
			player.status(ModMessageLang.WEBSTONE_FIRST_NODE_MESSAGE.toComponent())
			return
		}

		val redstoneWebHandler = RedstoneWebHandler.get(level)
		if (firstNode is WebLineAnchor && redstoneWebHandler.getLine(firstNode.parentLineUuid) == null) {
			itemStack.remove(ModDataComponents.WEB_NODE)
			return
		}

		if (firstNode is ArachnodePort && redstoneWebHandler.getOwningArachnode(firstNode) == null) {
			itemStack.remove(ModDataComponents.WEB_NODE)
			return
		}

		val canonicalFirstNode = redstoneWebHandler.getCanonicalNode(firstNode)
		val canonicalSelectedNode = redstoneWebHandler.getCanonicalNode(selectedNode)
		val invalidMessage = getInvalidMessage(
			level,
			player,
			itemStack,
			canonicalFirstNode,
			canonicalSelectedNode
		)

		if (invalidMessage != null) {
			player.status(invalidMessage.toComponent())
			return
		}

		if (!player.hasInfiniteMaterials()) {
			val lineLength = canonicalFirstNode.position.distanceTo(canonicalSelectedNode.position)
			val webstoneCost = lineLength * WEBSTONE_PER_BLOCK
			val remainingWebstone = itemStack
				.getOrDefault(ModDataComponents.STORED_WEBSTONE, 0.0) - webstoneCost

			itemStack.set(
				ModDataComponents.STORED_WEBSTONE,
				remainingWebstone.coerceAtLeast(0.0)
			)
		}

		val line = RedstoneWebLine(UUID.randomUUID(), canonicalFirstNode, canonicalSelectedNode)
		redstoneWebHandler.addLine(level, line)
		itemStack.remove(ModDataComponents.WEB_NODE)
		player.status(ModMessageLang.WEBSTONE_LINE_CREATED_MESSAGE.toComponent())
	}

	private fun getInvalidMessage(
		level: Level,
		player: Player,
		itemStack: ItemStack,
		firstNode: WebNode,
		secondNode: WebNode
	): String? {
		if (firstNode.uuid == secondNode.uuid) {
			return ModMessageLang.SAME_LINE_MESSAGE
		}

		val areAnchorsOnSameLine = firstNode is WebLineAnchor &&
			secondNode is WebLineAnchor &&
			firstNode.parentLineUuid == secondNode.parentLineUuid
		if (areAnchorsOnSameLine) {
			return ModMessageLang.SAME_LINE_MESSAGE
		}

		if (firstNode.position.distanceToSqr(secondNode.position) >= MAX_LENGTH * MAX_LENGTH) {
			return ModMessageLang.WEBSTONE_TOO_LONG_MESSAGE
		}

		if (!player.hasInfiniteMaterials()) {
			val lineLength = firstNode.position.distanceTo(secondNode.position)
			val webstoneCost = lineLength * WEBSTONE_PER_BLOCK
			val availableWebstone = itemStack.getOrDefault(ModDataComponents.STORED_WEBSTONE, 0.0)

			if (webstoneCost > availableWebstone) {
				return ModMessageLang.NOT_ENOUGH_WEBSTONE_MESSAGE
			}
		}

		val clipContext = ClipContext(
			firstNode.position,
			secondNode.position,
			ClipContext.Block.COLLIDER,
			ClipContext.Fluid.NONE,
			player
		)
		if (level.clip(clipContext).type != HitResult.Type.MISS) {
			return ModMessageLang.WEBSTONE_OBSTRUCTED_MESSAGE
		}

		return null
	}

	fun canCreateLine(
		level: Level,
		player: Player,
		itemStack: ItemStack,
		firstNode: WebNode,
		secondNode: WebNode
	): Boolean {
		return getInvalidMessage(level, player, itemStack, firstNode, secondNode) == null
	}

	companion object {
		private const val MAX_LENGTH = 10.0
		private const val WEBSTONE_PER_BLOCK = 2.0
		const val MAX_STORED_WEBSTONE = 1024.0

		val DEFAULT_PROPERTIES: Supplier<Properties> = Supplier {
			Properties()
				.stacksTo(1)
				.component(ModDataComponents.STORED_WEBSTONE.get(), 0.0)
		}
	}
}
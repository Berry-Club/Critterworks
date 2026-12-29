package dev.aaronhowser.mods.critterworks.item

import dev.aaronhowser.mods.aaron.misc.AaronExtensions.isItem
import dev.aaronhowser.mods.aaron.misc.AaronExtensions.toComponent
import dev.aaronhowser.mods.aaron.misc.AaronExtensions.toGrayComponent
import dev.aaronhowser.mods.critterworks.datagen.language.ModMenuLang
import dev.aaronhowser.mods.critterworks.handler.grappling_octopus.SquidStats
import dev.aaronhowser.mods.critterworks.handler.grappling_octopus.TentacleTethers.Companion.TETHER_FLIGHT_MOD
import dev.aaronhowser.mods.critterworks.handler.grappling_octopus.TentacleTethers.Companion.tetherTentacles
import dev.aaronhowser.mods.critterworks.registry.ModDataComponents
import dev.aaronhowser.mods.critterworks.registry.ModItems
import net.minecraft.ChatFormatting
import net.minecraft.network.chat.Component
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.TooltipFlag
import net.minecraft.world.level.Level
import net.neoforged.neoforge.common.NeoForgeMod
import top.theillusivec4.curios.api.CuriosApi
import top.theillusivec4.curios.api.SlotContext
import top.theillusivec4.curios.api.type.capability.ICurioItem
import kotlin.jvm.optionals.getOrNull

class SuspendingSquidItem(properties: Properties) : Item(properties), ICurioItem {

	override fun onUnequip(
		slotContext: SlotContext,
		newStack: ItemStack,
		stack: ItemStack
	) {
		if (!newStack.isItem(this)) {
			val player = slotContext.entity
			if (player is ServerPlayer) {
				player.tetherTentacles = null
			}
		}

		super.onUnequip(slotContext, newStack, stack)
	}

	override fun curioTick(slotContext: SlotContext, stack: ItemStack) {
		val player = slotContext.entity as? ServerPlayer ?: return
		val stats = stack.get(ModDataComponents.SQUID_STATS) ?: return

		if (player.abilities.flying) {
			val flightAttribute = player.getAttribute(NeoForgeMod.CREATIVE_FLIGHT) ?: return
			if (flightAttribute.hasModifier(TETHER_FLIGHT_MOD)) {
				discharge(stack, stats)
			}
		} else if (stack.squidStamina < stats.maxStamina) {
			charge(stack, stats)
		}
	}

	override fun inventoryTick(
		stack: ItemStack,
		level: Level,
		entity: Entity,
		slotId: Int,
		isSelected: Boolean
	) {
		val stats = stack.get(ModDataComponents.SQUID_STATS)
		val isWorn = entity is Player && getWornSquid(entity) === stack
		if (!level.isClientSide && stats != null && !isWorn) {
			charge(stack, stats)
		}

		super.inventoryTick(stack, level, entity, slotId, isSelected)
	}

	override fun shouldCauseReequipAnimation(
		oldStack: ItemStack,
		newStack: ItemStack,
		slotChanged: Boolean
	): Boolean {
		if (slotChanged || oldStack.item != newStack.item) return true
		if (ItemStack.matches(oldStack, newStack)) return false

		val previousStack = oldStack.copy()
		previousStack.set(ModDataComponents.SQUID_STAMINA, newStack.get(ModDataComponents.SQUID_STAMINA))
		return !ItemStack.matches(previousStack, newStack)
	}

	override fun appendHoverText(
		stack: ItemStack,
		context: TooltipContext,
		tooltipComponents: MutableList<Component>,
		tooltipFlag: TooltipFlag
	) {
		val stats = stack.getOrDefault(ModDataComponents.SQUID_STATS, SquidStats.DEFAULT)
		val drainPerSecond = stats.staminaDrain * 20

		val duration = if (drainPerSecond > 0) {
			"%.2f".format(stats.maxStamina / drainPerSecond)
		} else {
			"∞"
		}

		tooltipComponents += ModMenuLang.SQUID_MAX_DURATION.toGrayComponent(duration)

		if (tooltipFlag.hasShiftDown()) {
			val length = "%.2f".format(stats.maxArmLength)
			val speed = "%.2f".format(stats.flightSpeedMod)
			val maxStamina = "%.2f".format(stats.maxStamina)
			val drain = "%.2f".format(drainPerSecond)

			tooltipComponents += ModMenuLang.SQUID_ARMS.toGrayComponent(stats.maxArms)
			tooltipComponents += ModMenuLang.SQUID_ARM_LENGTH.toGrayComponent(length)
			tooltipComponents += ModMenuLang.SQUID_SPEED.toGrayComponent(speed)
			tooltipComponents += ModMenuLang.SQUID_MAX_STAMINA.toGrayComponent(maxStamina)
			tooltipComponents += ModMenuLang.SQUID_STAMINA_DRAIN.toGrayComponent(drain)
		} else {
			tooltipComponents += ModMenuLang.SHIFT_FOR_INFO
				.toComponent()
				.withStyle(ChatFormatting.DARK_GRAY)
		}
	}

	override fun canEquipFromUse(slotContext: SlotContext, stack: ItemStack): Boolean = true
	override fun canSync(slotContext: SlotContext, stack: ItemStack): Boolean = true

	companion object {
		val DEFAULT_PROPERTIES: () -> Properties = {
			Properties()
				.stacksTo(1)
				.component(ModDataComponents.SQUID_STATS.get(), SquidStats.DEFAULT)
				.component(ModDataComponents.SQUID_STAMINA, SquidStats.DEFAULT.maxStamina)
		}

		var ItemStack.squidStamina: Double
			get() = getOrDefault(ModDataComponents.SQUID_STAMINA, 0.0)
			set(value) {
				set(ModDataComponents.SQUID_STAMINA, value)
			}

		fun getWornSquid(player: Player): ItemStack {
			val inventory = CuriosApi.getCuriosInventory(player)
				.getOrNull() ?: return ItemStack.EMPTY

			return inventory.findFirstCurio(ModItems.SUSPENDING_SQUID.get())
				.getOrNull()
				?.stack()
				?: ItemStack.EMPTY
		}

		fun getSquidStats(player: Player): SquidStats? {
			return getWornSquid(player).get(ModDataComponents.SQUID_STATS)
		}

		private fun charge(stack: ItemStack, stats: SquidStats) {
			val new = stack.squidStamina + 1
			stack.squidStamina = new.coerceAtMost(stats.maxStamina)
		}

		private fun discharge(stack: ItemStack, stats: SquidStats) {
			val new = stack.squidStamina - stats.staminaDrain
			stack.squidStamina = new.coerceAtLeast(0.0)
		}
	}

}
package dev.aaronhowser.mods.critterworks.item

import dev.aaronhowser.mods.critterworks.handler.grappling_octopus.OctopusStats
import dev.aaronhowser.mods.critterworks.handler.grappling_octopus.TentacleTethers
import dev.aaronhowser.mods.critterworks.handler.grappling_octopus.TentacleTethers.Companion.tetherTentacles
import dev.aaronhowser.mods.critterworks.registry.ModDataComponents
import dev.aaronhowser.mods.critterworks.registry.ModItems
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import top.theillusivec4.curios.api.CuriosApi
import top.theillusivec4.curios.api.SlotContext
import top.theillusivec4.curios.api.type.capability.ICurioItem
import kotlin.jvm.optionals.getOrNull

class GrapplingOctopusItem(properties: Properties) : Item(properties), ICurioItem {

	override fun onUnequip(
		slotContext: SlotContext,
		newStack: ItemStack,
		stack: ItemStack
	) {
		val player = slotContext.entity
		if (player is Player) {
			player.tetherTentacles = null
		}

		super.onUnequip(slotContext, newStack, stack)
	}

	companion object {
		private val DEFAULT_STATS = OctopusStats(
			maxArms = TentacleTethers.MAX_COUNT,
			maxArmLength = TentacleTethers.RANGE,
			flightSpeedMod = 1.0,
			maxStamina = 100.0,
			staminaDrain = 1.0
		)

		val DEFAULT_PROPERTIES: () -> Properties = {
			Properties()
				.stacksTo(1)
				.component(ModDataComponents.OCTOPUS_STATS.get(), DEFAULT_STATS)
		}

		@JvmStatic
		fun getWornOctopus(player: Player): ItemStack {
			val inventory = CuriosApi.getCuriosInventory(player)
				.getOrNull() ?: return ItemStack.EMPTY

			return inventory.findFirstCurio(ModItems.GRAPPLING_OCTOPUS.get())
				.getOrNull()
				?.stack()
				?: ItemStack.EMPTY
		}

		@JvmStatic
		fun getOctopusStats(player: Player): OctopusStats? {
			return getWornOctopus(player).get(ModDataComponents.OCTOPUS_STATS)
		}
	}

}
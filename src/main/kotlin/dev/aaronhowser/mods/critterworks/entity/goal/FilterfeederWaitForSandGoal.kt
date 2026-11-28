package dev.aaronhowser.mods.critterworks.entity.goal

import dev.aaronhowser.mods.critterworks.datagen.tag.ModItemTagsProvider
import dev.aaronhowser.mods.critterworks.entity.FilterfeederEntity
import net.minecraft.world.entity.ai.goal.TemptGoal
import net.minecraft.world.item.crafting.Ingredient

class FilterfeederWaitForSandGoal(
	private val filterfeeder: FilterfeederEntity
) : TemptGoal(filterfeeder, 1.0, Ingredient.of(ModItemTagsProvider.FILTERFEEDER_FOOD), false) {

	override fun tick() {
		super.tick()
		filterfeeder.navigation.stop()
	}

}
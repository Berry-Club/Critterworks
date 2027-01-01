package dev.aaronhowser.mods.critterworks.entity

import dev.aaronhowser.mods.critterworks.registry.ModDataComponents
import net.minecraft.core.component.DataComponents
import net.minecraft.world.entity.Mob
import net.minecraft.world.item.ItemStack

interface CatchableMob {

	fun setCaughtItemStack(stack: ItemStack)

	fun getCaughtItemStack(): ItemStack

	fun loadItemData(stack: ItemStack) {
		val entity = getAsMob()
		entity.setPersistenceRequired()

		val entityHealth = stack.get(ModDataComponents.ENTITY_HEALTH)
		if (entityHealth != null) {
			entity.health = entityHealth
		}

		val customName = stack.get(DataComponents.CUSTOM_NAME)
		if (customName != null) {
			entity.customName = customName
		}
	}

	fun saveItemData(stack: ItemStack) {
		val entity = getAsMob()
		stack.set(ModDataComponents.ENTITY_HEALTH, entity.health)

		val customName = entity.customName
		if (customName != null) {
			stack.set(DataComponents.CUSTOM_NAME, customName)
		}
	}

	private fun getAsMob(): Mob {
		check(this is Mob) { "Catchable entities must be mobs" }
		return this
	}

}
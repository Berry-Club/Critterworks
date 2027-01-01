package dev.aaronhowser.mods.critterworks.item

import dev.aaronhowser.mods.critterworks.entity.CatchableMob
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.Mob
import net.minecraft.world.entity.item.ItemEntity
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.Level

interface MobItem<T> where T : Mob, T : CatchableMob {

	val mobType: EntityType<T>

	fun createMob(level: Level, stack: ItemStack): T? {
		val mob = mobType.create(level) ?: return null
		mob.setCaughtItemStack(stack)
		return mob
	}

	fun canReleaseDroppedMob(entity: ItemEntity): Boolean {
		return entity.tickCount >= SPAWN_DELAY_TICKS
	}

	fun releaseDroppedMob(stack: ItemStack, entity: ItemEntity): Boolean {
		if (entity.level().isClientSide || !canReleaseDroppedMob(entity)) return false

		return CatchableMob.spawnFromItemStack(stack, entity, mobType)
	}

	companion object {
		private const val SPAWN_DELAY_TICKS = 5 * 20
	}

}
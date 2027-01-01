package dev.aaronhowser.mods.critterworks.item

import dev.aaronhowser.mods.aaron.misc.AaronExtensions.nextRange
import dev.aaronhowser.mods.critterworks.entity.CatchableMob
import dev.aaronhowser.mods.critterworks.registry.ModDataComponents
import net.minecraft.util.Mth
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.Mob
import net.minecraft.world.entity.item.ItemEntity
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.Level
import kotlin.math.roundToInt

interface MobItem<T> where T : Mob, T : CatchableMob {

	val mobType: EntityType<T>
	val maximumHealth: Float

	fun createMob(level: Level, stack: ItemStack): T? {
		val mob = mobType.create(level) ?: return null
		mob.setCaughtItemStack(stack)
		return mob
	}

	fun canReleaseDroppedMob(entity: ItemEntity): Boolean {
		return entity.tickCount >= SPAWN_DELAY_TICKS
	}

	fun releaseDroppedMob(stack: ItemStack, entity: ItemEntity): Boolean {
		val level = entity.level()
		if (level.isClientSide || !canReleaseDroppedMob(entity)) return false

		val mob = createMob(level, stack.copyWithCount(1)) ?: return false
		mob.moveTo(
			entity.x + level.random.nextRange(-0.1, 0.1),
			entity.y,
			entity.z + level.random.nextRange(-0.1, 0.1),
			level.random.nextRange(0f, 360f),
			0f
		)

		if (!level.addFreshEntity(mob)) return false

		stack.shrink(1)
		if (stack.isEmpty) entity.discard()
		return true
	}

	fun isHealthBarVisible(stack: ItemStack): Boolean {
		return getHealth(stack) < maximumHealth
	}

	fun getHealthBarWidth(stack: ItemStack): Int {
		val healthPercentage = getHealthPercentage(stack)
		return (healthPercentage * ITEM_BAR_WIDTH).roundToInt()
	}

	fun getHealthBarColor(stack: ItemStack): Int {
		val healthPercentage = getHealthPercentage(stack)
		return Mth.hsvToRgb(healthPercentage / 3f, 1f, 1f)
	}

	private fun getHealthPercentage(stack: ItemStack): Float {
		val health = getHealth(stack)
		return Mth.clamp(health / maximumHealth, 0f, 1f)
	}

	private fun getHealth(stack: ItemStack): Float {
		return stack.getOrDefault(ModDataComponents.ENTITY_HEALTH, maximumHealth)
	}

	companion object {
		private const val ITEM_BAR_WIDTH = 13
		private const val SPAWN_DELAY_TICKS = 5 * 20
	}

}
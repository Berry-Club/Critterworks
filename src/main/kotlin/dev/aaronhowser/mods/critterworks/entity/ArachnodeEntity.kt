package dev.aaronhowser.mods.critterworks.entity

import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.PathfinderMob
import net.minecraft.world.entity.ai.attributes.AttributeSupplier
import net.minecraft.world.entity.ai.attributes.Attributes
import net.minecraft.world.level.Level
import software.bernie.geckolib.animatable.GeoEntity
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache
import software.bernie.geckolib.animation.AnimatableManager
import software.bernie.geckolib.util.GeckoLibUtil

abstract class ArachnodeEntity(
	entityType: EntityType<out ArachnodeEntity>,
	level: Level
) : PathfinderMob(entityType, level), GeoEntity {

	private val animatableInstanceCache = GeckoLibUtil.createInstanceCache(this)

	override fun registerControllers(controllers: AnimatableManager.ControllerRegistrar) = Unit
	override fun getAnimatableInstanceCache(): AnimatableInstanceCache = animatableInstanceCache

	companion object {
		const val WIDTH = HoppingSpiderEntity.WIDTH / 2f
		const val HEIGHT = HoppingSpiderEntity.HEIGHT / 2f
		const val RENDER_SCALE = HoppingSpiderEntity.RENDER_SCALE / 2f

		fun createAttributes(): AttributeSupplier {
			return createMobAttributes()
				.add(Attributes.MAX_HEALTH, 2.0)
				.add(Attributes.MOVEMENT_SPEED, 0.25)
				.build()
		}
	}
}
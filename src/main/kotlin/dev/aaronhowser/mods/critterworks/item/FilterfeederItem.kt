package dev.aaronhowser.mods.critterworks.item

import dev.aaronhowser.mods.critterworks.client.item.filterfeeder.FilterfeederItemRenderer
import dev.aaronhowser.mods.critterworks.entity.CatchableMob
import dev.aaronhowser.mods.critterworks.entity.FilterfeederEntity
import dev.aaronhowser.mods.critterworks.registry.ModEntityTypes
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.item.ItemEntity
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import software.bernie.geckolib.animatable.GeoItem
import software.bernie.geckolib.animatable.client.GeoRenderProvider
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache
import software.bernie.geckolib.animation.AnimatableManager
import software.bernie.geckolib.util.GeckoLibUtil
import java.util.function.Consumer

abstract class FilterfeederItem(
	properties: Properties,
	val filterType: FilterfeederEntity.FilterType
) : Item(properties), GeoItem, MobItem<FilterfeederEntity> {

	override val mobType: EntityType<FilterfeederEntity>
		get() = ModEntityTypes.FILTERFEEDER.get()

	private val animatableInstanceCache = GeckoLibUtil.createInstanceCache(this)

	override fun isBarVisible(stack: ItemStack): Boolean {
		return CatchableMob.isHealthBarVisible(stack, FilterfeederEntity.MAX_HEALTH)
	}

	override fun getBarWidth(stack: ItemStack): Int {
		return CatchableMob.getHealthBarWidth(stack, FilterfeederEntity.MAX_HEALTH)
	}

	override fun getBarColor(stack: ItemStack): Int {
		return CatchableMob.getHealthBarColor(stack, FilterfeederEntity.MAX_HEALTH)
	}

	override fun canReleaseDroppedMob(entity: ItemEntity): Boolean {
		return entity.isInWater
	}

	override fun onEntityItemUpdate(stack: ItemStack, entity: ItemEntity): Boolean {
		return releaseDroppedMob(stack, entity)
	}

	override fun createGeoRenderer(consumer: Consumer<GeoRenderProvider>) {
		consumer.accept(object : GeoRenderProvider {
			private val renderer by lazy { FilterfeederItemRenderer() }

			override fun getGeoItemRenderer(): BlockEntityWithoutLevelRenderer {
				return renderer
			}
		})
	}

	override fun registerControllers(controllers: AnimatableManager.ControllerRegistrar) = Unit
	override fun getAnimatableInstanceCache(): AnimatableInstanceCache = animatableInstanceCache


}
package dev.aaronhowser.mods.critterworks.item

import dev.aaronhowser.mods.aaron.misc.AaronExtensions.toComponent
import dev.aaronhowser.mods.critterworks.client.item.hopping_spider.HoppingSpiderItemRenderer
import dev.aaronhowser.mods.critterworks.entity.CatchableMob
import dev.aaronhowser.mods.critterworks.entity.hopping_spider.HoppingSpiderEntity
import dev.aaronhowser.mods.critterworks.handler.spider.HoppingSpider
import dev.aaronhowser.mods.critterworks.item.component.HoppingSpiderAnimation
import dev.aaronhowser.mods.critterworks.registry.ModDataComponents
import dev.aaronhowser.mods.critterworks.registry.ModEntityTypes
import dev.aaronhowser.mods.critterworks.registry.ModItems
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer
import net.minecraft.core.component.DataComponents
import net.minecraft.world.entity.EquipmentSlot
import net.minecraft.world.entity.item.ItemEntity
import net.minecraft.world.item.Equipable
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import software.bernie.geckolib.animatable.GeoItem
import software.bernie.geckolib.animatable.SingletonGeoAnimatable
import software.bernie.geckolib.animatable.client.GeoRenderProvider
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache
import software.bernie.geckolib.animation.*
import software.bernie.geckolib.constant.DataTickets
import software.bernie.geckolib.util.GeckoLibUtil
import java.util.function.Consumer

class HoppingSpiderItem(properties: Properties) : Item(properties), GeoItem, Equipable {

	private val animatableInstanceCache = GeckoLibUtil.createInstanceCache(this)

	init {
		SingletonGeoAnimatable.registerSyncedAnimatable(this)
	}

	override fun isBarVisible(stack: ItemStack): Boolean {
		return CatchableMob.isHealthBarVisible(stack, HoppingSpiderEntity.MAX_HEALTH)
	}

	override fun getBarWidth(stack: ItemStack): Int {
		return CatchableMob.getHealthBarWidth(stack, HoppingSpiderEntity.MAX_HEALTH)
	}

	override fun getBarColor(stack: ItemStack): Int {
		return CatchableMob.getHealthBarColor(stack, HoppingSpiderEntity.MAX_HEALTH)
	}

	override fun onEntityItemUpdate(stack: ItemStack, entity: ItemEntity): Boolean {
		val level = entity.level()
		if (level.isClientSide || entity.tickCount < SPAWN_DELAY_TICKS) return false

		val spider = ModEntityTypes.HOPPING_SPIDER.get().create(level) ?: return false
		spider.moveTo(
			entity.x,
			entity.y,
			entity.z,
			entity.yRot,
			entity.xRot
		)

		spider.setSpiderStack(stack.copy())

		if (!level.addFreshEntity(spider)) return false

		entity.discard()
		return true
	}

	override fun getEquipmentSlot(): EquipmentSlot {
		return EquipmentSlot.HEAD
	}

	override fun createGeoRenderer(consumer: Consumer<GeoRenderProvider>) {
		consumer.accept(object : GeoRenderProvider {
			private val renderer by lazy { HoppingSpiderItemRenderer() }

			override fun getGeoItemRenderer(): BlockEntityWithoutLevelRenderer {
				return renderer
			}
		})
	}

	override fun registerControllers(controllers: AnimatableManager.ControllerRegistrar) {
		controllers.add(AnimationController(this, "main", 0, ::selectAnimation))
	}

	private fun selectAnimation(animationState: AnimationState<HoppingSpiderItem>): PlayState {
		val stack = animationState.getData(DataTickets.ITEMSTACK)
		val animation = if (stack == null) {
			HoppingSpiderAnimation.IDLE
		} else {
			stack.getOrDefault(
				ModDataComponents.HOPPING_SPIDER_ANIMATION,
				HoppingSpiderAnimation.IDLE
			)
		}

		return animationState.setAndContinue(
			RawAnimation.begin().thenLoop(animation.animationName)
		)
	}

	override fun getAnimatableInstanceCache(): AnimatableInstanceCache = animatableInstanceCache

	companion object {
		private const val SPAWN_DELAY_TICKS = 5 * 20

		val DEFAULT_PROPERTIES = {
			Properties()
				.stacksTo(1)
				.component(ModDataComponents.ENTITY_HEALTH, HoppingSpiderEntity.MAX_HEALTH)
		}

		fun createSpider(stack: ItemStack): HoppingSpider {
			val customName = stack.get(DataComponents.CUSTOM_NAME)?.string
			return HoppingSpider(customName = customName)
		}

		fun createStack(spider: HoppingSpider): ItemStack {
			val stack = ModItems.HOPPING_SPIDER.toStack()
			val customName = spider.customName

			if (customName != null) {
				stack.set(DataComponents.CUSTOM_NAME, customName.toComponent())
			}

			return stack
		}
	}
}
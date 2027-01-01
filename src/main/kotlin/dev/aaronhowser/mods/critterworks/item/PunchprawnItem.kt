package dev.aaronhowser.mods.critterworks.item

import dev.aaronhowser.mods.critterworks.client.item.punchprawn.PunchprawnItemRenderer
import dev.aaronhowser.mods.critterworks.config.ServerConfig
import dev.aaronhowser.mods.critterworks.entity.CatchableMob
import dev.aaronhowser.mods.critterworks.entity.PunchprawnEntity
import dev.aaronhowser.mods.critterworks.registry.ModDataComponents
import dev.aaronhowser.mods.critterworks.registry.ModEntityTypes
import dev.aaronhowser.mods.critterworks.registry.ModItems
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.server.level.ServerPlayer
import net.minecraft.sounds.SoundEvents
import net.minecraft.world.InteractionResult
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.item.ItemEntity
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.context.UseOnContext
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent
import software.bernie.geckolib.animatable.GeoItem
import software.bernie.geckolib.animatable.client.GeoRenderProvider
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache
import software.bernie.geckolib.animation.AnimatableManager
import software.bernie.geckolib.util.GeckoLibUtil
import top.theillusivec4.curios.api.CuriosApi
import top.theillusivec4.curios.api.SlotContext
import top.theillusivec4.curios.api.type.capability.ICurioItem
import java.util.function.Consumer
import kotlin.jvm.optionals.getOrNull

class PunchprawnItem(properties: Properties) : Item(properties), ICurioItem, GeoItem, MobItem<PunchprawnEntity> {

	override val mobType: EntityType<PunchprawnEntity>
		get() = ModEntityTypes.PUNCHPRAWN.get()

	private val animatableInstanceCache = GeckoLibUtil.createInstanceCache(this)

	override fun canEquipFromUse(slotContext: SlotContext, stack: ItemStack): Boolean = true
	override fun canSync(slotContext: SlotContext, stack: ItemStack): Boolean = true

	override fun isBarVisible(stack: ItemStack): Boolean {
		return CatchableMob.isHealthBarVisible(stack, PunchprawnEntity.MAX_HEALTH)
	}

	override fun getBarWidth(stack: ItemStack): Int {
		return CatchableMob.getHealthBarWidth(stack, PunchprawnEntity.MAX_HEALTH)
	}

	override fun getBarColor(stack: ItemStack): Int {
		return CatchableMob.getHealthBarColor(stack, PunchprawnEntity.MAX_HEALTH)
	}

	override fun onEntityItemUpdate(stack: ItemStack, entity: ItemEntity): Boolean {
		if (!stack.has(ModDataComponents.ENTITY_DATA)) return false
		return releaseDroppedMob(stack, entity)
	}

	override fun useOn(context: UseOnContext): InteractionResult {
		val stack = context.itemInHand
		if (!context.isSecondaryUseActive || !stack.has(ModDataComponents.ENTITY_DATA)) return InteractionResult.PASS

		val level = context.level
		if (level.isClientSide) return InteractionResult.SUCCESS

		val punchprawn = createMob(level, stack) ?: return InteractionResult.FAIL

		val position = context.clickedPos
		val state = level.getBlockState(position)
		val spawnPosition = if (state.getCollisionShape(level, position).isEmpty) {
			position
		} else {
			position.relative(context.clickedFace)
		}

		punchprawn.setPos(spawnPosition.bottomCenter)
		if (!level.noCollision(punchprawn) || !level.addFreshEntity(punchprawn)) return InteractionResult.FAIL

		stack.shrink(1)
		punchprawn.playSound(SoundEvents.ITEM_FRAME_REMOVE_ITEM)
		return InteractionResult.CONSUME
	}

	override fun createGeoRenderer(consumer: Consumer<GeoRenderProvider>) {
		consumer.accept(object : GeoRenderProvider {
			private val renderer by lazy { PunchprawnItemRenderer() }

			override fun getGeoItemRenderer(): BlockEntityWithoutLevelRenderer = renderer
		})
	}

	override fun registerControllers(controllers: AnimatableManager.ControllerRegistrar) {}
	override fun getAnimatableInstanceCache(): AnimatableInstanceCache = animatableInstanceCache

	companion object {
		private fun isWornBy(player: ServerPlayer): Boolean {
			val inventory = CuriosApi.getCuriosInventory(player)
				.getOrNull() ?: return false

			return inventory.findFirstCurio(ModItems.PUNCHPRAWN.get()).isPresent
		}

		fun handleIncomingDamage(event: LivingIncomingDamageEvent) {
			if (event.isCanceled) return

			val attacker = event.source.entity as? ServerPlayer ?: return

			if (
				!event.source.isDirect
				|| !attacker.mainHandItem.isEmpty
				|| attacker.cooldowns.isOnCooldown(ModItems.PUNCHPRAWN.get())
				|| !isWornBy(attacker)
			) return

			event.amount += ServerConfig.CONFIG.wornPunchprawnDamageBoost.get().toFloat()
			attacker.cooldowns.addCooldown(ModItems.PUNCHPRAWN.get(), ServerConfig.CONFIG.wornPunchprawnCooldown.get())

			val knockback = ServerConfig.CONFIG.wornPunchprawnKnockback.get() * 0.5
			val lookAngle = attacker.lookAngle
			event.entity.knockback(knockback, -lookAngle.x, -lookAngle.z)

			val level = attacker.serverLevel()
			level.sendParticles(
				ParticleTypes.EXPLOSION,
				event.entity.x,
				event.entity.y + event.entity.bbHeight / 2.0,
				event.entity.z,
				3,
				0.15,
				0.15,
				0.15,
				0.0
			)
		}
	}

}
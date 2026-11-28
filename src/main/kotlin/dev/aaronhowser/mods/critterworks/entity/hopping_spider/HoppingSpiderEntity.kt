package dev.aaronhowser.mods.critterworks.entity.hopping_spider

import dev.aaronhowser.mods.aaron.misc.AaronExtensions.getDefaultInstance
import dev.aaronhowser.mods.aaron.misc.AaronExtensions.random
import dev.aaronhowser.mods.aaron.registry.actual.AaronAttributes
import dev.aaronhowser.mods.critterworks.entity.CatchableMob
import dev.aaronhowser.mods.critterworks.entity.hopping_spider.control.HoppingSpiderMoveControl
import dev.aaronhowser.mods.critterworks.entity.hopping_spider.goal.HoppingSpiderInspectItemGoal
import dev.aaronhowser.mods.critterworks.entity.hopping_spider.goal.HoppingSpiderWanderGoal
import dev.aaronhowser.mods.critterworks.registry.ModItems
import net.minecraft.nbt.CompoundTag
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.PathfinderMob
import net.minecraft.world.entity.ai.attributes.AttributeSupplier
import net.minecraft.world.entity.ai.attributes.Attributes
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal
import net.minecraft.world.entity.item.ItemEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.Level
import software.bernie.geckolib.animatable.GeoEntity
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache
import software.bernie.geckolib.animation.AnimatableManager
import software.bernie.geckolib.animation.AnimationController
import software.bernie.geckolib.animation.AnimationState
import software.bernie.geckolib.animation.PlayState
import software.bernie.geckolib.animation.RawAnimation
import software.bernie.geckolib.util.GeckoLibUtil
import java.util.*

class HoppingSpiderEntity(
	entityType: EntityType<out HoppingSpiderEntity>,
	level: Level
) : PathfinderMob(entityType, level), GeoEntity, CatchableMob {

	private val animatableInstanceCache = GeckoLibUtil.createInstanceCache(this)
	val hoppingMoveControl = HoppingSpiderMoveControl(this)
	private var spiderStack = ItemStack.EMPTY
	private var lastInterestingItemUuid: UUID? = null

	init {
		moveControl = hoppingMoveControl
	}

	override fun registerGoals() {
		goalSelector.addGoal(1, HoppingSpiderInspectItemGoal(this))
		goalSelector.addGoal(2, HoppingSpiderWanderGoal(this))
		goalSelector.addGoal(3, LookAtPlayerGoal(this, Player::class.java, 6f))
		goalSelector.addGoal(4, RandomLookAroundGoal(this))
	}

	fun chooseInterestingItem(searchDistance: Double): ItemEntity? {
		val nearbyItems = level().getEntitiesOfClass(
			ItemEntity::class.java,
			boundingBox.inflate(searchDistance)
		)

		val validItems = mutableListOf<ItemEntity>()
		val differentItems = mutableListOf<ItemEntity>()

		for (itemEntity in nearbyItems) {
			if (!itemEntity.isAlive) continue

			validItems.add(itemEntity)
			if (itemEntity.uuid == lastInterestingItemUuid) continue
			differentItems.add(itemEntity)
		}

		if (validItems.isEmpty()) return null

		val chosenItem = if (differentItems.isNotEmpty()) {
			differentItems.random(random)
		} else {
			if (random.nextInt(SAME_ITEM_RECONSIDERATION_CHANCE) != 0) return null
			validItems.random(random)
		}

		lastInterestingItemUuid = chosenItem.uuid
		return chosenItem
	}

	override fun setCaughtItemStack(stack: ItemStack) {
		spiderStack = stack.copy()
		loadItemData(stack)
	}

	override fun getCaughtItemStack(): ItemStack {
		val stack = if (spiderStack.isEmpty) {
			ModItems.HOPPING_SPIDER.getDefaultInstance()
		} else {
			spiderStack.copy()
		}

		saveItemData(stack)

		return stack
	}

	override fun readAdditionalSaveData(tag: CompoundTag) {
		super.readAdditionalSaveData(tag)

		if (!tag.contains(SPIDER_STACK_TAG)) return

		spiderStack = ItemStack.parseOptional(
			registryAccess(),
			tag.getCompound(SPIDER_STACK_TAG)
		)
	}

	override fun addAdditionalSaveData(tag: CompoundTag) {
		super.addAdditionalSaveData(tag)

		if (spiderStack.isEmpty) return

		tag.put(
			SPIDER_STACK_TAG,
			spiderStack.save(registryAccess())
		)
	}

	override fun registerControllers(controllers: AnimatableManager.ControllerRegistrar) {
		controllers.add(AnimationController(this, "movement", 3, ::selectMovementAnimation))
	}

	private fun selectMovementAnimation(animationState: AnimationState<HoppingSpiderEntity>): PlayState {
		if (!animationState.isMoving) return PlayState.STOP

		return animationState.setAndContinue(WALK_ANIMATION)
	}

	override fun getAnimatableInstanceCache(): AnimatableInstanceCache = animatableInstanceCache

	companion object {
		const val WIDTH = 0.75f
		const val HEIGHT = 0.5f
		const val MAX_HEALTH = 4f
		private const val SPIDER_STACK_TAG = "SpiderStack"
		private const val SAME_ITEM_RECONSIDERATION_CHANCE = 4

		private val WALK_ANIMATION: RawAnimation =
			RawAnimation.begin()
				.thenLoop("animation.hopping_spider.walk")

		fun createAttributes(): AttributeSupplier {
			return createMobAttributes()
				.add(Attributes.MAX_HEALTH, MAX_HEALTH.toDouble())
				.add(Attributes.MOVEMENT_SPEED, 0.25)
				.add(AaronAttributes.HORIZONTAL_AIR_DRAG, 1.0)
				.build()
		}
	}
}
package dev.aaronhowser.mods.critterworks.entity

import dev.aaronhowser.mods.aaron.misc.AaronExtensions.getDefaultInstance
import dev.aaronhowser.mods.aaron.misc.AaronExtensions.oneIn
import dev.aaronhowser.mods.aaron.misc.AaronExtensions.random
import dev.aaronhowser.mods.aaron.registry.actual.AaronAttributes
import dev.aaronhowser.mods.critterworks.entity.control.HoppingSpiderMoveControl
import dev.aaronhowser.mods.critterworks.entity.goal.HoppingSpiderInspectItemGoal
import dev.aaronhowser.mods.critterworks.entity.goal.HoppingSpiderWanderGoal
import dev.aaronhowser.mods.critterworks.registry.ModItems
import net.minecraft.nbt.CompoundTag
import net.minecraft.network.syncher.EntityDataAccessor
import net.minecraft.network.syncher.EntityDataSerializers
import net.minecraft.network.syncher.SynchedEntityData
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
import software.bernie.geckolib.animation.*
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

	var isDancing: Boolean
		get() = entityData.get(DATA_IS_DANCING)
		set(value) = entityData.set(DATA_IS_DANCING, value)

	init {
		moveControl = hoppingMoveControl
	}

	override fun registerGoals() {
		goalSelector.addGoal(1, HoppingSpiderInspectItemGoal(this))
		goalSelector.addGoal(2, HoppingSpiderWanderGoal(this))
		goalSelector.addGoal(3, LookAtPlayerGoal(this, Player::class.java, 6f))
		goalSelector.addGoal(4, RandomLookAroundGoal(this))
	}

	override fun defineSynchedData(builder: SynchedEntityData.Builder) {
		super.defineSynchedData(builder)

		builder.define(DATA_IS_DANCING, false)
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
			if (!random.oneIn(4)) return null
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
		controllers.add(
			AnimationController(
				this,
				"movement",
				3,
				::selectMovementAnimation
			).setAnimationSpeedHandler(::getAnimationSpeed)
		)
	}

	private fun getAnimationSpeed(hoppingSpider: HoppingSpiderEntity): Double {
		if (hoppingSpider.isDancing) return 1.0

		return hoppingSpider.deltaMovement.horizontalDistance() * MOVEMENT_ANIMATION_SPEED_MULTIPLIER
	}

	private fun selectMovementAnimation(animationState: AnimationState<HoppingSpiderEntity>): PlayState {
		if (isDancing) return animationState.setAndContinue(DANCE_ANIMATION)
		if (!animationState.isMoving) return PlayState.STOP

		return animationState.setAndContinue(WALK_ANIMATION)
	}

	override fun getAnimatableInstanceCache(): AnimatableInstanceCache = animatableInstanceCache

	companion object {
		const val WIDTH = 0.5625f
		const val HEIGHT = 0.375f
		const val RENDER_SCALE = 0.75f
		const val MAX_HEALTH = 4f

		private const val MOVEMENT_ANIMATION_SPEED_MULTIPLIER = 10.0
		private const val SPIDER_STACK_TAG = "SpiderStack"

		private val DATA_IS_DANCING: EntityDataAccessor<Boolean> =
			SynchedEntityData.defineId(
				HoppingSpiderEntity::class.java,
				EntityDataSerializers.BOOLEAN
			)

		private val WALK_ANIMATION: RawAnimation =
			RawAnimation.begin()
				.thenLoop("animation.hopping_spider.walk")

		private val DANCE_ANIMATION: RawAnimation =
			RawAnimation.begin()
				.thenLoop("animation.hopping_spider.dance")

		fun createAttributes(): AttributeSupplier {
			return createMobAttributes()
				.add(Attributes.MAX_HEALTH, MAX_HEALTH.toDouble())
				.add(Attributes.MOVEMENT_SPEED, 0.25)
				.add(AaronAttributes.HORIZONTAL_AIR_DRAG, 1.0)
				.build()
		}
	}
}
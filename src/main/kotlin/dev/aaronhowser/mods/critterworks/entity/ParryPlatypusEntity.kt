package dev.aaronhowser.mods.critterworks.entity

import dev.aaronhowser.mods.aaron.misc.AaronExtensions.getDefaultInstance
import dev.aaronhowser.mods.aaron.misc.AaronExtensions.isClientSide
import dev.aaronhowser.mods.aaron.misc.AaronExtensions.isFluid
import dev.aaronhowser.mods.aaron.misc.AaronExtensions.isItem
import dev.aaronhowser.mods.critterworks.datagen.tag.ModItemTagsProvider
import dev.aaronhowser.mods.critterworks.entity.control.AmphibiousMoveControl
import dev.aaronhowser.mods.critterworks.entity.goal.LowAmphibiousWanderGoal
import dev.aaronhowser.mods.critterworks.registry.ModEntityTypes
import dev.aaronhowser.mods.critterworks.registry.ModItems
import net.minecraft.core.BlockPos
import net.minecraft.nbt.CompoundTag
import net.minecraft.server.level.ServerLevel
import net.minecraft.sounds.SoundEvents
import net.minecraft.tags.FluidTags
import net.minecraft.util.RandomSource
import net.minecraft.world.InteractionHand
import net.minecraft.world.InteractionResult
import net.minecraft.world.entity.AgeableMob
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.MobSpawnType
import net.minecraft.world.entity.ai.attributes.AttributeSupplier
import net.minecraft.world.entity.ai.attributes.Attributes
import net.minecraft.world.entity.ai.control.SmoothSwimmingLookControl
import net.minecraft.world.entity.ai.goal.*
import net.minecraft.world.entity.ai.navigation.AmphibiousPathNavigation
import net.minecraft.world.entity.ai.navigation.PathNavigation
import net.minecraft.world.entity.animal.Animal
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.ItemUtils
import net.minecraft.world.item.Items
import net.minecraft.world.level.Level
import net.minecraft.world.level.ServerLevelAccessor
import net.minecraft.world.level.pathfinder.PathType
import software.bernie.geckolib.animatable.GeoEntity
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache
import software.bernie.geckolib.animation.*
import software.bernie.geckolib.util.GeckoLibUtil

class ParryPlatypusEntity(
	entityType: EntityType<out ParryPlatypusEntity>,
	level: Level
) : Animal(entityType, level), GeoEntity, CatchableMob {

	private val animatableInstanceCache = GeckoLibUtil.createInstanceCache(this)
	private var platypusStack = ItemStack.EMPTY

	init {
		moveControl = AmphibiousMoveControl(this)
		lookControl = SmoothSwimmingLookControl(this, 10)
		setPathfindingMalus(PathType.WATER, 0f)
	}

	override fun registerGoals() {
		goalSelector.addGoal(1, BreedGoal(this, 1.0))
		goalSelector.addGoal(2, TemptGoal(this, 1.1, { it.isItem(ModItemTagsProvider.PLATYPUS_FOOD) }, false))
		goalSelector.addGoal(3, FollowParentGoal(this, 1.1))
		goalSelector.addGoal(4, LowAmphibiousWanderGoal(this, 3))
		goalSelector.addGoal(5, LookAtPlayerGoal(this, Player::class.java, 6f))
		goalSelector.addGoal(6, RandomLookAroundGoal(this))
	}

	override fun mobInteract(player: Player, hand: InteractionHand): InteractionResult {
		val itemInHand = player.getItemInHand(hand)
		if (itemInHand.isItem(Items.BUCKET) && !isBaby) {
			player.playSound(SoundEvents.COW_MILK, 1.0f, 1.0f)

			val milkStack = ItemUtils.createFilledResult(
				itemInHand,
				player,
				Items.MILK_BUCKET.defaultInstance
			)

			player.setItemInHand(hand, milkStack)
			return InteractionResult.sidedSuccess(isClientSide)
		}

		return super.mobInteract(player, hand)
	}

	override fun createNavigation(level: Level): PathNavigation {
		return AmphibiousPathNavigation(this, level)
	}

	override fun isFood(stack: ItemStack): Boolean {
		return stack.isItem(ModItemTagsProvider.PLATYPUS_FOOD)
	}

	override fun setCaughtItemStack(stack: ItemStack) {
		platypusStack = stack.copy()
		loadItemData(stack)
	}

	override fun getCaughtItemStack(): ItemStack {
		val stack = if (platypusStack.isEmpty) {
			ModItems.PARRY_PLATYPUS.getDefaultInstance()
		} else {
			platypusStack.copy()
		}

		saveItemData(stack)

		return stack
	}

	override fun getBreedOffspring(level: ServerLevel, otherParent: AgeableMob): AgeableMob? {
		return ModEntityTypes.PARRY_PLATYPUS.get().create(level)
	}

	override fun readAdditionalSaveData(tag: CompoundTag) {
		super.readAdditionalSaveData(tag)

		if (!tag.contains(PLATYPUS_STACK_TAG)) return

		val savedStack = ItemStack.parseOptional(
			registryAccess(),
			tag.getCompound(PLATYPUS_STACK_TAG)
		)

		platypusStack = savedStack
	}

	override fun addAdditionalSaveData(tag: CompoundTag) {
		super.addAdditionalSaveData(tag)

		if (platypusStack.isEmpty) return

		tag.put(
			PLATYPUS_STACK_TAG,
			platypusStack.save(registryAccess())
		)
	}

	override fun registerControllers(controllers: AnimatableManager.ControllerRegistrar) {
		controllers.add(
			AnimationController(
				this,
				"movement",
				3,
				::selectMovementAnimation
			).setAnimationSpeedHandler {
				val movementSpeed = if (isInWater) {
					deltaMovement.length()
				} else {
					deltaMovement.horizontalDistance()
				}

				movementSpeed * MOVEMENT_ANIMATION_SPEED_MULTIPLIER
			}
		)
	}

	private fun selectMovementAnimation(animationState: AnimationState<ParryPlatypusEntity>): PlayState {
		if (!animationState.isMoving) return PlayState.STOP

		val animation = if (isInWater) SWIM_ANIMATION else WALK_ANIMATION
		return animationState.setAndContinue(animation)
	}

	override fun getAnimatableInstanceCache(): AnimatableInstanceCache = animatableInstanceCache

	companion object {
		const val WIDTH = 0.875f
		const val HEIGHT = 0.375f
		const val MAX_HEALTH = 10f
		private const val MOVEMENT_ANIMATION_SPEED_MULTIPLIER = 10.0
		private const val PLATYPUS_STACK_TAG = "PlatypusStack"

		private val WALK_ANIMATION: RawAnimation =
			RawAnimation.begin()
				.thenLoop("animation.platypus.walk")

		private val SWIM_ANIMATION: RawAnimation =
			RawAnimation.begin()
				.thenLoop("animation.platypus.swim")

		fun createAttributes(): AttributeSupplier {
			return createMobAttributes()
				.add(Attributes.MAX_HEALTH, MAX_HEALTH.toDouble())
				.add(Attributes.MOVEMENT_SPEED, 0.25)
				.build()
		}

		fun checkSpawnRules(
			entityType: EntityType<ParryPlatypusEntity>,
			level: ServerLevelAccessor,
			spawnType: MobSpawnType,
			position: BlockPos,
			random: RandomSource
		): Boolean {
			if (level.getFluidState(position).isFluid(FluidTags.WATER)) return true

			return checkAnimalSpawnRules(entityType, level, spawnType, position, random)
		}
	}
}
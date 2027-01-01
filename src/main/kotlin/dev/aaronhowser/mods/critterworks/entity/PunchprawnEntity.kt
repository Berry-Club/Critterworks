package dev.aaronhowser.mods.critterworks.entity

import dev.aaronhowser.mods.aaron.misc.AaronExtensions.getDefaultInstance
import dev.aaronhowser.mods.aaron.misc.AaronExtensions.getMinimalTag
import dev.aaronhowser.mods.aaron.misc.AaronExtensions.isClientSide
import dev.aaronhowser.mods.aaron.misc.AaronExtensions.isFluid
import dev.aaronhowser.mods.aaron.misc.AaronExtensions.isItem
import dev.aaronhowser.mods.aaron.misc.AaronExtensions.isServerSide
import dev.aaronhowser.mods.aaron.misc.AaronExtensions.nextRange
import dev.aaronhowser.mods.aaron.misc.AaronExtensions.oneIn
import dev.aaronhowser.mods.critterworks.datagen.tag.ModItemTagsProvider
import dev.aaronhowser.mods.critterworks.entity.control.PunchprawnMoveControl
import dev.aaronhowser.mods.critterworks.entity.goal.LowAmphibiousWanderGoal
import dev.aaronhowser.mods.critterworks.entity.goal.PunchprawnFollowOwnerGoal
import dev.aaronhowser.mods.critterworks.entity.goal.PunchprawnSitGoal
import dev.aaronhowser.mods.critterworks.registry.ModDataComponents
import dev.aaronhowser.mods.critterworks.registry.ModEntityTypes
import dev.aaronhowser.mods.critterworks.registry.ModItems
import net.minecraft.core.BlockPos
import net.minecraft.server.level.ServerLevel
import net.minecraft.tags.FluidTags
import net.minecraft.util.RandomSource
import net.minecraft.world.InteractionHand
import net.minecraft.world.InteractionResult
import net.minecraft.world.entity.*
import net.minecraft.world.entity.ai.attributes.AttributeSupplier
import net.minecraft.world.entity.ai.attributes.Attributes
import net.minecraft.world.entity.ai.control.SmoothSwimmingLookControl
import net.minecraft.world.entity.ai.goal.*
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal
import net.minecraft.world.entity.ai.goal.target.OwnerHurtByTargetGoal
import net.minecraft.world.entity.ai.goal.target.OwnerHurtTargetGoal
import net.minecraft.world.entity.ai.navigation.AmphibiousPathNavigation
import net.minecraft.world.entity.ai.navigation.PathNavigation
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.component.CustomData
import net.minecraft.world.item.crafting.Ingredient
import net.minecraft.world.level.Level
import net.minecraft.world.level.LevelReader
import net.minecraft.world.level.ServerLevelAccessor
import net.minecraft.world.level.block.LeavesBlock
import net.minecraft.world.level.pathfinder.PathType
import net.minecraft.world.level.pathfinder.WalkNodeEvaluator
import net.neoforged.neoforge.common.NeoForgeMod
import net.neoforged.neoforge.event.EventHooks
import software.bernie.geckolib.animatable.GeoEntity
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache
import software.bernie.geckolib.animation.AnimatableManager
import software.bernie.geckolib.util.GeckoLibUtil
import kotlin.math.abs

class PunchprawnEntity(
	entityType: EntityType<out PunchprawnEntity>,
	level: Level
) : TamableAnimal(entityType, level), GeoEntity, CatchableMob {

	private val animatableInstanceCache = GeckoLibUtil.createInstanceCache(this)

	init {
		moveControl = PunchprawnMoveControl(this)
		lookControl = SmoothSwimmingLookControl(this, 10)
		setPathfindingMalus(PathType.WATER, 0f)
	}

	override fun registerGoals() {
		goalSelector.addGoal(1, PunchprawnSitGoal(this))
		goalSelector.addGoal(2, MeleeAttackGoal(this, 1.0, true))
		goalSelector.addGoal(3, PunchprawnFollowOwnerGoal(this, 1.0, 8f, 2f))
		goalSelector.addGoal(4, BreedGoal(this, 1.0))
		goalSelector.addGoal(
			5,
			TemptGoal(
				this,
				1.1,
				Ingredient.of(ModItemTagsProvider.PUNCHPRAWN_BREEDING_FOOD),
				false
			)
		)
		goalSelector.addGoal(6, FollowParentGoal(this, 1.1))
		goalSelector.addGoal(7, LowAmphibiousWanderGoal(this, 5))
		goalSelector.addGoal(8, LookAtPlayerGoal(this, Player::class.java, 6f))
		goalSelector.addGoal(9, RandomLookAroundGoal(this))

		targetSelector.addGoal(1, OwnerHurtByTargetGoal(this))
		targetSelector.addGoal(2, OwnerHurtTargetGoal(this))
		targetSelector.addGoal(3, HurtByTargetGoal(this))
		targetSelector.addGoal(4, NearestAttackableTargetGoal(this, Player::class.java, true))
	}

	override fun createNavigation(level: Level): PathNavigation {
		return AmphibiousPathNavigation(this, level)
	}

	override fun checkSpawnObstruction(level: LevelReader): Boolean {
		return level.isUnobstructed(this)
	}

	override fun isFood(stack: ItemStack): Boolean {
		return stack.isItem(ModItemTagsProvider.PUNCHPRAWN_BREEDING_FOOD)
	}

	override fun canAttack(target: LivingEntity): Boolean {
		if (isBaby) return false

		if (target is Player) {
			if (isTame) return false
			if (target.isHolding {
					it.isItem(ModItemTagsProvider.PUNCHPRAWN_TAMING_FOOD)
						|| it.isItem(ModItemTagsProvider.PUNCHPRAWN_BREEDING_FOOD)
				}) return false
		}

		return super.canAttack(target)
	}

	override fun tryToTeleportToOwner() {
		val currentOwner = owner ?: return
		val ownerPosition = currentOwner.blockPosition()
		var attempt = 0

		while (attempt < 10) {
			val horizontalOffsetX = random.nextRange(-3, 4)
			val horizontalOffsetZ = random.nextRange(-3, 4)

			if (abs(horizontalOffsetX) >= 2 || abs(horizontalOffsetZ) >= 2) {
				val verticalOffset = random.nextRange(-1, 2)
				val destination = ownerPosition.offset(
					horizontalOffsetX,
					verticalOffset,
					horizontalOffsetZ
				)

				if (tryTeleportTo(destination)) return
			}

			attempt++
		}
	}

	private fun tryTeleportTo(destination: BlockPos): Boolean {
		val destinationPathType = WalkNodeEvaluator.getPathTypeStatic(this, destination)
		val isWalkable = destinationPathType == PathType.WALKABLE
		val isWater = level()
			.getFluidState(destination)
			.isFluid(FluidTags.WATER)

		if (!isWalkable && !isWater) return false
		if (isWalkable && level().getBlockState(destination.below()).block is LeavesBlock) return false

		val positionOffset = destination.subtract(blockPosition())
		if (!level().noCollision(this, boundingBox.move(positionOffset))) return false

		teleportTo(
			destination.x + 0.5,
			destination.y.toDouble(),
			destination.z + 0.5
		)
		navigation.stop()
		return true
	}

	override fun mobInteract(player: Player, hand: InteractionHand): InteractionResult {
		val superResult = super.mobInteract(player, hand)
		if (superResult.consumesAction()) return superResult

		val heldStack = player.getItemInHand(hand)

		if (!isTame && heldStack.isItem(ModItemTagsProvider.PUNCHPRAWN_TAMING_FOOD)) {
			if (isServerSide) {
				heldStack.consume(1, player)
				tryToTame(player)
			}

			return InteractionResult.sidedSuccess(isClientSide)
		}

		if (!isTame || !isOwnedBy(player) || !heldStack.isEmpty) {
			return superResult
		}

		if (isServerSide) {
			isOrderedToSit = !isOrderedToSit
			target = null
			navigation.stop()
		}

		return InteractionResult.sidedSuccess(isClientSide)
	}

	override fun getCaughtItemStack(): ItemStack {
		val stack = ModItems.PUNCHPRAWN.getDefaultInstance()
		val tag = getMinimalTag(stripUniqueness = false)
		stack.set(ModDataComponents.ENTITY_DATA, CustomData.of(tag))
		saveItemData(stack)
		return stack
	}

	override fun setCaughtItemStack(stack: ItemStack) {
		val data = stack.get(ModDataComponents.ENTITY_DATA)
		if (data != null) {
			val spawnPosition = position()
			load(data.copyTag())
			setPos(spawnPosition)
		}

		loadItemData(stack)
	}

	private fun tryToTame(player: Player) {
		if (random.oneIn(5) && !EventHooks.onAnimalTame(this, player)) {
			tame(player)
			navigation.stop()
			target = null
			level().broadcastEntityEvent(this, EntityEvent.TAMING_SUCCEEDED)
		} else {
			level().broadcastEntityEvent(this, EntityEvent.TAMING_FAILED)
		}
	}

	override fun getBreedOffspring(level: ServerLevel, otherParent: AgeableMob): AgeableMob? {
		val offspring = ModEntityTypes.PUNCHPRAWN.get().create(level) ?: return null
		var parentOwner = ownerUUID

		if (parentOwner == null && otherParent is TamableAnimal) {
			parentOwner = otherParent.ownerUUID
		}

		if (parentOwner != null) {
			offspring.ownerUUID = parentOwner
			offspring.setTame(true, true)
		}

		return offspring
	}

	override fun registerControllers(controllers: AnimatableManager.ControllerRegistrar) {}
	override fun getAnimatableInstanceCache(): AnimatableInstanceCache = animatableInstanceCache

	companion object {
		const val WIDTH = 1f
		const val HEIGHT = 1f
		const val MAX_HEALTH = 20f

		fun createAttributes(): AttributeSupplier {
			return createMobAttributes()
				.add(Attributes.MAX_HEALTH, MAX_HEALTH.toDouble())
				.add(Attributes.MOVEMENT_SPEED, 0.27)
				.add(NeoForgeMod.SWIM_SPEED, 1.5)
				.add(Attributes.ATTACK_DAMAGE, 5.0)
				.add(Attributes.ATTACK_KNOCKBACK, 3.5)
				.build()
		}

		fun checkSpawnRules(
			entityType: EntityType<PunchprawnEntity>,
			level: ServerLevelAccessor,
			spawnType: MobSpawnType,
			position: BlockPos,
			random: RandomSource
		): Boolean {
			return level.getFluidState(position).isFluid(FluidTags.WATER)
		}
	}

}
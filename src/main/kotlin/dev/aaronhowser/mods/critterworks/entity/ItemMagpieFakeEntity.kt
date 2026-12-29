package dev.aaronhowser.mods.critterworks.entity

import dev.aaronhowser.mods.aaron.misc.AaronExtensions.getUuidOrNull
import dev.aaronhowser.mods.aaron.misc.AaronExtensions.isClientSide
import dev.aaronhowser.mods.aaron.misc.AaronExtensions.isDamageSource
import dev.aaronhowser.mods.aaron.misc.AaronExtensions.isFull
import dev.aaronhowser.mods.aaron.misc.AaronExtensions.isServerSide
import dev.aaronhowser.mods.aaron.misc.AaronExtensions.putUuidIfNotNull
import dev.aaronhowser.mods.critterworks.item.component.ItemFilterComponent
import dev.aaronhowser.mods.critterworks.item.component.MagpieStatsComponent
import dev.aaronhowser.mods.critterworks.registry.ModEntityTypes
import net.minecraft.nbt.CompoundTag
import net.minecraft.nbt.NbtOps
import net.minecraft.network.syncher.SynchedEntityData
import net.minecraft.server.level.ServerPlayer
import net.minecraft.tags.DamageTypeTags
import net.minecraft.world.ContainerHelper
import net.minecraft.world.Containers
import net.minecraft.world.SimpleContainer
import net.minecraft.world.damagesource.DamageSource
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.OwnableEntity
import net.minecraft.world.entity.item.ItemEntity
import net.minecraft.world.entity.projectile.ItemSupplier
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items
import net.minecraft.world.level.Level
import net.minecraft.world.phys.AABB
import net.minecraft.world.phys.Vec3
import java.util.*

class ItemMagpieFakeEntity(
	entityType: EntityType<*>,
	level: Level
) : Entity(entityType, level), OwnableEntity, ItemSupplier {

	var stats: MagpieStatsComponent = MagpieStatsComponent.DEFAULT
		private set(value) {
			field = value
			if (inventory.containerSize != value.slots) {
				inventory = SimpleContainer(value.slots)
			}
		}

	var inventory = SimpleContainer(stats.slots)
		private set

	private var ownerUuid: UUID? = null
	private var filter: ItemFilterComponent = ItemFilterComponent.ALWAYS_PASS
	private var currentTarget: ItemEntity? = null

	private var interpolationTarget = Vec3.ZERO
	private var interpolationSteps = 0

	override fun lerpTo(
		x: Double,
		y: Double,
		z: Double,
		yRot: Float,
		xRot: Float,
		steps: Int
	) {
		interpolationSteps = steps
		interpolationTarget = Vec3(x, y, z)
		setRot(yRot, xRot)
		if (steps <= 0) setPos(interpolationTarget)
	}

	override fun tick() {
		super.tick()

		if (isClientSide) {
			clientTick()
		} else {
			serverTick()
		}
	}

	private fun clientTick() {
		if (interpolationSteps > 0) {
			setPos(position().lerp(interpolationTarget, 1.0 / interpolationSteps))
			interpolationSteps--
		}
	}

	private fun serverTick() {
		val player = owner as? ServerPlayer
		if (player == null || !player.isAlive) {
			discard()
			return
		}

		val target = currentTarget ?: findTarget(player, filter, stats, this)

		if (target == null) {
			returnItems(player)
		} else {
			currentTarget = target
			collectItems(player, target)
		}
	}

	private fun returnItems(player: ServerPlayer) {
		if (!flyTowards(player.position())) return

		for (stack in inventory.items) {
			if (stack.isEmpty) continue

			for (slot in player.inventory.items.indices) {
				val existing = player.inventory.items[slot]
				if (!ItemStack.isSameItemSameComponents(existing, stack)) continue
				if (existing.count >= existing.maxStackSize) continue

				player.inventory.add(slot, stack)
				if (stack.isEmpty) break
			}

			if (stack.isEmpty) continue
			val freeSlot = player.inventory.freeSlot
			if (freeSlot >= 0) player.inventory.add(freeSlot, stack)
		}

		discard()
	}

	private fun collectItems(player: ServerPlayer, target: ItemEntity) {
		if (canCollect(player, target, filter, this)) {
			if (!flyTowards(target.position())) return

			collect(player, target)

			val nearbyItems = level()
				.getEntitiesOfClass(ItemEntity::class.java, boundingBox.inflate(1.0))
				.sortedBy { it.distanceToSqr(this) }

			for (item in nearbyItems) {
				if (inventory.isFull()) break
				if (item !== target && canCollect(player, item, filter, this)) collect(player, item)
			}
		}

		currentTarget = findTarget(player, filter, stats, this)
		if (currentTarget == null && inventory.isEmpty) discard()
	}

	private fun collect(player: ServerPlayer, item: ItemEntity) {
		val stack = item.item
		val amount = availableSpace(player, stack, this)
		if (amount == 0) return

		val remainder = inventory.addItem(stack.copyWithCount(amount))
		val remainingCount = stack.count - amount + remainder.count
		if (remainingCount == 0) {
			item.discard()
		} else {
			item.item = stack.copyWithCount(remainingCount)
		}
	}

	private fun flyTowards(destination: Vec3): Boolean {
		val offset = position().vectorTo(destination)
		if (offset.lengthSqr() <= stats.flightSpeed * stats.flightSpeed) {
			setPos(destination)
			return true
		}

		val movement = offset.normalize().scale(stats.flightSpeed)
		setPos(position().add(movement))
		return false
	}

	override fun getItem(): ItemStack = Items.FEATHER.defaultInstance

	override fun getOwnerUUID(): UUID? = ownerUuid

	override fun isInvulnerableTo(source: DamageSource): Boolean {
		return source.isDamageSource(DamageTypeTags.BYPASSES_INVULNERABILITY)
	}

	override fun remove(reason: RemovalReason) {
		if (isServerSide && reason.shouldDestroy()) {
			Containers.dropContents(level(), this, inventory)
		}

		super.remove(reason)
	}

	override fun defineSynchedData(builder: SynchedEntityData.Builder) {}

	override fun readAdditionalSaveData(compound: CompoundTag) {
		ownerUuid = compound.getUuidOrNull(OWNER_TAG)

		val statsTag = compound.get(STATS_TAG)
		if (statsTag != null) {
			stats = MagpieStatsComponent.CODEC
				.parse(NbtOps.INSTANCE, statsTag)
				.result()
				.orElse(MagpieStatsComponent.DEFAULT)!!
		}

		ContainerHelper.loadAllItems(compound, inventory.items, registryAccess())

		val filterTag = compound.get(FILTER_TAG) ?: return
		val registryOps = registryAccess().createSerializationContext(NbtOps.INSTANCE)
		filter = ItemFilterComponent.CODEC
			.parse(registryOps, filterTag)
			.result()
			.orElse(ItemFilterComponent.ALWAYS_PASS)!!
	}

	override fun addAdditionalSaveData(compound: CompoundTag) {
		compound.putUuidIfNotNull(OWNER_TAG, ownerUuid)

		compound.put(
			STATS_TAG,
			MagpieStatsComponent.CODEC
				.encodeStart(NbtOps.INSTANCE, stats)
				.getOrThrow()
		)

		ContainerHelper.saveAllItems(compound, inventory.items, registryAccess())

		compound.put(
			FILTER_TAG,
			ItemFilterComponent.CODEC
				.encodeStart(
					registryAccess().createSerializationContext(NbtOps.INSTANCE),
					filter
				)
				.getOrThrow()
		)
	}

	companion object {
		private const val OWNER_TAG = "Owner"
		private const val STATS_TAG = "Stats"
		private const val FILTER_TAG = "Filter"

		private fun findTarget(
			player: ServerPlayer,
			filter: ItemFilterComponent,
			stats: MagpieStatsComponent,
			raven: ItemMagpieFakeEntity? = null
		): ItemEntity? {
			if (raven != null && raven.inventory.isFull()) return null

			val diameter = stats.searchRadius * 2
			val bounds = AABB.ofSize(player.position(), diameter, diameter, diameter)
			val origin = raven?.position() ?: player.eyePosition

			return player.serverLevel()
				.getEntitiesOfClass(ItemEntity::class.java, bounds) {
					canCollect(player, it, filter, raven) && availableSpace(player, it.item, raven) > 0
				}
				.minByOrNull { it.distanceToSqr(origin) }
		}

		private fun matchingSpace(player: ServerPlayer, stack: ItemStack): Int {
			var space = 0
			for (existing in player.inventory.items) {
				if (ItemStack.isSameItemSameComponents(existing, stack)) {
					space += existing.maxStackSize - existing.count
				}
			}

			return space
		}

		private fun availableSpace(player: ServerPlayer, stack: ItemStack, raven: ItemMagpieFakeEntity?): Int {
			var emptySlots = 0
			for (existing in player.inventory.items) {
				if (existing.isEmpty) emptySlots++
			}

			val cargo = raven?.inventory?.items
			if (emptySlots > (cargo?.size ?: 0)) return stack.count
			if (cargo == null) return matchingSpace(player, stack).coerceIn(0, stack.count)

			var space = matchingSpace(player, stack)
			for (slot in cargo.indices) {
				val carried = cargo[slot]
				if (carried.isEmpty) continue
				if (ItemStack.isSameItemSameComponents(carried, stack)) {
					space -= carried.count
					continue
				}

				// Reserve empty slots once per distinct item after filling matching stacks.
				var count = 0
				for (otherSlot in cargo.indices) {
					val other = cargo[otherSlot]
					if (!ItemStack.isSameItemSameComponents(other, carried)) continue
					if (otherSlot < slot) break
					count += other.count
				}
				if (count == 0) continue

				val overflow = count - matchingSpace(player, carried)
				if (overflow > 0) emptySlots -= Math.ceilDiv(overflow, carried.maxStackSize)
			}

			space += emptySlots.coerceAtLeast(0) * stack.maxStackSize
			return space.coerceIn(0, stack.count)
		}

		private fun canCollect(
			player: ServerPlayer,
			item: ItemEntity,
			filter: ItemFilterComponent,
			raven: ItemMagpieFakeEntity?
		): Boolean {
			if (!item.isAlive || item.hasPickUpDelay()) return false
			if (item.target != null && item.target != player.uuid) return false
			if (raven != null && !raven.inventory.canAddItem(item.item)) return false

			val pickupArea = player.boundingBox.inflate(1.0, 0.5, 1.0)
			return !pickupArea.intersects(item.boundingBox) && filter.test(item.item)
		}

		fun spawn(
			owner: ServerPlayer,
			filter: ItemFilterComponent,
			stats: MagpieStatsComponent
		): ItemMagpieFakeEntity? {
			val firstTarget = findTarget(owner, filter, stats) ?: return null
			val level = owner.serverLevel()
			val entity = ModEntityTypes.FAKE_ITEM_MAGPIE.get()
				.create(level)
				?: return null

			entity.stats = stats
			entity.filter = filter
			entity.ownerUuid = owner.uuid
			entity.setPos(owner.eyePosition)
			entity.currentTarget = firstTarget
			if (!level.addFreshEntity(entity)) return null

			return entity
		}
	}

}
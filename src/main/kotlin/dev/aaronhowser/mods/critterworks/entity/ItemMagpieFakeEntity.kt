package dev.aaronhowser.mods.critterworks.entity

import dev.aaronhowser.mods.aaron.misc.AaronExtensions.getUuidOrNull
import dev.aaronhowser.mods.aaron.misc.AaronExtensions.isClientSide
import dev.aaronhowser.mods.aaron.misc.AaronExtensions.isDamageSource
import dev.aaronhowser.mods.aaron.misc.AaronExtensions.isFull
import dev.aaronhowser.mods.aaron.misc.AaronExtensions.isSameItemSameComponents
import dev.aaronhowser.mods.aaron.misc.AaronExtensions.isServerSide
import dev.aaronhowser.mods.aaron.misc.AaronExtensions.putUuidIfNotNull
import dev.aaronhowser.mods.critterworks.item.component.ItemFilterComponent
import dev.aaronhowser.mods.critterworks.item.component.MagpieStatsComponent
import dev.aaronhowser.mods.critterworks.registry.ModEntityTypes
import it.unimi.dsi.fastutil.objects.Object2IntOpenCustomHashMap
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
import net.minecraft.world.item.ItemStackLinkedSet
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

		val target = currentTarget ?: findTarget(player)

		if (target == null) {
			returnItems(player)
		} else {
			currentTarget = target
			collectItems(player, target)
		}
	}

	private fun needsToReturn(): Boolean {
		return !stats.teleportsItems && inventory.isFull()
	}

	private fun findTarget(owner: ServerPlayer): ItemEntity? {
		if (needsToReturn()) return null

		return findTarget(
			owner,
			filter,
			inventory,
			position(),
			stats.searchRadius
		)
	}

	private fun returnItems(player: ServerPlayer) {
		if (!flyTowards(player.position())) return

		for (stack in inventory.items) {
			if (!stack.isEmpty) player.inventory.add(stack)
		}

		discard()
	}

	private fun collectItems(player: ServerPlayer, target: ItemEntity) {
		if (canCollect(player, target, filter, inventory)) {
			if (!flyTowards(target.position())) return

			collect(player, target)
			if (needsToReturn()) {
				currentTarget = null
				return
			}

			val nearbyItems = level()
				.getEntitiesOfClass(ItemEntity::class.java, boundingBox.inflate(1.0))

			for (item in nearbyItems) {
				if (item === target || !canCollect(player, item, filter, inventory)) continue

				collect(player, item)
				if (needsToReturn()) break
			}
		}

		currentTarget = findTarget(player)

		if (currentTarget == null && inventory.isEmpty) discard()
	}

	private fun collect(player: ServerPlayer, item: ItemEntity) {
		val remainder = if (stats.teleportsItems) {
			val stack = item.item.copy()
			player.inventory.add(stack)
			stack
		} else {
			inventory.addItem(item.item)
		}

		if (remainder.isEmpty) {
			item.discard()
		} else {
			item.item = remainder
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

		fun spawn(
			owner: ServerPlayer,
			filter: ItemFilterComponent,
			stats: MagpieStatsComponent
		): ItemMagpieFakeEntity? {
			val firstTarget = findTarget(
				owner,
				filter,
				null,
				owner.position(),
				stats.searchRadius
			) ?: return null

			val level = owner.serverLevel()
			val entity = ModEntityTypes.FAKE_ITEM_MAGPIE.get()
				.create(level)
				?: return null

			entity.stats = stats
			entity.filter = filter
			entity.ownerUuid = owner.uuid
			entity.currentTarget = firstTarget

			entity.setPos(owner.eyePosition)
			if (!level.addFreshEntity(entity)) return null

			return entity
		}

		private fun findTarget(
			player: ServerPlayer,
			filter: ItemFilterComponent,
			magpieInventory: SimpleContainer?,
			origin: Vec3,
			searchRadius: Double
		): ItemEntity? {
			val diameter = searchRadius * 2
			val aabb = AABB.ofSize(
				player.position(),
				diameter, diameter, diameter
			)

			return player.serverLevel()
				.getEntitiesOfClass(ItemEntity::class.java, aabb) {
					canCollect(player, it, filter, magpieInventory)
				}
				.minByOrNull { it.distanceToSqr(origin) }
		}

		private fun canCollect(
			player: ServerPlayer,
			itemEntity: ItemEntity,
			filter: ItemFilterComponent,
			magpieInventory: SimpleContainer?
		): Boolean {
			if (!itemEntity.isAlive || itemEntity.hasPickUpDelay()) return false

			val target = itemEntity.target
			if (target != null && target != player.uuid) return false

			val isTouchingAlready = player.boundingBox
				.inflate(1.0, 0.5, 1.0)
				.intersects(itemEntity.boundingBox)
			if (isTouchingAlready) return false

			if (!filter.test(itemEntity.item)) return false

			return canDeliver(player, itemEntity.item, magpieInventory)
		}

		private fun canDeliver(
			player: ServerPlayer,
			stack: ItemStack,
			magpieInventory: SimpleContainer?
		): Boolean {
			if (magpieInventory == null || magpieInventory.isEmpty) {
				var remaining = stack.count - availableSpace(player.offhandItem, stack)
				for (stored in player.inventory.items) {
					if (stored.isEmpty) return true

					remaining -= availableSpace(stored, stack)
					if (remaining <= 0) return true
				}

				return false
			}

			var pickupCount = 0
			for (carried in magpieInventory.items) {
				if (carried.isEmpty) {
					pickupCount = stack.count
					break
				}

				pickupCount += availableSpace(carried, stack)
			}

			if (pickupCount == 0) return false

			var freeSlots = 0
			for (stored in player.inventory.items) {
				if (!stored.isEmpty) continue

				freeSlots++
				if (freeSlots >= magpieInventory.containerSize) return true
			}

			val deliveryCounts = Object2IntOpenCustomHashMap(
				magpieInventory.containerSize,
				ItemStackLinkedSet.TYPE_AND_TAG
			)

			deliveryCounts.addTo(stack, minOf(pickupCount, stack.count))

			for (carried in magpieInventory.items) {
				if (carried.isEmpty) continue
				deliveryCounts.addTo(carried, carried.count)
			}

			for (entry in deliveryCounts.object2IntEntrySet()) {
				var remaining = entry.intValue - availableSpace(player.offhandItem, entry.key)
				for (stored in player.inventory.items) {
					remaining -= availableSpace(stored, entry.key)
					if (remaining <= 0) break
				}

				if (remaining <= 0) continue

				freeSlots -= Math.ceilDiv(remaining, entry.key.maxStackSize)
				if (freeSlots < 0) return false
			}

			return true
		}

		private fun availableSpace(stored: ItemStack, stack: ItemStack): Int {
			if (!stored.isStackable || !stored.isSameItemSameComponents(stack)) return 0

			return stored.maxStackSize - stored.count
		}
	}

}
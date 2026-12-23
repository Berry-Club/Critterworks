package dev.aaronhowser.mods.critterworks.event

import dev.aaronhowser.mods.aaron.misc.AaronExtensions.isDamageSource
import dev.aaronhowser.mods.critterworks.Critterworks
import dev.aaronhowser.mods.critterworks.command.ModCommands
import dev.aaronhowser.mods.critterworks.config.ServerConfig
import dev.aaronhowser.mods.critterworks.datagen.tag.ModDamageTypeTagsProvider
import dev.aaronhowser.mods.critterworks.entity.*
import dev.aaronhowser.mods.critterworks.handler.chunkloader.ChunkLoaderHandler
import dev.aaronhowser.mods.critterworks.handler.snail.EvilSnailHandler
import dev.aaronhowser.mods.critterworks.handler.tentacle_tether.TentacleTethers
import dev.aaronhowser.mods.critterworks.handler.tentacle_tether.TentacleTethers.Companion.tetherTentacles
import dev.aaronhowser.mods.critterworks.handler.web.item.ItemWebHandler
import dev.aaronhowser.mods.critterworks.handler.web.redstone.RedstoneWebHandler
import dev.aaronhowser.mods.critterworks.item.ParryPlatypusItem
import dev.aaronhowser.mods.critterworks.item.SnailShieldItem
import dev.aaronhowser.mods.critterworks.packet.ModPacketHandler
import dev.aaronhowser.mods.critterworks.registry.ModDataComponents
import dev.aaronhowser.mods.critterworks.registry.ModEntityTypes
import dev.aaronhowser.mods.critterworks.registry.ModPotions
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.entity.SpawnPlacementTypes
import net.minecraft.world.entity.animal.Animal
import net.minecraft.world.entity.item.ItemEntity
import net.minecraft.world.level.levelgen.Heightmap
import net.neoforged.bus.api.EventPriority
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.neoforge.capabilities.Capabilities
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent
import net.neoforged.neoforge.event.RegisterCommandsEvent
import net.neoforged.neoforge.event.brewing.RegisterBrewingRecipesEvent
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent
import net.neoforged.neoforge.event.entity.EntityEvent
import net.neoforged.neoforge.event.entity.EntityInvulnerabilityCheckEvent
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent
import net.neoforged.neoforge.event.entity.item.ItemExpireEvent
import net.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent
import net.neoforged.neoforge.event.entity.living.LivingShieldBlockEvent
import net.neoforged.neoforge.event.entity.player.PlayerEvent
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent
import net.neoforged.neoforge.event.level.BlockEvent
import net.neoforged.neoforge.event.level.ChunkWatchEvent
import net.neoforged.neoforge.event.tick.PlayerTickEvent
import net.neoforged.neoforge.event.tick.ServerTickEvent
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent

@EventBusSubscriber(modid = Critterworks.MOD_ID)
object CommonEvents {

	@SubscribeEvent
	fun registerPayloads(event: RegisterPayloadHandlersEvent) {
		ModPacketHandler.registerPayloads(event)
	}

	@SubscribeEvent
	fun onChunkWatch(event: ChunkWatchEvent.Watch) {
		ItemWebHandler.get(event.player.serverLevel()).syncChunk(event.player, event.pos)
		RedstoneWebHandler.get(event.player.serverLevel()).syncChunk(event.player, event.pos)
	}

	@SubscribeEvent
	fun onChunkUnwatch(event: ChunkWatchEvent.UnWatch) {
		ItemWebHandler.get(event.player.serverLevel()).forgetChunk(event.player, event.pos)
		RedstoneWebHandler.get(event.player.serverLevel()).forgetChunk(event.player, event.pos)
	}

	@SubscribeEvent
	fun onBlockBreak(event: BlockEvent.BreakEvent) {
		markWebLinesForValidation(event)
	}

	@SubscribeEvent
	fun onBlockPlace(event: BlockEvent.EntityPlaceEvent) {
		markWebLinesForValidation(event)
	}

	private fun markWebLinesForValidation(event: BlockEvent) {
		val level = event.level
		if (level !is ServerLevel) return

		ItemWebHandler.get(level).markForValidation(event.pos)
		RedstoneWebHandler.get(level).markForValidation(event.pos)
	}

	@SubscribeEvent
	fun onServerTick(event: ServerTickEvent.Post) {
		val level = event.server.overworld()

		for (serverLevel in event.server.allLevels) {
			ItemWebHandler.get(serverLevel).validateChangedChunks(serverLevel)

			val redstoneWebHandler = RedstoneWebHandler.get(serverLevel)
			redstoneWebHandler.validateChangedChunks(serverLevel)
			redstoneWebHandler.tick(serverLevel)
		}

		EvilSnailHandler.get(level).tick(event.server)
	}

	@SubscribeEvent
	fun onLivingDeath(event: LivingDeathEvent) {
		SproutsnailEntity.handleDeath(event)
	}

	@SubscribeEvent
	fun registerEntityAttributes(event: EntityAttributeCreationEvent) {
		event.put(ModEntityTypes.DIRECTIONAL_ARACHNODE.get(), ArachnodeEntity.createAttributes())
		event.put(ModEntityTypes.FILTERFEEDER.get(), FilterfeederEntity.createAttributes())
		event.put(ModEntityTypes.HOPPING_SPIDER.get(), HoppingSpiderEntity.createAttributes())
		event.put(ModEntityTypes.INVERTING_ARACHNODE.get(), ArachnodeEntity.createAttributes())
		event.put(ModEntityTypes.PARRY_PLATYPUS.get(), ParryPlatypusEntity.createAttributes())
		event.put(ModEntityTypes.PUNCHPRAWN.get(), PunchprawnEntity.createAttributes())
		event.put(ModEntityTypes.SCOOCHWORM.get(), ScoochwormEntity.createAttributes())
		event.put(ModEntityTypes.SPROUTSNAIL.get(), SproutsnailEntity.createAttributes())
	}

	@SubscribeEvent
	fun onEntitySize(event: EntityEvent.Size) {
		SnailShieldItem.handleEntitySize(event)
	}

	@SubscribeEvent
	fun registerSpawnPlacements(event: RegisterSpawnPlacementsEvent) {
		event.register(
			ModEntityTypes.FILTERFEEDER.get(),
			SpawnPlacementTypes.IN_WATER,
			Heightmap.Types.OCEAN_FLOOR,
			FilterfeederEntity::checkSpawnRules,
			RegisterSpawnPlacementsEvent.Operation.REPLACE
		)

		event.register(
			ModEntityTypes.PUNCHPRAWN.get(),
			SpawnPlacementTypes.IN_WATER,
			Heightmap.Types.OCEAN_FLOOR,
			PunchprawnEntity::checkSpawnRules,
			RegisterSpawnPlacementsEvent.Operation.REPLACE
		)

		event.register(
			ModEntityTypes.PARRY_PLATYPUS.get(),
			SpawnPlacementTypes.NO_RESTRICTIONS,
			Heightmap.Types.OCEAN_FLOOR,
			ParryPlatypusEntity::checkSpawnRules,
			RegisterSpawnPlacementsEvent.Operation.REPLACE
		)

		event.register(
			ModEntityTypes.SPROUTSNAIL.get(),
			SpawnPlacementTypes.ON_GROUND,
			Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
			Animal::checkAnimalSpawnRules,
			RegisterSpawnPlacementsEvent.Operation.REPLACE
		)
	}

	@SubscribeEvent
	fun registerCapabilities(event: RegisterCapabilitiesEvent) {
		event.registerEntity(
			Capabilities.ItemHandler.ENTITY,
			ModEntityTypes.SCOOCHWORM_PART.get()
		) { bodyPart, _ -> bodyPart.getItemHandler() }

		event.registerEntity(
			Capabilities.ItemHandler.ENTITY_AUTOMATION,
			ModEntityTypes.SCOOCHWORM_PART.get()
		) { bodyPart, _ -> bodyPart.getItemHandler() }
	}

	@SubscribeEvent
	fun registerBrewingRecipes(event: RegisterBrewingRecipesEvent) {
		ModPotions.registerRecipes(event)
	}

	@SubscribeEvent
	fun onEntityInvulnerabilityCheck(event: EntityInvulnerabilityCheckEvent) {
		val entity = event.entity
		if (entity is ItemEntity
			&& event.source.isDamageSource(ModDamageTypeTagsProvider.TARDIGRADE_PROTECTS_FROM)
			&& entity.item.has(ModDataComponents.HAS_TARDIGRADE)
		) {
			event.isInvulnerable = true
		}
	}

	@SubscribeEvent
	fun onItemExpire(event: ItemExpireEvent) {
		if (ServerConfig.CONFIG.tardigradeDisablesExpiring.get()
			&& event.entity.item.has(ModDataComponents.HAS_TARDIGRADE)
		) {
			event.entity.setUnlimitedLifetime()
		}
	}

	@SubscribeEvent
	fun beforePlayerTick(event: PlayerTickEvent.Pre) {
		TentacleTethers.handlePlayerTick(event)
	}

	@SubscribeEvent
	fun afterPlayerTick(event: PlayerTickEvent.Post) {
		SnailShieldItem.handlePlayerTick(event)
		PunchprawnEntity.handlePlayerTick(event)
	}

	@SubscribeEvent
	fun onIncomingDamage(event: LivingIncomingDamageEvent) {
		SnailShieldItem.handleIncomingDamage(event)
		PunchprawnEntity.handleIncomingDamage(event)
	}

	@SubscribeEvent
	fun onShieldBlock(event: LivingShieldBlockEvent) {
		ParryPlatypusItem.handleShieldBlock(event)
	}

	@SubscribeEvent
	fun onLivingChangeTarget(event: LivingChangeTargetEvent) {
		SnailShieldItem.handleTargetChange(event)
	}

	@SubscribeEvent(priority = EventPriority.LOW)
	fun onRightClickBlockLate(event: PlayerInteractEvent.RightClickBlock) {
		PunchprawnEntity.tryPlacePunchprawn(event)
	}

	@SubscribeEvent
	fun onRegisterCommandsEvent(event: RegisterCommandsEvent) {
		ModCommands.register(event.dispatcher, event.buildContext)
	}

	@SubscribeEvent
	fun onPlayerLoggedIn(event: PlayerEvent.PlayerLoggedInEvent) {
		val player = event.entity
		val server = player.server ?: return
		ChunkLoaderHandler.synchronizePlayer(server, player.uuid)
	}

}
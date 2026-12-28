package dev.aaronhowser.mods.critterworks.registry

import dev.aaronhowser.mods.critterworks.Critterworks
import dev.aaronhowser.mods.critterworks.entity.*
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.MobCategory
import net.neoforged.neoforge.registries.DeferredHolder
import net.neoforged.neoforge.registries.DeferredRegister
import java.util.function.Supplier

object ModEntityTypes {

	val ENTITY_TYPE_REGISTRY: DeferredRegister<EntityType<*>> =
		DeferredRegister.create(BuiltInRegistries.ENTITY_TYPE, Critterworks.MOD_ID)

	val SCOOCHWORM: DeferredHolder<EntityType<*>, EntityType<ScoochwormEntity>> =
		register(
			"scoochworm",
			EntityType.Builder.of(::ScoochwormEntity, MobCategory.CREATURE)
				.sized(ScoochwormEntity.SIZE, ScoochwormEntity.SIZE)
		)

	val SCOOCHWORM_PART: DeferredHolder<EntityType<*>, EntityType<ScoochwormPartEntity>> =
		register(
			"scoochworm_part",
			EntityType.Builder.of(::ScoochwormPartEntity, MobCategory.MISC)
				.sized(ScoochwormEntity.SIZE, ScoochwormEntity.SIZE)
				.clientTrackingRange(10)
				.updateInterval(3)
		)

	val FILTERFEEDER: DeferredHolder<EntityType<*>, EntityType<FilterfeederEntity>> =
		register(
			"filterfeeder",
			EntityType.Builder.of(::FilterfeederEntity, MobCategory.WATER_CREATURE)
				.sized(FilterfeederEntity.WIDTH, FilterfeederEntity.HEIGHT)
		)

	val HOPPING_SPIDER: DeferredHolder<EntityType<*>, EntityType<HoppingSpiderEntity>> =
		register(
			"hopping_spider",
			EntityType.Builder.of(::HoppingSpiderEntity, MobCategory.CREATURE)
				.sized(HoppingSpiderEntity.WIDTH, HoppingSpiderEntity.HEIGHT)
		)

	val DIRECTIONAL_ARACHNODE: DeferredHolder<EntityType<*>, EntityType<DirectionalArachnodeEntity>> =
		register(
			"directional_arachnode",
			EntityType.Builder.of(::DirectionalArachnodeEntity, MobCategory.CREATURE)
				.sized(ArachnodeEntity.WIDTH, ArachnodeEntity.HEIGHT)
		)

	val INVERTING_ARACHNODE: DeferredHolder<EntityType<*>, EntityType<InvertingArachnodeEntity>> =
		register(
			"inverting_arachnode",
			EntityType.Builder.of(::InvertingArachnodeEntity, MobCategory.CREATURE)
				.sized(ArachnodeEntity.WIDTH, ArachnodeEntity.HEIGHT)
		)

	val PUNCHPRAWN: DeferredHolder<EntityType<*>, EntityType<PunchprawnEntity>> =
		register(
			"punchprawn",
			EntityType.Builder.of(::PunchprawnEntity, MobCategory.WATER_CREATURE)
				.sized(PunchprawnEntity.WIDTH, PunchprawnEntity.HEIGHT)
		)

	val PARRY_PLATYPUS: DeferredHolder<EntityType<*>, EntityType<ParryPlatypusEntity>> =
		register(
			"parry_platypus",
			EntityType.Builder.of(::ParryPlatypusEntity, MobCategory.CREATURE)
				.sized(ParryPlatypusEntity.WIDTH, ParryPlatypusEntity.HEIGHT)
		)

	val SPROUTSNAIL: DeferredHolder<EntityType<*>, EntityType<SproutsnailEntity>> =
		register(
			"sproutsnail",
			EntityType.Builder.of(::SproutsnailEntity, MobCategory.CREATURE)
				.sized(SproutsnailEntity.WIDTH, SproutsnailEntity.HEIGHT)
		)

	val FAKE_ITEM_MAGPIE =
		register(
			"fake_item_magpie",
			EntityType.Builder.of(::ItemMagpieFakeEntity, MobCategory.MISC)
				.noSummon()
		)

	private fun <T : Entity> register(
		name: String,
		builder: EntityType.Builder<T>
	): DeferredHolder<EntityType<*>, EntityType<T>> {
		return ENTITY_TYPE_REGISTRY.register(name, Supplier {
			builder.build(name)
		})
	}
}
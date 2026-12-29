package dev.aaronhowser.mods.critterworks.registry

import dev.aaronhowser.mods.aaron.registry.AaronDataComponentRegistry
import dev.aaronhowser.mods.critterworks.Critterworks
import dev.aaronhowser.mods.critterworks.entity.scoochworm.data.WormColor
import dev.aaronhowser.mods.critterworks.handler.grappling_octopus.SquidStats
import dev.aaronhowser.mods.critterworks.item.component.*
import net.minecraft.core.component.DataComponentType
import net.minecraft.core.registries.Registries
import net.minecraft.util.Unit
import net.minecraft.world.item.component.CustomData
import net.neoforged.neoforge.registries.DeferredHolder
import net.neoforged.neoforge.registries.DeferredRegister
import java.util.UUID

object ModDataComponents : AaronDataComponentRegistry() {

	val DATA_COMPONENT_REGISTRY: DeferredRegister.DataComponents =
		DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, Critterworks.MOD_ID)

	override fun getDataComponentRegistry(): DeferredRegister.DataComponents = DATA_COMPONENT_REGISTRY

	val ENTITY_DATA: DeferredHolder<DataComponentType<*>, DataComponentType<CustomData>> =
		register("entity_data", CustomData.CODEC, CustomData.STREAM_CODEC)
	val WORM_COLOR: DeferredHolder<DataComponentType<*>, DataComponentType<WormColor>> =
		register("worm_color", WormColor.CODEC, WormColor.STREAM_CODEC)
	val WEB_NODE: DeferredHolder<DataComponentType<*>, DataComponentType<WebNodeDataComponent>> =
		register("web_node", WebNodeDataComponent.CODEC, WebNodeDataComponent.STREAM_CODEC)
	val ITEM_FILTER: DeferredHolder<DataComponentType<*>, DataComponentType<ItemFilterComponent>> =
		register("item_filter", ItemFilterComponent.CODEC, ItemFilterComponent.STREAM_CODEC)
	val FLUID_FILTER: DeferredHolder<DataComponentType<*>, DataComponentType<FluidFilterComponent>> =
		register("fluid_filter", FluidFilterComponent.CODEC, FluidFilterComponent.STREAM_CODEC)
	val WEB_PORT: DeferredHolder<DataComponentType<*>, DataComponentType<WebPortComponent>> =
		register("web_port", WebPortComponent.CODEC, WebPortComponent.STREAM_CODEC)
	val WEB_FLUID: DeferredHolder<DataComponentType<*>, DataComponentType<Double>> =
		double("web_fluid")
	val STORED_WEBSTONE: DeferredHolder<DataComponentType<*>, DataComponentType<Double>> =
		double("stored_webstone")
	val HOPPING_SPIDER_ANIMATION: DeferredHolder<DataComponentType<*>, DataComponentType<HoppingSpiderAnimation>> =
		register("hopping_spider_animation", HoppingSpiderAnimation.CODEC, HoppingSpiderAnimation.STREAM_CODEC)
	val PARRY_PLATYPUS_USE_TICKS: DeferredHolder<DataComponentType<*>, DataComponentType<Int>> =
		int("parry_platypus_use_ticks")
	val ENTITY_HEALTH: DeferredHolder<DataComponentType<*>, DataComponentType<Float>> =
		float("entity_health")
	val HELD_SPARKPOLLEN: DeferredHolder<DataComponentType<*>, DataComponentType<Int>> =
		int("held_sparkpollen")
	val SPARKBUG_BUSH: DeferredHolder<DataComponentType<*>, DataComponentType<Long>> =
		long("sparkbug_bush")
	val IS_INPUT: DeferredHolder<DataComponentType<*>, DataComponentType<Boolean>> =
		boolean("is_input")
	val HAS_TARDIGRADE: DeferredHolder<DataComponentType<*>, DataComponentType<Unit>> =
		unit("has_tardigrade")
	val SQUID_STATS: DeferredHolder<DataComponentType<*>, DataComponentType<SquidStats>> =
		register("squid_stats", SquidStats.CODEC, SquidStats.STREAM_CODEC)
	val SQUID_STAMINA: DeferredHolder<DataComponentType<*>, DataComponentType<Double>> =
		double("squid_stamina")
	val MOB_UUID: DeferredHolder<DataComponentType<*>, DataComponentType<UUID>> =
		uuid("mob_uuid")
	val MAGPIE_STATS: DeferredHolder<DataComponentType<*>, DataComponentType<MagpieStatsComponent>> =
		register("magpie_stats", MagpieStatsComponent.CODEC, MagpieStatsComponent.STREAM_CODEC)

}
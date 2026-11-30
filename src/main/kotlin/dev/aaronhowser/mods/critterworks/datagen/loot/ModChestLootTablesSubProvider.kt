package dev.aaronhowser.mods.critterworks.datagen.loot

import dev.aaronhowser.mods.aaron.datagen.AaronLootTableDsl
import dev.aaronhowser.mods.critterworks.Critterworks
import dev.aaronhowser.mods.critterworks.registry.ModItems
import net.minecraft.core.HolderLookup
import net.minecraft.core.registries.Registries
import net.minecraft.data.loot.LootTableSubProvider
import net.minecraft.resources.ResourceKey
import net.minecraft.world.level.storage.loot.LootTable
import java.util.function.BiConsumer

class ModChestLootTablesSubProvider(
	private val registries: HolderLookup.Provider
) : LootTableSubProvider {

	override fun generate(output: BiConsumer<ResourceKey<LootTable>, LootTable.Builder?>) {
		output.accept(
			ARACHNODES,
			AaronLootTableDsl.table {
				pool {
					empty(12)
					item(ModItems.DIRECTIONAL_ARACHNODE.get(), 3)
					item(ModItems.INVERTING_ARACHNODE.get(), 1)
				}
			}
		)
	}

	companion object {
		val ARACHNODES: ResourceKey<LootTable> = ResourceKey.create(
			Registries.LOOT_TABLE,
			Critterworks.modResource("chests/arachnodes")
		)
	}
}
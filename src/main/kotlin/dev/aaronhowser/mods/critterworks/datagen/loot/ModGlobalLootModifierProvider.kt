package dev.aaronhowser.mods.critterworks.datagen.loot

import dev.aaronhowser.mods.critterworks.Critterworks
import net.minecraft.core.HolderLookup
import net.minecraft.data.PackOutput
import net.minecraft.resources.ResourceKey
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.storage.loot.BuiltInLootTables
import net.minecraft.world.level.storage.loot.LootTable
import net.minecraft.world.level.storage.loot.predicates.LootItemBlockStatePropertyCondition
import net.neoforged.neoforge.common.data.GlobalLootModifierProvider
import net.neoforged.neoforge.common.loot.AddTableLootModifier
import net.neoforged.neoforge.common.loot.LootTableIdCondition
import java.util.concurrent.CompletableFuture

class ModGlobalLootModifierProvider(
	output: PackOutput,
	lookupProvider: CompletableFuture<HolderLookup.Provider>
) : GlobalLootModifierProvider(output, lookupProvider, Critterworks.MOD_ID) {

	override fun start() {
		addArachnodeLootModifier("dungeon_arachnodes", BuiltInLootTables.SIMPLE_DUNGEON)
		addArachnodeLootModifier("stronghold_corridor_arachnodes", BuiltInLootTables.STRONGHOLD_CORRIDOR)
		addArachnodeLootModifier("stronghold_crossing_arachnodes", BuiltInLootTables.STRONGHOLD_CROSSING)
		addArachnodeLootModifier("stronghold_library_arachnodes", BuiltInLootTables.STRONGHOLD_LIBRARY)

		add(
			"tardigrade_from_moss",
			AddTableLootModifier(
				arrayOf(
					LootItemBlockStatePropertyCondition
						.hasBlockStateProperties(Blocks.MOSS_BLOCK)
						.build()
				),
				ModOtherLootTablesSubProvider.TARDIGRADE_FROM_MOSS
			)
		)
	}

	private fun addArachnodeLootModifier(name: String, lootTable: ResourceKey<LootTable>) {
		add(
			name,
			AddTableLootModifier(
				arrayOf(LootTableIdCondition.Builder(lootTable.location()).build()),
				ModChestLootTablesSubProvider.ARACHNODES
			)
		)
	}
}
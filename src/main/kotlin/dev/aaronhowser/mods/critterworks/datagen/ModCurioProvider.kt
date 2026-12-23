package dev.aaronhowser.mods.critterworks.datagen

import dev.aaronhowser.mods.critterworks.Critterworks
import net.minecraft.core.HolderLookup
import net.minecraft.data.PackOutput
import net.minecraft.resources.ResourceLocation
import net.neoforged.neoforge.common.data.ExistingFileHelper
import top.theillusivec4.curios.api.CuriosDataProvider
import java.util.concurrent.CompletableFuture

class ModCurioProvider(
	output: PackOutput,
	fileHelper: ExistingFileHelper,
	registries: CompletableFuture<HolderLookup.Provider>
) : CuriosDataProvider(Critterworks.MOD_ID, output, fileHelper, registries) {

	override fun generate(registries: HolderLookup.Provider, fileHelper: ExistingFileHelper) {
		createSlot(GRAPPLING_OCTOPUS_SLOT)
			.size(1)
			.icon(ResourceLocation.fromNamespaceAndPath("curios", "slot/empty_back_slot"))

		createEntities("player")
			.addPlayer()
			.addSlots(GRAPPLING_OCTOPUS_SLOT)
	}

	companion object {
		const val GRAPPLING_OCTOPUS_SLOT = "grappling_octopus"
	}
}
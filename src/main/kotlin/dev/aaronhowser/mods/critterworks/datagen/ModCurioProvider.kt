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
		createSlot(HEAD_CRITTER)
			.size(1)
			.icon(curioRl("slot/empty_head_slot"))

		createSlot(BACK_CRITTER)
			.size(1)
			.icon(curioRl("slot/empty_back_slot"))

		createSlot(SHOULDER_CRITTER)
			.size(2)
			.icon(curioRl("slot/empty_head_slot"))

		createEntities("player")
			.addPlayer()
			.addSlots(HEAD_CRITTER, BACK_CRITTER, SHOULDER_CRITTER)
	}

	companion object {
		const val HEAD_CRITTER = "head_critter"
		const val BACK_CRITTER = "back_critter"
		const val SHOULDER_CRITTER = "shooter_critter"

		private fun curioRl(path: String) = ResourceLocation.fromNamespaceAndPath("curios", path)
	}
}
package dev.aaronhowser.mods.critterworks.client.item.parry_platypus

import dev.aaronhowser.mods.critterworks.Critterworks
import dev.aaronhowser.mods.critterworks.item.ParryPlatypusItem
import net.minecraft.resources.ResourceLocation
import software.bernie.geckolib.model.DefaultedGeoModel

class ParryPlatypusItemModel : DefaultedGeoModel<ParryPlatypusItem>(
	Critterworks.modResource("parry_platypus")
) {
	override fun getModelResource(animatable: ParryPlatypusItem): ResourceLocation =
		Critterworks.modResource("geo/item/parry_platypus.geo.json")

	override fun subtype(): String = "entity"
}
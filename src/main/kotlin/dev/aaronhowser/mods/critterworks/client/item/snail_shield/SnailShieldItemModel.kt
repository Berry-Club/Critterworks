package dev.aaronhowser.mods.critterworks.client.item.snail_shield

import dev.aaronhowser.mods.critterworks.Critterworks
import dev.aaronhowser.mods.critterworks.item.SnailShieldItem
import net.minecraft.resources.ResourceLocation
import software.bernie.geckolib.model.DefaultedGeoModel

class SnailShieldItemModel : DefaultedGeoModel<SnailShieldItem>(
	Critterworks.modResource("snail_shield")
) {
	override fun getModelResource(animatable: SnailShieldItem): ResourceLocation =
		Critterworks.modResource("geo/item/snail_shield.geo.json")

	override fun subtype(): String = "entity"
}
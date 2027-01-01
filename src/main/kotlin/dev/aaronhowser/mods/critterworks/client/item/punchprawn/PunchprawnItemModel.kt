package dev.aaronhowser.mods.critterworks.client.item.punchprawn

import dev.aaronhowser.mods.critterworks.Critterworks
import dev.aaronhowser.mods.critterworks.item.PunchprawnItem
import software.bernie.geckolib.model.DefaultedItemGeoModel

class PunchprawnItemModel : DefaultedItemGeoModel<PunchprawnItem>(
	Critterworks.modResource("punchprawn")
)
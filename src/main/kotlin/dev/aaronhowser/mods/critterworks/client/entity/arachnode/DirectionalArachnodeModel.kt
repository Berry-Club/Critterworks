package dev.aaronhowser.mods.critterworks.client.entity.arachnode

import dev.aaronhowser.mods.critterworks.Critterworks
import dev.aaronhowser.mods.critterworks.entity.DirectionalArachnodeEntity
import software.bernie.geckolib.model.DefaultedEntityGeoModel

class DirectionalArachnodeModel : DefaultedEntityGeoModel<DirectionalArachnodeEntity>(
	Critterworks.modResource("directional_arachnode")
)
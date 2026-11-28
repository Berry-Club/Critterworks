package dev.aaronhowser.mods.critterworks.client.entity.hopping_spider

import dev.aaronhowser.mods.critterworks.Critterworks
import dev.aaronhowser.mods.critterworks.entity.HoppingSpiderEntity
import software.bernie.geckolib.model.DefaultedEntityGeoModel

class HoppingSpiderModel : DefaultedEntityGeoModel<HoppingSpiderEntity>(
	Critterworks.modResource("hopping_spider"),
	"head"
)
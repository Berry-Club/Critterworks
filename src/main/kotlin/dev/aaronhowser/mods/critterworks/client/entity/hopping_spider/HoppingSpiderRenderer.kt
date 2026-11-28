package dev.aaronhowser.mods.critterworks.client.entity.hopping_spider

import dev.aaronhowser.mods.critterworks.entity.hopping_spider.HoppingSpiderEntity
import net.minecraft.client.renderer.entity.EntityRendererProvider
import software.bernie.geckolib.renderer.GeoEntityRenderer

class HoppingSpiderRenderer(
	context: EntityRendererProvider.Context
) : GeoEntityRenderer<HoppingSpiderEntity>(context, HoppingSpiderModel())
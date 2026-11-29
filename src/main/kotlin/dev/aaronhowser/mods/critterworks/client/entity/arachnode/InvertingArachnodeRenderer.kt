package dev.aaronhowser.mods.critterworks.client.entity.arachnode

import dev.aaronhowser.mods.critterworks.entity.InvertingArachnodeEntity
import net.minecraft.client.renderer.entity.EntityRendererProvider

class InvertingArachnodeRenderer(
	context: EntityRendererProvider.Context
) : ArachnodeRenderer<InvertingArachnodeEntity>(context, InvertingArachnodeModel())
package dev.aaronhowser.mods.critterworks.client.entity.arachnode

import dev.aaronhowser.mods.critterworks.entity.DirectionalArachnodeEntity
import net.minecraft.client.renderer.entity.EntityRendererProvider

class DirectionalArachnodeRenderer(
	context: EntityRendererProvider.Context
) : ArachnodeRenderer<DirectionalArachnodeEntity>(context, DirectionalArachnodeModel())
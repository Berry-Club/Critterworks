package dev.aaronhowser.mods.critterworks.client.entity.arachnode

import com.mojang.blaze3d.vertex.PoseStack
import dev.aaronhowser.mods.critterworks.entity.ArachnodeEntity
import net.minecraft.client.renderer.entity.EntityRendererProvider
import software.bernie.geckolib.cache.`object`.BakedGeoModel
import software.bernie.geckolib.model.GeoModel
import software.bernie.geckolib.renderer.GeoEntityRenderer

abstract class ArachnodeRenderer<T : ArachnodeEntity>(
	context: EntityRendererProvider.Context,
	model: GeoModel<T>
) : GeoEntityRenderer<T>(context, model) {

	override fun scaleModelForRender(
		widthScale: Float,
		heightScale: Float,
		poseStack: PoseStack,
		animatable: T,
		model: BakedGeoModel,
		isReRender: Boolean,
		partialTick: Float,
		packedLight: Int,
		packedOverlay: Int
	) {
		super.scaleModelForRender(
			widthScale * ArachnodeEntity.RENDER_SCALE,
			heightScale * ArachnodeEntity.RENDER_SCALE,
			poseStack,
			animatable,
			model,
			isReRender,
			partialTick,
			packedLight,
			packedOverlay
		)
	}
}
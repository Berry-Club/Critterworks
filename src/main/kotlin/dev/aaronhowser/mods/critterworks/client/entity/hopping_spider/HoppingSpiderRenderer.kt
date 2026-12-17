package dev.aaronhowser.mods.critterworks.client.entity.hopping_spider

import com.mojang.blaze3d.vertex.PoseStack
import dev.aaronhowser.mods.critterworks.entity.HoppingSpiderEntity
import net.minecraft.client.renderer.entity.EntityRendererProvider
import software.bernie.geckolib.cache.`object`.BakedGeoModel
import software.bernie.geckolib.renderer.GeoEntityRenderer

class HoppingSpiderRenderer(
	context: EntityRendererProvider.Context
) : GeoEntityRenderer<HoppingSpiderEntity>(context, HoppingSpiderModel()) {

	override fun scaleModelForRender(
		widthScale: Float,
		heightScale: Float,
		poseStack: PoseStack,
		animatable: HoppingSpiderEntity,
		model: BakedGeoModel,
		isReRender: Boolean,
		partialTick: Float,
		packedLight: Int,
		packedOverlay: Int
	) {
		super.scaleModelForRender(
			widthScale * HoppingSpiderEntity.RENDER_SCALE,
			heightScale * HoppingSpiderEntity.RENDER_SCALE,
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
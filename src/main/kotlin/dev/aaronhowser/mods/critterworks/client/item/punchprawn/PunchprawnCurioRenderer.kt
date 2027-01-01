package dev.aaronhowser.mods.critterworks.client.item.punchprawn

import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.math.Axis
import dev.aaronhowser.mods.aaron.misc.AaronDsls.withPose
import net.minecraft.client.Minecraft
import net.minecraft.client.model.EntityModel
import net.minecraft.client.model.HumanoidModel
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.entity.RenderLayerParent
import net.minecraft.client.renderer.texture.OverlayTexture
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.item.ItemDisplayContext
import net.minecraft.world.item.ItemStack
import top.theillusivec4.curios.api.SlotContext
import top.theillusivec4.curios.api.client.ICurioRenderer

class PunchprawnCurioRenderer : ICurioRenderer {

	override fun <T : LivingEntity, M : EntityModel<T>> render(
		stack: ItemStack,
		slotContext: SlotContext,
		poseStack: PoseStack,
		renderLayerParent: RenderLayerParent<T, M>,
		bufferSource: MultiBufferSource,
		packedLight: Int,
		limbSwing: Float,
		limbSwingAmount: Float,
		partialTick: Float,
		ageInTicks: Float,
		netHeadYaw: Float,
		headPitch: Float
	) {
		val wearer = slotContext.entity
		if (wearer.isInvisible) return
		val model = renderLayerParent.model as? HumanoidModel<*> ?: return

		poseStack.withPose {
			model.head.translateAndRotate(poseStack)
			poseStack.translate(0.0, -0.45, 0.0)
			poseStack.mulPose(Axis.ZP.rotationDegrees(180f))
			Minecraft.getInstance().itemRenderer.renderStatic(
				stack,
				ItemDisplayContext.NONE,
				packedLight,
				OverlayTexture.NO_OVERLAY,
				poseStack,
				bufferSource,
				wearer.level(),
				wearer.id
			)
		}
	}

}
package dev.aaronhowser.mods.critterworks.client.tentacle_tether

import com.mojang.blaze3d.vertex.PoseStack
import dev.aaronhowser.mods.critterworks.Critterworks
import dev.aaronhowser.mods.critterworks.registry.ModAttachmentTypes
import net.minecraft.client.Minecraft
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.RenderType
import net.minecraft.world.entity.player.Player
import net.minecraft.world.phys.Vec3
import net.neoforged.api.distmarker.Dist
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.neoforge.client.event.RenderLevelStageEvent

@EventBusSubscriber(
	modid = Critterworks.MOD_ID,
	value = [Dist.CLIENT]
)
object TentacleTetherRenderer {

	@SubscribeEvent
	fun renderTethers(event: RenderLevelStageEvent) {
		if (event.stage != RenderLevelStageEvent.Stage.AFTER_ENTITIES) return

		val minecraft = Minecraft.getInstance()
		val level = minecraft.level ?: return
		val cameraPosition = event.camera.position
		val partialTick = event.partialTick.getGameTimeDeltaPartialTick(true)
		val bufferSource = minecraft.renderBuffers().bufferSource()
		val renderType = RenderType.lines()
		val pose = event.poseStack.last()

		for (player in level.players()) {
			renderPlayerTethers(player, partialTick, cameraPosition, bufferSource, renderType, pose)
		}

		bufferSource.endBatch(renderType)
	}

	private fun renderPlayerTethers(
		player: Player,
		partialTick: Float,
		cameraPosition: Vec3,
		bufferSource: MultiBufferSource.BufferSource,
		renderType: RenderType,
		pose: PoseStack.Pose
	) {
		val tetherPositions = player.getData(ModAttachmentTypes.TETHER_TENTACLES).points
		if (tetherPositions.isEmpty()) return

		val midpoint = player.getPosition(partialTick)
			.add(0.0, player.bbHeight / 2.0, 0.0)
		val start = midpoint.subtract(cameraPosition)

		for (tetherPosition in tetherPositions) {
			val direction = tetherPosition.subtract(midpoint)
				.normalize()
			if (direction.lengthSqr() == 0.0) continue

			val end = tetherPosition.subtract(cameraPosition)
			val normalX = direction.x.toFloat()
			val normalY = direction.y.toFloat()
			val normalZ = direction.z.toFloat()
			val buffer = bufferSource.getBuffer(renderType)

			buffer.addVertex(pose, start.x.toFloat(), start.y.toFloat(), start.z.toFloat())
				.setColor(0xFFFFFFFF.toInt())
				.setNormal(pose, normalX, normalY, normalZ)

			buffer.addVertex(pose, end.x.toFloat(), end.y.toFloat(), end.z.toFloat())
				.setColor(0xFFFFFFFF.toInt())
				.setNormal(pose, normalX, normalY, normalZ)
		}
	}

}
package dev.aaronhowser.mods.critterworks.client.tentacle_tether

import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.blaze3d.vertex.VertexConsumer
import dev.aaronhowser.mods.critterworks.Critterworks
import dev.aaronhowser.mods.critterworks.config.ClientConfig
import dev.aaronhowser.mods.critterworks.registry.ModAttachmentTypes
import net.minecraft.client.Minecraft
import net.minecraft.client.renderer.RenderType
import net.minecraft.util.Mth
import net.minecraft.world.entity.player.Player
import net.minecraft.world.phys.Vec3
import net.neoforged.api.distmarker.Dist
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.neoforge.client.event.RenderLevelStageEvent
import java.awt.Color
import kotlin.random.Random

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
		val renderHullOutline = ClientConfig.CONFIG.renderTentacleTetherHullOutline.get()

		for (player in level.players()) {
			renderPlayerTethers(
				player,
				partialTick,
				cameraPosition,
				bufferSource.getBuffer(renderType),
				pose,
				renderHullOutline
			)
		}

		bufferSource.endBatch(renderType)

		if (ClientConfig.CONFIG.renderTentacleTetherPlanes.get()) {
			val planeRenderType = RenderType.debugQuads()
			val planeBuffer = bufferSource.getBuffer(planeRenderType)

			for (player in level.players()) {
				renderPlayerPlanes(player, cameraPosition, planeBuffer, pose)
			}

			bufferSource.endBatch(planeRenderType)
		}
	}

	private fun renderPlayerPlanes(
		player: Player,
		cameraPosition: Vec3,
		buffer: VertexConsumer,
		pose: PoseStack.Pose
	) {
		val points = player.getData(ModAttachmentTypes.TETHER_TENTACLES).points
		val playerHash = player.uuid.hashCode()
		val minimumAreaSquared = Mth.EPSILON.toDouble() * Mth.EPSILON

		for (firstIndex in 0 until points.size - 2) {
			val first = points[firstIndex]
			val firstVertex = cameraPosition.vectorTo(first)
			val firstHash = first.hashCode()

			for (secondIndex in firstIndex + 1 until points.size - 1) {
				val second = points[secondIndex]
				val firstEdge = first.vectorTo(second)
				val secondVertex = cameraPosition.vectorTo(second)
				val secondHash = second.hashCode()

				for (thirdIndex in secondIndex + 1 until points.size) {
					val third = points[thirdIndex]

					val crossProduct = firstEdge.cross(first.vectorTo(third))
					if (crossProduct.lengthSqr() <= minimumAreaSquared) continue

					val color = getPlaneColor(playerHash, firstHash, secondHash, third.hashCode())
					val thirdVertex = cameraPosition.vectorTo(third)
					renderPlaneTriangle(buffer, pose, firstVertex, secondVertex, thirdVertex, color)
				}
			}
		}
	}

	private fun getPlaneColor(
		playerHash: Int,
		firstHash: Int,
		secondHash: Int,
		thirdHash: Int
	): Int {
		val smallestHash = minOf(firstHash, secondHash, thirdHash)
		val largestHash = maxOf(firstHash, secondHash, thirdHash)
		val middleHash = firstHash + secondHash + thirdHash - smallestHash - largestHash
		val triangleHash = 31 * (31 * smallestHash + middleHash) + largestHash

		val random = Random(31 * playerHash + triangleHash)
		val color = Color.HSBtoRGB(random.nextFloat(), 0.75f, 1.0f)
		return (color and 0xFFFFFF) or 0x33000000
	}

	private fun renderPlaneTriangle(
		buffer: VertexConsumer,
		pose: PoseStack.Pose,
		firstVertex: Vec3,
		secondVertex: Vec3,
		thirdVertex: Vec3,
		color: Int
	) {
		addPlaneVertex(buffer, pose, firstVertex, color)
		addPlaneVertex(buffer, pose, secondVertex, color)
		addPlaneVertex(buffer, pose, thirdVertex, color)
		addPlaneVertex(buffer, pose, thirdVertex, color)
	}

	private fun addPlaneVertex(buffer: VertexConsumer, pose: PoseStack.Pose, position: Vec3, color: Int) {
		buffer.addVertex(pose, position.x.toFloat(), position.y.toFloat(), position.z.toFloat())
			.setColor(color)
	}

	private fun renderPlayerTethers(
		player: Player,
		partialTick: Float,
		cameraPosition: Vec3,
		buffer: VertexConsumer,
		pose: PoseStack.Pose,
		renderHullOutline: Boolean
	) {
		val tethers = player.getData(ModAttachmentTypes.TETHER_TENTACLES)
		val points = tethers.points
		if (points.isEmpty()) return

		val midpoint = player.getPosition(partialTick)
			.add(0.0, player.bbHeight / 2.0, 0.0)

		for (firstIndex in points.indices) {
			val first = points[firstIndex]
			renderLine(buffer, pose, cameraPosition, midpoint, first, 0xFFFFFFFF.toInt())
			if (!renderHullOutline) continue

			for (secondIndex in firstIndex + 1 until points.size) {
				val second = points[secondIndex]
				if (!tethers.isHullEdge(first, second)) continue

				renderLine(buffer, pose, cameraPosition, first, second, 0xFF00FFFF.toInt())
			}
		}
	}

	private fun renderLine(
		buffer: VertexConsumer,
		pose: PoseStack.Pose,
		cameraPosition: Vec3,
		first: Vec3,
		second: Vec3,
		color: Int
	) {
		val direction = first.vectorTo(second)
			.normalize()
		if (direction == Vec3.ZERO) return

		val start = first.subtract(cameraPosition)
		val end = second.subtract(cameraPosition)
		val normalX = direction.x.toFloat()
		val normalY = direction.y.toFloat()
		val normalZ = direction.z.toFloat()

		buffer.addVertex(pose, start.x.toFloat(), start.y.toFloat(), start.z.toFloat())
			.setColor(color)
			.setNormal(pose, normalX, normalY, normalZ)

		buffer.addVertex(pose, end.x.toFloat(), end.y.toFloat(), end.z.toFloat())
			.setColor(color)
			.setNormal(pose, normalX, normalY, normalZ)
	}

}
package dev.aaronhowser.mods.critterworks.client.tentacle_tether

import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.blaze3d.vertex.VertexConsumer
import dev.aaronhowser.mods.critterworks.Critterworks
import dev.aaronhowser.mods.critterworks.config.ClientConfig
import dev.aaronhowser.mods.critterworks.handler.tentacle_tether.HullPlane
import dev.aaronhowser.mods.critterworks.registry.ModAttachmentTypes
import net.minecraft.client.Minecraft
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.RenderType
import net.minecraft.util.Mth
import net.minecraft.world.entity.player.Player
import net.minecraft.world.phys.Vec3
import net.neoforged.api.distmarker.Dist
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.neoforge.client.event.RenderLevelStageEvent
import java.awt.Color
import kotlin.math.abs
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
		val players = level.players()
		val bufferSource = minecraft.renderBuffers()
			.bufferSource()

		renderTetherLines(event, players, bufferSource)

		if (ClientConfig.CONFIG.renderTentacleTetherPlanes.get()) {
			renderHullPlanes(event, players, bufferSource)
		}
	}

	private fun renderTetherLines(
		event: RenderLevelStageEvent,
		players: List<Player>,
		bufferSource: MultiBufferSource.BufferSource
	) {
		val renderType = RenderType.lines()
		val buffer = bufferSource.getBuffer(renderType)
		val cameraPosition = event.camera.position
		val pose = event.poseStack.last()
		val partialTick = event.partialTick.getGameTimeDeltaPartialTick(true)
		val renderHullOutline = ClientConfig.CONFIG.renderTentacleTetherHullOutline.get()

		for (player in players) {
			renderPlayerTethers(player, partialTick, cameraPosition, buffer, pose, renderHullOutline)
		}

		bufferSource.endBatch(renderType)
	}

	private fun renderHullPlanes(
		event: RenderLevelStageEvent,
		players: List<Player>,
		bufferSource: MultiBufferSource.BufferSource
	) {
		val renderType = RenderType.debugQuads()
		val buffer = bufferSource.getBuffer(renderType)
		val cameraPosition = event.camera.position
		val pose = event.poseStack.last()

		for (player in players) {
			renderPlayerPlanes(player, cameraPosition, buffer, pose)
		}

		bufferSource.endBatch(renderType)
	}

	private fun renderPlayerPlanes(
		player: Player,
		cameraPosition: Vec3,
		buffer: VertexConsumer,
		pose: PoseStack.Pose
	) {
		val tethers = player.getData(ModAttachmentTypes.TETHER_TENTACLES)
		val playerHash = player.uuid.hashCode()

		for (plane in tethers.hullPlanes) {
			val color = getPlaneColor(playerHash, plane.hashCode())
			renderHullPlane(plane, tethers.hullEdges, cameraPosition, buffer, pose, color)
		}
	}

	private fun renderHullPlane(
		plane: HullPlane,
		edges: List<Pair<Vec3, Vec3>>,
		cameraPosition: Vec3,
		buffer: VertexConsumer,
		pose: PoseStack.Pose,
		color: Int
	) {
		val origin = cameraPosition.vectorTo(plane.origin)

		for ((start, end) in edges) {
			if (!isEdgeOnPlane(plane, start, end)) continue

			val winding = getTriangleWinding(plane, start, end)
			if (abs(winding) <= Mth.EPSILON) continue

			val first = cameraPosition.vectorTo(start)
			val second = cameraPosition.vectorTo(end)
			if (winding > 0) {
				renderPlaneTriangle(buffer, pose, origin, first, second, color)
			} else {
				renderPlaneTriangle(buffer, pose, origin, second, first, color)
			}
		}
	}

	private fun isEdgeOnPlane(plane: HullPlane, start: Vec3, end: Vec3): Boolean {
		return abs(plane.distance(start)) <= Mth.EPSILON &&
				abs(plane.distance(end)) <= Mth.EPSILON
	}

	private fun getTriangleWinding(plane: HullPlane, start: Vec3, end: Vec3): Double {
		val normal = plane.origin.vectorTo(start)
			.cross(plane.origin.vectorTo(end))

		return normal.dot(plane.normal)
	}

	private fun getPlaneColor(playerHash: Int, planeHash: Int): Int {
		val random = Random(31 * playerHash + planeHash)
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

		for (point in points) {
			renderLine(buffer, pose, cameraPosition, midpoint, point, 0xFFFFFFFF.toInt())
		}

		if (!renderHullOutline) return

		for ((start, end) in tethers.hullEdges) {
			renderLine(buffer, pose, cameraPosition, start, end, 0xFF00FFFF.toInt())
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

		addLineVertex(buffer, pose, first.subtract(cameraPosition), direction, color)
		addLineVertex(buffer, pose, second.subtract(cameraPosition), direction, color)
	}

	private fun addLineVertex(
		buffer: VertexConsumer,
		pose: PoseStack.Pose,
		position: Vec3,
		direction: Vec3,
		color: Int
	) {
		buffer.addVertex(pose, position.x.toFloat(), position.y.toFloat(), position.z.toFloat())
			.setColor(color)
			.setNormal(pose, direction.x.toFloat(), direction.y.toFloat(), direction.z.toFloat())
	}

}
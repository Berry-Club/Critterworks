package dev.aaronhowser.mods.critterworks.client.tentacle_tether

import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.blaze3d.vertex.VertexConsumer
import com.mojang.math.Axis
import dev.aaronhowser.mods.aaron.misc.AaronDsls.withPose
import dev.aaronhowser.mods.critterworks.Critterworks
import dev.aaronhowser.mods.critterworks.handler.tentacle_tether.TentacleTethers.Companion.tetherTentacles
import dev.aaronhowser.mods.critterworks.registry.ModAttachmentTypes
import net.minecraft.client.Minecraft
import net.minecraft.client.renderer.LevelRenderer
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.RenderType
import net.minecraft.client.renderer.texture.OverlayTexture
import net.minecraft.core.BlockPos
import net.minecraft.resources.ResourceLocation
import net.minecraft.util.Mth
import net.minecraft.world.entity.player.Player
import net.minecraft.world.phys.Vec3
import net.neoforged.api.distmarker.Dist
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.neoforge.client.event.RenderLevelStageEvent
import software.bernie.geckolib.cache.GeckoLibCache
import software.bernie.geckolib.cache.`object`.GeoCube
import kotlin.math.atan2
import kotlin.math.roundToInt

@EventBusSubscriber(
	modid = Critterworks.MOD_ID,
	value = [Dist.CLIENT]
)
object TentacleTetherRenderer {

	private val segmentModel: ResourceLocation =
		Critterworks.modResource("geo/entity/tentacle_tether_segment.geo.json")
	private val segmentTexture: ResourceLocation =
		Critterworks.modResource("textures/entity/tentacle_tether_segment.png")

	private const val SEGMENT_LENGTH = 8.0 / 16.0
	private const val START_SCALE = 0.75
	private const val TIP_SCALE = 0.5

	@SubscribeEvent
	fun renderTethers(event: RenderLevelStageEvent) {
		if (event.stage != RenderLevelStageEvent.Stage.AFTER_ENTITIES) return

		val minecraft = Minecraft.getInstance()
		val level = minecraft.level ?: return
		val players = level.players()
		val bufferSource = minecraft.renderBuffers()
			.bufferSource()

		renderSegments(event, players, bufferSource)
		TentacleTetherDebugRenderer.render(event, players, bufferSource)
	}

	private fun renderSegments(
		event: RenderLevelStageEvent,
		players: List<Player>,
		bufferSource: MultiBufferSource.BufferSource
	) {
		val model = GeckoLibCache.getBakedModels()[segmentModel] ?: return
		val cube = model.topLevelBones()
			.first().cubes
			.first()

		val camera = event.camera
		val firstPersonPlayer = if (camera.isDetached) null else camera.entity as? Player
		val opaqueType = RenderType.entityCutout(segmentTexture)
		val opaqueBuffer = bufferSource.getBuffer(opaqueType)

		for (player in players) {
			if (player === firstPersonPlayer) continue
			renderPlayerTethers(event, player, opaqueBuffer, cube, firstPerson = false)
		}

		bufferSource.endBatch(opaqueType)

		if (firstPersonPlayer == null) return

		val translucentType = RenderType.entityTranslucentCull(segmentTexture)
		val translucentBuffer = bufferSource.getBuffer(translucentType)
		renderPlayerTethers(event, firstPersonPlayer, translucentBuffer, cube, firstPerson = true)
		bufferSource.endBatch(translucentType)
	}

	private fun renderPlayerTethers(
		event: RenderLevelStageEvent,
		player: Player,
		buffer: VertexConsumer,
		cube: GeoCube,
		firstPerson: Boolean
	) {
		val cameraPosition = event.camera.position
		val poseStack = event.poseStack
		val partialTick = event.partialTick.getGameTimeDeltaPartialTick(true)

		val points = player.tetherTentacles?.points
		if (points.isNullOrEmpty()) return

		val bodyYaw = Mth.rotLerp(partialTick, player.yBodyRotO, player.yBodyRot)
		val forward = Vec3.directionFromRotation(0f, bodyYaw)
		val waistHeight = player.bbHeight * 5.0 / 12.0
		val backOffset = if (player.isCrouching) 7.0 / 16.0 else 2.0 / 16.0

		val start = player.getPosition(partialTick)
			.add(0.0, waistHeight, 0.0)
			.subtract(forward.scale(backOffset * player.scale))

		poseStack.withPose {
			val relativePosition = start.subtract(cameraPosition)
			poseStack.translate(relativePosition.x, relativePosition.y, relativePosition.z)

			for (point in points) {
				renderTether(player, start, point, poseStack, buffer, cube, firstPerson)
			}
		}
	}

	private fun renderTether(
		player: Player,
		start: Vec3,
		end: Vec3,
		poseStack: PoseStack,
		buffer: VertexConsumer,
		cube: GeoCube,
		firstPerson: Boolean
	) {
		val offset = start.vectorTo(end)
		val distance = offset.length()
		if (distance <= Mth.EPSILON) return

		val averageLength = SEGMENT_LENGTH * (START_SCALE + TIP_SCALE) / 2.0
		val segmentCount = (distance / averageLength).roundToInt()
			.coerceAtLeast(1)
		val lengthAdjustment = distance / (segmentCount * averageLength)

		poseStack.withPose {
			poseStack.mulPose(
				Axis.YP.rotation(
					atan2(-offset.x, -offset.z).toFloat()
				)
			)

			poseStack.mulPose(
				Axis.XP.rotation(
					-atan2(offset.horizontalDistance(), offset.y).toFloat()
				)
			)

			var travelled = 0.0
			for (index in 0 until segmentCount) {
				val progress = (index + 0.5) / segmentCount

				val scale = Mth.lerp(progress, START_SCALE, TIP_SCALE)
				val lengthScale = scale * lengthAdjustment
				val length = SEGMENT_LENGTH * lengthScale

				val center = start.lerp(end, (travelled + length / 2.0) / distance)
				val segmentStart = travelled
				travelled += length

				val alpha = if (firstPerson && segmentCount > 1) {
					(255.0 * index / (segmentCount - 1)).roundToInt()
				} else {
					255
				}

				if (alpha == 0) continue

				val light = LevelRenderer.getLightColor(player.level(), BlockPos.containing(center))

				poseStack.withPose {
					poseStack.translate(0.0, segmentStart, 0.0)
					poseStack.scale(scale.toFloat(), lengthScale.toFloat(), scale.toFloat())
					renderSegment(cube, poseStack.last(), buffer, light, alpha)
				}
			}
		}
	}

	private fun renderSegment(cube: GeoCube, pose: PoseStack.Pose, buffer: VertexConsumer, light: Int, alpha: Int) {
		for (quad in cube.quads()) {
			if (quad == null) continue

			val normal = quad.normal()
			for (vertex in quad.vertices()) {
				val position = vertex.position()

				buffer.addVertex(pose, position.x, position.y, position.z)
					.setColor(255, 255, 255, alpha)
					.setUv(vertex.texU(), vertex.texV())
					.setOverlay(OverlayTexture.NO_OVERLAY)
					.setLight(light)
					.setNormal(pose, normal.x, normal.y, normal.z)
			}
		}
	}

}
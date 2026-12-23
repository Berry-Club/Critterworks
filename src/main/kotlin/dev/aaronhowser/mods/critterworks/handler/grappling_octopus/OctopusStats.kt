package dev.aaronhowser.mods.critterworks.handler.grappling_octopus

import com.mojang.serialization.Codec
import com.mojang.serialization.codecs.RecordCodecBuilder
import io.netty.buffer.ByteBuf
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.network.codec.StreamCodec

//TODO: Color
data class OctopusStats(
	val maxArms: Int,
	val maxArmLength: Double,
	val flightSpeedMod: Double,
	val maxStamina: Double,
	val staminaDrain: Double
) {

	companion object {
		val DEFAULT = OctopusStats(
			maxArms = 8,
			maxArmLength = 16.0,
			flightSpeedMod = 1.0,
			maxStamina = 100.0,
			staminaDrain = 1.0
		)

		val CODEC: Codec<OctopusStats> =
			RecordCodecBuilder.create { instance ->
				instance.group(
					Codec.INT
						.fieldOf("count")
						.forGetter(OctopusStats::maxArms),
					Codec.DOUBLE
						.fieldOf("length")
						.forGetter(OctopusStats::maxArmLength),
					Codec.DOUBLE
						.fieldOf("speed")
						.forGetter(OctopusStats::flightSpeedMod),
					Codec.DOUBLE
						.fieldOf("stamina")
						.forGetter(OctopusStats::maxStamina),
					Codec.DOUBLE
						.fieldOf("stamina_drain")
						.forGetter(OctopusStats::staminaDrain),
				).apply(instance, ::OctopusStats)
			}

		val STREAM_CODEC: StreamCodec<ByteBuf, OctopusStats> =
			StreamCodec.composite(
				ByteBufCodecs.VAR_INT, OctopusStats::maxArms,
				ByteBufCodecs.DOUBLE, OctopusStats::maxArmLength,
				ByteBufCodecs.DOUBLE, OctopusStats::flightSpeedMod,
				ByteBufCodecs.DOUBLE, OctopusStats::maxStamina,
				ByteBufCodecs.DOUBLE, OctopusStats::staminaDrain,
				::OctopusStats
			)
	}

}
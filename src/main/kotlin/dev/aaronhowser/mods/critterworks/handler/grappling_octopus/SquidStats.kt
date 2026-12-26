package dev.aaronhowser.mods.critterworks.handler.grappling_octopus

import com.mojang.serialization.Codec
import com.mojang.serialization.codecs.RecordCodecBuilder
import io.netty.buffer.ByteBuf
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.network.codec.StreamCodec

//TODO: Color
data class SquidStats(
	val maxArms: Int,
	val maxArmLength: Double,
	val flightSpeedMod: Double,
	val maxStamina: Double,
	val staminaDrain: Double
) {

	companion object {
		val DEFAULT = SquidStats(
			maxArms = 8,
			maxArmLength = 16.0,
			flightSpeedMod = -0.6,
			maxStamina = 600.0,
			staminaDrain = 1.0
		)

		val CODEC: Codec<SquidStats> =
			RecordCodecBuilder.create { instance ->
				instance.group(
					Codec.INT
						.fieldOf("count")
						.forGetter(SquidStats::maxArms),
					Codec.DOUBLE
						.fieldOf("length")
						.forGetter(SquidStats::maxArmLength),
					Codec.DOUBLE
						.fieldOf("speed")
						.forGetter(SquidStats::flightSpeedMod),
					Codec.DOUBLE
						.fieldOf("stamina")
						.forGetter(SquidStats::maxStamina),
					Codec.DOUBLE
						.fieldOf("stamina_drain")
						.forGetter(SquidStats::staminaDrain),
				).apply(instance, ::SquidStats)
			}

		val STREAM_CODEC: StreamCodec<ByteBuf, SquidStats> =
			StreamCodec.composite(
				ByteBufCodecs.VAR_INT, SquidStats::maxArms,
				ByteBufCodecs.DOUBLE, SquidStats::maxArmLength,
				ByteBufCodecs.DOUBLE, SquidStats::flightSpeedMod,
				ByteBufCodecs.DOUBLE, SquidStats::maxStamina,
				ByteBufCodecs.DOUBLE, SquidStats::staminaDrain,
				::SquidStats
			)
	}

}
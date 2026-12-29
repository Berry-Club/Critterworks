package dev.aaronhowser.mods.critterworks.item.component

import com.mojang.serialization.Codec
import com.mojang.serialization.codecs.RecordCodecBuilder
import io.netty.buffer.ByteBuf
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.network.codec.StreamCodec

data class MagpieStatsComponent(
	val slots: Int,
	val flightSpeed: Double,
	val searchRadius: Double,
	val ghostsThroughBlocks: Boolean,
	val teleportsItems: Boolean
) {

	companion object {
		val DEFAULT = MagpieStatsComponent(
			slots = 2,
			flightSpeed = 0.6,
			searchRadius = 10.0,
			ghostsThroughBlocks = false,
			teleportsItems = false
		)

		val CODEC: Codec<MagpieStatsComponent> =
			RecordCodecBuilder.create { instance ->
				instance.group(
					Codec.INT
						.optionalFieldOf("slots", 0)
						.forGetter(MagpieStatsComponent::slots),
					Codec.DOUBLE
						.fieldOf("flight_speed")
						.forGetter(MagpieStatsComponent::flightSpeed),
					Codec.DOUBLE
						.fieldOf("radius")
						.forGetter(MagpieStatsComponent::searchRadius),
					Codec.BOOL
						.optionalFieldOf("noclip", false)
						.forGetter(MagpieStatsComponent::ghostsThroughBlocks),
					Codec.BOOL
						.optionalFieldOf("teleports", false)
						.forGetter(MagpieStatsComponent::teleportsItems),
				).apply(instance, ::MagpieStatsComponent)
			}

		val STREAM_CODEC: StreamCodec<ByteBuf, MagpieStatsComponent> =
			StreamCodec.composite(
				ByteBufCodecs.VAR_INT, MagpieStatsComponent::slots,
				ByteBufCodecs.DOUBLE, MagpieStatsComponent::flightSpeed,
				ByteBufCodecs.DOUBLE, MagpieStatsComponent::searchRadius,
				ByteBufCodecs.BOOL, MagpieStatsComponent::ghostsThroughBlocks,
				ByteBufCodecs.BOOL, MagpieStatsComponent::teleportsItems,
				::MagpieStatsComponent
			)
	}

}
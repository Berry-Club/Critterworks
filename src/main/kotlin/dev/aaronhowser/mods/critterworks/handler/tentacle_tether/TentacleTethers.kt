package dev.aaronhowser.mods.critterworks.handler.tentacle_tether

import com.mojang.serialization.Codec
import dev.aaronhowser.mods.aaron.serialization.AaronExtraStreamCodecs
import io.netty.buffer.ByteBuf
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.network.codec.StreamCodec
import net.minecraft.world.phys.Vec3

class TentacleTethers(
	val points: List<Vec3>
) {

	companion object {
		val CODEC: Codec<TentacleTethers> =
			Vec3.CODEC
				.listOf()
				.xmap(::TentacleTethers, TentacleTethers::points)

		val STREAM_CODEC: StreamCodec<ByteBuf, TentacleTethers> =
			AaronExtraStreamCodecs.VEC3
				.apply(ByteBufCodecs.list())
				.map(::TentacleTethers, TentacleTethers::points)
	}

}
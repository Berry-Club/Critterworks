package dev.aaronhowser.mods.critterworks.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.aaronhowser.mods.critterworks.entity.FilterfeederEntity;
import dev.aaronhowser.mods.critterworks.handler.grappling_octopus.TentacleTethers;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LocalPlayer.class)
public abstract class LocalPlayerMixin {

	@ModifyExpressionValue(
		method = "aiStep",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/world/entity/player/Abilities;getFlyingSpeed()F"
		)
	)
	private float critterworks$tetherFlightSpeed(float speed) {
		return TentacleTethers.getTetherFlightSpeed((LocalPlayer) (Object) this, speed);
	}

	@Inject(
		method = "getWaterVision",
		at = @At("RETURN"),
		cancellable = true
	)
	private void critterworks$filterfeederFog(CallbackInfoReturnable<Float> cir) {
		var player = (LocalPlayer) (Object) this;
		var minimumWaterVision = FilterfeederEntity.getMinWaterFog(player.level(), player.position());

		if (minimumWaterVision > cir.getReturnValue()) {
			cir.setReturnValue(minimumWaterVision);
		}
	}

}
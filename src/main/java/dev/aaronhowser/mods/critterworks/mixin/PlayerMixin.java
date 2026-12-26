package dev.aaronhowser.mods.critterworks.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.aaronhowser.mods.critterworks.handler.grappling_octopus.TentacleTethers;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Player.class)
public abstract class PlayerMixin {

	@ModifyExpressionValue(
		method = "getFlyingSpeed",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/world/entity/player/Abilities;getFlyingSpeed()F"
		)
	)
	private float critterworks$tetherFlightSpeed(float speed) {
		return TentacleTethers.getTetherFlightSpeed((Player) (Object) this, speed);
	}

}
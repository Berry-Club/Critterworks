package dev.aaronhowser.mods.critterworks.control

import com.mojang.blaze3d.platform.InputConstants
import dev.aaronhowser.mods.critterworks.datagen.language.ModControlLang
import net.minecraft.client.KeyMapping
import net.neoforged.neoforge.client.settings.KeyConflictContext
import org.lwjgl.glfw.GLFW

object ModKeyMappings {

	val TENTACLE_TETHER = KeyMapping(
		ModControlLang.TENTACLE_TETHER,
		KeyConflictContext.IN_GAME,
		InputConstants.Type.KEYSYM,
		GLFW.GLFW_KEY_UNKNOWN,
		ModControlLang.CATEGORY
	)

}
package dev.aaronhowser.mods.critterworks.entity

import net.minecraft.world.entity.EntityType
import net.minecraft.world.level.Level

//TODO: Behavior
class InvertingArachnodeEntity(
	entityType: EntityType<out InvertingArachnodeEntity>,
	level: Level
) : ArachnodeEntity(entityType, level)
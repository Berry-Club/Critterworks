package dev.aaronhowser.mods.critterworks.datagen.language

import dev.aaronhowser.mods.critterworks.registry.ModEntityTypes

object ModEntityLang {

	const val ITEM_FILTERFEEDER = "entity.critterworks.filterfeeder.item"
	const val FLUID_FILTERFEEDER = "entity.critterworks.filterfeeder.fluid"
	const val EVIL_SNAIL = "entity.critterworks.evilsnail"
	const val EVIL_SNAIL_DEATH = "death.attack.evilSnail"
	const val PARRY_PLATYPUS_DEATH = "death.attack.parryPlatypus"

	fun add(provider: ModLanguageProvider) {
		provider.apply {
			addEntityType(ModEntityTypes.DIRECTIONAL_ARACHNODE, "Directional Arachnode")
			addEntityType(ModEntityTypes.SCOOCHWORM, "Scoochworm")
			addEntityType(ModEntityTypes.SCOOCHWORM_PART, "Scoochworm Segment")
			addEntityType(ModEntityTypes.FILTERFEEDER, "Filterfeeder")
			addEntityType(ModEntityTypes.HOPPING_SPIDER, "Hopping Spider")
			addEntityType(ModEntityTypes.INVERTING_ARACHNODE, "Inverting Arachnode")
			addEntityType(ModEntityTypes.PUNCHPRAWN, "Punchprawn")
			addEntityType(ModEntityTypes.PARRY_PLATYPUS, "Parry Platypus")
			addEntityType(ModEntityTypes.SPROUTSNAIL, "Sproutsnail")
			addEntityType(ModEntityTypes.FAKE_ITEM_MAGPIE, "\"Item Magpie\"")

			add(ITEM_FILTERFEEDER, "Item Filterfeeder")
			add(FLUID_FILTERFEEDER, "Fluid Filterfeeder")
			add(EVIL_SNAIL, "The Snail That Kills %s")
			add(EVIL_SNAIL_DEATH, $$"%1$s was killed by the Snail That Kills %1$s")
			add(PARRY_PLATYPUS_DEATH, $$"%1$s had their attack reflected by %2$s")
		}
	}
}
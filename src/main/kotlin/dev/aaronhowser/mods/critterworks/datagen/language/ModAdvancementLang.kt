package dev.aaronhowser.mods.critterworks.datagen.language

object ModAdvancementLang {

	const val ROOT_TITLE = "advancements.critterworks.root.title"
	const val ROOT_DESC = "advancements.critterworks.root.desc"

	const val BREAK_APPLE_SLICE_TITLE = "advancements.critterworks.break_apple_slice.title"
	const val BREAK_APPLE_SLICE_DESC = "advancements.critterworks.break_apple_slice.desc"
	const val INTERACT_WITH_SCOOCHWORM_TITLE = "advancements.critterworks.interact_with_scoochworm.title"
	const val INTERACT_WITH_SCOOCHWORM_DESC = "advancements.critterworks.interact_with_scoochworm.desc"
	const val ATTACH_TO_SCOOCHWORM_TITLE = "advancements.critterworks.attach_to_scoochworm.title"
	const val ATTACH_TO_SCOOCHWORM_DESC = "advancements.critterworks.attach_to_scoochworm.desc"
	const val SPLIT_SCOOCHWORM_TITLE = "advancements.critterworks.split_scoochworm.title"
	const val SPLIT_SCOOCHWORM_DESC = "advancements.critterworks.split_scoochworm.desc"
	const val WITNESS_HEAD_ON_COLLISION_TITLE = "advancements.critterworks.witness_head_on_collision.title"
	const val WITNESS_HEAD_ON_COLLISION_DESC = "advancements.critterworks.witness_head_on_collision.desc"
	const val DYE_SCOOCHWORM_TITLE = "advancements.critterworks.dye_scoochworm.title"
	const val DYE_SCOOCHWORM_DESC = "advancements.critterworks.dye_scoochworm.desc"
	const val EAT_DYEBERRY_TITLE = "advancements.critterworks.eat_dyeberry.title"
	const val EAT_DYEBERRY_DESC = "advancements.critterworks.eat_dyeberry.desc"
	const val EAT_AARONBERRY_TITLE = "advancements.critterworks.eat_aaronberry.title"
	const val EAT_AARONBERRY_DESC = "advancements.critterworks.eat_aaronberry.desc"

	const val FIND_SPIDER_TITLE = "advancements.critterworks.find_spider.title"
	const val FIND_SPIDER_DESC = "advancement.critterworks.find_spider.desc"
	const val WEB_MAKING_TITLE = "advancements.critterworks.web_making.title"
	const val WEB_MAKING_DESC = "advancements.critterworks.web_making.desc"
	const val WEB_PORT_TITLE = "advancements.critterworks.web_port.title"
	const val WEB_PORT_DESC = "advancements.critterworks.web_port.desc"

	const val SPARKBUG_BUSH_TITLE = "advancements.critterworks.sparkbug_bush.title"
	const val SPARKBUG_BUSH_DESC = "advancements.critterworks.sparkbug_bush.desc"
	const val USE_SPARKPOLLEN_TITLE = "advancements.critterworks.use_sparkpollen.title"
	const val USE_SPARKPOLLEN_DESC = "advancements.critterworks.use_sparkpollen.desc"

	const val FIND_SPROUTSNAIL_TITLE = "advancements.critterworks.find_sproutsnail.title"
	const val FIND_SPROUTSNAIL_DESC = "advancements.critterworks.find_sproutsnail.desc"
	const val USE_SPROUTSNAIL_TITLE = "advancements.critterworks.use_sproutsnail.title"
	const val USE_SPROUTSNAIL_DESC = "advancements.critterworks.use_sproutsnail.desc"
	const val EVIL_SPROUTSNAIL_TITLE = "advancements.critterworks.evil_sproutsnail.title"
	const val EVIL_SPROUTSNAIL_DESC = "advancements.critterworks.evil_sproutsnail.desc"
	const val SNAIL_SHIELD_TITLE = "advancements.critterworks.snail_shield.title"
	const val SNAIL_SHIELD_DESC = "advancements.critterworks.snail_shield.desc"

	const val CATCH_FILTERFEEDER_TITLE = "advancements.critterworks.catch_filterfeeder.title"
	const val CATCH_FILTERFEEDER_DESC = "advancements.critterworks.catch_filterfeeder.desc"
	const val APPLY_TARDIGRADE_TITLE = "advancements.critterworks.apply_tardigade.title"
	const val APPLY_TARDIGRADE_DESC = "advancements.critterworks.apply_tardigade.desc"

	const val GET_CRITTER_CATCHER_TITLE = "advancements.critterworks.get_critter_catcher.title"
	const val GET_CRITTER_CATCHER_DESC = "advancements.critterworks.get_critter_catcher.desc"
	const val USE_CRITTER_CAGE_TITLE = "advancements.critterworks.use_critter_cage.title"
	const val USE_CRITTER_CAGE_DESC = "advancements.critterworks.use_critter_cage.desc"

	const val GET_WEB_WEAVER_TITLE = "advancement.critterworks.get_web_weaver.title"
	const val GET_WEB_WEAVER_DESC = "advancement.critterworks.get_web_weaver.desc"
	const val GET_ARACHNODE_TITLE = "advancement.critterworks.get_arachnode.title"
	const val GET_ARACHNODE_DESC = "advancement.critterworks.get_arachnode.desc"

	const val CATCH_SQUID_TITLE = "advancement.critterworks.catch_squid.title"
	const val CATCH_SQUID_DESC = "advancement.critterworks.catch_squid.desc"
	const val BREED_SQUID_TITLE = "advancement.critterworks.breed_squid.title"
	const val BREED_SQUID_DESC = "advancement.critterworks.breed_squid.desc"

	fun add(provider: ModLanguageProvider) {
		provider.apply {
			add(ROOT_TITLE, "Critterworks")
			add(ROOT_DESC, "I sure hope it does!")
			add(BREAK_APPLE_SLICE_TITLE, "The Big Apple")
			add(BREAK_APPLE_SLICE_DESC, "Find and break into a Big Apple, which spawns in Lush Caves")
			add(INTERACT_WITH_SCOOCHWORM_TITLE, "The Hungry Hungry Scoochworm")
			add(INTERACT_WITH_SCOOCHWORM_DESC, "Interact with a Scoochworm")
			add(ATTACH_TO_SCOOCHWORM_TITLE, "Dress to Impress")
			add(ATTACH_TO_SCOOCHWORM_DESC, "Attach something to a Scoochworm")
			add(SPLIT_SCOOCHWORM_TITLE, "How Babies Are Made")
			add(SPLIT_SCOOCHWORM_DESC, "Split a Scoochworm with Shears")
			add(WITNESS_HEAD_ON_COLLISION_TITLE, "Smoochworm")
			add(WITNESS_HEAD_ON_COLLISION_DESC, "Get two Scoochworms to run into each other head-on")
			add(DYE_SCOOCHWORM_TITLE, "Dye a Scoochworm")
			add(DYE_SCOOCHWORM_DESC, "Dye a Scoochworm with a dyeberry")
			add(EAT_DYEBERRY_TITLE, "Eat a Dyeberry")
			add(EAT_DYEBERRY_DESC, "Eat a dyeberry")
			add(EAT_AARONBERRY_TITLE, "You're Eating My Flesh!")
			add(EAT_AARONBERRY_DESC, "Eat an Aaronberry")
			add(FIND_SPIDER_TITLE, "The Other Cave Spider")
			add(FIND_SPIDER_DESC, "Find a Hopping Spider Nest underground")
			add(WEB_MAKING_TITLE, "Thwip")
			add(WEB_MAKING_DESC, "Make Artificial Spinnerets, which can connect two points with a Web Line")
			add(WEB_PORT_TITLE, "25565")
			add(WEB_PORT_DESC, "Make a Web Port, which lets Spiders interact with the connected inventory")
			add(GET_CRITTER_CATCHER_TITLE, "Catch of the Day")
			add(GET_CRITTER_CATCHER_DESC, "Get a Critter Catcher")
			add(CATCH_FILTERFEEDER_TITLE, "It's OK They Like It")
			add(CATCH_FILTERFEEDER_DESC, "Catch a Filterfeeder")
			add(APPLY_TARDIGRADE_TITLE, "Water Bear!")
			add(APPLY_TARDIGRADE_DESC, "Find a Tardigrade and craft it with an item")
			add(SPARKBUG_BUSH_TITLE, "You Would Not Believe Your Eyes")
			add(SPARKBUG_BUSH_DESC, "Find a Sparkbug Bush, which transfers FE")
			add(USE_SPARKPOLLEN_TITLE, "Smells like Energy")
			add(USE_SPARKPOLLEN_DESC, "Link the Sparkbug Bush to machines with Sparkpollen")
			add(USE_CRITTER_CAGE_TITLE, "Zoochosis")
			add(USE_CRITTER_CAGE_DESC, "Use a Critter Cage to capture a mob")
			add(FIND_SPROUTSNAIL_TITLE, "Potted Plodder")
			add(FIND_SPROUTSNAIL_DESC, "Find a Sproutsnail in the world")
			add(USE_SPROUTSNAIL_TITLE, "Like Real Snails Only The Exact Opposite")
			add(USE_SPROUTSNAIL_DESC, "Sproutsnails will try to grow nearby crops!")
			add(EVIL_SPROUTSNAIL_TITLE, "That Evil Snail That I Hate")
			add(EVIL_SPROUTSNAIL_DESC, "You might want to give it some space")
			add(SNAIL_SHIELD_TITLE, "Home Away From Home")
			add(SNAIL_SHIELD_DESC, "Sneak to protect, stay still to hide")
			add(GET_WEB_WEAVER_TITLE, "Web Developer")
			add(GET_WEB_WEAVER_DESC, "The Web Weaver makes Webstone Lines")
			add(GET_ARACHNODE_TITLE, "Turing Tarantula")
			add(GET_ARACHNODE_DESC, "Arachnodes perform logic on Webstone Lines")
			add(CATCH_SQUID_TITLE, "Octopus Traveler")
			add(CATCH_SQUID_DESC, "Get a Suspending Squid. This name was funnier when it was an octopus.")
			add(BREED_SQUID_TITLE, "Stick Swinger")
			add(BREED_SQUID_DESC, "Breed Suspending Squid to get one with better stats.")
		}
	}
}
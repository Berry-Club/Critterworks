package dev.aaronhowser.mods.critterworks.datagen.language

import dev.aaronhowser.mods.critterworks.datagen.ModCurioProvider

object ModMenuLang {

	const val CONTAINER_EMPTY = "tooltip.critterworks.container.empty"
	const val CONTAINER_STACK = "tooltip.critterworks.container.stack"
	const val CONTAINER_STACKS = "tooltip.critterworks.container.stacks"
	const val WHITELIST = "tooltip.critterworks.filter.whitelist"
	const val BLACKLIST = "tooltip.critterworks.filter.blacklist"
	const val FILTER_ITEM = "tooltip.critterworks.filter.item"
	const val FILTER_ITEM_TAG = "tooltip.critterworks.filter.item_tag"
	const val FILTER_FLUID = "tooltip.critterworks.filter.fluid"
	const val FILTER_FLUID_TAG = "tooltip.critterworks.filter.fluid_tag"
	const val FILTER_IGNORE_COMPONENTS = "tooltip.critterworks.filter.ignore_components"
	const val FILTER_IGNORE_DAMAGE = "tooltip.critterworks.filter.ignore_damage"
	const val FILTER_REQUIRE_COMPONENTS = "tooltip.critterworks.filter.require_components"
	const val FILTER_LIST_POINT = "tooltip.critterworks.filter.list_point"
	const val WEB_PORT_COLOR = "menu.critterworks.web_port.color"
	const val WEB_PORT_INPUT = "menu.critterworks.web_port.input"
	const val WEB_PORT_OUTPUT = "menu.critterworks.web_port.output"
	const val WEB_PORT_PRIORITY = "menu.critterworks.web_port.priority"
	const val WEB_PORT_COLOR_TOOLTIP = "tooltip.critterworks.web_port.color"
	const val WEB_PORT_INPUT_TOOLTIP = "tooltip.critterworks.web_port.input"
	const val WEB_PORT_OUTPUT_TOOLTIP = "tooltip.critterworks.web_port.output"
	const val WEB_PORT_DIRECTION_TOOLTIP = "tooltip.critterworks.web_port.direction"
	const val WEB_PORT_FILTER_TOOLTIP = "tooltip.critterworks.web_port.filter"
	const val WEB_PORT_FILTER_EMPTY_TOOLTIP = "tooltip.critterworks.web_port.filter_empty"
	const val WEB_PORT_PRIORITY_TOOLTIP = "tooltip.critterworks.web_port.priority"
	const val WEB_PORT_DESCRIPTION = "tooltip.critterworks.web_port.description"
	const val WEB_PORT_INSTRUCTIONS = "tooltip.critterworks.web_port.instructions"
	const val WEBSTONE = "tooltip.critterworks.webstone_weaver.webstone"
	const val WEBSTONE_REFILL_INSTRUCTIONS = "tooltip.critterworks.webstone_weaver.refill_instructions"
	const val WEBSTONE_WEAVER_INSTRUCTIONS = "tooltip.critterworks.webstone_weaver.instructions"
	const val WEBSTONE_PROBE_INSTRUCTIONS = "tooltip.critterworks.webstone_probe.instructions"
	const val ARACHNODE_PLACEMENT_INSTRUCTIONS = "tooltip.critterworks.arachnode.placement_instructions"
	const val DIRECTIONAL_ARACHNODE_INSTRUCTIONS = "tooltip.critterworks.directional_arachnode.instructions"
	const val INVERTING_ARACHNODE_INSTRUCTIONS = "tooltip.critterworks.inverting_arachnode.instructions"
	const val SPARKPOLLEN_INSTRUCTIONS = "tooltip.critterworks.sparkpollen_pouch.instructions"
	const val SPARKPOLLEN_MODE_INSTRUCTIONS = "tooltip.critterworks.sparkpollen_pouch.mode_instructions"
	const val SNAIL_SHIELD_INSTRUCTIONS = "tooltip.critterworks.snail_shield.instructions"
	const val SNAIL_SHIELD_HIDE_INSTRUCTIONS = "tooltip.critterworks.snail_shield.hide_instructions"
	const val TARDIGRADE_INSTRUCTIONS = "tooltip.critterworks.tardigrade.instructions"
	const val SPIDER_NEST_TITLE = "menu.critterworks.spider_nest.title"
	const val SPIDER_NEST_SPIDER = "menu.critterworks.spider_nest.spider"
	const val SPIDER_NEST_POSITION = "menu.critterworks.spider_nest.position"
	const val SPIDER_NEST_IDLE = "menu.critterworks.spider_nest.idle"
	const val SPIDER_NEST_WANDERING = "menu.critterworks.spider_nest.wandering"
	const val SPIDER_NEST_COLLECTING = "menu.critterworks.spider_nest.collecting"
	const val SPIDER_NEST_DELIVERING = "menu.critterworks.spider_nest.delivering"
	const val SPIDER_NEST_WAITING = "menu.critterworks.spider_nest.waiting"
	const val SPIDER_NEST_RETURNING_ITEM = "menu.critterworks.spider_nest.returning_item"
	const val SPIDER_NEST_RETURNING = "menu.critterworks.spider_nest.returning"
	const val SPIDER_NEST_FAILURE = "menu.critterworks.spider_nest.failure"
	const val WEB_FLUID = "tooltip.critterworks.artificial_spinnerets.web_fluid"
	const val WEB_FLUID_INSTRUCTIONS = "tooltip.critterworks.artificial_spinnerets.web_fluid_instructions"
	const val SPINNERET_INSTRUCTIONS = "tooltip.critterworks.artificial_spinnerets.spinneret_instructions"
	const val SHIFT_FOR_INFO = "tooltip.critterworks.shift_for_info"
	const val CRITTER_CATCHER_TOOLTIP = "tooltip.critterworks.crittercater_catcher"
	const val LOCKBOX_INSTRUCTIONS = "tooltip.critterworks.lockbox.instructions"
	const val GPS_TOOLTIP = "tooltip.critterworks.gps.tooltip"
	const val GPS_INSTALLED_TOOLTIP = "tooltip.critterworks.gps.installed"
	const val MAGPIE_FLIGHT_SPEED = "tooltip.critterworks.magpie_stats.flight_speed"
	const val MAGPIE_SEARCH_RADIUS = "tooltip.critterworks.magpie_stats.search_radius"
	const val MAGPIE_SLOTS = "tooltip.critterworks.magpie_stats.slots"
	const val MAGPIE_TELEPORTS_ITEMS = "tooltip.critterworks.magpie_stats.teleports_items"
	const val MAGPIE_GHOSTS_THROUGH_BLOCKS = "tooltip.critterworks.magpie_stats.ghosts_through_blocks"
	const val SQUID_ARMS = "tooltip.critterworks.squid_stats.arms"
	const val SQUID_ARM_LENGTH = "tooltip.critterworks.squid_stats.length"
	const val SQUID_SPEED = "tooltip.critterworks.squid_stats.speed"
	const val SQUID_MAX_STAMINA = "tooltip.critterworks.squid_stats.max_stamina"
	const val SQUID_STAMINA_DRAIN = "tooltip.critterworks.squid_stats.stamina_drain"
	const val SQUID_MAX_DURATION = "tooltip.critterworks.squid_stats.max_duration"

	fun add(provider: ModLanguageProvider) {
		fun add(key: String, value: String) = provider.add(key, value)

		fun addCurioSlot(slot: String, name: String, modifierTooltip: String) {
			add("curios.identifier.$slot", name)
			add("curios.modifiers.$slot", modifierTooltip)
		}

		add(CONTAINER_EMPTY, "Empty")
		add(CONTAINER_STACK, "Contains %s stack")
		add(CONTAINER_STACKS, "Contains %s stacks")
		add(LOCKBOX_INSTRUCTIONS, "Attaches to a Scoochworm to let it store items")
		add(WHITELIST, "Whitelist")
		add(BLACKLIST, "Blacklist")
		add(FILTER_ITEM, "Specific Item")
		add(FILTER_ITEM_TAG, "Item Tag")
		add(FILTER_FLUID, "Specific Fluid")
		add(FILTER_FLUID_TAG, "Fluid Tag")
		add(FILTER_IGNORE_COMPONENTS, "Ignore Components")
		add(FILTER_IGNORE_DAMAGE, "Ignore Damage")
		add(FILTER_REQUIRE_COMPONENTS, "Require Matching Components")
		add(FILTER_LIST_POINT, "â€¢ %s")
		add(WEB_PORT_COLOR, "Color: %s")
		add(WEB_PORT_INPUT, "Input")
		add(WEB_PORT_OUTPUT, "Output")
		add(WEB_PORT_PRIORITY, "Priority")
		add(SPIDER_NEST_TITLE, "Hopping Spiders")
		add(SPIDER_NEST_SPIDER, "Spider %s")
		add(SPIDER_NEST_POSITION, "Position: %s, %s, %s")
		add(SPIDER_NEST_IDLE, "Job: Idle")
		add(SPIDER_NEST_WANDERING, "Job: Wandering")
		add(SPIDER_NEST_COLLECTING, "Job: Collecting %s items")
		add(SPIDER_NEST_DELIVERING, "Job: Delivering %s")
		add(SPIDER_NEST_WAITING, "Job: Waiting (%s)")
		add(SPIDER_NEST_RETURNING_ITEM, "Job: Returning item (%s)")
		add(SPIDER_NEST_RETURNING, "Job: Returning to nest")
		add("$SPIDER_NEST_FAILURE.destination_missing", "destination missing")
		add("$SPIDER_NEST_FAILURE.source_missing", "source missing")
		add("$SPIDER_NEST_FAILURE.destination_not_output", "output disabled")
		add("$SPIDER_NEST_FAILURE.channel_changed", "channel changed")
		add("$SPIDER_NEST_FAILURE.filter_changed", "filter changed")
		add("$SPIDER_NEST_FAILURE.destination_unavailable", "inventory unavailable")
		add("$SPIDER_NEST_FAILURE.destination_full", "destination full")
		add(WEB_PORT_COLOR_TOOLTIP, "Color: %s")
		add(WEB_PORT_INPUT_TOOLTIP, "Input")
		add(WEB_PORT_OUTPUT_TOOLTIP, "Output")
		add(WEB_PORT_DIRECTION_TOOLTIP, "Direction: %s")
		add(WEB_PORT_FILTER_TOOLTIP, "Filter: %s")
		add(WEB_PORT_FILTER_EMPTY_TOOLTIP, "None")
		add(WEB_PORT_PRIORITY_TOOLTIP, "Priority: %s")
		add(WEB_PORT_DESCRIPTION, "Connects an inventory to a Web Network")
		add(WEB_PORT_INSTRUCTIONS, "Use to configure, then place on a Web Line endpoint")
		add(WEBSTONE, "Webstone: %s / %s")
		add(WEBSTONE_REFILL_INSTRUCTIONS, "Click Webstone onto the Weaver to refill it")
		add(WEBSTONE_WEAVER_INSTRUCTIONS, "Use on two points to connect them with a Webstone Line")
		add(WEBSTONE_PROBE_INSTRUCTIONS, "Use on a Webstone Line to see its signal strength")
		add(ARACHNODE_PLACEMENT_INSTRUCTIONS, "Place on a surface or Webstone Line")
		add(DIRECTIONAL_ARACHNODE_INSTRUCTIONS, "Passes its input signal to its output")
		add(INVERTING_ARACHNODE_INSTRUCTIONS, "Outputs 15 when its input is off, and 0 when on")
		add(SPARKPOLLEN_INSTRUCTIONS, "Use on a Sparkbug Bush, then an energy connection")
		add(SPARKPOLLEN_MODE_INSTRUCTIONS, "Sneak and use in the air to switch between input and output")
		add(SNAIL_SHIELD_INSTRUCTIONS, "Hold in either hand and sneak to hide in your shell")
		add(SNAIL_SHIELD_HIDE_INSTRUCTIONS, "Remain still for 5 seconds to hide from nearby mobs")
		add(TARDIGRADE_INSTRUCTIONS, "Craft with an item to protect it while dropped")
		add(WEB_FLUID, "Web Fluid: %s / %s")
		add(WEB_FLUID_INSTRUCTIONS, "Click String onto the Spinnerets to refill them")
		add(SPINNERET_INSTRUCTIONS, "Right-click two points to connect them with a Web Line")
		add(SHIFT_FOR_INFO, "[Shift for Info]")
		add(CRITTER_CATCHER_TOOLTIP, "Catches certain mobs as items")
		add(GPS_TOOLTIP, "Makes a Scoochworm load its chunks")
		add(GPS_INSTALLED_TOOLTIP, "%s/%s installed")
		addCurioSlot(ModCurioProvider.HEAD_CRITTER, "Head Critter", "When worn on head:")
		addCurioSlot(ModCurioProvider.BACK_CRITTER, "Back Critter", "When carried on back:")
		addCurioSlot(ModCurioProvider.SHOULDER_CRITTER, "Shoulder Critter", "When carried on shoulder:")
		add(MAGPIE_FLIGHT_SPEED, "Flight Speed: %s")
		add(MAGPIE_SEARCH_RADIUS, "Search Radius: %s")
		add(MAGPIE_SLOTS, "Slots: %d")
		add(MAGPIE_TELEPORTS_ITEMS, "Teleports Items to You")
		add(MAGPIE_GHOSTS_THROUGH_BLOCKS, "Flies Through Blocks")
		add(SQUID_ARMS, "Arms: %d")
		add(SQUID_ARM_LENGTH, "Length: %s")
		add(SQUID_SPEED, "Speed: %s")
		add(SQUID_MAX_STAMINA, "Max Stamina: %s")
		add(SQUID_STAMINA_DRAIN, "Stamina Drain: %s/s")
		add(SQUID_MAX_DURATION, "Max Duration: %ss")
	}
}
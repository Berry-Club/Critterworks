# 1.7.0

### Added

- Suspending Squid
	- Found in water, obviously
	- Can be worn in a Curio slot, which allows you to use a keybind to have it latch on to the block you're looking at
	- While in the 3d shape made by the Tentacle Tethers, you are given creative mode flight
		- Yes this is basically the Redstone Hook from Hooked. Consider, however, that it would be cooler if it were a squid.
	- Squids have 6 stats, which can be modified via breeding:
		- Color
		- Arm count
		- Arm length
		- Flight speed
		- Max grip stamina
			- How long it can support you
		- Grip stamina drain
- Item Magpie
	- When caught, can be worn on your shoulder
    - Flies around and picks up items for you
    - Has stats:
      - Carry capacity
      - Speed
      - Search radius
      - Ability to pass through blocks
      - Ability to teleport items to you
- Some advancements

### Changed

- Platypus can now be milked

# 1.6.0

### Added

- Parry Platypus
	- Can be used like a shield
		- Blocked hits will reflect a portion of damage onto the attacker
		- Blocking at the perfect moment will reflect much more
	- Spawns naturally on riverbanks and in river water
	- Pick it up with a Critter Catcher
- Webstone Weaver
	- Can be used to place lines of Webstone across blocks
		- Act like Hopping Spider web lines, but can't be used by Hopping Spiders
		- Uses 2 Webstone per block
	- They carry a redstone signal that does not decay
	- This signal is carried along through connected Webstone lines
	- Signals input and output via the blocks they're connected to
- Arachnodes
	- Can be placed on either a block or an existing Webstone line
	- They have 2 Webstone ports
		- The port at their rear is the input
		- The port at their head is the output
	- Directional Arachnode
		- Simply carries the input signal to the output, without letting the output power the input
	- Inverting Arachnode
		- Outputs a signal when the input does not have one
	- For now, just find them in dungeon/stronghold chests
- Webstone Probe
	- Use it on a Webstone line or node to see its signal strength
- Snail Slime block
	- Sneak right-click the Snail Slime item on a block to place a square on that face
	- Touching it is like touching Honey, making you slide down
- Critter Catcher
	- Bug net that's required to pick up entities that also exist as items, such as Filterfeeders and the Parry Platypus
- Hopping Spiders have an entity now
	- One spawns next to each Hopping Spider Nest during worldgen
	- Dropping a Hopping Spider item on the ground will spawn the entity after 5 seconds
	- They like looking at dropped items and do a lil dance!

### Changed

- Tardigrade recipes no longer pollute every item in JEI
- Web interactions have separate client-configurable snap radii for sneaking and not sneaking
- Item and Fluid Filterfeeder menus and data components are now use Irregular Implements' version as a base, rather than Excessive Utilities
	- This unfortunately is not backwards compatible, but like, 3 people play this mod rn :(
- The Snail Shield does not activate while flying
- Improved the model transformations of several items
- Punchprawns can be bred with Seagrass
- Sproutsnails can be bred with Mushrooms
- You can no longer catch pets owned by someone other than you with the Critter Cage
- Entities that have an item form (like Filterfeeders) now save how much health they have
	- Can be seen as durability
- Entities that have an item form keep any changed name
	- Works if the name was changed as an item in an Anvil or as a mob with a Name tag
- Changed the model, texture, and animations of the Hopping Spider
- Improved the tooltips of several items
- Web Line render distance is now client-configurable, defualting to 128
- Walk animations move faster the faster the entity is walking

### Fixed

- Fixed certain mobs not moving their heads to look at you
- Removed a bit of the Snail Shield texture that was z-fighting
- The Scoochworm Apple feature now uses its own RandomSource when spawning the Scoochworm (#4)
- Hopefully fixed the problem where Scoochworms would kinda just fly off into the distance for no reason
- The Lockbox kicks you out of the gui as appropriate (#5)

# 1.5.1

### Changed

- Added a new `#critterworks:sproutsnail_blacklist` block tag
	- Mostly just contains blocks like Grass and Sweet Berry Bushes

### Fixed

- Fixed Critter Cages taking too long to mine with a pickaxe
- Fixed a typo

# 1.5.0

### Added

- Punchprawns
	- New mob that spawns around Ocean Monuments
	- Defaults to being hostile but can be tamed with Pearls
		- Follow you around while tamed, in and out of water
		- Sneak right-click your tamed Punchprawn to put them on your head
			- When riding your head, bare-handed melee attacks become much stronger
			- Right-click a block to place it back down again
- Sproutsnail
	- New mob
	- Acts as a flower pot - you can plant certain plant items in their shell
		- This isn't AI I just like em-dashes and couldn't figure out a different punctuation :(
	- Has a configurable 20% chance to Bone Meal applicable blocks it travels through
	- Prefers moving toward farther bonemealable blocks nearby
	- Adults passively drop Snail Slime every 5–10 minutes
	- Has a 10% chance to drop a Snail Shell Fragment when killed by a player
- Snail Shield
	- Repaired with Snail Shell Fragments
	- Makes you immortal while active
	- Activates while sneaking with it in either hand
		- Greatly reduces movement speed
		- Also cannot left or right click
		- After standing still for 5 seconds, most mobs forget and cannot target you
- The Snail That Kills You
	- Has a 1% chance of appearing when a Sproutsnail is killed by the player
		- Chance is configurable
		- Does not spawn if you already have one chasing you
	- Constantly moves in a straight line towards you
		- Goes through blocks
		- Moves 0.05 blocks per tick by default (configurable)
		- Only moves while the player is online and in the same dimension
	- Can be caught in a Critter Cage maybe possibly 👉👈
	- When The Snail That Kills You reaches you, it kills you and ends the chase
		- You can permanently end the chase by tanking the hit 5 times with an active Snail Shield (configurable)
	- Has commands under `/critterworks snail-chase`
- Pearl
	- Has a 10% chance of being produced when giving Sand to Filterfeeders
- Snail Slime
	- Acts like Bone Meal
- Snail Shell Fragment
- Several advancements

### Changed

- Hopping Spiders can now be worn in your head slot
- Scoochworm parts have been given the `#c:capturing_not_supported` and `#c:teleporting_not_supported` tags
- The Critter Cage can now capture most serializable living entities lacking the `#c:capturing_not_supported` tag
- Configured Filterfeeders are set as persistent
- Holding Sand will make a Filterfeeder stop moving, so you can more easily feed it

### Fixed

- Lockbox items were opening when one attached to a Scoochworm was also open (#2)

### Removed

- Web Pathfinder
	- This was a debug item that serves no purpose any more

# 1.4.0

### Added

- Item/Fluid Filterfeeders
	- New clam mobs found in ocean and river biomes
	- Click to collect as an item, works like an Item/Fluid Filter
	- Drop the item in water to turn it back into a mob
	- Also removes water fog within a radius around them

### Changed

- Tardigrades drop from 1% of Moss Blocks, increasing with Fortune
- Schoochstem vines now generate along Lush Cave surfaces
- The Lockbox can now take an Item Filterfeeder to limit what can go into it
- Updated the Lockbox's screen texture

### Fixed

- Fixed the config for the Pollen Point radius not being respected

### Removed

- Item Filter
	- Aliased it to the new item though

# 1.3.0

### Added

- Sparkpollen Pouch
- Sparkbug Bush
	- New block used to transfer FE wirelessly, can be found rarely in forests and swamps
	- Bind the Pouch to a Bush, and then mark nearby block faces as inputs or outputs
	- Every tick it tries to transfer energy from inputs to outputs
		- Inputs spread their FE equally across all outputs that accept
		- Firefly particles spawn near Pollen Points that are doing work
- Tardigrade
	- Craft with almost any item stack to protect it while dropped
		- Technically only applies to damage sources that use the tag `#critterworks:tardigrade_protects_from`
			- Only includes `#neoforge:is_environment` by default
		- Config that makes it also disable expiring after 5 minutes
	- Craft a Tardigraded item with a Potion of Poison to remove it

### Changed

- When riding a Scoochworm, your view is rotated to match its rotation
	- Aka, when you're on the ceiling, the world looks upside down
	- This can be disabled in the client config
- Added recipes to everything that was missing one

# 1.2.0

### Added

- Debug client config that renders the movement path of every Scoochworm
- Debug server config that sends a clickable message in chat to tp to structures as they spawn
- Hopping Spider animations
	- 4 animations for each combination of moving/still and holding/not holding an item

### Changed

- Using a Critter Cage while not sneaking will place the Scoochworm instead of placing the block
- New texture for the Scoochworm Depot and Stem-Encased Comparator
- New texture and model for the Hopping Spider Nest
- If Spiders have no path to their nest, they reset
- Natural Hopping Spider Nests spawn with fewer spiders, especially when they have smaller webs
- Hopping Spider nest and Scoochworm Apple worldgen rarity has been adjusted
- You can now configure the scale that Hopping Spiders render at on Web Lines

### Fixed

- Fixed Lockbox contents being lost after reloading a world
- Fixed Scoochworms that are on a wall when the world loads always moving downwards
- Hopefully fixed the crash when Scoochworm Apples spawn
- Fixed Critter Cage missing localization

# 1.1.0

### Added

- Scoochworm GPS
	- Can be used on a Scoochworm Segment to attach a Chunkloader
	- Configurable max of 15 per player, loads in a plus shape centered on the head

### Changed

- Changed the layout of the Web Port menu
- Web Line and Node interactions are now their own events

### Fixed

- Fixed Web Lines only rendering if Iris was installed (????)

# 1.0.0

- Initial alpha release
- Everything is broken
**Critterworks** is a mod centered around using various **critters** for automation and other tasks. They range from logistics and energy transport to tools, weapons, and pets.

# Scoochworms

The **Scoochworm** is essentially a living train, that's good at carrying a large amount of items a long distance. They're made up of multiple entities, with the head dictating travel and the segments trailing along.

Scoochworms can wander along solid surfaces, including walls and ceilings, but will follow **Scoochstems** whenever they find them. You can bonemeal Scoochstems to extend them, and use an Axe to disable individual faces.

Scoochworms can be found in large apple structures in Lush Caves. Lush Caves also contain Scoochstems and various colors of **Dyeberry**, which can be used to recolor Scoochworms or yourself. Feeding Melons to a Scoochworm will extend it to up to 16 segments, and using Shears on a middle segment will split it into two smaller Scoochworms.

**Colored Scoochstems** only allow Scoochworms of a matching color to travel along them!

Scoochworm segment entities can have various __attachments__ to perform various functions:

*   **Saddles** allow you to ride the segment
*   The **Lockbox** adds a 27 slot inventory to the segment.
	*   Any items that the head passes over will be eaten, transported to the first Lockbox that they can fit into.
	*   While the segment with the Lockbox is upside down, it will open, and its items will come pouring out!
	*   They also have an exposed item handler for entity item automation, so Hoppers and anything else that supports that capability can interact as well.
*   The **Scoochworm GPS** keeps the chunk containing the head and the four adjacent chunks loaded.

The **Stem-Encased Comparator** will output a signal based on the amount of items held by any Scoochworm segment currently using it as a support. The checked items can be filtered.

The **Scoochworm Depot** will prevent Scoochworms from detaching from it while it has a redstone signal. In tandem with the Stem-Encased Comparator, this allows you to lock the Scoochworm in place until it's done being emptied!

# Hopping Spider

If Scoochworms are trains, **Hopping Spiders** function more like __item pipes.__ Scoochworms are to move things from your quarry to your base, Hopping Spiders are to move things from your chest to your furnace and back.

Hopping Spiders do their actual work while inserted into **Hopping Spider Nests**. They also have a mob form, and dropping the item will bring it to life after a few seconds. As a mob, they like looking at dropped items and doing a dance! You can even wear one as a hat.

Using **Artificial Spinnerets**, place **Web Lines** between nearby block faces with a clear path between them. Web Lines can also connect to other Web Lines, making **Web Networks**!

If a Web Network is connected to a Hopping Spider Nest, any held Hopping Spiders will come out to wander them aimlessly. To give them purpose, use **Web Ports**.

Place a Web Port on any Web Line node that's attached to a block to allow Spiders to insert or extract items from that block. Web Ports have 4 settings:

*   **Color**
*   **Priority** (higher is more important)
*   **Input** (take items from block) or **Output** (insert items into block)
*   And they can also hold an **Item Filterfeeder**

Spiders without jobs will look for something to do. They'll check high priority input Ports first, then see if there's any filter-matching items that can go to output Ports of the same color, with high priority Ports being checked first.

# Filterfeeders

**Filterfeeders** are clams found swimming along the bottom of oceans and rivers. Being near one clears away water fog, letting you see much farther underwater.

There are two kinds: **Item Filterfeeders** and **Fluid Filterfeeders**. Catch one with a **Critter Catcher** and it becomes a configurable filter item. Item Filterfeeders can be inserted into things like Web Ports, Lockboxes, and Stem-Encased Comparators. Drop either kind back into water to return it to its mob form.

Feeding a Filterfeeder Sand has a chance to produce a **Pearl**, which can be used to tame Punchprawns.

# Sparkbugs

**Sparkbug Bushes** contain a swarm of tiny critters that transfer FE wirelessly. They can be found in forests and swamps.

Bind a **Sparkpollen Pouch** to a Bush, then use it to mark nearby block faces as either charging inputs or grounding outputs. Every tick, the Bush pulls energy from its inputs and distributes it equally among outputs that can accept it. Active connections are marked by firefly particles.

# Sproutsnails

**Sproutsnails** are peaceful creatures found in swamps. They seek out nearby plants and crops that can grow, then occasionally Bone Meal them as they crawl past. Adults also shed **Snail Slime**, which works as Bone Meal or can be placed on the side of a block to make a sticky surface.

Killing one can drop a **Snail Shell Fragment** used to repair the **Snail Shield**. The Shield encloses you in a shell while sneaking, preventing damage and knockback at the cost of almost all mobility. Stay still long enough and most mobs will forget you exist.

Very rarely, killing a Sproutsnail summons **The Snail That Kills You**. It will pass through blocks and pursue you until it reaches you. Surviving enough encounters with an active Snail Shield is the only way to end its chase permanently.

# Punchprawns

**Punchprawns** spawn around Ocean Monuments and are hostile unless you're holding a Pearl. Pearls can also be used to tame them.

Tamed Punchprawns follow you on land and through water. Use a **Critter Catcher** on your own adult Punchprawn, then equip it in the **Head Critter** slot. To release it, sneak-right-click a block with the item or leave it on the ground for five seconds. While wearing one, fully charged bare-handed attacks deal a large amount of extra damage and knockback.

# Parry Platypus

**Parry Platypeople** can be found in and around rivers. Use a Critter Catcher to pick one up, then hold it like a Shield.

Blocking normally reflects part of the incoming damage back at the attacker, but blocking at the perfect moment reflects much more, knocks the attacker away, and prevents the Platypus from taking damage.

# Tardigrades

**Tardigrades** can be found by breaking Moss Blocks. Craft one with almost any item to protect that item while it's dropped in the world, making it immune to environmental damage and, if enabled in the config, preventing it from despawning.

Craft a protected item with a Potion of Poison to remove its Tardigrade.

# Webstone

**Webstone Lines** are redstone wires that can be placed freely between block faces. Their signal does not decay over distance, and connected lines all carry the strongest signal in the network.

Use a **Webstone Weaver** to create the lines, and a **Webstone Probe** to inspect their signal strength. **Arachnodes** can be placed on lines to perform logic:

*   **Directional Arachnodes** carry a signal in only one direction
*   **Inverting Arachnodes** output a signal while their input is unpowered

Arachnodes can currently be found in dungeon and Stronghold chests. Like Hopping Spiders, dropping one turns it into a mob.

# Critter Catching

The **Critter Catcher** is used to pick up critters that also have an item form, including Hopping Spiders, Filterfeeders, tamed adult Punchprawns, Parry Platypeople, and Arachnodes.

For most other creatures, the **Critter Cage** can capture nearly any living entity and preserve all of its data. Filled cages can be placed as blocks, and a redstone signal can release whatever is inside. Scoochworms can even enter an open Cage automatically when it's placed at the end of their route.
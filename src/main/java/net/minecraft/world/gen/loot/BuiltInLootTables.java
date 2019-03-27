package net.minecraft.world.gen.loot;

import com.google.common.collect.Sets;
import java.util.Collections;
import java.util.Set;
import net.minecraft.resource.Identifier;

public class BuiltInLootTables {
    private static final Set<Identifier> ALL = Sets.newHashSet();
    private static final Set<Identifier> ALL_UNMODIFIABLE = Collections.unmodifiableSet(ALL);
    public static final Identifier EMPTY = new Identifier("empty");
    public static final Identifier SPAWN_BONUS_CHEST = register("chests/spawn_bonus_chest");
    public static final Identifier END_CITY_TREASURE = register("chests/end_city_treasure");
    public static final Identifier SIMPLE_DUNGEON_CHEST = register("chests/simple_dungeon");
    public static final Identifier VILLAGE_BLACKSMITH = register("chests/village/village_weaponsmith");
    public static final Identifier f_3616069 = register("chests/village/village_toolsmith");
    public static final Identifier f_4122510 = register("chests/village/village_armorer");
    public static final Identifier f_6636724 = register("chests/village/village_cartographer");
    public static final Identifier f_8745731 = register("chests/village/village_mason");
    public static final Identifier f_6915446 = register("chests/village/village_shepherd");
    public static final Identifier f_1007073 = register("chests/village/village_butcher");
    public static final Identifier f_7665662 = register("chests/village/village_fletcher");
    public static final Identifier f_9198366 = register("chests/village/village_fisher");
    public static final Identifier f_3575988 = register("chests/village/village_tannery");
    public static final Identifier f_6989315 = register("chests/village/village_temple");
    public static final Identifier f_6698956 = register("chests/village/village_desert_house");
    public static final Identifier f_3698284 = register("chests/village/village_plains_house");
    public static final Identifier f_8463382 = register("chests/village/village_taiga_house");
    public static final Identifier f_1085332 = register("chests/village/village_snowy_house");
    public static final Identifier f_0509774 = register("chests/village/village_savanna_house");
    public static final Identifier ABANDONED_MINESHAFT = register("chests/abandoned_mineshaft");
    public static final Identifier NETHER_BRIDGE = register("chests/nether_bridge");
    public static final Identifier STRONGHOLD_LIBRARY = register("chests/stronghold_library");
    public static final Identifier STRONGHOLD_CROSSING = register("chests/stronghold_crossing");
    public static final Identifier STRONGHOLD_CORRIDOR = register("chests/stronghold_corridor");
    public static final Identifier DESERT_PYRAMID = register("chests/desert_pyramid");
    public static final Identifier JUNGLE_TEMPLE = register("chests/jungle_temple");
    public static final Identifier JUNGLE_TEMPLE_DISPENSER = register("chests/jungle_temple_dispenser");
    public static final Identifier IGLOO = register("chests/igloo_chest");
    public static final Identifier WOODLAND_MANSION = register("chests/woodland_mansion");
    public static final Identifier UNDERWATER_RUIN_SMALL = register("chests/underwater_ruin_small");
    public static final Identifier UNDERWATER_RUIN_BIG = register("chests/underwater_ruin_big");
    public static final Identifier BURIED_TREASURE = register("chests/buried_treasure");
    public static final Identifier SHIPWRECK_MAP = register("chests/shipwreck_map");
    public static final Identifier SHIPWRECK_SUPPLY = register("chests/shipwreck_supply");
    public static final Identifier SHIPWRECK_TREASURE = register("chests/shipwreck_treasure");
    public static final Identifier f_3433395 = register("chests/pillager_outpost");
    public static final Identifier WHITE_SHEEP = register("entities/sheep/white");
    public static final Identifier ORANGE_SHEEP = register("entities/sheep/orange");
    public static final Identifier MAGENTA_SHEEP = register("entities/sheep/magenta");
    public static final Identifier LIGHT_BLUE_SHEEP = register("entities/sheep/light_blue");
    public static final Identifier YELLOW_SHEEP = register("entities/sheep/yellow");
    public static final Identifier LIME_SHEEP = register("entities/sheep/lime");
    public static final Identifier PINK_SHEEP = register("entities/sheep/pink");
    public static final Identifier GRAY_SHEEP = register("entities/sheep/gray");
    public static final Identifier LIGHT_GRAY_SHEEP = register("entities/sheep/light_gray");
    public static final Identifier CYAN_SHEEP = register("entities/sheep/cyan");
    public static final Identifier PURPLE_SHEEP = register("entities/sheep/purple");
    public static final Identifier BLUE_SHEEP = register("entities/sheep/blue");
    public static final Identifier BROWN_SHEEP = register("entities/sheep/brown");
    public static final Identifier GREEN_SHEEP = register("entities/sheep/green");
    public static final Identifier RED_SHEEP = register("entities/sheep/red");
    public static final Identifier BLACK_SHEEP = register("entities/sheep/black");
    public static final Identifier FISHING_GAMEPLAY = register("gameplay/fishing");
    public static final Identifier FISHING_JUNK_GAMEPLAY = register("gameplay/fishing/junk");
    public static final Identifier FISHING_TREASURE_GAMEPLAY = register("gameplay/fishing/treasure");
    public static final Identifier FISHING_FISH_GAMEPLAY = register("gameplay/fishing/fish");
    public static final Identifier f_3326637 = register("gameplay/cat_morning_gift");
    public static final Identifier f_1549985 = register("gameplay/hero_of_the_village/armorer_gift");
    public static final Identifier f_5852946 = register("gameplay/hero_of_the_village/butcher_gift");
    public static final Identifier f_8950195 = register("gameplay/hero_of_the_village/cartographer_gift");
    public static final Identifier f_5256755 = register("gameplay/hero_of_the_village/cleric_gift");
    public static final Identifier f_1174703 = register("gameplay/hero_of_the_village/farmer_gift");
    public static final Identifier f_7990806 = register("gameplay/hero_of_the_village/fisherman_gift");
    public static final Identifier f_6138577 = register("gameplay/hero_of_the_village/fletcher_gift");
    public static final Identifier f_1058636 = register("gameplay/hero_of_the_village/leatherworker_gift");
    public static final Identifier f_0706131 = register("gameplay/hero_of_the_village/librarian_gift");
    public static final Identifier f_3552994 = register("gameplay/hero_of_the_village/mason_gift");
    public static final Identifier f_8906307 = register("gameplay/hero_of_the_village/shepherd_gift");
    public static final Identifier f_0440255 = register("gameplay/hero_of_the_village/toolsmith_gift");
    public static final Identifier f_0060099 = register("gameplay/hero_of_the_village/weaponsmith_gift");

    private static Identifier register(String string) {
        return register(new Identifier(string));
    }

    private static Identifier register(Identifier identifier) {
        if (ALL.add(identifier)) {
            return identifier;
        } else {
            throw new IllegalArgumentException(identifier + " is already a registered built-in loot table");
        }
    }

    public static Set<Identifier> m_6517397() {
        return ALL_UNMODIFIABLE;
    }
}


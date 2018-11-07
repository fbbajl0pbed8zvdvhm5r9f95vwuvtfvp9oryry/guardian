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
    public static final Identifier VILLAGE_BLACKSMITH = register("chests/village_blacksmith");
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
    public static final Identifier WITCH = register("entities/witch");
    public static final Identifier BLAZE = register("entities/blaze");
    public static final Identifier CREEPER = register("entities/creeper");
    public static final Identifier SPIDER = register("entities/spider");
    public static final Identifier CAVE_SPIDER = register("entities/cave_spider");
    public static final Identifier GIANT = register("entities/giant");
    public static final Identifier SILVERFISH = register("entities/silverfish");
    public static final Identifier ENDERMAN = register("entities/enderman");
    public static final Identifier GUARDIAN = register("entities/guardian");
    public static final Identifier ELDER_GUARDIAN = register("entities/elder_guardian");
    public static final Identifier SHULKER = register("entities/shulker");
    public static final Identifier IRON_GOLEM = register("entities/iron_golem");
    public static final Identifier SNOWMAN = register("entities/snow_golem");
    public static final Identifier RABBIT = register("entities/rabbit");
    public static final Identifier CHICKEN = register("entities/chicken");
    public static final Identifier PANDA_ENTITIE = register("entities/panda");
    public static final Identifier PHANTOM = register("entities/phantom");
    public static final Identifier PIG = register("entities/pig");
    public static final Identifier POLAR_BEAR = register("entities/polar_bear");
    public static final Identifier HORSE = register("entities/horse");
    public static final Identifier DONKEY = register("entities/donkey");
    public static final Identifier MULE = register("entities/mule");
    public static final Identifier ZOMBIE_HORSE = register("entities/zombie_horse");
    public static final Identifier SKELETON_HORSE = register("entities/skeleton_horse");
    public static final Identifier COW = register("entities/cow");
    public static final Identifier MUSHROOM_COW = register("entities/mushroom_cow");
    public static final Identifier WOLF = register("entities/wolf");
    public static final Identifier OCELOT = register("entities/ocelot");
    public static final Identifier SHEEP = register("entities/sheep");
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
    public static final Identifier BAT = register("entities/bat");
    public static final Identifier SLIME = register("entities/slime");
    public static final Identifier MAGMA_CUBE = register("entities/magma_cube");
    public static final Identifier GHAST = register("entities/ghast");
    public static final Identifier SQUID = register("entities/squid");
    public static final Identifier ENDERMITE = register("entities/endermite");
    public static final Identifier ZOMBIE = register("entities/zombie");
    public static final Identifier ZOMBIE_PIGMAN = register("entities/zombie_pigman");
    public static final Identifier SKELETON = register("entities/skeleton");
    public static final Identifier WITHER_SKELETON = register("entities/wither_skeleton");
    public static final Identifier STRAY = register("entities/stray");
    public static final Identifier HUSK = register("entities/husk");
    public static final Identifier VILLAGER = register("entities/zombie_villager");
    public static final Identifier VILLAGER_ENTITIE = register("entities/villager");
    public static final Identifier EVOCATION_ILLAGER = register("entities/evoker");
    public static final Identifier VINDICATION_ILLAGER = register("entities/vindicator");
    public static final Identifier LLAMA = register("entities/llama");
    public static final Identifier PARROT = register("entities/parrot");
    public static final Identifier PUFFERFISH = register("entities/pufferfish");
    public static final Identifier VEX = register("entities/vex");
    public static final Identifier ENDER_DRAGON = register("entities/ender_dragon");
    public static final Identifier TURTLE = register("entities/turtle");
    public static final Identifier SALMON = register("entities/salmon");
    public static final Identifier COD = register("entities/cod");
    public static final Identifier TROPICAL_FISH = register("entities/tropical_fish");
    public static final Identifier DROWNED = register("entities/drowned");
    public static final Identifier DOLPHIN = register("entities/dolphin");
    public static final Identifier ILLAGER_BEAST_ENTITIE = register("entities/illager_beast");
    public static final Identifier CAT_ENTITIE = register("entities/cat");
    public static final Identifier CAT_MORNING_GIFT_ENTITIE = register("entities/cat_morning_gift");
    public static final Identifier WITHER_ENTITIE = register("entities/wither");
    public static final Identifier ARMOR_STAND_ENTITIE = register("entities/armor_stand");
    public static final Identifier PLAYER_ENTITIE = register("entities/player");
    public static final Identifier FISHING_GAMEPLAY = register("gameplay/fishing");
    public static final Identifier FISHING_JUNK_GAMEPLAY = register("gameplay/fishing/junk");
    public static final Identifier FISHING_TREASURE_GAMEPLAY = register("gameplay/fishing/treasure");
    public static final Identifier FISHING_FISH_GAMEPLAY = register("gameplay/fishing/fish");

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

    public static Set<Identifier> m_06804875() {
        return ALL_UNMODIFIABLE;
    }
}


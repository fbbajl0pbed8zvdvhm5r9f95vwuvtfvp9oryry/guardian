package net.minecraft.stat;

import net.minecraft.block.Block;
import net.minecraft.entity.EntityType;
import net.minecraft.item.Item;
import net.minecraft.resource.Identifier;
import net.minecraft.util.registry.Registry;

public class Stats {
    public static final StatType<Block> MINED = registerType("mined", Registry.BLOCK);
    public static final StatType<Item> CRAFTED = registerType("crafted", Registry.ITEM);
    public static final StatType<Item> USED = registerType("used", Registry.ITEM);
    public static final StatType<Item> BROKEN = registerType("broken", Registry.ITEM);
    public static final StatType<Item> PICKED_UP = registerType("picked_up", Registry.ITEM);
    public static final StatType<Item> DROPPED = registerType("dropped", Registry.ITEM);
    public static final StatType<EntityType<?>> KILLED = registerType("killed", Registry.ENTITY_TYPE);
    public static final StatType<EntityType<?>> KILLED_BY = registerType("killed_by", Registry.ENTITY_TYPE);
    public static final StatType<Identifier> CUSTOM = registerType("custom", Registry.CUSTOM_STAT);
    public static final Identifier GAMES_LEFT = register("leave_game", StatFormatter.NUMBER);
    public static final Identifier MINUTES_PLAYED = register("play_one_minute", StatFormatter.TIME);
    public static final Identifier TIME_SINCE_DEATH = register("time_since_death", StatFormatter.TIME);
    public static final Identifier TIME_SINCE_REST = register("time_since_rest", StatFormatter.TIME);
    public static final Identifier SNEAK_TIME = register("sneak_time", StatFormatter.TIME);
    public static final Identifier CM_WALKED = register("walk_one_cm", StatFormatter.DISTANCE);
    public static final Identifier CROUCH_ONE_CM = register("crouch_one_cm", StatFormatter.DISTANCE);
    public static final Identifier SPRINT_ONE_CM = register("sprint_one_cm", StatFormatter.DISTANCE);
    public static final Identifier WALK_ON_WATER_ONE_CM = register("walk_on_water_one_cm", StatFormatter.DISTANCE);
    public static final Identifier CM_FALLEN = register("fall_one_cm", StatFormatter.DISTANCE);
    public static final Identifier CM_CLIMB = register("climb_one_cm", StatFormatter.DISTANCE);
    public static final Identifier CM_FLOWN = register("fly_one_cm", StatFormatter.DISTANCE);
    public static final Identifier CM_DIVEN = register("walk_under_water_one_cm", StatFormatter.DISTANCE);
    public static final Identifier CM_MINECART = register("minecart_one_cm", StatFormatter.DISTANCE);
    public static final Identifier CM_SAILED = register("boat_one_cm", StatFormatter.DISTANCE);
    public static final Identifier CM_PIG = register("pig_one_cm", StatFormatter.DISTANCE);
    public static final Identifier CM_HORSE = register("horse_one_cm", StatFormatter.DISTANCE);
    public static final Identifier CM_AVIATED = register("aviate_one_cm", StatFormatter.DISTANCE);
    public static final Identifier CM_SWUM = register("swim_one_cm", StatFormatter.DISTANCE);
    public static final Identifier JUMPS = register("jump", StatFormatter.NUMBER);
    public static final Identifier DROPS = register("drop", StatFormatter.NUMBER);
    public static final Identifier DAMAGE_DEALT = register("damage_dealt", StatFormatter.DIVIDE_BY_TEN);
    public static final Identifier DAMAGE_DEALT_ABSORBED = register("damage_dealt_absorbed", StatFormatter.DIVIDE_BY_TEN);
    public static final Identifier DAMAGE_DEALT_RESISTED = register("damage_dealt_resisted", StatFormatter.DIVIDE_BY_TEN);
    public static final Identifier DAMAGE_TAKEN = register("damage_taken", StatFormatter.DIVIDE_BY_TEN);
    public static final Identifier DAMAGE_BLOCKED_BY_SHIELD = register("damage_blocked_by_shield", StatFormatter.DIVIDE_BY_TEN);
    public static final Identifier DAMAGE_ABSORBED = register("damage_absorbed", StatFormatter.DIVIDE_BY_TEN);
    public static final Identifier DAMAGE_RESISTED = register("damage_resisted", StatFormatter.DIVIDE_BY_TEN);
    public static final Identifier DEATHS = register("deaths", StatFormatter.NUMBER);
    public static final Identifier MOBS_KILLED = register("mob_kills", StatFormatter.NUMBER);
    public static final Identifier ANIMALS_BRED = register("animals_bred", StatFormatter.NUMBER);
    public static final Identifier PLAYERS_KILLED = register("player_kills", StatFormatter.NUMBER);
    public static final Identifier FISH_CAUGHT = register("fish_caught", StatFormatter.NUMBER);
    public static final Identifier TALKED_TO_VILLAGER = register("talked_to_villager", StatFormatter.NUMBER);
    public static final Identifier TRADED_WITH_VILLAGER = register("traded_with_villager", StatFormatter.NUMBER);
    public static final Identifier CAKE_SLICES_EATEN = register("eat_cake_slice", StatFormatter.NUMBER);
    public static final Identifier CAULDRONS_FILLED = register("fill_cauldron", StatFormatter.NUMBER);
    public static final Identifier CAULDRONS_USED = register("use_cauldron", StatFormatter.NUMBER);
    public static final Identifier ARMOR_CLEANED = register("clean_armor", StatFormatter.NUMBER);
    public static final Identifier BANNER_CLEANED = register("clean_banner", StatFormatter.NUMBER);
    public static final Identifier CLEAN_SHULKER_BOX = register("clean_shulker_box", StatFormatter.NUMBER);
    public static final Identifier BREWING_STAND_INTERACTIONS = register("interact_with_brewingstand", StatFormatter.NUMBER);
    public static final Identifier BEACON_INTERACTIONS = register("interact_with_beacon", StatFormatter.NUMBER);
    public static final Identifier DROPPERS_INSPECTED = register("inspect_dropper", StatFormatter.NUMBER);
    public static final Identifier HOPPERS_INSPECTED = register("inspect_hopper", StatFormatter.NUMBER);
    public static final Identifier DISPENSERS_INSPECTED = register("inspect_dispenser", StatFormatter.NUMBER);
    public static final Identifier NOTE_BLOCKS_PLAYED = register("play_noteblock", StatFormatter.NUMBER);
    public static final Identifier NOTE_BLOCKS_TUNED = register("tune_noteblock", StatFormatter.NUMBER);
    public static final Identifier FLOWERS_POTTED = register("pot_flower", StatFormatter.NUMBER);
    public static final Identifier TRAPPED_CHESTS_TRIGGERED = register("trigger_trapped_chest", StatFormatter.NUMBER);
    public static final Identifier ENDER_CHESTS_OPENED = register("open_enderchest", StatFormatter.NUMBER);
    public static final Identifier ITEMS_ENCHANTED = register("enchant_item", StatFormatter.NUMBER);
    public static final Identifier RECORDS_PLAYED = register("play_record", StatFormatter.NUMBER);
    public static final Identifier FURNACE_INTERACTIONS = register("interact_with_furnace", StatFormatter.NUMBER);
    public static final Identifier CRAFTING_TABLE_INTERACTIONS = register("interact_with_crafting_table", StatFormatter.NUMBER);
    public static final Identifier CHESTS_OPENED = register("open_chest", StatFormatter.NUMBER);
    public static final Identifier SLEEP_IN_BED = register("sleep_in_bed", StatFormatter.NUMBER);
    public static final Identifier SHULKER_BOXES_OPENED = register("open_shulker_box", StatFormatter.NUMBER);
    public static final Identifier OPEN_BARREL = register("open_barrel", StatFormatter.NUMBER);
    public static final Identifier INTERACT_WITH_BLAST_FURNACE = register("interact_with_blast_furnace", StatFormatter.NUMBER);
    public static final Identifier INTERACT_WITH_SMOKER = register("interact_with_smoker", StatFormatter.NUMBER);
    public static final Identifier INTERACT_WITH_LECTERN = register("interact_with_lectern", StatFormatter.NUMBER);
    public static final Identifier INTERACT_WITH_CAMPFIRE = register("interact_with_campfire", StatFormatter.NUMBER);
    public static final Identifier INTERACT_WITH_CARTOGRAPHY_TABLE = register("interact_with_cartography_table", StatFormatter.NUMBER);
    public static final Identifier INTERACT_WITH_LOOM = register("interact_with_loom", StatFormatter.NUMBER);
    public static final Identifier INTERACT_WITH_STONECUTTER = register("interact_with_stonecutter", StatFormatter.NUMBER);
    public static final Identifier BELL_RING = register("bell_ring", StatFormatter.NUMBER);
    public static final Identifier RAID_TRIGGER = register("raid_trigger", StatFormatter.NUMBER);
    public static final Identifier RAID_WIN = register("raid_win", StatFormatter.NUMBER);

    private static Identifier register(String string, StatFormatter statFormatter) {
        Identifier identifier = new Identifier(string);
        Registry.register(Registry.CUSTOM_STAT, string, identifier);
        CUSTOM.get(identifier, statFormatter);
        return identifier;
    }

    private static <T> StatType<T> registerType(String string, Registry<T> registry) {
        return Registry.register(Registry.STAT, string, new StatType<>(registry));
    }
}


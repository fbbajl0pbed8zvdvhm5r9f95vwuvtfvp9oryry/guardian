package net.minecraft.stat;

import net.minecraft.block.Block;
import net.minecraft.entity.EntityType;
import net.minecraft.item.Item;
import net.minecraft.resource.Identifier;
import net.minecraft.util.registry.IdRegistry;

public class Stats {
    public static final IdRegistry<Identifier, StatType<?>> BY_KEY = new IdRegistry<>();
    private static final IdRegistry<Identifier, Identifier> f_5596506 = new IdRegistry<>();
    public static final StatType<Block> MINED = registerType("mined", Block.REGISTRY);
    public static final StatType<Item> CRAFTED = registerType("crafted", Item.REGISTRY);
    public static final StatType<Item> USED = registerType("used", Item.REGISTRY);
    public static final StatType<Item> BROKEN = registerType("broken", Item.REGISTRY);
    public static final StatType<Item> PICKED_UP = registerType("picked_up", Item.REGISTRY);
    public static final StatType<Item> DROPPED = registerType("dropped", Item.REGISTRY);
    public static final StatType<EntityType<?>> KILLED = registerType("killed", EntityType.REGISTRY);
    public static final StatType<EntityType<?>> KILLED_BY = registerType("killed_by", EntityType.REGISTRY);
    public static final StatType<Identifier> CUSTOM = registerType("custom", f_5596506);
    public static final Identifier GAMES_LEFT = register("leave_game", StatFormatter.DEFAULT);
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
    public static final Identifier JUMPS = register("jump", StatFormatter.DEFAULT);
    public static final Identifier DROPS = register("drop", StatFormatter.DEFAULT);
    public static final Identifier DAMAGE_DEALT = register("damage_dealt", StatFormatter.DIVIDE_BY_TEN);
    public static final Identifier DAMAGE_TAKEN = register("damage_taken", StatFormatter.DIVIDE_BY_TEN);
    public static final Identifier DEATHS = register("deaths", StatFormatter.DEFAULT);
    public static final Identifier MOBS_KILLED = register("mob_kills", StatFormatter.DEFAULT);
    public static final Identifier ANIMALS_BRED = register("animals_bred", StatFormatter.DEFAULT);
    public static final Identifier PLAYERS_KILLED = register("player_kills", StatFormatter.DEFAULT);
    public static final Identifier FISH_CAUGHT = register("fish_caught", StatFormatter.DEFAULT);
    public static final Identifier TALKED_TO_VILLAGER = register("talked_to_villager", StatFormatter.DEFAULT);
    public static final Identifier TRADED_WITH_VILLAGER = register("traded_with_villager", StatFormatter.DEFAULT);
    public static final Identifier CAKE_SLICES_EATEN = register("eat_cake_slice", StatFormatter.DEFAULT);
    public static final Identifier CAULDRONS_FILLED = register("fill_cauldron", StatFormatter.DEFAULT);
    public static final Identifier CAULDRONS_USED = register("use_cauldron", StatFormatter.DEFAULT);
    public static final Identifier ARMOR_CLEANED = register("clean_armor", StatFormatter.DEFAULT);
    public static final Identifier BANNER_CLEANED = register("clean_banner", StatFormatter.DEFAULT);
    public static final Identifier BREWING_STAND_INTERACTIONS = register("interact_with_brewingstand", StatFormatter.DEFAULT);
    public static final Identifier BEACON_INTERACTIONS = register("interact_with_beacon", StatFormatter.DEFAULT);
    public static final Identifier DROPPERS_INSPECTED = register("inspect_dropper", StatFormatter.DEFAULT);
    public static final Identifier HOPPERS_INSPECTED = register("inspect_hopper", StatFormatter.DEFAULT);
    public static final Identifier DISPENSERS_INSPECTED = register("inspect_dispenser", StatFormatter.DEFAULT);
    public static final Identifier NOTE_BLOCKS_PLAYED = register("play_noteblock", StatFormatter.DEFAULT);
    public static final Identifier NOTE_BLOCKS_TUNED = register("tune_noteblock", StatFormatter.DEFAULT);
    public static final Identifier FLOWERS_POTTED = register("pot_flower", StatFormatter.DEFAULT);
    public static final Identifier TRAPPED_CHESTS_TRIGGERED = register("trigger_trapped_chest", StatFormatter.DEFAULT);
    public static final Identifier ENDER_CHESTS_OPENED = register("open_enderchest", StatFormatter.DEFAULT);
    public static final Identifier ITEMS_ENCHANTED = register("enchant_item", StatFormatter.DEFAULT);
    public static final Identifier RECORDS_PLAYED = register("play_record", StatFormatter.DEFAULT);
    public static final Identifier FURNACE_INTERACTIONS = register("interact_with_furnace", StatFormatter.DEFAULT);
    public static final Identifier CRAFTING_TABLE_INTERACTIONS = register("interact_with_crafting_table", StatFormatter.DEFAULT);
    public static final Identifier CHESTS_OPENED = register("open_chest", StatFormatter.DEFAULT);
    public static final Identifier SLEEP_IN_BED = register("sleep_in_bed", StatFormatter.DEFAULT);
    public static final Identifier SHULKER_BOXES_OPENED = register("open_shulker_box", StatFormatter.DEFAULT);

    private static Identifier register(String string, StatFormatter statFormatter) {
        Identifier identifier = new Identifier(string);
        f_5596506.put(identifier, identifier);
        CUSTOM.get(identifier, statFormatter);
        return identifier;
    }

    private static <T> StatType<T> registerType(String string, IdRegistry<Identifier, T> idRegistry) {
        StatType<T> statType = new StatType<>(idRegistry);
        BY_KEY.put(new Identifier(string), statType);
        return statType;
    }
}


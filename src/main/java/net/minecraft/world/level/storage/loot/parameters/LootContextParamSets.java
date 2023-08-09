package net.minecraft.world.level.storage.loot.parameters;

import com.google.common.collect.BiMap;
import com.google.common.collect.HashBiMap;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Function;
import net.minecraft.resources.ResourceLocation;

public class LootContextParamSets {
    private static final BiMap<ResourceLocation, LootContextParamSet> REGISTRY = HashBiMap.create();
    public static final Codec<LootContextParamSet> CODEC;
    public static final LootContextParamSet EMPTY;
    public static final LootContextParamSet CHEST;
    public static final LootContextParamSet COMMAND;
    public static final LootContextParamSet SELECTOR;
    public static final LootContextParamSet FISHING;
    public static final LootContextParamSet ENTITY;
    public static final LootContextParamSet ARCHAEOLOGY;
    public static final LootContextParamSet GIFT;
    public static final LootContextParamSet PIGLIN_BARTER;
    public static final LootContextParamSet ADVANCEMENT_REWARD;
    public static final LootContextParamSet ADVANCEMENT_ENTITY;
    public static final LootContextParamSet ADVANCEMENT_LOCATION;
    public static final LootContextParamSet ALL_PARAMS;
    public static final LootContextParamSet BLOCK;

    private static LootContextParamSet register(String string, Consumer<LootContextParamSet.Builder> consumer) {
        LootContextParamSet.Builder builder = new LootContextParamSet.Builder();
        consumer.accept(builder);
        LootContextParamSet lootContextParamSet = builder.build();
        ResourceLocation resourceLocation = new ResourceLocation(string);
        LootContextParamSet lootContextParamSet2 = (LootContextParamSet)REGISTRY.put(resourceLocation, lootContextParamSet);
        if (lootContextParamSet2 != null) {
            throw new IllegalStateException("Loot table parameter set " + resourceLocation + " is already registered");
        } else {
            return lootContextParamSet;
        }
    }

    static {
        Codec var10000 = ResourceLocation.CODEC;
        Function var10001 = (resourceLocation) -> {
            return (DataResult)Optional.ofNullable((LootContextParamSet)REGISTRY.get(resourceLocation)).map(DataResult::success).orElseGet(() -> {
                return DataResult.error(() -> {
                    return "No parameter set exists with id: '" + resourceLocation + "'";
                });
            });
        };
        BiMap var10002 = REGISTRY.inverse();
        Objects.requireNonNull(var10002);
        CODEC = var10000.comapFlatMap(var10001, var10002::get);
        EMPTY = register("empty", (builder) -> {
        });
        CHEST = register("chest", (builder) -> {
            builder.required(LootContextParams.ORIGIN).optional(LootContextParams.THIS_ENTITY);
        });
        COMMAND = register("command", (builder) -> {
            builder.required(LootContextParams.ORIGIN).optional(LootContextParams.THIS_ENTITY);
        });
        SELECTOR = register("selector", (builder) -> {
            builder.required(LootContextParams.ORIGIN).required(LootContextParams.THIS_ENTITY);
        });
        FISHING = register("fishing", (builder) -> {
            builder.required(LootContextParams.ORIGIN).required(LootContextParams.TOOL).optional(LootContextParams.THIS_ENTITY);
        });
        ENTITY = register("entity", (builder) -> {
            builder.required(LootContextParams.THIS_ENTITY).required(LootContextParams.ORIGIN).required(LootContextParams.DAMAGE_SOURCE).optional(LootContextParams.KILLER_ENTITY).optional(LootContextParams.DIRECT_KILLER_ENTITY).optional(LootContextParams.LAST_DAMAGE_PLAYER);
        });
        ARCHAEOLOGY = register("archaeology", (builder) -> {
            builder.required(LootContextParams.ORIGIN).optional(LootContextParams.THIS_ENTITY);
        });
        GIFT = register("gift", (builder) -> {
            builder.required(LootContextParams.ORIGIN).required(LootContextParams.THIS_ENTITY);
        });
        PIGLIN_BARTER = register("barter", (builder) -> {
            builder.required(LootContextParams.THIS_ENTITY);
        });
        ADVANCEMENT_REWARD = register("advancement_reward", (builder) -> {
            builder.required(LootContextParams.THIS_ENTITY).required(LootContextParams.ORIGIN);
        });
        ADVANCEMENT_ENTITY = register("advancement_entity", (builder) -> {
            builder.required(LootContextParams.THIS_ENTITY).required(LootContextParams.ORIGIN);
        });
        ADVANCEMENT_LOCATION = register("advancement_location", (builder) -> {
            builder.required(LootContextParams.THIS_ENTITY).required(LootContextParams.ORIGIN).required(LootContextParams.TOOL).required(LootContextParams.BLOCK_STATE);
        });
        ALL_PARAMS = register("generic", (builder) -> {
            builder.required(LootContextParams.THIS_ENTITY).required(LootContextParams.LAST_DAMAGE_PLAYER).required(LootContextParams.DAMAGE_SOURCE).required(LootContextParams.KILLER_ENTITY).required(LootContextParams.DIRECT_KILLER_ENTITY).required(LootContextParams.ORIGIN).required(LootContextParams.BLOCK_STATE).required(LootContextParams.BLOCK_ENTITY).required(LootContextParams.TOOL).required(LootContextParams.EXPLOSION_RADIUS);
        });
        BLOCK = register("block", (builder) -> {
            builder.required(LootContextParams.BLOCK_STATE).required(LootContextParams.ORIGIN).required(LootContextParams.TOOL).optional(LootContextParams.THIS_ENTITY).optional(LootContextParams.BLOCK_ENTITY).optional(LootContextParams.EXPLOSION_RADIUS);
        });
    }
}


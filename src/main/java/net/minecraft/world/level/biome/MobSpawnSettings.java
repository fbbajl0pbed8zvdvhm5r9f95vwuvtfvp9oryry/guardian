package net.minecraft.world.level.biome;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.mojang.datafixers.util.Function4;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.function.BiFunction;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.core.Registry;
import net.minecraft.util.StringRepresentable;
import net.minecraft.util.WeighedRandom;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class MobSpawnSettings {
    public static final Logger LOGGER = LogManager.getLogger();
    public static final MobSpawnSettings EMPTY = new MobSpawnSettings(0.1F, (Map)Stream.of(MobCategory.values()).collect(ImmutableMap.toImmutableMap((mobCategory) -> {
        return mobCategory;
    }, (mobCategory) -> {
        return ImmutableList.of();
    })), ImmutableMap.of(), false);
    public static final MapCodec<MobSpawnSettings> CODEC = RecordCodecBuilder.mapCodec((instance) -> {
        RecordCodecBuilder var10001 = Codec.floatRange(0.0F, 0.9999999F).optionalFieldOf("creature_spawn_probability", 0.1F).forGetter((mobSpawnSettings) -> {
            return mobSpawnSettings.creatureGenerationProbability;
        });
        Codec var10002 = MobCategory.CODEC;
        Codec var10003 = MobSpawnSettings.SpawnerData.CODEC.listOf();
        Logger var10005 = LOGGER;
        var10005.getClass();
        return instance.group(var10001, Codec.simpleMap(var10002, var10003.promotePartial(Util.prefix("Spawn data: ", var10005::error)), StringRepresentable.keys(MobCategory.values())).fieldOf("spawners").forGetter((mobSpawnSettings) -> {
            return mobSpawnSettings.spawners;
        }), Codec.simpleMap(Registry.ENTITY_TYPE, MobSpawnSettings.MobSpawnCost.CODEC, Registry.ENTITY_TYPE).fieldOf("spawn_costs").forGetter((mobSpawnSettings) -> {
            return mobSpawnSettings.mobSpawnCosts;
        }), Codec.BOOL.fieldOf("player_spawn_friendly").orElse(false).forGetter(MobSpawnSettings::playerSpawnFriendly)).apply(instance, (Function4)(MobSpawnSettings::new));
    });
    private final float creatureGenerationProbability;
    private final Map<MobCategory, List<SpawnerData>> spawners;
    private final Map<EntityType<?>, MobSpawnCost> mobSpawnCosts;
    private final boolean playerSpawnFriendly;

    private MobSpawnSettings(float f, Map<MobCategory, List<SpawnerData>> map, Map<EntityType<?>, MobSpawnCost> map2, boolean bl) {
        this.creatureGenerationProbability = f;
        this.spawners = map;
        this.mobSpawnCosts = map2;
        this.playerSpawnFriendly = bl;
    }

    public List<SpawnerData> getMobs(MobCategory mobCategory) {
        return (List)this.spawners.getOrDefault(mobCategory, ImmutableList.of());
    }

    @Nullable
    public MobSpawnCost getMobSpawnCost(EntityType<?> entityType) {
        return (MobSpawnCost)this.mobSpawnCosts.get(entityType);
    }

    public float getCreatureProbability() {
        return this.creatureGenerationProbability;
    }

    public boolean playerSpawnFriendly() {
        return this.playerSpawnFriendly;
    }

    public static class Builder {
        private final Map<MobCategory, List<SpawnerData>> spawners = (Map)Stream.of(MobCategory.values()).collect(ImmutableMap.toImmutableMap((mobCategory) -> {
            return mobCategory;
        }, (mobCategory) -> {
            return Lists.newArrayList();
        }));
        private final Map<EntityType<?>, MobSpawnCost> mobSpawnCosts = Maps.newLinkedHashMap();
        private float creatureGenerationProbability = 0.1F;
        private boolean playerCanSpawn;

        public Builder addSpawn(MobCategory mobCategory, SpawnerData spawnerData) {
            ((List)this.spawners.get(mobCategory)).add(spawnerData);
            return this;
        }

        public Builder addMobCharge(EntityType<?> entityType, double d, double e) {
            this.mobSpawnCosts.put(entityType, new MobSpawnCost(e, d));
            return this;
        }

        public Builder creatureGenerationProbability(float f) {
            this.creatureGenerationProbability = f;
            return this;
        }

        public Builder setPlayerCanSpawn() {
            this.playerCanSpawn = true;
            return this;
        }

        public MobSpawnSettings build() {
            return new MobSpawnSettings(this.creatureGenerationProbability, (Map)this.spawners.entrySet().stream().collect(ImmutableMap.toImmutableMap(Map.Entry::getKey, (entry) -> {
                return ImmutableList.copyOf((Collection)entry.getValue());
            })), ImmutableMap.copyOf(this.mobSpawnCosts), this.playerCanSpawn);
        }
    }

    public static class MobSpawnCost {
        public static final Codec<MobSpawnCost> CODEC = RecordCodecBuilder.create((instance) -> {
            return instance.group(Codec.DOUBLE.fieldOf("energy_budget").forGetter((mobSpawnCost) -> {
                return mobSpawnCost.energyBudget;
            }), Codec.DOUBLE.fieldOf("charge").forGetter((mobSpawnCost) -> {
                return mobSpawnCost.charge;
            })).apply(instance, (BiFunction)(MobSpawnCost::new));
        });
        private final double energyBudget;
        private final double charge;

        private MobSpawnCost(double d, double e) {
            this.energyBudget = d;
            this.charge = e;
        }

        public double getEnergyBudget() {
            return this.energyBudget;
        }

        public double getCharge() {
            return this.charge;
        }
    }

    public static class SpawnerData extends WeighedRandom.WeighedRandomItem {
        public static final Codec<SpawnerData> CODEC = RecordCodecBuilder.create((instance) -> {
            return instance.group(Registry.ENTITY_TYPE.fieldOf("type").forGetter((spawnerData) -> {
                return spawnerData.type;
            }), Codec.INT.fieldOf("weight").forGetter((spawnerData) -> {
                return spawnerData.weight;
            }), Codec.INT.fieldOf("minCount").forGetter((spawnerData) -> {
                return spawnerData.minCount;
            }), Codec.INT.fieldOf("maxCount").forGetter((spawnerData) -> {
                return spawnerData.maxCount;
            })).apply(instance, (Function4)(SpawnerData::new));
        });
        public final EntityType<?> type;
        public final int minCount;
        public final int maxCount;

        public SpawnerData(EntityType<?> entityType, int i, int j, int k) {
            super(i);
            this.type = entityType.getCategory() == MobCategory.MISC ? EntityType.PIG : entityType;
            this.minCount = j;
            this.maxCount = k;
        }

        public String toString() {
            return EntityType.getKey(this.type) + "*(" + this.minCount + "-" + this.maxCount + "):" + this.weight;
        }
    }
}


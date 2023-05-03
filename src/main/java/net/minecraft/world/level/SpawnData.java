package net.minecraft.world.level;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import java.util.function.BiFunction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.InclusiveRange;
import net.minecraft.util.random.SimpleWeightedRandomList;

public record SpawnData(CompoundTag entityToSpawn, Optional<CustomSpawnRules> customSpawnRules) {
    public static final String ENTITY_TAG = "entity";
    public static final Codec<SpawnData> CODEC = RecordCodecBuilder.create((instance) -> {
        return instance.group(CompoundTag.CODEC.fieldOf("entity").forGetter((spawnData) -> {
            return spawnData.entityToSpawn;
        }), SpawnData.CustomSpawnRules.CODEC.optionalFieldOf("custom_spawn_rules").forGetter((spawnData) -> {
            return spawnData.customSpawnRules;
        })).apply(instance, (BiFunction)(SpawnData::new));
    });
    public static final Codec<SimpleWeightedRandomList<SpawnData>> LIST_CODEC;

    public SpawnData() {
        this(new CompoundTag(), Optional.empty());
    }

    public SpawnData(CompoundTag compoundTag, Optional<CustomSpawnRules> optional) {
        if (compoundTag.contains("id")) {
            ResourceLocation resourceLocation = ResourceLocation.tryParse(compoundTag.getString("id"));
            if (resourceLocation != null) {
                compoundTag.putString("id", resourceLocation.toString());
            } else {
                compoundTag.remove("id");
            }
        }

        this.entityToSpawn = compoundTag;
        this.customSpawnRules = optional;
    }

    public CompoundTag getEntityToSpawn() {
        return this.entityToSpawn;
    }

    public Optional<CustomSpawnRules> getCustomSpawnRules() {
        return this.customSpawnRules;
    }

    public CompoundTag entityToSpawn() {
        return this.entityToSpawn;
    }

    public Optional<CustomSpawnRules> customSpawnRules() {
        return this.customSpawnRules;
    }

    static {
        LIST_CODEC = SimpleWeightedRandomList.wrappedCodecAllowingEmpty(CODEC);
    }

    public static record CustomSpawnRules(InclusiveRange<Integer> blockLightLimit, InclusiveRange<Integer> skyLightLimit) {
        private static final InclusiveRange<Integer> LIGHT_RANGE = new InclusiveRange(0, 15);
        public static final Codec<CustomSpawnRules> CODEC = RecordCodecBuilder.create((instance) -> {
            return instance.group(lightLimit("block_light_limit").forGetter((customSpawnRules) -> {
                return customSpawnRules.blockLightLimit;
            }), lightLimit("sky_light_limit").forGetter((customSpawnRules) -> {
                return customSpawnRules.skyLightLimit;
            })).apply(instance, (BiFunction)(CustomSpawnRules::new));
        });

        public CustomSpawnRules(InclusiveRange<Integer> inclusiveRange, InclusiveRange<Integer> inclusiveRange2) {
            this.blockLightLimit = inclusiveRange;
            this.skyLightLimit = inclusiveRange2;
        }

        private static DataResult<InclusiveRange<Integer>> checkLightBoundaries(InclusiveRange<Integer> inclusiveRange) {
            return !LIGHT_RANGE.contains(inclusiveRange) ? DataResult.error(() -> {
                return "Light values must be withing range " + LIGHT_RANGE;
            }) : DataResult.success(inclusiveRange);
        }

        private static MapCodec<InclusiveRange<Integer>> lightLimit(String string) {
            return ExtraCodecs.validate(InclusiveRange.INT.optionalFieldOf(string, LIGHT_RANGE), CustomSpawnRules::checkLightBoundaries);
        }

        public InclusiveRange<Integer> blockLightLimit() {
            return this.blockLightLimit;
        }

        public InclusiveRange<Integer> skyLightLimit() {
            return this.skyLightLimit;
        }
    }
}


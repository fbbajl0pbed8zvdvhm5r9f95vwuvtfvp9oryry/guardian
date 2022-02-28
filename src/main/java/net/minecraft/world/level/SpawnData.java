package net.minecraft.world.level;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.Util;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.InclusiveRange;
import net.minecraft.util.random.SimpleWeightedRandomList;

public record SpawnData(CompoundTag entityToSpawn, Optional<SpawnData.CustomSpawnRules> customSpawnRules) {
    public static final Codec<SpawnData> CODEC = RecordCodecBuilder.create(
        codec -> codec.group(
                CompoundTag.CODEC.fieldOf("entity").forGetter(data -> data.entityToSpawn),
                SpawnData.CustomSpawnRules.CODEC.optionalFieldOf("custom_spawn_rules").forGetter(data -> data.customSpawnRules)
            )
            .apply(codec, SpawnData::new)
    );
    public static final Codec<SimpleWeightedRandomList<SpawnData>> LIST_CODEC = SimpleWeightedRandomList.wrappedCodecAllowingEmpty(CODEC);
    public static final String DEFAULT_TYPE = "minecraft:pig";

    public SpawnData() {
        this(Util.make(new CompoundTag(), tag -> tag.putString("id", "minecraft:pig")), Optional.empty());
    }

    public SpawnData {
        ResourceLocation resourceLocation = ResourceLocation.tryParse(entityToSpawn.getString("id"));
        entityToSpawn.putString("id", resourceLocation != null ? resourceLocation.toString() : "minecraft:pig");
    }

    public CompoundTag getEntityToSpawn() {
        return this.entityToSpawn;
    }

    public Optional<SpawnData.CustomSpawnRules> getCustomSpawnRules() {
        return this.customSpawnRules;
    }

    public record CustomSpawnRules(InclusiveRange<Integer> blockLightLimit, InclusiveRange<Integer> skyLightLimit) {
        private static final InclusiveRange<Integer> LIGHT_RANGE = new InclusiveRange<>(0, 15);
        public static final Codec<SpawnData.CustomSpawnRules> CODEC = RecordCodecBuilder.create(
            codec -> codec.group(
                    InclusiveRange.INT
                        .optionalFieldOf("block_light_limit", LIGHT_RANGE)
                        .flatXmap(SpawnData.CustomSpawnRules::checkLightBoundaries, SpawnData.CustomSpawnRules::checkLightBoundaries)
                        .forGetter(rules -> rules.blockLightLimit),
                    InclusiveRange.INT
                        .optionalFieldOf("sky_light_limit", LIGHT_RANGE)
                        .flatXmap(SpawnData.CustomSpawnRules::checkLightBoundaries, SpawnData.CustomSpawnRules::checkLightBoundaries)
                        .forGetter(rules -> rules.skyLightLimit)
                )
                .apply(codec, SpawnData.CustomSpawnRules::new)
        );

        private static DataResult<InclusiveRange<Integer>> checkLightBoundaries(InclusiveRange<Integer> lightValues) {
            return !LIGHT_RANGE.contains(lightValues) ? DataResult.error("Light values must be withing range " + LIGHT_RANGE) : DataResult.success(lightValues);
        }
    }
}


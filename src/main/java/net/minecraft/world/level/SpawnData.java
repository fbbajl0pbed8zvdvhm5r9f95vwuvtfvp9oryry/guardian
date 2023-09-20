package net.minecraft.world.level;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.InclusiveRange;
import net.minecraft.util.random.SimpleWeightedRandomList;

public record SpawnData(CompoundTag entityToSpawn, Optional<SpawnData.CustomSpawnRules> customSpawnRules) {
    public static final String ENTITY_TAG = "entity";
    public static final Codec<SpawnData> CODEC = RecordCodecBuilder.create(
        instance -> instance.group(
                CompoundTag.CODEC.fieldOf("entity").forGetter(data -> data.entityToSpawn),
                SpawnData.CustomSpawnRules.CODEC.optionalFieldOf("custom_spawn_rules").forGetter(data -> data.customSpawnRules)
            )
            .apply(instance, SpawnData::new)
    );
    public static final Codec<SimpleWeightedRandomList<SpawnData>> LIST_CODEC = SimpleWeightedRandomList.wrappedCodecAllowingEmpty(CODEC);

    public SpawnData() {
        this(new CompoundTag(), Optional.empty());
    }

    public SpawnData(CompoundTag entityToSpawn, Optional<SpawnData.CustomSpawnRules> customSpawnRules) {
        if (entityToSpawn.contains("id")) {
            ResourceLocation resourceLocation = ResourceLocation.tryParse(entityToSpawn.getString("id"));
            if (resourceLocation != null) {
                entityToSpawn.putString("id", resourceLocation.toString());
            } else {
                entityToSpawn.remove("id");
            }
        }

        this.entityToSpawn = entityToSpawn;
        this.customSpawnRules = customSpawnRules;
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
            instance -> instance.group(
                    lightLimit("block_light_limit").forGetter(rules -> rules.blockLightLimit),
                    lightLimit("sky_light_limit").forGetter(customSpawnRules -> customSpawnRules.skyLightLimit)
                )
                .apply(instance, SpawnData.CustomSpawnRules::new)
        );

        private static DataResult<InclusiveRange<Integer>> checkLightBoundaries(InclusiveRange<Integer> lightValues) {
            return !LIGHT_RANGE.contains(lightValues)
                ? DataResult.error(() -> "Light values must be withing range " + LIGHT_RANGE)
                : DataResult.success(lightValues);
        }

        private static MapCodec<InclusiveRange<Integer>> lightLimit(String fieldName) {
            return ExtraCodecs.validate(InclusiveRange.INT.optionalFieldOf(fieldName, LIGHT_RANGE), SpawnData.CustomSpawnRules::checkLightBoundaries);
        }
    }
}


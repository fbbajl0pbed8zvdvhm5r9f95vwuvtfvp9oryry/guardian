package net.minecraft.world.level.levelgen.structure;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.function.BiFunction;
import javax.annotation.Nullable;
import net.minecraft.util.StringRepresentable;
import net.minecraft.util.random.WeightedRandomList;
import net.minecraft.world.level.biome.MobSpawnSettings;

public record StructureSpawnOverride(BoundingBoxType boundingBox, WeightedRandomList<MobSpawnSettings.SpawnerData> spawns) {
    public static final Codec<StructureSpawnOverride> CODEC = RecordCodecBuilder.create((instance) -> {
        return instance.group(StructureSpawnOverride.BoundingBoxType.CODEC.fieldOf("bounding_box").forGetter(StructureSpawnOverride::boundingBox), WeightedRandomList.codec(MobSpawnSettings.SpawnerData.CODEC).fieldOf("spawns").forGetter(StructureSpawnOverride::spawns)).apply(instance, (BiFunction)(StructureSpawnOverride::new));
    });

    public StructureSpawnOverride(BoundingBoxType boundingBoxType, WeightedRandomList<MobSpawnSettings.SpawnerData> weightedRandomList) {
        this.boundingBox = boundingBoxType;
        this.spawns = weightedRandomList;
    }

    public BoundingBoxType boundingBox() {
        return this.boundingBox;
    }

    public WeightedRandomList<MobSpawnSettings.SpawnerData> spawns() {
        return this.spawns;
    }

    public static enum BoundingBoxType implements StringRepresentable {
        PIECE("piece"),
        STRUCTURE("full");

        public static final BoundingBoxType[] VALUES = values();
        public static final Codec<BoundingBoxType> CODEC = StringRepresentable.fromEnum(() -> {
            return VALUES;
        }, BoundingBoxType::byName);
        private final String id;

        private BoundingBoxType(String string) {
            this.id = string;
        }

        public String getSerializedName() {
            return this.id;
        }

        @Nullable
        public static BoundingBoxType byName(@Nullable String string) {
            if (string == null) {
                return null;
            } else {
                BoundingBoxType[] var1 = VALUES;
                int var2 = var1.length;

                for(int var3 = 0; var3 < var2; ++var3) {
                    BoundingBoxType boundingBoxType = var1[var3];
                    if (boundingBoxType.id.equals(string)) {
                        return boundingBoxType;
                    }
                }

                return null;
            }
        }
    }
}


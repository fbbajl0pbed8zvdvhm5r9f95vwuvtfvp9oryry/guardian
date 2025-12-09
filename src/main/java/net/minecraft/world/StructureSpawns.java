package net.minecraft.world;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.StringIdentifiable;
import net.minecraft.util.collection.WeightedPool;
import net.minecraft.world.biome.SpawnSettings;

public record StructureSpawns(StructureSpawns.BoundingBox boundingBox, WeightedPool<SpawnSettings.SpawnEntry> spawns) {
    public static final Codec<StructureSpawns> CODEC = RecordCodecBuilder.create(
        instance -> instance.group(
                StructureSpawns.BoundingBox.CODEC.fieldOf("bounding_box").forGetter(StructureSpawns::boundingBox),
                WeightedPool.createCodec(SpawnSettings.SpawnEntry.CODEC).fieldOf("spawns").forGetter(StructureSpawns::spawns)
            )
            .apply(instance, StructureSpawns::new)
    );

    public enum BoundingBox implements StringIdentifiable {
        PIECE("piece"),
        STRUCTURE("full");

        public static final Codec<StructureSpawns.BoundingBox> CODEC = StringIdentifiable.createCodec(StructureSpawns.BoundingBox::values);
        private final String name;

        BoundingBox(final String name) {
            this.name = name;
        }

        @Override
        public String asString() {
            return this.name;
        }
    }
}


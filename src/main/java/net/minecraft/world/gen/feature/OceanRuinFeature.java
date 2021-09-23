package net.minecraft.world.gen.feature;

import com.mojang.serialization.Codec;
import java.util.Arrays;
import java.util.Map;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import net.minecraft.class_6622;
import net.minecraft.class_6626;
import net.minecraft.structure.OceanRuinGenerator;
import net.minecraft.util.BlockRotation;
import net.minecraft.util.StringIdentifiable;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.Heightmap;

public class OceanRuinFeature extends StructureFeature<OceanRuinFeatureConfig> {
    public OceanRuinFeature(Codec<OceanRuinFeatureConfig> codec) {
        super(codec, OceanRuinFeature::method_38700);
    }

    private static void method_38700(class_6626 structurePiecesHolder, OceanRuinFeatureConfig oceanRuinFeatureConfig, class_6622.class_6623 record) {
        if (record.method_38707(Heightmap.Type.OCEAN_FLOOR_WG)) {
            BlockPos blockPos = new BlockPos(record.chunkPos().getStartX(), 90, record.chunkPos().getStartZ());
            BlockRotation blockRotation = BlockRotation.random(record.random());
            OceanRuinGenerator.addPieces(record.structureManager(), blockPos, blockRotation, structurePiecesHolder, record.random(), oceanRuinFeatureConfig);
        }
    }

    public enum BiomeType implements StringIdentifiable {
        WARM("warm"),
        COLD("cold");

        public static final Codec<OceanRuinFeature.BiomeType> CODEC = StringIdentifiable.createCodec(
            OceanRuinFeature.BiomeType::values, OceanRuinFeature.BiomeType::byName
        );
        private static final Map<String, OceanRuinFeature.BiomeType> BY_NAME = Arrays.stream(values())
            .collect(Collectors.toMap(OceanRuinFeature.BiomeType::getName, biomeType -> (OceanRuinFeature.BiomeType)biomeType));
        private final String name;

        BiomeType(String name) {
            this.name = name;
        }

        public String getName() {
            return this.name;
        }

        @Nullable
        public static OceanRuinFeature.BiomeType byName(String name) {
            return BY_NAME.get(name);
        }

        @Override
        public String asString() {
            return this.name;
        }
    }
}


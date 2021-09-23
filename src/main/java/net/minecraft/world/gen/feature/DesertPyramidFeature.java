package net.minecraft.world.gen.feature;

import com.mojang.serialization.Codec;
import net.minecraft.class_6622;
import net.minecraft.class_6626;
import net.minecraft.structure.DesertTempleGenerator;
import net.minecraft.world.Heightmap;

public class DesertPyramidFeature extends StructureFeature<DefaultFeatureConfig> {
    public DesertPyramidFeature(Codec<DefaultFeatureConfig> codec) {
        super(codec, DesertPyramidFeature::method_38673);
    }

    private static void method_38673(class_6626 structurePiecesHolder, DefaultFeatureConfig defaultFeatureConfig, class_6622.class_6623 record) {
        if (record.method_38707(Heightmap.Type.WORLD_SURFACE_WG)) {
            if (record.method_38705(21, 21) >= record.chunkGenerator().getSeaLevel()) {
                structurePiecesHolder.addPiece(new DesertTempleGenerator(record.random(), record.chunkPos().getStartX(), record.chunkPos().getStartZ()));
            }
        }
    }
}


package net.minecraft.world.gen.feature;

import java.util.Map;
import java.util.Optional;
import net.minecraft.class_7147$class_7148;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.structure.StructurePiecesCollector;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.registry.RegistryEntryList;
import net.minecraft.world.Heightmap;
import net.minecraft.world.StructureSpawns;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.gen.GenerationStep;

public abstract class BasicTempleStructureFeature extends StructureFeature {
    private final class_7147$class_7148 field_37741;
    private int field_37742;
    private int field_37743;

    protected BasicTempleStructureFeature(
        class_7147$class_7148 lvt1,
        int i,
        int j,
        RegistryEntryList<Biome> validBiomes,
        Map<SpawnGroup, StructureSpawns> structureSpawns,
        GenerationStep.Feature featureGenerationStep,
        boolean bl
    ) {
        super(validBiomes, structureSpawns, featureGenerationStep, bl);
        this.field_37741 = lvt1;
        this.field_37742 = i;
        this.field_37743 = j;
    }

    @Override
    public Optional<StructureFeature.class_7150> method_38676(StructureFeature.class_7149 record) {
        return method_41610(record, this.field_37742, this.field_37743) < record.chunkGenerator().getSeaLevel()
            ? Optional.empty()
            : method_41612(record, Heightmap.Type.WORLD_SURFACE_WG, structurePiecesCollector -> this.method_41606(structurePiecesCollector, record));
    }

    private void method_41606(StructurePiecesCollector structurePiecesCollector, StructureFeature.class_7149 record) {
        ChunkPos chunkPos = record.chunkPos();
        structurePiecesCollector.addPiece(this.field_37741.construct(record.random(), chunkPos.getStartX(), chunkPos.getStartZ()));
    }
}


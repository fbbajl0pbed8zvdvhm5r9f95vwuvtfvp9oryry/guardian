package net.minecraft.world.gen.feature;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.structure.StrongholdGenerator;
import net.minecraft.structure.StructurePiece;
import net.minecraft.structure.StructurePiecesCollector;
import net.minecraft.structure.StructureType;
import net.minecraft.util.registry.RegistryEntryList;
import net.minecraft.world.StructureSpawns;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.gen.GenerationStep;

public class StrongholdFeature extends StructureFeature {
    public static final Codec<StrongholdFeature> CODEC = RecordCodecBuilder.create(instance -> method_41608(instance).apply(instance, StrongholdFeature::new));

    public StrongholdFeature(RegistryEntryList<Biome> registryEntryList, Map<SpawnGroup, StructureSpawns> map, GenerationStep.Feature feature, boolean bl) {
        super(registryEntryList, map, feature, bl);
    }

    @Override
    public Optional<StructureFeature.class_7150> method_38676(StructureFeature.class_7149 record) {
        return Optional.of(
            new StructureFeature.class_7150(record.chunkPos().getStartPos(), structurePiecesCollector -> method_41691(structurePiecesCollector, record))
        );
    }

    private static void method_41691(StructurePiecesCollector structurePiecesCollector, StructureFeature.class_7149 record) {
        int i = 0;

        StrongholdGenerator.Start start;
        do {
            structurePiecesCollector.clear();
            record.random().setCarverSeed(record.seed() + i++, record.chunkPos().x, record.chunkPos().z);
            StrongholdGenerator.init();
            start = new StrongholdGenerator.Start(record.random(), record.chunkPos().getOffsetX(2), record.chunkPos().getOffsetZ(2));
            structurePiecesCollector.addPiece(start);
            start.fillOpenings(start, structurePiecesCollector, record.random());
            List<StructurePiece> list = start.pieces;

            while (!list.isEmpty()) {
                int j = record.random().nextInt(list.size());
                StructurePiece structurePiece = list.remove(j);
                structurePiece.fillOpenings(start, structurePiecesCollector, record.random());
            }

            structurePiecesCollector.shiftInto(record.chunkGenerator().getSeaLevel(), record.chunkGenerator().getMinimumY(), record.random(), 10);
        } while (structurePiecesCollector.isEmpty() || start.portalRoom == null);
    }

    @Override
    public StructureType<?> getType() {
        return StructureType.STRONGHOLD;
    }
}


package net.minecraft.world.gen.feature;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Map;
import java.util.Optional;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.structure.BuriedTreasureGenerator;
import net.minecraft.structure.StructurePiecesCollector;
import net.minecraft.structure.StructureType;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.registry.RegistryEntryList;
import net.minecraft.world.Heightmap;
import net.minecraft.world.StructureSpawns;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.gen.GenerationStep;

public class BuriedTreasureFeature extends StructureFeature {
    public static final Codec<BuriedTreasureFeature> CODEC = RecordCodecBuilder.create(
        instance -> method_41608(instance).apply(instance, BuriedTreasureFeature::new)
    );

    public BuriedTreasureFeature(RegistryEntryList<Biome> registryEntryList, Map<SpawnGroup, StructureSpawns> map, GenerationStep.Feature feature, boolean bl) {
        super(registryEntryList, map, feature, bl);
    }

    @Override
    public Optional<StructureFeature.class_7150> method_38676(StructureFeature.class_7149 record) {
        return method_41612(record, Heightmap.Type.OCEAN_FLOOR_WG, structurePiecesCollector -> addPieces(structurePiecesCollector, record));
    }

    private static void addPieces(StructurePiecesCollector collector, StructureFeature.class_7149 record) {
        BlockPos blockPos = new BlockPos(record.chunkPos().getOffsetX(9), 90, record.chunkPos().getOffsetZ(9));
        collector.addPiece(new BuriedTreasureGenerator.Piece(blockPos));
    }

    @Override
    public StructureType<?> getType() {
        return StructureType.BURIED_TREASURE;
    }
}


package net.minecraft.structure.pool;

import java.util.List;
import java.util.Random;
import net.minecraft.class_3778$class_4182;
import net.minecraft.structure.PoolStructurePiece;
import net.minecraft.structure.StructureFeatures;
import net.minecraft.structure.StructureManager;
import net.minecraft.structure.StructurePiece;
import net.minecraft.util.BlockRotation;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.gen.chunk.ChunkGenerator;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class StructurePoolBasedGenerator {
    private static final Logger LOGGER = LogManager.getLogger();
    public static final StructurePoolRegistry REGISTRY = new StructurePoolRegistry();

    public static void addPieces(
        Identifier startPoolId,
        int size,
        StructurePoolBasedGenerator.PieceFactory pieceFactory,
        ChunkGenerator<?> chunkGenerator,
        StructureManager structureManager,
        BlockPos pos,
        List<StructurePiece> pieces,
        Random random
    ) {
        StructureFeatures.initialize();
        new class_3778$class_4182(startPoolId, size, pieceFactory, chunkGenerator, structureManager, pos, pieces, random);
    }

    static {
        REGISTRY.add(StructurePool.EMPTY);
    }

    public interface PieceFactory {
        PoolStructurePiece create(
            StructureManager structureManager,
            StructurePoolElement structurePoolElement,
            BlockPos blockPos,
            int i,
            BlockRotation blockRotation,
            BlockBox blockBox
        );
    }
}


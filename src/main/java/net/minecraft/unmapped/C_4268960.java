package net.minecraft.unmapped;

import java.util.List;
import net.minecraft.block.BlockRotation;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.chunk.AbstractChunkGenerator;
import net.minecraft.world.gen.WorldGenRandom;
import net.minecraft.world.gen.structure.StructureBox;
import net.minecraft.world.gen.structure.StructurePiece;
import net.minecraft.world.gen.structure.template.StructureManager;

public class C_4268960 {
    public static void m_1907360(
        AbstractChunkGenerator<?> abstractChunkGenerator,
        StructureManager structureManager,
        BlockPos blockPos,
        List<StructurePiece> list,
        WorldGenRandom worldGenRandom,
        C_3146632 c_3146632
    ) {
        C_1658361.m_8394232();
        C_2175867.m_1208987();
        C_8254487.m_2742110();
        C_8196505.m_2547458();
        C_8464022.m_0888822();
        C_6738509.m_2964124(
            c_3146632.f_6118841, c_3146632.f_5471751, C_4268960.C_6104376::new, abstractChunkGenerator, structureManager, blockPos, list, worldGenRandom
        );
    }

    public static class C_6104376 extends C_5110042 {
        public C_6104376(
            StructureManager structureManager, C_3694724 c_3694724, BlockPos blockPos, int i, BlockRotation blockRotation, StructureBox structureBox
        ) {
            super(C_5169260.f_6518443, structureManager, c_3694724, blockPos, i, blockRotation, structureBox);
        }

        public C_6104376(StructureManager structureManager, NbtCompound nbtCompound) {
            super(structureManager, nbtCompound, C_5169260.f_6518443);
        }
    }
}


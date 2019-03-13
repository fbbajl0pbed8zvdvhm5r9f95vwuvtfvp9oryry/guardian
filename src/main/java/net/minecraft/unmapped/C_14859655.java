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

public class C_14859655 {
    public static void m_63905590(
        AbstractChunkGenerator<?> abstractChunkGenerator,
        StructureManager structureManager,
        BlockPos blockPos,
        List<StructurePiece> list,
        WorldGenRandom worldGenRandom,
        C_72373046 c_72373046
    ) {
        C_96172760.m_54160792();
        C_99168861.m_86631171();
        C_13661200.m_95098985();
        C_91218276.m_43852205();
        C_84744258.m_27599145();
        C_51272023.m_00687008(
            c_72373046.f_05545296, c_72373046.f_87494105, C_14859655.C_32401198::new, abstractChunkGenerator, structureManager, blockPos, list, worldGenRandom
        );
    }

    public static class C_32401198 extends C_11783614 {
        public C_32401198(
            StructureManager structureManager, C_63984096 c_63984096, BlockPos blockPos, int i, BlockRotation blockRotation, StructureBox structureBox
        ) {
            super(C_16447690.f_13037250, structureManager, c_63984096, blockPos, i, blockRotation, structureBox);
        }

        public C_32401198(StructureManager structureManager, NbtCompound nbtCompound) {
            super(structureManager, nbtCompound, C_16447690.f_13037250);
        }
    }
}


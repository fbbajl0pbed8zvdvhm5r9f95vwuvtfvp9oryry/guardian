package net.minecraft.unmapped;

import com.mojang.datafixers.Dynamic;
import com.mojang.datafixers.types.DynamicOps;
import java.util.List;
import java.util.Random;
import net.minecraft.block.BlockRotation;
import net.minecraft.resource.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.gen.structure.StructureBox;
import net.minecraft.world.gen.structure.template.StructureManager;
import net.minecraft.world.gen.structure.template.StructureTemplate;

public interface C_63984096 {
    <T> Dynamic<T> m_35565132(DynamicOps<T> dynamicOps);

    List<StructureTemplate.StructureBlock> m_60532257(StructureManager structureManager, BlockPos blockPos, BlockRotation blockRotation, Random random);

    StructureBox m_66276247(StructureManager structureManager, BlockPos blockPos, BlockRotation blockRotation);

    boolean m_61149808(WorldAccess worldAccess, BlockPos blockPos, BlockRotation blockRotation, StructureBox structureBox, Random random);

    C_63984096 m_59702951(C_79288707.C_47227365 c_47227365);

    C_79288707.C_47227365 m_16441734();

    Identifier m_01367857();
}


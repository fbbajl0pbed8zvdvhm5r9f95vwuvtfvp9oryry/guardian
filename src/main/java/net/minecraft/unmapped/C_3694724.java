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

public interface C_3694724 {
    <T> Dynamic<T> m_8115780(DynamicOps<T> dynamicOps);

    List<StructureTemplate.StructureBlock> m_3037341(StructureManager structureManager, BlockPos blockPos, BlockRotation blockRotation, Random random);

    StructureBox m_6175559(StructureManager structureManager, BlockPos blockPos, BlockRotation blockRotation);

    boolean m_1463148(WorldAccess worldAccess, BlockPos blockPos, BlockRotation blockRotation, StructureBox structureBox, Random random);

    C_3694724 m_6074327(C_6553606.C_2272876 c_2272876);

    C_6553606.C_2272876 m_9779435();

    Identifier m_8816793();
}


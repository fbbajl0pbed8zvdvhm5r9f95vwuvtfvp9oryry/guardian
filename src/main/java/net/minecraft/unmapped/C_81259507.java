package net.minecraft.unmapped;

import com.mojang.datafixers.Dynamic;
import com.mojang.datafixers.types.DynamicOps;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import net.minecraft.block.BlockRotation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.gen.structure.StructureBox;
import net.minecraft.world.gen.structure.template.StructureManager;
import net.minecraft.world.gen.structure.template.StructureTemplate;

public class C_81259507 extends C_63984096 {
    public static final C_81259507 f_31301275 = new C_81259507();

    private C_81259507() {
        super(C_79288707.C_47227365.TERRAIN_MATCHING);
    }

    @Override
    public List<StructureTemplate.StructureBlock> m_60532257(StructureManager structureManager, BlockPos blockPos, BlockRotation blockRotation, Random random) {
        return Collections.emptyList();
    }

    @Override
    public StructureBox m_66276247(StructureManager structureManager, BlockPos blockPos, BlockRotation blockRotation) {
        return StructureBox.infinite();
    }

    @Override
    public boolean m_61149808(
        StructureManager structureManager, WorldAccess worldAccess, BlockPos blockPos, BlockRotation blockRotation, StructureBox structureBox, Random random
    ) {
        return true;
    }

    @Override
    public C_83888515 m_88585108() {
        return C_83888515.f_83009047;
    }

    @Override
    public <T> Dynamic<T> m_35565132(DynamicOps<T> dynamicOps) {
        return new Dynamic<>(dynamicOps, dynamicOps.emptyMap());
    }

    @Override
    public String toString() {
        return "Empty";
    }
}


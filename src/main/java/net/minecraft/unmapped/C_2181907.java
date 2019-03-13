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

public class C_2181907 extends C_3694724 {
    public static final C_2181907 f_7456984 = new C_2181907();

    private C_2181907() {
        super(C_6553606.C_2272876.f_6832226);
    }

    @Override
    public List<StructureTemplate.StructureBlock> m_3037341(StructureManager structureManager, BlockPos blockPos, BlockRotation blockRotation, Random random) {
        return Collections.emptyList();
    }

    @Override
    public StructureBox m_6175559(StructureManager structureManager, BlockPos blockPos, BlockRotation blockRotation) {
        return StructureBox.infinite();
    }

    @Override
    public boolean m_1463148(
        StructureManager structureManager, WorldAccess worldAccess, BlockPos blockPos, BlockRotation blockRotation, StructureBox structureBox, Random random
    ) {
        return true;
    }

    @Override
    public C_3914457 m_5490993() {
        return C_3914457.f_3634746;
    }

    @Override
    public <T> Dynamic<T> m_8115780(DynamicOps<T> dynamicOps) {
        return new Dynamic<>(dynamicOps, dynamicOps.emptyMap());
    }

    @Override
    public String toString() {
        return "Empty";
    }
}


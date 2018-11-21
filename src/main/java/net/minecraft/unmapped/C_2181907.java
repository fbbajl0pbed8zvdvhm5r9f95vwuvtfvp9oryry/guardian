package net.minecraft.unmapped;

import com.mojang.datafixers.Dynamic;
import com.mojang.datafixers.types.DynamicOps;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import net.minecraft.block.BlockRotation;
import net.minecraft.resource.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.gen.structure.StructureBox;
import net.minecraft.world.gen.structure.template.StructureManager;
import net.minecraft.world.gen.structure.template.StructureTemplate;

public class C_2181907 extends C_5182797 {
    public static final Identifier f_3788001 = new Identifier("empty_pool_element");
    public static final C_2181907 f_7456984 = new C_2181907();

    @Override
    public List<StructureTemplate.StructureBlock> m_3037341(StructureManager structureManager, BlockPos blockPos, BlockRotation blockRotation, Random random) {
        return Collections.emptyList();
    }

    @Override
    public StructureBox m_6175559(StructureManager structureManager, BlockPos blockPos, BlockRotation blockRotation) {
        return StructureBox.infinite();
    }

    @Override
    public boolean m_1463148(WorldAccess worldAccess, BlockPos blockPos, BlockRotation blockRotation, StructureBox structureBox, Random random) {
        return true;
    }

    @Override
    public Identifier m_8816793() {
        return f_3788001;
    }

    @Override
    public <T> Dynamic<T> m_8115780(DynamicOps<T> dynamicOps) {
        return new Dynamic<>(dynamicOps, dynamicOps.emptyMap());
    }

    public static <T> C_2181907 m_9096165(Dynamic<T> dynamic) {
        return f_7456984;
    }
}


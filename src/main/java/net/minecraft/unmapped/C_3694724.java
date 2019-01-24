package net.minecraft.unmapped;

import com.mojang.datafixers.Dynamic;
import com.mojang.datafixers.types.DynamicOps;
import java.util.List;
import java.util.Random;
import net.minecraft.block.BlockRotation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.gen.structure.StructureBox;
import net.minecraft.world.gen.structure.template.StructureManager;
import net.minecraft.world.gen.structure.template.StructureTemplate;

public abstract class C_3694724 {
    private C_6553606.C_2272876 f_5964802 = C_6553606.C_2272876.f_0822411;

    public abstract List<StructureTemplate.StructureBlock> m_3037341(
        StructureManager structureManager, BlockPos blockPos, BlockRotation blockRotation, Random random
    );

    public abstract StructureBox m_6175559(StructureManager structureManager, BlockPos blockPos, BlockRotation blockRotation);

    public abstract boolean m_1463148(
        StructureManager structureManager, WorldAccess worldAccess, BlockPos blockPos, BlockRotation blockRotation, StructureBox structureBox, Random random
    );

    public abstract C_3914457 m_5490993();

    public void m_7975589(
        WorldAccess worldAccess,
        StructureTemplate.StructureBlock structureBlock,
        BlockPos blockPos,
        BlockRotation blockRotation,
        Random random,
        StructureBox structureBox
    ) {
    }

    public C_3694724 m_6074327(C_6553606.C_2272876 c_2272876) {
        this.f_5964802 = c_2272876;
        return this;
    }

    public C_6553606.C_2272876 m_9779435() {
        return this.f_5964802;
    }

    protected abstract <T> Dynamic<T> m_8115780(DynamicOps<T> dynamicOps);

    public <T> Dynamic<T> m_1494537(DynamicOps<T> dynamicOps) {
        return new Dynamic<>(
            dynamicOps,
            dynamicOps.mergeInto(
                this.m_8115780(dynamicOps).getValue(),
                dynamicOps.createString("element_type"),
                dynamicOps.createString(Registry.f_4129840.getKey(this.m_5490993()).toString())
            )
        );
    }
}


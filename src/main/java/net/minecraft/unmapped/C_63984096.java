package net.minecraft.unmapped;

import com.mojang.datafixers.Dynamic;
import com.mojang.datafixers.types.DynamicOps;
import java.util.List;
import java.util.Random;
import javax.annotation.Nullable;
import net.minecraft.block.BlockRotation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.gen.structure.StructureBox;
import net.minecraft.world.gen.structure.template.StructureManager;
import net.minecraft.world.gen.structure.template.StructureTemplate;

public abstract class C_63984096 {
    @Nullable
    private volatile C_79288707.C_47227365 f_54614991 = null;

    protected C_63984096(C_79288707.C_47227365 c_47227365) {
        this.f_54614991 = c_47227365;
    }

    protected C_63984096(Dynamic<?> dynamic) {
        this.f_54614991 = C_79288707.C_47227365.m_40613316(dynamic.get("projection").asString(C_79288707.C_47227365.RIGID.m_44738987()));
    }

    public abstract List<StructureTemplate.StructureBlock> m_60532257(
        StructureManager structureManager, BlockPos blockPos, BlockRotation blockRotation, Random random
    );

    public abstract StructureBox m_66276247(StructureManager structureManager, BlockPos blockPos, BlockRotation blockRotation);

    public abstract boolean m_61149808(
        StructureManager structureManager, WorldAccess worldAccess, BlockPos blockPos, BlockRotation blockRotation, StructureBox structureBox, Random random
    );

    public abstract C_83888515 m_88585108();

    public void m_30512293(
        WorldAccess worldAccess,
        StructureTemplate.StructureBlock structureBlock,
        BlockPos blockPos,
        BlockRotation blockRotation,
        Random random,
        StructureBox structureBox
    ) {
    }

    public C_63984096 m_59702951(C_79288707.C_47227365 c_47227365) {
        this.f_54614991 = c_47227365;
        return this;
    }

    public C_79288707.C_47227365 m_16441734() {
        C_79288707.C_47227365 c_47227365 = this.f_54614991;
        if (c_47227365 == null) {
            throw new IllegalStateException();
        } else {
            return c_47227365;
        }
    }

    protected abstract <T> Dynamic<T> m_35565132(DynamicOps<T> dynamicOps);

    public <T> Dynamic<T> m_00885649(DynamicOps<T> dynamicOps) {
        T object = this.m_35565132(dynamicOps).getValue();
        T object2 = dynamicOps.mergeInto(
            object, dynamicOps.createString("element_type"), dynamicOps.createString(Registry.STRUCTURE_POOL_ELEMENT.getKey(this.m_88585108()).toString())
        );
        return new Dynamic<>(
            dynamicOps, dynamicOps.mergeInto(object2, dynamicOps.createString("projection"), dynamicOps.createString(this.f_54614991.m_44738987()))
        );
    }

    public int m_65680920() {
        return 1;
    }
}


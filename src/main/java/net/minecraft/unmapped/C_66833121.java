package net.minecraft.unmapped;

import com.google.common.collect.ImmutableMap;
import com.mojang.datafixers.Dynamic;
import com.mojang.datafixers.types.DynamicOps;
import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;
import net.minecraft.block.BlockRotation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.gen.structure.StructureBox;
import net.minecraft.world.gen.structure.template.StructureManager;
import net.minecraft.world.gen.structure.template.StructureTemplate;

public class C_66833121 extends C_63984096 {
    private final List<C_63984096> f_25700681;

    @Deprecated
    public C_66833121(List<C_63984096> list) {
        this(list, C_79288707.C_47227365.RIGID);
    }

    public C_66833121(List<C_63984096> list, C_79288707.C_47227365 c_47227365) {
        super(c_47227365);
        if (list.isEmpty()) {
            throw new IllegalArgumentException("Elements are empty");
        }

        this.f_25700681 = list;
        this.m_46445972(c_47227365);
    }

    public C_66833121(Dynamic<?> dynamic) {
        super(dynamic);
        List<C_63984096> list = dynamic.get("elements")
            .asList(dynamicx -> C_70705804.m_66802779(dynamicx, Registry.STRUCTURE_POOL_ELEMENT, "element_type", C_81259507.f_31301275));
        if (list.isEmpty()) {
            throw new IllegalArgumentException("Elements are empty");
        }

        this.f_25700681 = list;
    }

    @Override
    public List<StructureTemplate.StructureBlock> m_60532257(StructureManager structureManager, BlockPos blockPos, BlockRotation blockRotation, Random random) {
        return this.f_25700681.get(0).m_60532257(structureManager, blockPos, blockRotation, random);
    }

    @Override
    public StructureBox m_66276247(StructureManager structureManager, BlockPos blockPos, BlockRotation blockRotation) {
        StructureBox structureBox = StructureBox.infinite();

        for (C_63984096 c_63984096 : this.f_25700681) {
            StructureBox structureBox2 = c_63984096.m_66276247(structureManager, blockPos, blockRotation);
            structureBox.union(structureBox2);
        }

        return structureBox;
    }

    @Override
    public boolean m_61149808(
        StructureManager structureManager, WorldAccess worldAccess, BlockPos blockPos, BlockRotation blockRotation, StructureBox structureBox, Random random
    ) {
        for (C_63984096 c_63984096 : this.f_25700681) {
            if (!c_63984096.m_61149808(structureManager, worldAccess, blockPos, blockRotation, structureBox, random)) {
                return false;
            }
        }

        return true;
    }

    @Override
    public C_83888515 m_88585108() {
        return C_83888515.f_82834430;
    }

    @Override
    public C_63984096 m_59702951(C_79288707.C_47227365 c_47227365) {
        super.m_59702951(c_47227365);
        this.m_46445972(c_47227365);
        return this;
    }

    @Override
    public <T> Dynamic<T> m_35565132(DynamicOps<T> dynamicOps) {
        T object = dynamicOps.createList(this.f_25700681.stream().map(c_63984096 -> c_63984096.m_00885649(dynamicOps).getValue()));
        return new Dynamic<>(dynamicOps, dynamicOps.createMap(ImmutableMap.of(dynamicOps.createString("elements"), object)));
    }

    @Override
    public String toString() {
        return "List[" + this.f_25700681.stream().map(Object::toString).collect(Collectors.joining(", ")) + "]";
    }

    private void m_46445972(C_79288707.C_47227365 c_47227365) {
        this.f_25700681.forEach(c_63984096 -> c_63984096.m_59702951(c_47227365));
    }
}


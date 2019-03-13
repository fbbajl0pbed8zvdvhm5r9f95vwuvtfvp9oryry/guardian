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

public class C_8745078 extends C_3694724 {
    private final List<C_3694724> f_1671349;

    @Deprecated
    public C_8745078(List<C_3694724> list) {
        this(list, C_6553606.C_2272876.f_0822411);
    }

    public C_8745078(List<C_3694724> list, C_6553606.C_2272876 c_2272876) {
        super(c_2272876);
        if (list.isEmpty()) {
            throw new IllegalArgumentException("Elements are empty");
        }

        this.f_1671349 = list;
        this.m_2855788(c_2272876);
    }

    public C_8745078(Dynamic<?> dynamic) {
        super(dynamic);
        List<C_3694724> list = dynamic.get("elements")
            .asList(dynamicx -> C_6023402.m_4300857(dynamicx, Registry.f_4129840, "element_type", C_2181907.f_7456984));
        if (list.isEmpty()) {
            throw new IllegalArgumentException("Elements are empty");
        }

        this.f_1671349 = list;
    }

    @Override
    public List<StructureTemplate.StructureBlock> m_3037341(StructureManager structureManager, BlockPos blockPos, BlockRotation blockRotation, Random random) {
        return this.f_1671349.get(0).m_3037341(structureManager, blockPos, blockRotation, random);
    }

    @Override
    public StructureBox m_6175559(StructureManager structureManager, BlockPos blockPos, BlockRotation blockRotation) {
        StructureBox structureBox = StructureBox.infinite();

        for (C_3694724 c_3694724 : this.f_1671349) {
            StructureBox structureBox2 = c_3694724.m_6175559(structureManager, blockPos, blockRotation);
            structureBox.union(structureBox2);
        }

        return structureBox;
    }

    @Override
    public boolean m_1463148(
        StructureManager structureManager, WorldAccess worldAccess, BlockPos blockPos, BlockRotation blockRotation, StructureBox structureBox, Random random
    ) {
        for (C_3694724 c_3694724 : this.f_1671349) {
            if (!c_3694724.m_1463148(structureManager, worldAccess, blockPos, blockRotation, structureBox, random)) {
                return false;
            }
        }

        return true;
    }

    @Override
    public C_3914457 m_5490993() {
        return C_3914457.f_8182907;
    }

    @Override
    public C_3694724 m_6074327(C_6553606.C_2272876 c_2272876) {
        super.m_6074327(c_2272876);
        this.m_2855788(c_2272876);
        return this;
    }

    @Override
    public <T> Dynamic<T> m_8115780(DynamicOps<T> dynamicOps) {
        T object = dynamicOps.createList(this.f_1671349.stream().map(c_3694724 -> c_3694724.m_1494537(dynamicOps).getValue()));
        return new Dynamic<>(dynamicOps, dynamicOps.createMap(ImmutableMap.of(dynamicOps.createString("elements"), object)));
    }

    @Override
    public String toString() {
        return "List[" + this.f_1671349.stream().map(Object::toString).collect(Collectors.joining(", ")) + "]";
    }

    private void m_2855788(C_6553606.C_2272876 c_2272876) {
        this.f_1671349.forEach(c_3694724 -> c_3694724.m_6074327(c_2272876));
    }
}


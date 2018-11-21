package net.minecraft.unmapped;

import com.google.common.collect.ImmutableMap;
import com.mojang.datafixers.Dynamic;
import com.mojang.datafixers.types.DynamicOps;
import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.minecraft.block.BlockRotation;
import net.minecraft.resource.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.gen.structure.StructureBox;
import net.minecraft.world.gen.structure.template.StructureManager;
import net.minecraft.world.gen.structure.template.StructureTemplate;

public class C_8745078 extends C_5182797 {
    public static final Identifier f_4940938 = new Identifier("list_pool_element");
    private final List<C_3694724> f_1671349;

    public C_8745078(List<C_3694724> list) {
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
    public boolean m_1463148(WorldAccess worldAccess, BlockPos blockPos, BlockRotation blockRotation, StructureBox structureBox, Random random) {
        for (C_3694724 c_3694724 : this.f_1671349) {
            if (!c_3694724.m_1463148(worldAccess, blockPos, blockRotation, structureBox, random)) {
                return false;
            }
        }

        return true;
    }

    @Override
    public Identifier m_8816793() {
        return f_4940938;
    }

    @Override
    public C_3694724 m_6074327(C_6553606.C_2272876 c_2272876) {
        this.f_1671349.forEach(c_3694724 -> c_3694724.m_6074327(c_2272876));
        return this;
    }

    @Override
    public <T> Dynamic<T> m_8115780(DynamicOps<T> dynamicOps) {
        T object = dynamicOps.createList(this.f_1671349.stream().map(c_3694724 -> {
            T objectx = c_3694724.m_8115780(dynamicOps).getValue();
            return dynamicOps.mergeInto(objectx, dynamicOps.createString("element_type"), dynamicOps.createString(c_3694724.m_8816793().toString()));
        }));
        return new Dynamic<>(dynamicOps, dynamicOps.createMap(ImmutableMap.of(dynamicOps.createString("elements"), object)));
    }

    public static <T> C_8745078 m_2546493(Dynamic<T> dynamic) {
        List<C_3694724> list = dynamic.get("elements")
            .flatMap(Dynamic::getStream)
            .orElseGet(Stream::empty)
            .map(C_9319469::m_6293788)
            .collect(Collectors.toList());
        return new C_8745078(list);
    }
}


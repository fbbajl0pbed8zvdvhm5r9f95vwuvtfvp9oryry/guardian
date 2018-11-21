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

public class C_66833121 extends C_92240005 {
    public static final Identifier f_37901018 = new Identifier("list_pool_element");
    private final List<C_63984096> f_25700681;

    public C_66833121(List<C_63984096> list) {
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
    public boolean m_61149808(WorldAccess worldAccess, BlockPos blockPos, BlockRotation blockRotation, StructureBox structureBox, Random random) {
        for (C_63984096 c_63984096 : this.f_25700681) {
            if (!c_63984096.m_61149808(worldAccess, blockPos, blockRotation, structureBox, random)) {
                return false;
            }
        }

        return true;
    }

    @Override
    public Identifier m_01367857() {
        return f_37901018;
    }

    @Override
    public C_63984096 m_59702951(C_79288707.C_47227365 c_47227365) {
        this.f_25700681.forEach(c_63984096 -> c_63984096.m_59702951(c_47227365));
        return this;
    }

    @Override
    public <T> Dynamic<T> m_35565132(DynamicOps<T> dynamicOps) {
        T object = dynamicOps.createList(this.f_25700681.stream().map(c_63984096 -> {
            T objectx = c_63984096.m_35565132(dynamicOps).getValue();
            return dynamicOps.mergeInto(objectx, dynamicOps.createString("element_type"), dynamicOps.createString(c_63984096.m_01367857().toString()));
        }));
        return new Dynamic<>(dynamicOps, dynamicOps.createMap(ImmutableMap.of(dynamicOps.createString("elements"), object)));
    }

    public static <T> C_66833121 m_45389240(Dynamic<T> dynamic) {
        List<C_63984096> list = dynamic.get("elements")
            .flatMap(Dynamic::getStream)
            .orElseGet(Stream::empty)
            .map(C_23048496::m_44142161)
            .collect(Collectors.toList());
        return new C_66833121(list);
    }
}


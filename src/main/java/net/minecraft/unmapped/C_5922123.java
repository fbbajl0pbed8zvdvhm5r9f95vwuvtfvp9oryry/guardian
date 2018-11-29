package net.minecraft.unmapped;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.mojang.datafixers.Dynamic;
import com.mojang.datafixers.types.DynamicOps;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.state.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldView;
import net.minecraft.world.gen.structure.template.StructurePlaceSettings;
import net.minecraft.world.gen.structure.template.StructureProcessor;
import net.minecraft.world.gen.structure.template.StructureTemplate;

public class C_5922123 extends StructureProcessor {
    public static final C_5922123 f_5983717 = new C_5922123(ImmutableList.of(Blocks.STRUCTURE_BLOCK));
    public static final C_5922123 f_5649806 = new C_5922123(ImmutableList.of(Blocks.AIR));
    public static final C_5922123 f_6656145 = new C_5922123(ImmutableList.of(Blocks.AIR, Blocks.STRUCTURE_BLOCK));
    private final ImmutableList<Block> f_3395761;

    public C_5922123(ImmutableList<Block> immutableList) {
        this.f_3395761 = immutableList;
    }

    public C_5922123(Dynamic<?> dynamic) {
        this(
            dynamic.get("blocks")
                .flatMap(Dynamic::getStream)
                .orElse(Stream.empty())
                .<Block>map(dynamicx -> BlockState.m_3594061(dynamicx).getBlock())
                .collect(ImmutableList.toImmutableList())
        );
    }

    @Nullable
    @Override
    public StructureTemplate.StructureBlock process(
        WorldView worldView,
        BlockPos blockPos,
        StructureTemplate.StructureBlock structureBlock,
        StructureTemplate.StructureBlock structureBlock2,
        StructurePlaceSettings structurePlaceSettings
    ) {
        return this.f_3395761.contains(structureBlock2.state.getBlock()) ? null : structureBlock2;
    }

    @Override
    protected C_8763705 m_7373238() {
        return C_8763705.BLOCK_IGNORE;
    }

    @Override
    protected <T> Dynamic<T> m_9690836(DynamicOps<T> dynamicOps) {
        return new Dynamic<>(
            dynamicOps,
            dynamicOps.createMap(
                ImmutableMap.of(
                    dynamicOps.createString("blocks"),
                    dynamicOps.createList(this.f_3395761.stream().map(block -> BlockState.m_0532093(dynamicOps, block.defaultState()).getValue()))
                )
            )
        );
    }
}


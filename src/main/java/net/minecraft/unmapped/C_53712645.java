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

public class C_53712645 extends StructureProcessor {
    public static final C_53712645 f_97884617 = new C_53712645(ImmutableList.of(Blocks.STRUCTURE_BLOCK));
    public static final C_53712645 f_60377538 = new C_53712645(ImmutableList.of(Blocks.AIR));
    public static final C_53712645 f_50724789 = new C_53712645(ImmutableList.of(Blocks.AIR, Blocks.STRUCTURE_BLOCK));
    private final ImmutableList<Block> f_84608459;

    public C_53712645(ImmutableList<Block> immutableList) {
        this.f_84608459 = immutableList;
    }

    public C_53712645(Dynamic<?> dynamic) {
        this(
            dynamic.get("blocks")
                .flatMap(Dynamic::getStream)
                .orElse(Stream.empty())
                .<Block>map(dynamicx -> BlockState.m_49083147(dynamicx).getBlock())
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
        return this.f_84608459.contains(structureBlock2.state.getBlock()) ? null : structureBlock2;
    }

    @Override
    protected C_46816539 m_65765934() {
        return C_46816539.f_00103339;
    }

    @Override
    protected <T> Dynamic<T> m_07504851(DynamicOps<T> dynamicOps) {
        return new Dynamic<>(
            dynamicOps,
            dynamicOps.createMap(
                ImmutableMap.of(
                    dynamicOps.createString("blocks"),
                    dynamicOps.createList(this.f_84608459.stream().map(block -> BlockState.m_12177257(dynamicOps, block.defaultState()).getValue()))
                )
            )
        );
    }
}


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
import net.minecraft.resource.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldView;
import net.minecraft.world.gen.structure.template.StructurePlaceSettings;
import net.minecraft.world.gen.structure.template.StructureProcessor;
import net.minecraft.world.gen.structure.template.StructureTemplate;

public class C_53712645 implements StructureProcessor {
    public static final Identifier f_89922718 = new Identifier("block_ignore");
    public static final C_53712645 f_97884617 = new C_53712645(ImmutableList.of(Blocks.STRUCTURE_BLOCK));
    public static final C_53712645 f_60377538 = new C_53712645(ImmutableList.of(Blocks.AIR));
    public static final C_53712645 f_50724789 = new C_53712645(ImmutableList.of(Blocks.AIR, Blocks.STRUCTURE_BLOCK));
    private final ImmutableList<Block> f_84608459;

    public C_53712645(ImmutableList<Block> immutableList) {
        this.f_84608459 = immutableList;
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
    public Identifier m_20390895() {
        return f_89922718;
    }

    @Override
    public <T> Dynamic<T> m_07504851(DynamicOps<T> dynamicOps) {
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

    public static <T> C_53712645 m_42198368(Dynamic<T> dynamic) {
        ImmutableList<Block> immutableList = dynamic.get("blocks")
            .flatMap(Dynamic::getStream)
            .orElse(Stream.empty())
            .<Block>map(dynamicx -> BlockState.m_49083147(dynamicx).getBlock())
            .collect(ImmutableList.toImmutableList());
        return new C_53712645(immutableList);
    }
}


package net.minecraft.world.gen.feature;

import com.google.common.collect.ImmutableMap;
import com.mojang.datafixers.Dynamic;
import com.mojang.datafixers.types.DynamicOps;
import java.util.List;
import net.minecraft.block.Blocks;
import net.minecraft.block.state.BlockState;
import net.minecraft.world.gen.Configuration;

public class DiskConfiguration implements Configuration {
    public final BlockState block;
    public final int radius;
    public final int height;
    public final List<BlockState> targets;

    public DiskConfiguration(BlockState blockState, int i, int j, List<BlockState> list) {
        this.block = blockState;
        this.radius = i;
        this.height = j;
        this.targets = list;
    }

    @Override
    public <T> Dynamic<T> m_80269572(DynamicOps<T> dynamicOps) {
        return new Dynamic<>(
            dynamicOps,
            dynamicOps.createMap(
                ImmutableMap.of(
                    dynamicOps.createString("state"),
                    BlockState.m_12177257(dynamicOps, this.block).getValue(),
                    dynamicOps.createString("radius"),
                    dynamicOps.createInt(this.radius),
                    dynamicOps.createString("y_size"),
                    dynamicOps.createInt(this.height),
                    dynamicOps.createString("targets"),
                    dynamicOps.createList(this.targets.stream().map(blockState -> BlockState.m_12177257(dynamicOps, blockState).getValue()))
                )
            )
        );
    }

    public static <T> DiskConfiguration m_43689114(Dynamic<T> dynamic) {
        BlockState blockState = dynamic.get("state").map(BlockState::m_49083147).orElse(Blocks.AIR.defaultState());
        int i = dynamic.get("radius").asInt(0);
        int j = dynamic.get("y_size").asInt(0);
        List<BlockState> list = dynamic.get("targets").asList(BlockState::m_49083147);
        return new DiskConfiguration(blockState, i, j, list);
    }
}


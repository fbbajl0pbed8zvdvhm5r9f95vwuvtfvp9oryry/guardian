package net.minecraft.world.gen.feature;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Lists;
import com.mojang.datafixers.Dynamic;
import com.mojang.datafixers.types.DynamicOps;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.minecraft.block.Blocks;
import net.minecraft.block.state.BlockState;
import net.minecraft.world.gen.Configuration;

public class SimpleBlockConfiguration implements Configuration {
    final BlockState state;
    final List<BlockState> placeOn;
    final List<BlockState> placeIn;
    final List<BlockState> placeUnder;

    public SimpleBlockConfiguration(BlockState blockState, List<BlockState> list, List<BlockState> list2, List<BlockState> list3) {
        this.state = blockState;
        this.placeOn = list;
        this.placeIn = list2;
        this.placeUnder = list3;
    }

    public SimpleBlockConfiguration(BlockState blockState, BlockState[] blockStates, BlockState[] blockStates2, BlockState[] blockStates3) {
        this(blockState, Lists.newArrayList(blockStates), Lists.newArrayList(blockStates2), Lists.newArrayList(blockStates3));
    }

    @Override
    public <T> Dynamic<T> m_80269572(DynamicOps<T> dynamicOps) {
        T object = BlockState.m_12177257(dynamicOps, this.state).getValue();
        T object2 = dynamicOps.createList(this.placeOn.stream().map(blockState -> BlockState.m_12177257(dynamicOps, blockState).getValue()));
        T object3 = dynamicOps.createList(this.placeIn.stream().map(blockState -> BlockState.m_12177257(dynamicOps, blockState).getValue()));
        T object4 = dynamicOps.createList(this.placeUnder.stream().map(blockState -> BlockState.m_12177257(dynamicOps, blockState).getValue()));
        return new Dynamic<>(
            dynamicOps,
            dynamicOps.createMap(
                ImmutableMap.of(
                    dynamicOps.createString("to_place"),
                    object,
                    dynamicOps.createString("place_on"),
                    object2,
                    dynamicOps.createString("place_in"),
                    object3,
                    dynamicOps.createString("place_under"),
                    object4
                )
            )
        );
    }

    public static <T> SimpleBlockConfiguration m_26750314(Dynamic<T> dynamic) {
        BlockState blockState = dynamic.get("to_place").map(BlockState::m_49083147).orElse(Blocks.AIR.defaultState());
        List<BlockState> list = dynamic.get("place_on")
            .flatMap(Dynamic::getStream)
            .orElseGet(Stream::empty)
            .map(BlockState::m_49083147)
            .collect(Collectors.toList());
        List<BlockState> list2 = dynamic.get("place_in")
            .flatMap(Dynamic::getStream)
            .orElseGet(Stream::empty)
            .map(BlockState::m_49083147)
            .collect(Collectors.toList());
        List<BlockState> list3 = dynamic.get("place_under")
            .flatMap(Dynamic::getStream)
            .orElseGet(Stream::empty)
            .map(BlockState::m_49083147)
            .collect(Collectors.toList());
        return new SimpleBlockConfiguration(blockState, list, list2, list3);
    }
}


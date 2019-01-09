package net.minecraft.world.gen.feature;

import com.google.common.collect.ImmutableMap;
import com.mojang.datafixers.Dynamic;
import com.mojang.datafixers.types.DynamicOps;
import java.util.Arrays;
import java.util.Map;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.predicate.BlockPredicate;
import net.minecraft.world.gen.Configuration;

public class VeinConfiguration implements Configuration {
    public final VeinConfiguration.C_0315627 replaceable;
    public final int size;
    public final BlockState state;

    public VeinConfiguration(VeinConfiguration.C_0315627 c_0315627, BlockState blockState, int i) {
        this.size = i;
        this.state = blockState;
        this.replaceable = c_0315627;
    }

    @Override
    public <T> Dynamic<T> m_0420110(DynamicOps<T> dynamicOps) {
        return new Dynamic<>(
            dynamicOps,
            dynamicOps.createMap(
                ImmutableMap.of(
                    dynamicOps.createString("size"),
                    dynamicOps.createInt(this.size),
                    dynamicOps.createString("target"),
                    dynamicOps.createString(this.replaceable.m_0227364()),
                    dynamicOps.createString("state"),
                    BlockState.m_0532093(dynamicOps, this.state).getValue()
                )
            )
        );
    }

    public static VeinConfiguration m_2397128(Dynamic<?> dynamic) {
        int i = dynamic.get("size").asInt(0);
        VeinConfiguration.C_0315627 c_0315627 = VeinConfiguration.C_0315627.m_6725111(dynamic.get("target").asString(""));
        BlockState blockState = dynamic.get("state").map(BlockState::m_3594061).orElse(Blocks.AIR.defaultState());
        return new VeinConfiguration(c_0315627, blockState, i);
    }

    public enum C_0315627 {
        f_5266490("natural_stone", blockState -> {
            if (blockState == null) {
                return false;
            }

            Block block = blockState.getBlock();
            return block == Blocks.STONE || block == Blocks.GRANITE || block == Blocks.DIORITE || block == Blocks.ANDESITE;
        }),
        f_5093418("netherrack", new BlockPredicate(Blocks.NETHERRACK));

        private static final Map<String, VeinConfiguration.C_0315627> f_5186902 = Arrays.stream(values())
            .collect(Collectors.toMap(VeinConfiguration.C_0315627::m_0227364, c_0315627 -> (VeinConfiguration.C_0315627)c_0315627));
        private final String f_9894700;
        private final Predicate<BlockState> f_1473648;

        C_0315627(String string, Predicate<BlockState> predicate) {
            this.f_9894700 = string;
            this.f_1473648 = predicate;
        }

        public String m_0227364() {
            return this.f_9894700;
        }

        public static VeinConfiguration.C_0315627 m_6725111(String string) {
            return f_5186902.get(string);
        }

        public Predicate<BlockState> m_7400596() {
            return this.f_1473648;
        }
    }
}


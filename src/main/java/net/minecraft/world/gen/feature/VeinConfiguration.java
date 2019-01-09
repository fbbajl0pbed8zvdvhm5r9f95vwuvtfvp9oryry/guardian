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
    public final VeinConfiguration.C_78730165 replaceable;
    public final int size;
    public final BlockState state;

    public VeinConfiguration(VeinConfiguration.C_78730165 c_78730165, BlockState blockState, int i) {
        this.size = i;
        this.state = blockState;
        this.replaceable = c_78730165;
    }

    @Override
    public <T> Dynamic<T> m_80269572(DynamicOps<T> dynamicOps) {
        return new Dynamic<>(
            dynamicOps,
            dynamicOps.createMap(
                ImmutableMap.of(
                    dynamicOps.createString("size"),
                    dynamicOps.createInt(this.size),
                    dynamicOps.createString("target"),
                    dynamicOps.createString(this.replaceable.m_97392327()),
                    dynamicOps.createString("state"),
                    BlockState.m_12177257(dynamicOps, this.state).getValue()
                )
            )
        );
    }

    public static VeinConfiguration m_89518825(Dynamic<?> dynamic) {
        int i = dynamic.get("size").asInt(0);
        VeinConfiguration.C_78730165 c_78730165 = VeinConfiguration.C_78730165.m_84226367(dynamic.get("target").asString(""));
        BlockState blockState = dynamic.get("state").map(BlockState::m_49083147).orElse(Blocks.AIR.defaultState());
        return new VeinConfiguration(c_78730165, blockState, i);
    }

    public enum C_78730165 {
        NATURAL_STONE("natural_stone", blockState -> {
            if (blockState == null) {
                return false;
            }

            Block block = blockState.getBlock();
            return block == Blocks.STONE || block == Blocks.GRANITE || block == Blocks.DIORITE || block == Blocks.ANDESITE;
        }),
        NETHERRACK("netherrack", new BlockPredicate(Blocks.NETHERRACK));

        private static final Map<String, VeinConfiguration.C_78730165> f_14844910 = Arrays.stream(values())
            .collect(Collectors.toMap(VeinConfiguration.C_78730165::m_97392327, c_78730165 -> (VeinConfiguration.C_78730165)c_78730165));
        private final String f_94481470;
        private final Predicate<BlockState> f_90113234;

        C_78730165(String string, Predicate<BlockState> predicate) {
            this.f_94481470 = string;
            this.f_90113234 = predicate;
        }

        public String m_97392327() {
            return this.f_94481470;
        }

        public static VeinConfiguration.C_78730165 m_84226367(String string) {
            return f_14844910.get(string);
        }

        public Predicate<BlockState> m_19439186() {
            return this.f_90113234;
        }
    }
}


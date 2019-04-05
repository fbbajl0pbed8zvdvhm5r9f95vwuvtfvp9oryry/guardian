package net.minecraft.unmapped;

import com.google.common.collect.ImmutableMap;
import com.mojang.datafixers.Dynamic;
import com.mojang.datafixers.types.DynamicOps;
import net.minecraft.block.Blocks;
import net.minecraft.block.state.BlockState;
import net.minecraft.world.gen.Configuration;

public class C_76000158 implements Configuration {
    public final int f_37959943;
    public final BlockState f_97139339;

    public C_76000158(int i, BlockState blockState) {
        this.f_37959943 = i;
        this.f_97139339 = blockState;
    }

    @Override
    public <T> Dynamic<T> m_80269572(DynamicOps<T> dynamicOps) {
        return new Dynamic<>(
            dynamicOps,
            dynamicOps.createMap(
                ImmutableMap.of(
                    dynamicOps.createString("height"),
                    dynamicOps.createInt(this.f_37959943),
                    dynamicOps.createString("state"),
                    BlockState.m_12177257(dynamicOps, this.f_97139339).getValue()
                )
            )
        );
    }

    public static <T> C_76000158 m_84920235(Dynamic<T> dynamic) {
        int i = dynamic.get("height").asInt(0);
        BlockState blockState = dynamic.get("state").map(BlockState::m_49083147).orElse(Blocks.AIR.defaultState());
        return new C_76000158(i, blockState);
    }
}


package net.minecraft.unmapped;

import com.google.common.collect.ImmutableMap;
import com.mojang.datafixers.Dynamic;
import com.mojang.datafixers.types.DynamicOps;
import net.minecraft.block.Blocks;
import net.minecraft.block.state.BlockState;
import net.minecraft.world.gen.Configuration;

public class C_4041168 implements Configuration {
    public final int f_3986048;
    public final BlockState f_5203533;

    public C_4041168(int i, BlockState blockState) {
        this.f_3986048 = i;
        this.f_5203533 = blockState;
    }

    @Override
    public <T> Dynamic<T> m_0420110(DynamicOps<T> dynamicOps) {
        return new Dynamic<>(
            dynamicOps,
            dynamicOps.createMap(
                ImmutableMap.of(
                    dynamicOps.createString("height"),
                    dynamicOps.createInt(this.f_3986048),
                    dynamicOps.createString("state"),
                    BlockState.m_0532093(dynamicOps, this.f_5203533).getValue()
                )
            )
        );
    }

    public static <T> C_4041168 m_8144562(Dynamic<T> dynamic) {
        int i = dynamic.get("height").asInt(0);
        BlockState blockState = dynamic.get("state").map(BlockState::m_3594061).orElse(Blocks.AIR.defaultState());
        return new C_4041168(i, blockState);
    }
}


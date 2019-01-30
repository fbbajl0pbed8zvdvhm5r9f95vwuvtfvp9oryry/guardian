package net.minecraft.world.gen.feature;

import com.google.common.collect.ImmutableMap;
import com.mojang.datafixers.Dynamic;
import com.mojang.datafixers.types.DynamicOps;
import java.util.Optional;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.gen.Configuration;

public class EndGatewayConfiguration implements Configuration {
    private final Optional<BlockPos> f_6412818;
    private final boolean exact;

    private EndGatewayConfiguration(Optional<BlockPos> optional, boolean bl) {
        this.f_6412818 = optional;
        this.exact = bl;
    }

    public static EndGatewayConfiguration m_4687191(BlockPos blockPos, boolean bl) {
        return new EndGatewayConfiguration(Optional.of(blockPos), bl);
    }

    public static EndGatewayConfiguration m_5295808() {
        return new EndGatewayConfiguration(Optional.empty(), false);
    }

    public Optional<BlockPos> m_5267872() {
        return this.f_6412818;
    }

    public boolean isExitExact() {
        return this.exact;
    }

    @Override
    public <T> Dynamic<T> m_0420110(DynamicOps<T> dynamicOps) {
        return new Dynamic<>(
            dynamicOps,
            this.f_6412818
                .<T>map(
                    blockPos -> dynamicOps.createMap(
                        ImmutableMap.of(
                            dynamicOps.createString("exit_x"),
                            dynamicOps.createInt(blockPos.getX()),
                            dynamicOps.createString("exit_y"),
                            dynamicOps.createInt(blockPos.getY()),
                            dynamicOps.createString("exit_z"),
                            dynamicOps.createInt(blockPos.getZ()),
                            dynamicOps.createString("exact"),
                            dynamicOps.createBoolean(this.exact)
                        )
                    )
                )
                .orElse(dynamicOps.emptyMap())
        );
    }

    public static <T> EndGatewayConfiguration m_9627383(Dynamic<T> dynamic) {
        Optional<BlockPos> optional = dynamic.get("exit_x")
            .asNumber()
            .flatMap(
                number -> dynamic.get("exit_y")
                    .asNumber()
                    .flatMap(
                        number2 -> dynamic.get("exit_z").asNumber().map(number3 -> new BlockPos(number.intValue(), number2.intValue(), number3.intValue()))
                    )
            );
        boolean bl = dynamic.get("exact").asBoolean(false);
        return new EndGatewayConfiguration(optional, bl);
    }
}


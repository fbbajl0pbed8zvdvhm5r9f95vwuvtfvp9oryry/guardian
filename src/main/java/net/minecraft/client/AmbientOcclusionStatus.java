package net.minecraft.client;

import java.util.function.IntFunction;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.ByIdMap;
import net.minecraft.util.OptionEnum;

@Environment(EnvType.CLIENT)
public enum AmbientOcclusionStatus implements OptionEnum {
    OFF(0, "options.ao.off"),
    MIN(1, "options.ao.min"),
    MAX(2, "options.ao.max");

    private static final IntFunction<AmbientOcclusionStatus> BY_ID = ByIdMap.continuous(
        AmbientOcclusionStatus::getId, values(), ByIdMap.OutOfBoundsStrategy.WRAP
    );
    private final int id;
    private final String key;

    AmbientOcclusionStatus(int i, String string) {
        this.id = i;
        this.key = string;
    }

    @Override
    public int getId() {
        return this.id;
    }

    @Override
    public String getKey() {
        return this.key;
    }

    public static AmbientOcclusionStatus byId(int i) {
        return BY_ID.apply(i);
    }
}


package net.minecraft.unmapped;

import com.google.common.collect.ImmutableMap;
import com.mojang.datafixers.Dynamic;
import com.mojang.datafixers.types.DynamicOps;
import java.util.Objects;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.dimension.DimensionType;

public final class C_9000156 implements C_1106167 {
    private final DimensionType f_5802786;
    private final BlockPos f_4989768;

    private C_9000156(DimensionType dimensionType, BlockPos blockPos) {
        this.f_5802786 = dimensionType;
        this.f_4989768 = blockPos;
    }

    public static C_9000156 m_3340575(DimensionType dimensionType, BlockPos blockPos) {
        return new C_9000156(dimensionType, blockPos);
    }

    public static C_9000156 m_3787813(Dynamic<?> dynamic) {
        return dynamic.get("dimension")
            .map(DimensionType::m_0472539)
            .flatMap(dimensionType -> dynamic.get("pos").map(BlockPos::m_4163381).map(blockPos -> new C_9000156(dimensionType, blockPos)))
            .orElseThrow(() -> new IllegalArgumentException("Could not parse GlobalPos"));
    }

    public DimensionType m_2762688() {
        return this.f_5802786;
    }

    public BlockPos m_3536034() {
        return this.f_4989768;
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        } else if (object != null && this.getClass() == object.getClass()) {
            C_9000156 c_9000156 = (C_9000156)object;
            return Objects.equals(this.f_5802786, c_9000156.f_5802786) && Objects.equals(this.f_4989768, c_9000156.f_4989768);
        } else {
            return false;
        }
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.f_5802786, this.f_4989768);
    }

    @Override
    public <T> T m_0868415(DynamicOps<T> dynamicOps) {
        return dynamicOps.createMap(
            ImmutableMap.of(
                dynamicOps.createString("dimension"),
                this.f_5802786.m_0868415(dynamicOps),
                dynamicOps.createString("pos"),
                this.f_4989768.m_0868415(dynamicOps)
            )
        );
    }

    @Override
    public String toString() {
        return this.f_5802786.toString() + " " + this.f_4989768;
    }
}


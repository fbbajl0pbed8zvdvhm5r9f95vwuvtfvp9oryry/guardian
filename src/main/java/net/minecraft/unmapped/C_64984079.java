package net.minecraft.unmapped;

import com.google.common.collect.ImmutableMap;
import com.mojang.datafixers.Dynamic;
import com.mojang.datafixers.types.DynamicOps;
import java.util.Objects;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.dimension.DimensionType;

public final class C_64984079 implements C_32694969 {
    private final DimensionType f_65794122;
    private final BlockPos f_99145646;

    private C_64984079(DimensionType dimensionType, BlockPos blockPos) {
        this.f_65794122 = dimensionType;
        this.f_99145646 = blockPos;
    }

    public static C_64984079 m_49106864(DimensionType dimensionType, BlockPos blockPos) {
        return new C_64984079(dimensionType, blockPos);
    }

    public static C_64984079 m_29181864(Dynamic<?> dynamic) {
        return dynamic.get("dimension")
            .map(DimensionType::m_28506284)
            .flatMap(dimensionType -> dynamic.get("pos").map(BlockPos::m_48640966).map(blockPos -> new C_64984079(dimensionType, blockPos)))
            .orElseThrow(() -> new IllegalArgumentException("Could not parse GlobalPos"));
    }

    public DimensionType m_23827134() {
        return this.f_65794122;
    }

    public BlockPos m_98408279() {
        return this.f_99145646;
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        } else if (object != null && this.getClass() == object.getClass()) {
            C_64984079 c_64984079 = (C_64984079)object;
            return Objects.equals(this.f_65794122, c_64984079.f_65794122) && Objects.equals(this.f_99145646, c_64984079.f_99145646);
        } else {
            return false;
        }
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.f_65794122, this.f_99145646);
    }

    @Override
    public <T> T m_66868116(DynamicOps<T> dynamicOps) {
        return dynamicOps.createMap(
            ImmutableMap.of(
                dynamicOps.createString("dimension"),
                this.f_65794122.m_66868116(dynamicOps),
                dynamicOps.createString("pos"),
                this.f_99145646.m_66868116(dynamicOps)
            )
        );
    }

    @Override
    public String toString() {
        return this.f_65794122.toString() + " " + this.f_99145646;
    }
}


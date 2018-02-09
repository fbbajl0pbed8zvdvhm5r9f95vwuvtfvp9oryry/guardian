package net.minecraft.world;

import net.minecraft.util.math.BlockPos;

public interface Predicate<T> {
    boolean test(T object, BlockView blockView, BlockPos blockPos);
}


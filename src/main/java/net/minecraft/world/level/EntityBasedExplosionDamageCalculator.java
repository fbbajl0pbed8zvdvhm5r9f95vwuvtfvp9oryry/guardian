package net.minecraft.world.level;

import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;

class EntityBasedExplosionDamageCalculator implements ExplosionDamageCalculator {
    private final Entity source;

    EntityBasedExplosionDamageCalculator(Entity entity) {
        this.source = entity;
    }

    public Optional<Float> getBlockExplosionResistance(Explosion explosion, BlockGetter blockGetter, BlockPos blockPos, BlockState blockState, FluidState fluidState) {
        return DefaultExplosionDamageCalculator.INSTANCE.getBlockExplosionResistance(explosion, blockGetter, blockPos, blockState, fluidState).map((float_) -> {
            return this.source.getBlockExplosionResistance(explosion, blockGetter, blockPos, blockState, fluidState, float_);
        });
    }

    public boolean shouldBlockExplode(Explosion explosion, BlockGetter blockGetter, BlockPos blockPos, BlockState blockState, float f) {
        return this.source.shouldBlockExplode(explosion, blockGetter, blockPos, blockState, f);
    }
}


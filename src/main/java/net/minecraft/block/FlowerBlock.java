package net.minecraft.block;

import net.minecraft.block.shape.VoxelShape;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.living.effect.StatusEffect;
import net.minecraft.unmapped.C_76113457;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.BlockView;

public class FlowerBlock extends PlantBlock {
    protected static final VoxelShape SHAPE = Block.block(5.0, 0.0, 5.0, 11.0, 10.0, 11.0);
    private final StatusEffect effect;
    private final int effectDuration;

    public FlowerBlock(StatusEffect statusEffect, int i, Block.Properties properties) {
        super(properties);
        this.effect = statusEffect;
        if (statusEffect.isInstant()) {
            this.effectDuration = i;
        } else {
            this.effectDuration = i * 20;
        }
    }

    @Override
    public VoxelShape getShape(BlockState blockState, BlockView blockView, BlockPos blockPos, C_76113457 c_76113457) {
        Vec3d vec3d = blockState.getOffset(blockView, blockPos);
        return SHAPE.move(vec3d.x, vec3d.y, vec3d.z);
    }

    @Override
    public Block.OffsetType getOffsetType() {
        return Block.OffsetType.XZ;
    }

    public StatusEffect getEffect() {
        return this.effect;
    }

    public int getEffectDuration() {
        return this.effectDuration;
    }
}


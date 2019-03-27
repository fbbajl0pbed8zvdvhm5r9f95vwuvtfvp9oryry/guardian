package net.minecraft.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.render.block.RenderType;
import net.minecraft.entity.EntityType;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.BlockView;

public class BarrierBlock extends Block {
    protected BarrierBlock(Block.Properties properties) {
        super(properties);
    }

    @Override
    public boolean propagatesSkyLight(BlockState blockState, BlockView blockView, BlockPos blockPos) {
        return true;
    }

    @Override
    public RenderType getRenderType(BlockState blockState) {
        return RenderType.INVISIBLE;
    }

    @Override
    public boolean hasAmbientOcclusion(BlockState blockState) {
        return false;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public float getAmbientOcclusionLightLevel(BlockState blockState, BlockView blockView, BlockPos blockPos) {
        return 1.0F;
    }

    @Override
    public boolean canSpawn(BlockState blockState, BlockView blockView, BlockPos blockPos, EntityType<?> entityType) {
        return false;
    }
}


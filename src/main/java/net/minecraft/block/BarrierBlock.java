package net.minecraft.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.render.block.RenderType;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class BarrierBlock extends Block {
    protected BarrierBlock() {
        super(Material.BARRIER);
        this.setUnbreakable();
        this.setBlastResistance(6000001.0F);
        this.disableStats();
        this.isTranslucent = true;
    }

    @Override
    public RenderType getRenderType(BlockState blockState) {
        return RenderType.INVISIBLE;
    }

    @Override
    public boolean isSolidRender(BlockState blockState) {
        return false;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public float getAmbientOcclusionLightLevel(BlockState blockState) {
        return 1.0F;
    }

    @Override
    public void dropItems(World world, BlockPos blockPos, BlockState blockState, float f, int i) {
    }

    @Override
    public FaceShape getFaceShape(WorldView worldView, BlockState blockState, BlockPos blockPos, Direction direction) {
        return FaceShape.UNDEFINED;
    }
}


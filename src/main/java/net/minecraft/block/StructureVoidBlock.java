package net.minecraft.block;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.render.block.RenderType;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class StructureVoidBlock extends Block {
    private static final Box SHAPE = new Box(0.3, 0.3, 0.3, 0.7, 0.7, 0.7);

    protected StructureVoidBlock() {
        super(Material.STRUCTURE_VOID);
        this.setUnbreakable();
        this.setBlastResistance(6000001.0F);
    }

    @Override
    public RenderType getRenderType(BlockState blockState) {
        return RenderType.INVISIBLE;
    }

    @Nullable
    @Override
    public Box getCollisionShape(BlockState blockState, World world, BlockPos blockPos) {
        return EMPTY_BLOCK_SHAPE;
    }

    @Override
    public Box getShape(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        return SHAPE;
    }

    @Override
    public boolean isSolidRender(BlockState blockState) {
        return false;
    }

    @Override
    public boolean isCube(BlockState blockState) {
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
}


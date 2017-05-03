package net.minecraft.block;

import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.piston.PistonMoveBehavior;
import net.minecraft.block.sound.BlockSounds;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.DyeColor;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class GlazedTerracottaBlock extends HorizontalFacingBlock {
    public GlazedTerracottaBlock(DyeColor dyeColor) {
        super(Material.STONE, MapColor.of(dyeColor));
        this.setStrength(1.4F);
        this.setSounds(BlockSounds.STONE);
        String string = dyeColor.getName();
        if (string.length() > 1) {
            String string2 = string.substring(0, 1).toUpperCase() + string.substring(1, string.length());
            this.setKey("glazedTerracotta" + string2);
        }

        this.setCreativeModeTab(CreativeModeTab.DECORATIONS);
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, FACING);
    }

    @Override
    public BlockState rotate(BlockState blockState, BlockRotation blockRotation) {
        return blockState.set(FACING, blockRotation.apply(blockState.get(FACING)));
    }

    @Override
    public BlockState mirror(BlockState blockState, BlockMirror blockMirror) {
        return blockState.rotate(blockMirror.rotation(blockState.get(FACING)));
    }

    @Override
    public BlockState getPlacementState(World world, BlockPos blockPos, Direction direction, float f, float g, float h, int i, LivingEntity livingEntity) {
        return this.defaultState().set(FACING, livingEntity.getHorizontalFacing().getOpposite());
    }

    @Override
    public int getMetadataFromState(BlockState blockState) {
        int i = 0;
        return i | blockState.get(FACING).getIdHorizontal();
    }

    @Override
    public BlockState getStateFromMetadata(int i) {
        return this.defaultState().set(FACING, Direction.byIdHorizontal(i));
    }

    @Override
    public PistonMoveBehavior getPistonMoveBehavior(BlockState blockState) {
        return PistonMoveBehavior.PUSH_ONLY;
    }
}


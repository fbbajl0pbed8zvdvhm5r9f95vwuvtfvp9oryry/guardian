package net.minecraft.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.EnumProperty;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.DyeColor;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DefaultedList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class ConcretePowderBlock extends FallingBlock {
    public static final EnumProperty<DyeColor> COLOR = EnumProperty.of("color", DyeColor.class);

    public ConcretePowderBlock() {
        super(Material.SAND);
        this.setDefaultState(this.stateDefinition.any().set(COLOR, DyeColor.WHITE));
        this.setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS);
    }

    @Override
    public void land(World world, BlockPos blockPos, BlockState blockState, BlockState blockState2) {
        if (blockState2.getMaterial().isLiquid()) {
            world.setBlockState(blockPos, Blocks.CONCRETE.defaultState().set(ColoredBlock.COLOR, blockState.get(COLOR)), 3);
        }
    }

    protected boolean convertToConcrete(World world, BlockPos blockPos, BlockState blockState) {
        boolean bl = false;

        for (Direction direction : Direction.values()) {
            if (direction != Direction.DOWN) {
                BlockPos blockPos2 = blockPos.offset(direction);
                if (world.getBlockState(blockPos2).getMaterial() == Material.WATER) {
                    bl = true;
                    break;
                }
            }
        }

        if (bl) {
            world.setBlockState(blockPos, Blocks.CONCRETE.defaultState().set(ColoredBlock.COLOR, blockState.get(COLOR)), 3);
        }

        return bl;
    }

    @Override
    public void neighborChanged(BlockState blockState, World world, BlockPos blockPos, Block block, BlockPos blockPos2) {
        if (!this.convertToConcrete(world, blockPos, blockState)) {
            super.neighborChanged(blockState, world, blockPos, block, blockPos2);
        }
    }

    @Override
    public void onAdded(World world, BlockPos blockPos, BlockState blockState) {
        if (!this.convertToConcrete(world, blockPos, blockState)) {
            super.onAdded(world, blockPos, blockState);
        }
    }

    @Override
    public int getDropItemMetadata(BlockState blockState) {
        return blockState.get(COLOR).getId();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void addToCreativeMenu(CreativeModeTab creativeModeTab, DefaultedList<ItemStack> defaultedList) {
        for (DyeColor dyeColor : DyeColor.values()) {
            defaultedList.add(new ItemStack(this, 1, dyeColor.getId()));
        }
    }

    @Override
    public MapColor getMapColor(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        return MapColor.of(blockState.get(COLOR));
    }

    @Override
    public BlockState getStateFromMetadata(int i) {
        return this.defaultState().set(COLOR, DyeColor.byId(i));
    }

    @Override
    public int getMetadataFromState(BlockState blockState) {
        return blockState.get(COLOR).getId();
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, COLOR);
    }
}


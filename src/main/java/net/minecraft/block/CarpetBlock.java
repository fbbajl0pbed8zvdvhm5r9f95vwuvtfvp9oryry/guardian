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
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DefaultedList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class CarpetBlock extends Block {
    public static final EnumProperty<DyeColor> COLOR = EnumProperty.of("color", DyeColor.class);
    protected static final Box SHAPE = new Box(0.0, 0.0, 0.0, 1.0, 0.0625, 1.0);

    protected CarpetBlock() {
        super(Material.CARPET);
        this.setDefaultState(this.stateDefinition.any().set(COLOR, DyeColor.WHITE));
        this.setTicksRandomly(true);
        this.setCreativeModeTab(CreativeModeTab.DECORATIONS);
    }

    @Override
    public Box getShape(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        return SHAPE;
    }

    @Override
    public MapColor getMapColor(BlockState blockState) {
        return blockState.get(COLOR).getMapColor();
    }

    @Override
    public boolean isSolidRender(BlockState blockState) {
        return false;
    }

    @Override
    public boolean isCube(BlockState blockState) {
        return false;
    }

    @Override
    public boolean canBePlaced(World world, BlockPos blockPos) {
        return super.canBePlaced(world, blockPos) && this.canSurvive(world, blockPos);
    }

    @Override
    public void neighborChanged(BlockState blockState, World world, BlockPos blockPos, Block block, BlockPos blockPos2) {
        this.canSurviveOrBreak(world, blockPos, blockState);
    }

    private boolean canSurviveOrBreak(World world, BlockPos blockPos, BlockState blockState) {
        if (!this.canSurvive(world, blockPos)) {
            this.dropItems(world, blockPos, blockState, 0);
            world.removeBlock(blockPos);
            return false;
        } else {
            return true;
        }
    }

    private boolean canSurvive(World world, BlockPos blockPos) {
        return !world.isAir(blockPos.down());
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean shouldRenderFace(BlockState blockState, WorldView worldView, BlockPos blockPos, Direction direction) {
        if (direction == Direction.UP) {
            return true;
        } else {
            return worldView.getBlockState(blockPos.offset(direction)).getBlock() == this
                ? true
                : super.shouldRenderFace(blockState, worldView, blockPos, direction);
        }
    }

    @Override
    public int getDropItemMetadata(BlockState blockState) {
        return blockState.get(COLOR).getId();
    }

    @Override
    public BlockState getStateFromMetadata(int i) {
        return this.defaultState().set(COLOR, DyeColor.byId(i));
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void addToCreativeMenu(Item item, CreativeModeTab creativeModeTab, DefaultedList<ItemStack> defaultedList) {
        for (int i = 0; i < 16; i++) {
            defaultedList.add(new ItemStack(item, 1, i));
        }
    }

    @Override
    public int getMetadataFromState(BlockState blockState) {
        return blockState.get(COLOR).getId();
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, COLOR);
    }

    @Override
    public FaceShape getFaceShape(WorldView worldView, BlockState blockState, BlockPos blockPos, Direction direction) {
        return direction == Direction.DOWN ? FaceShape.SOLID : FaceShape.UNDEFINED;
    }
}


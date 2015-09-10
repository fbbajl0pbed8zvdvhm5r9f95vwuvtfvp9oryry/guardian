package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.IntegerProperty;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.stat.Stats;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class CakeBlock extends Block {
    public static final IntegerProperty BITES = IntegerProperty.of("bites", 0, 6);

    protected CakeBlock() {
        super(Material.CAKE);
        this.setDefaultState(this.stateDefinition.any().set(BITES, 0));
        this.setTicksRandomly(true);
    }

    @Override
    public void updateShape(WorldView worldView, BlockPos blockPos) {
        float f = 0.0625F;
        float g = (1 + worldView.getBlockState(blockPos).get(BITES) * 2) / 16.0F;
        float h = 0.5F;
        this.setShape(new Box(g, 0.0, f, 1.0F - f, h, 1.0F - f));
    }

    @Override
    public void resetShape() {
        float f = 0.0625F;
        float g = 0.5F;
        this.setShape(new Box(f, 0.0, f, 1.0F - f, g, 1.0F - f));
    }

    @Override
    public Box getCollisionShape(BlockState blockState, World world, BlockPos blockPos) {
        float f = 0.0625F;
        float g = (1 + blockState.get(BITES) * 2) / 16.0F;
        float h = 0.5F;
        return new Box(blockPos.getX() + g, blockPos.getY(), blockPos.getZ() + f, blockPos.getX() + 1 - f, blockPos.getY() + h, blockPos.getZ() + 1 - f);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Box getOutlineShape(BlockState blockState, World world, BlockPos blockPos) {
        return this.getCollisionShape(blockState, world, blockPos);
    }

    @Override
    public boolean isCube(BlockState blockState) {
        return false;
    }

    @Override
    public boolean isSolidRender(BlockState blockState) {
        return false;
    }

    @Override
    public boolean use(
        World world,
        BlockPos blockPos,
        BlockState blockState,
        PlayerEntity playerEntity,
        InteractionHand interactionHand,
        ItemStack itemStack,
        Direction direction,
        float f,
        float g,
        float h
    ) {
        this.eat(world, blockPos, blockState, playerEntity);
        return true;
    }

    @Override
    public void startMining(World world, BlockPos blockPos, PlayerEntity playerEntity) {
        this.eat(world, blockPos, world.getBlockState(blockPos), playerEntity);
    }

    private void eat(World world, BlockPos blockPos, BlockState blockState, PlayerEntity playerEntity) {
        if (playerEntity.canEat(false)) {
            playerEntity.incrementStat(Stats.CAKE_SLICES_EATEN);
            playerEntity.getHungerManager().add(2, 0.1F);
            int i = blockState.get(BITES);
            if (i < 6) {
                world.setBlockState(blockPos, blockState.set(BITES, i + 1), 3);
            } else {
                world.removeBlock(blockPos);
            }
        }
    }

    @Override
    public boolean canBePlaced(World world, BlockPos blockPos) {
        return super.canBePlaced(world, blockPos) ? this.canSurvive(world, blockPos) : false;
    }

    @Override
    public void neighborChanged(World world, BlockPos blockPos, BlockState blockState, Block block) {
        if (!this.canSurvive(world, blockPos)) {
            world.removeBlock(blockPos);
        }
    }

    private boolean canSurvive(World world, BlockPos blockPos) {
        return world.getBlockState(blockPos.down()).getMaterial().isSolid();
    }

    @Override
    public int getBaseDropCount(Random random) {
        return 0;
    }

    @Override
    public Item getDropItem(BlockState blockState, Random random, int i) {
        return null;
    }

    @Override
    public ItemStack getPickItem(World world, BlockPos blockPos, BlockState blockState) {
        return new ItemStack(Items.CAKE);
    }

    @Override
    public BlockState getStateFromMetadata(int i) {
        return this.defaultState().set(BITES, i);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public BlockLayer getRenderLayer() {
        return BlockLayer.CUTOUT;
    }

    @Override
    public int getMetadataFromState(BlockState blockState) {
        return blockState.get(BITES);
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, BITES);
    }

    @Override
    public int getAnalogSignal(BlockState blockState, World world, BlockPos blockPos) {
        return (7 - blockState.get(BITES)) * 2;
    }

    @Override
    public boolean isAnalogSignalSource(BlockState blockState) {
        return true;
    }
}


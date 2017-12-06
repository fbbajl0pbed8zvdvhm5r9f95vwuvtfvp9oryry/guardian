package net.minecraft.block;

import com.google.common.collect.Maps;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.block.shape.VoxelShape;
import net.minecraft.block.shape.VoxelShapes;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.client.render.block.RenderType;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemLike;
import net.minecraft.item.ItemStack;
import net.minecraft.locale.I18n;
import net.minecraft.stat.Stats;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class FlowerPotBlock extends Block {
    private static final Map<Block, Block> BLOCKS_BY_CONTENT = Maps.newHashMap();
    protected static final VoxelShape SHAPE = VoxelShapes.block(0.3125, 0.0, 0.3125, 0.6875, 0.375, 0.6875);
    private final Block content;

    public FlowerPotBlock(Block block) {
        super(Material.DECORATION);
        this.content = block;
        BLOCKS_BY_CONTENT.put(block, this);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public String getName() {
        return I18n.translate("item.flowerPot.name");
    }

    @Override
    public VoxelShape getShape(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        return SHAPE;
    }

    @Override
    public boolean isSolidRender(BlockState blockState) {
        return false;
    }

    @Override
    public RenderType getRenderType(BlockState blockState) {
        return RenderType.MODEL;
    }

    @Override
    public boolean isCube(BlockState blockState) {
        return false;
    }

    @Override
    public boolean use(
        BlockState blockState,
        World world,
        BlockPos blockPos,
        PlayerEntity playerEntity,
        InteractionHand interactionHand,
        Direction direction,
        float f,
        float g,
        float h
    ) {
        ItemStack itemStack = playerEntity.getItemInHand(interactionHand);
        Item item = itemStack.getItem();
        Block block = item instanceof BlockItem ? BLOCKS_BY_CONTENT.getOrDefault(((BlockItem)item).getBlock(), Blocks.AIR) : Blocks.AIR;
        boolean bl = block == Blocks.AIR;
        boolean bl2 = this.content == Blocks.AIR;
        if (bl != bl2) {
            if (bl2) {
                world.setBlockState(blockPos, block.defaultState(), 3);
                playerEntity.incrementStat(Stats.FLOWERS_POTTED);
                if (!playerEntity.abilities.creativeMode) {
                    itemStack.decrease(1);
                }
            } else {
                ItemStack itemStack2 = new ItemStack(this.content);
                if (itemStack.isEmpty()) {
                    playerEntity.setItemInHand(interactionHand, itemStack2);
                } else if (!playerEntity.addItem(itemStack2)) {
                    playerEntity.dropItem(itemStack2, false);
                }

                world.setBlockState(blockPos, Blocks.FLOWER_POT.defaultState(), 3);
            }
        }

        return true;
    }

    @Override
    public ItemStack getPickItem(World world, BlockPos blockPos, BlockState blockState) {
        return new ItemStack(this.content);
    }

    @Override
    public ItemLike getDropItem(BlockState blockState, World world, BlockPos blockPos, int i) {
        return Blocks.FLOWER_POT;
    }

    @Override
    public void dropItems(BlockState blockState, World world, BlockPos blockPos, float f, int i) {
        super.dropItems(blockState, world, blockPos, f, i);
        if (this.content != Blocks.AIR) {
            dropItem(world, blockPos, new ItemStack(this.content));
        }
    }

    @Override
    public BlockState updateShape(BlockState blockState, Direction direction, BlockState blockState2, World world, BlockPos blockPos, BlockPos blockPos2) {
        return direction == Direction.DOWN && !blockState.getOutlineShape(world, blockPos)
            ? Blocks.AIR.defaultState()
            : super.updateShape(blockState, direction, blockState2, world, blockPos, blockPos2);
    }

    @Override
    public boolean canBePlaced(BlockState blockState, World world, BlockPos blockPos) {
        return world.getBlockState(blockPos.down()).isFullBlock();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public BlockLayer getRenderLayer() {
        return BlockLayer.CUTOUT;
    }

    @Override
    public FaceShape getFaceShape(WorldView worldView, BlockState blockState, BlockPos blockPos, Direction direction) {
        return FaceShape.UNDEFINED;
    }
}


package net.minecraft.block;

import java.util.Random;
import javax.annotation.Nullable;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.block.piston.PistonMoveBehavior;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.ItemStack;
import net.minecraft.stat.Stats;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.LightType;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class IceBlock extends TransparentBlock {
    public IceBlock() {
        super(Material.ICE);
        this.slipperiness = 0.98F;
        this.setTicksRandomly(true);
        this.setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS);
    }

    @Override
    public int getOpacity(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        return Blocks.WATER.defaultState().getOpacity(worldView, blockPos);
    }

    @Override
    public BlockLayer getRenderLayer() {
        return BlockLayer.TRANSLUCENT;
    }

    @Override
    public void afterMinedByPlayer(
        World world, PlayerEntity playerEntity, BlockPos blockPos, BlockState blockState, @Nullable BlockEntity blockEntity, ItemStack itemStack
    ) {
        playerEntity.incrementStat(Stats.MINED.get(this));
        playerEntity.addFatigue(0.005F);
        if (this.hasSilkTouchDrops() && EnchantmentHelper.getLevel(Enchantments.SILK_TOUCH, itemStack) > 0) {
            dropItem(world, blockPos, this.getSilkTouchDrop(blockState));
        } else {
            if (world.dimension.yeetsWater()) {
                world.removeBlock(blockPos);
                return;
            }

            int i = EnchantmentHelper.getLevel(Enchantments.FORTUNE, itemStack);
            blockState.dropItems(world, blockPos, i);
            Material material = world.getBlockState(blockPos.down()).getMaterial();
            if (material.blocksMovement() || material.isLiquid()) {
                world.setBlockState(blockPos, Blocks.FLOWING_WATER.defaultState());
            }
        }
    }

    @Override
    public int getBaseDropCount(BlockState blockState, Random random) {
        return 0;
    }

    @Override
    public void tick(BlockState blockState, World world, BlockPos blockPos, Random random) {
        if (world.getLight(LightType.BLOCK, blockPos) > 11 - blockState.getOpacity(world, blockPos)) {
            this.melt(blockState, world, blockPos);
        }
    }

    protected void melt(BlockState blockState, World world, BlockPos blockPos) {
        if (world.dimension.yeetsWater()) {
            world.removeBlock(blockPos);
        } else {
            blockState.dropItems(world, blockPos, 0);
            world.setBlockState(blockPos, Blocks.WATER.defaultState());
            world.neighborChanged(blockPos, Blocks.WATER, blockPos);
        }
    }

    @Override
    public PistonMoveBehavior getPistonMoveBehavior(BlockState blockState) {
        return PistonMoveBehavior.NORMAL;
    }
}


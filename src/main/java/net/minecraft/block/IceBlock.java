package net.minecraft.block;

import java.util.Random;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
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

public class IceBlock extends TransparentBlock {
    public IceBlock() {
        super(Material.ICE, false);
        this.slipperiness = 0.98F;
        this.setTicksRandomly(true);
        this.setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public BlockLayer getRenderLayer() {
        return BlockLayer.TRANSLUCENT;
    }

    @Override
    public void afterMinedByPlayer(
        World world, PlayerEntity playerEntity, BlockPos blockPos, BlockState blockState, @Nullable BlockEntity blockEntity, @Nullable ItemStack itemStack
    ) {
        playerEntity.incrementStat(Stats.blockMined(this));
        playerEntity.addFatigue(0.025F);
        if (this.hasSilkTouchDrops() && EnchantmentHelper.getLevel(Enchantments.SILK_TOUCH, itemStack) > 0) {
            ItemStack itemStack2 = this.getSilkTouchDrop(blockState);
            if (itemStack2 != null) {
                dropItem(world, blockPos, itemStack2);
            }
        } else {
            if (world.dimension.yeetsWater()) {
                world.removeBlock(blockPos);
                return;
            }

            int i = EnchantmentHelper.getLevel(Enchantments.FORTUNE, itemStack);
            this.dropItems(world, blockPos, blockState, i);
            Material material = world.getBlockState(blockPos.down()).getMaterial();
            if (material.blocksMovement() || material.isLiquid()) {
                world.setBlockState(blockPos, Blocks.FLOWING_WATER.defaultState());
            }
        }
    }

    @Override
    public int getBaseDropCount(Random random) {
        return 0;
    }

    @Override
    public void tick(World world, BlockPos blockPos, BlockState blockState, Random random) {
        if (world.getLight(LightType.BLOCK, blockPos) > 11 - this.defaultState().getOpacity()) {
            this.melt(world, blockPos);
        }
    }

    protected void melt(World world, BlockPos blockPos) {
        if (world.dimension.yeetsWater()) {
            world.removeBlock(blockPos);
        } else {
            this.dropItems(world, blockPos, world.getBlockState(blockPos), 0);
            world.setBlockState(blockPos, Blocks.WATER.defaultState());
            world.neighborChanged(blockPos, Blocks.WATER);
        }
    }

    @Override
    public PistonMoveBehavior getPistonMoveBehavior(BlockState blockState) {
        return PistonMoveBehavior.NORMAL;
    }
}


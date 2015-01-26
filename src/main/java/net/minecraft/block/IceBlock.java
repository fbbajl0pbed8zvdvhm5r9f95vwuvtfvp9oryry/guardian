package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.enchantment.EnchantmentHelper;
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
    public void afterMinedByPlayer(World world, PlayerEntity playerEntity, BlockPos blockPos, BlockState blockState, BlockEntity blockEntity) {
        playerEntity.incrementStat(Stats.BLOCKS_MINED[Block.getId(this)]);
        playerEntity.addFatigue(0.025F);
        if (this.hasSilkTouchDrops() && EnchantmentHelper.hasSilkTouch(playerEntity)) {
            ItemStack itemStack = this.getSilkTouchDrop(blockState);
            if (itemStack != null) {
                dropItem(world, blockPos, itemStack);
            }
        } else {
            if (world.dimension.yeetsWater()) {
                world.removeBlock(blockPos);
                return;
            }

            int i = EnchantmentHelper.getFortuneLevel(playerEntity);
            this.dropItems(world, blockPos, blockState, i);
            Material material = world.getBlockState(blockPos.down()).getBlock().getMaterial();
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
        if (world.getLight(LightType.BLOCK, blockPos) > 11 - this.getOpacity()) {
            if (world.dimension.yeetsWater()) {
                world.removeBlock(blockPos);
            } else {
                this.dropItems(world, blockPos, world.getBlockState(blockPos), 0);
                world.setBlockState(blockPos, Blocks.WATER.defaultState());
            }
        }
    }

    @Override
    public int getPistonMoveBehavior() {
        return 0;
    }
}


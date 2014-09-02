package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.client.particle.ParticleType;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class RedstoneOreBlock extends Block {
    private final boolean lit;

    public RedstoneOreBlock(boolean var1) {
        super(Material.STONE);
        if (var1) {
            this.setTickRandomly(true);
        }

        this.lit = var1;
    }

    @Override
    public int getTickRate(World var1) {
        return 30;
    }

    @Override
    public void onBlockBreakStart(World var1, BlockPos var2, PlayerEntity var3) {
        this.activateGlowing(var1, var2);
        super.onBlockBreakStart(var1, var2, var3);
    }

    @Override
    public void onSteppedOn(World var1, BlockPos var2, Entity var3) {
        this.activateGlowing(var1, var2);
        super.onSteppedOn(var1, var2, var3);
    }

    @Override
    public boolean onUse(World var1, BlockPos var2, BlockState var3, PlayerEntity var4, Direction var5, float var6, float var7, float var8) {
        this.activateGlowing(var1, var2);
        return super.onUse(var1, var2, var3, var4, var5, var6, var7, var8);
    }

    private void activateGlowing(World var1, BlockPos var2) {
        this.emitParticles(var1, var2);
        if (this == Blocks.REDSTONE_ORE) {
            var1.setBlockState(var2, Blocks.LIT_REDSTONE_ORE.getDefaultState());
        }
    }

    @Override
    public void onScheduledTick(World var1, BlockPos var2, BlockState var3, Random var4) {
        if (this == Blocks.LIT_REDSTONE_ORE) {
            var1.setBlockState(var2, Blocks.REDSTONE_ORE.getDefaultState());
        }
    }

    @Override
    public Item getDropItem(BlockState var1, Random var2, int var3) {
        return Items.REDSTONE;
    }

    @Override
    public int getBonusDrops(int var1, Random var2) {
        return this.getDropCount(var2) + var2.nextInt(var1 + 1);
    }

    @Override
    public int getDropCount(Random var1) {
        return 4 + var1.nextInt(2);
    }

    @Override
    public void randomDropAsItem(World var1, BlockPos var2, BlockState var3, float var4, int var5) {
        super.randomDropAsItem(var1, var2, var3, var4, var5);
        if (this.getDropItem(var3, var1.random, var5) != Item.fromBlock(this)) {
            int var6 = 1 + var1.random.nextInt(5);
            this.dropExperience(var1, var2, var6);
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void randomDisplayTick(World var1, BlockPos var2, BlockState var3, Random var4) {
        if (this.lit) {
            this.emitParticles(var1, var2);
        }
    }

    private void emitParticles(World var1, BlockPos var2) {
        Random var3 = var1.random;
        double var4 = 0.0625;

        for (int var6 = 0; var6 < 6; var6++) {
            double var7 = var2.getX() + var3.nextFloat();
            double var9 = var2.getY() + var3.nextFloat();
            double var11 = var2.getZ() + var3.nextFloat();
            if (var6 == 0 && !var1.getBlockState(var2.up()).getBlock().hasTransparency()) {
                var9 = var2.getY() + var4 + 1.0;
            }

            if (var6 == 1 && !var1.getBlockState(var2.down()).getBlock().hasTransparency()) {
                var9 = var2.getY() - var4;
            }

            if (var6 == 2 && !var1.getBlockState(var2.south()).getBlock().hasTransparency()) {
                var11 = var2.getZ() + var4 + 1.0;
            }

            if (var6 == 3 && !var1.getBlockState(var2.north()).getBlock().hasTransparency()) {
                var11 = var2.getZ() - var4;
            }

            if (var6 == 4 && !var1.getBlockState(var2.east()).getBlock().hasTransparency()) {
                var7 = var2.getX() + var4 + 1.0;
            }

            if (var6 == 5 && !var1.getBlockState(var2.west()).getBlock().hasTransparency()) {
                var7 = var2.getX() - var4;
            }

            if (var7 < var2.getX() || var7 > var2.getX() + 1 || var9 < 0.0 || var9 > var2.getY() + 1 || var11 < var2.getZ() || var11 > var2.getZ() + 1) {
                var1.addParticle(ParticleType.REDSTONE, var7, var9, var11, 0.0, 0.0, 0.0);
            }
        }
    }

    @Override
    protected ItemStack createStackFromBlock(BlockState var1) {
        return new ItemStack(Blocks.REDSTONE_ORE);
    }
}


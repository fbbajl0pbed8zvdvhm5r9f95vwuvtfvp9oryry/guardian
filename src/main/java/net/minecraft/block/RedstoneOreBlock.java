package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.particle.ParticleType;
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
            this.setTicksRandomly(true);
        }

        this.lit = var1;
    }

    @Override
    public int getTickRate(World var1) {
        return 30;
    }

    @Override
    public void startMining(World var1, BlockPos var2, PlayerEntity var3) {
        this.interact(var1, var2);
        super.startMining(var1, var2, var3);
    }

    @Override
    public void onSteppedOn(World var1, BlockPos var2, Entity var3) {
        this.interact(var1, var2);
        super.onSteppedOn(var1, var2, var3);
    }

    @Override
    public boolean use(World var1, BlockPos var2, BlockState var3, PlayerEntity var4, Direction var5, float var6, float var7, float var8) {
        this.interact(var1, var2);
        return super.use(var1, var2, var3, var4, var5, var6, var7, var8);
    }

    private void interact(World var1, BlockPos var2) {
        this.addParticles(var1, var2);
        if (this == Blocks.REDSTONE_ORE) {
            var1.setBlockState(var2, Blocks.LIT_REDSTONE_ORE.defaultState());
        }
    }

    @Override
    public void tick(World var1, BlockPos var2, BlockState var3, Random var4) {
        if (this == Blocks.LIT_REDSTONE_ORE) {
            var1.setBlockState(var2, Blocks.REDSTONE_ORE.defaultState());
        }
    }

    @Override
    public Item getDropItem(BlockState var1, Random var2, int var3) {
        return Items.REDSTONE;
    }

    @Override
    public int getDropCount(int var1, Random var2) {
        return this.getBaseDropCount(var2) + var2.nextInt(var1 + 1);
    }

    @Override
    public int getBaseDropCount(Random var1) {
        return 4 + var1.nextInt(2);
    }

    @Override
    public void dropItems(World var1, BlockPos var2, BlockState var3, float var4, int var5) {
        super.dropItems(var1, var2, var3, var4, var5);
        if (this.getDropItem(var3, var1.random, var5) != Item.byBlock(this)) {
            int var6 = 1 + var1.random.nextInt(5);
            this.dropXp(var1, var2, var6);
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void randomDisplayTick(World var1, BlockPos var2, BlockState var3, Random var4) {
        if (this.lit) {
            this.addParticles(var1, var2);
        }
    }

    private void addParticles(World var1, BlockPos var2) {
        Random var3 = var1.random;
        double var4 = 0.0625;

        for (int var6 = 0; var6 < 6; var6++) {
            double var7 = var2.getX() + var3.nextFloat();
            double var9 = var2.getY() + var3.nextFloat();
            double var11 = var2.getZ() + var3.nextFloat();
            if (var6 == 0 && !var1.getBlockState(var2.up()).getBlock().isSolidRender()) {
                var9 = var2.getY() + var4 + 1.0;
            }

            if (var6 == 1 && !var1.getBlockState(var2.down()).getBlock().isSolidRender()) {
                var9 = var2.getY() - var4;
            }

            if (var6 == 2 && !var1.getBlockState(var2.south()).getBlock().isSolidRender()) {
                var11 = var2.getZ() + var4 + 1.0;
            }

            if (var6 == 3 && !var1.getBlockState(var2.north()).getBlock().isSolidRender()) {
                var11 = var2.getZ() - var4;
            }

            if (var6 == 4 && !var1.getBlockState(var2.east()).getBlock().isSolidRender()) {
                var7 = var2.getX() + var4 + 1.0;
            }

            if (var6 == 5 && !var1.getBlockState(var2.west()).getBlock().isSolidRender()) {
                var7 = var2.getX() - var4;
            }

            if (var7 < var2.getX() || var7 > var2.getX() + 1 || var9 < 0.0 || var9 > var2.getY() + 1 || var11 < var2.getZ() || var11 > var2.getZ() + 1) {
                var1.addParticle(ParticleType.REDSTONE, var7, var9, var11, 0.0, 0.0, 0.0);
            }
        }
    }

    @Override
    protected ItemStack getSilkTouchDrop(BlockState var1) {
        return new ItemStack(Blocks.REDSTONE_ORE);
    }
}


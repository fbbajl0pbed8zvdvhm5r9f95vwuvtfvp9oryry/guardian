package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

public class RedstoneOreBlock extends Block {
    private boolean lit;

    public RedstoneOreBlock(int var1, int var2, boolean var3) {
        super(var1, var2, Material.STONE);
        if (var3) {
            this.setTickRandomly(true);
        }

        this.lit = var3;
    }

    @Override
    public int method_473() {
        return 30;
    }

    @Override
    public void onBlockBreakStart(World var1, int var2, int var3, int var4, PlayerEntity var5) {
        this.method_377(var1, var2, var3, var4);
        super.onBlockBreakStart(var1, var2, var3, var4, var5);
    }

    @Override
    public void method_437(World var1, int var2, int var3, int var4, Entity var5) {
        this.method_377(var1, var2, var3, var4);
        super.method_437(var1, var2, var3, var4, var5);
    }

    @Override
    public boolean onActivated(World var1, int var2, int var3, int var4, PlayerEntity var5, int var6, float var7, float var8, float var9) {
        this.method_377(var1, var2, var3, var4);
        return super.onActivated(var1, var2, var3, var4, var5, var6, var7, var8, var9);
    }

    private void method_377(World var1, int var2, int var3, int var4) {
        this.method_378(var1, var2, var3, var4);
        if (this.id == Block.REDSTONE_ORE.id) {
            var1.method_3690(var2, var3, var4, Block.LIT_REDSTONE_ORE.id);
        }
    }

    @Override
    public void onTick(World var1, int var2, int var3, int var4, Random var5) {
        if (this.id == Block.LIT_REDSTONE_ORE.id) {
            var1.method_3690(var2, var3, var4, Block.REDSTONE_ORE.id);
        }
    }

    @Override
    public int method_398(int var1, Random var2, int var3) {
        return Item.REDSTONE.id;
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
    public void method_410(World var1, int var2, int var3, int var4, int var5, float var6, int var7) {
        super.method_410(var1, var2, var3, var4, var5, var6, var7);
        if (this.method_398(var5, var1.random, var7) != this.id) {
            int var8 = 1 + var1.random.nextInt(5);
            this.method_461(var1, var2, var3, var4, var8);
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void spawnParticles(World var1, int var2, int var3, int var4, Random var5) {
        if (this.lit) {
            this.method_378(var1, var2, var3, var4);
        }
    }

    private void method_378(World var1, int var2, int var3, int var4) {
        Random var5 = var1.random;
        double var6 = 0.0625;

        for (int var8 = 0; var8 < 6; var8++) {
            double var9 = var2 + var5.nextFloat();
            double var11 = var3 + var5.nextFloat();
            double var13 = var4 + var5.nextFloat();
            if (var8 == 0 && !var1.isTransparent(var2, var3 + 1, var4)) {
                var11 = var3 + 1 + var6;
            }

            if (var8 == 1 && !var1.isTransparent(var2, var3 - 1, var4)) {
                var11 = var3 + 0 - var6;
            }

            if (var8 == 2 && !var1.isTransparent(var2, var3, var4 + 1)) {
                var13 = var4 + 1 + var6;
            }

            if (var8 == 3 && !var1.isTransparent(var2, var3, var4 - 1)) {
                var13 = var4 + 0 - var6;
            }

            if (var8 == 4 && !var1.isTransparent(var2 + 1, var3, var4)) {
                var9 = var2 + 1 + var6;
            }

            if (var8 == 5 && !var1.isTransparent(var2 - 1, var3, var4)) {
                var9 = var2 + 0 - var6;
            }

            if (var9 < var2 || var9 > var2 + 1 || var11 < 0.0 || var11 > var3 + 1 || var13 < var4 || var13 > var4 + 1) {
                var1.spawnParticle("reddust", var9, var11, var13, 0.0, 0.0, 0.0);
            }
        }
    }

    @Override
    protected ItemStack method_448(int var1) {
        return new ItemStack(Block.REDSTONE_ORE);
    }
}


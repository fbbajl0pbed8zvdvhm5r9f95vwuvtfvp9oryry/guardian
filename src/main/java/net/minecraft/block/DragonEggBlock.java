package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.entity.FallingBlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

public class DragonEggBlock extends Block {
    public DragonEggBlock() {
        super(Material.EGG);
        this.setBoundingBox(0.0625F, 0.0F, 0.0625F, 0.9375F, 1.0F, 0.9375F);
    }

    @Override
    public void breakNaturally(World var1, int var2, int var3, int var4) {
        var1.method_3599(var2, var3, var4, this, this.getTickRate(var1));
    }

    @Override
    public void onNeighborUpdate(World var1, int var2, int var3, int var4, Block var5) {
        var1.method_3599(var2, var3, var4, this, this.getTickRate(var1));
    }

    @Override
    public void onTick(World var1, int var2, int var3, int var4, Random var5) {
        this.method_307(var1, var2, var3, var4);
    }

    private void method_307(World var1, int var2, int var3, int var4) {
        if (FallingBlock.method_6482(var1, var2, var3 - 1, var4) && var3 >= 0) {
            byte var5 = 32;
            if (!FallingBlock.instantFall && var1.isRegionLoaded(var2 - var5, var3 - var5, var4 - var5, var2 + var5, var3 + var5, var4 + var5)) {
                FallingBlockEntity var6 = new FallingBlockEntity(var1, var2 + 0.5F, var3 + 0.5F, var4 + 0.5F, this);
                var1.spawnEntity(var6);
            } else {
                var1.method_4722(var2, var3, var4);

                while (FallingBlock.method_6482(var1, var2, var3 - 1, var4) && var3 > 0) {
                    var3--;
                }

                if (var3 > 0) {
                    var1.setBlock(var2, var3, var4, this, 0, 2);
                }
            }
        }
    }

    @Override
    public boolean onActivated(World var1, int var2, int var3, int var4, PlayerEntity var5, int var6, float var7, float var8, float var9) {
        this.teleport(var1, var2, var3, var4);
        return true;
    }

    @Override
    public void onBlockBreakStart(World var1, int var2, int var3, int var4, PlayerEntity var5) {
        this.teleport(var1, var2, var3, var4);
    }

    private void teleport(World var1, int var2, int var3, int var4) {
        if (var1.getBlock(var2, var3, var4) == this) {
            for (int var5 = 0; var5 < 1000; var5++) {
                int var6 = var2 + var1.random.nextInt(16) - var1.random.nextInt(16);
                int var7 = var3 + var1.random.nextInt(8) - var1.random.nextInt(8);
                int var8 = var4 + var1.random.nextInt(16) - var1.random.nextInt(16);
                if (var1.getBlock(var6, var7, var8).material == Material.AIR) {
                    if (!var1.isClient) {
                        var1.setBlock(var6, var7, var8, this, var1.getBlockData(var2, var3, var4), 2);
                        var1.method_4722(var2, var3, var4);
                    } else {
                        short var9 = 128;

                        for (int var10 = 0; var10 < var9; var10++) {
                            double var11 = var1.random.nextDouble();
                            float var13 = (var1.random.nextFloat() - 0.5F) * 0.2F;
                            float var14 = (var1.random.nextFloat() - 0.5F) * 0.2F;
                            float var15 = (var1.random.nextFloat() - 0.5F) * 0.2F;
                            double var16 = var6 + (var2 - var6) * var11 + (var1.random.nextDouble() - 0.5) * 1.0 + 0.5;
                            double var18 = var7 + (var3 - var7) * var11 + var1.random.nextDouble() * 1.0 - 0.5;
                            double var20 = var8 + (var4 - var8) * var11 + (var1.random.nextDouble() - 0.5) * 1.0 + 0.5;
                            var1.spawnParticle("portal", var16, var18, var20, var13, var14, var15);
                        }
                    }

                    return;
                }
            }
        }
    }

    @Override
    public int getTickRate(World var1) {
        return 5;
    }

    @Override
    public boolean hasTransparency() {
        return false;
    }

    @Override
    public boolean renderAsNormalBlock() {
        return false;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean shouldRenderSide(BlockView var1, int var2, int var3, int var4, int var5) {
        return true;
    }

    @Override
    public int getBlockType() {
        return 27;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Item method_407(World var1, int var2, int var3, int var4) {
        return Item.byRawId(0);
    }
}


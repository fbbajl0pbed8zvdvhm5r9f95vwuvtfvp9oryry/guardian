package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.texture.SpriteRegistry;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.HugeMushroomFeature;

public class MushroomPlantBlock extends PlantBlock {
    private final String spriteName;

    protected MushroomPlantBlock(int var1, String var2) {
        super(var1);
        this.spriteName = var2;
        float var3 = 0.2F;
        this.setShape(0.5F - var3, 0.0F, 0.5F - var3, 0.5F + var3, var3 * 2.0F, 0.5F + var3);
        this.setTicksRandomly(true);
    }

    @Override
    public void tick(World var1, int var2, int var3, int var4, Random var5) {
        if (var5.nextInt(25) == 0) {
            byte var6 = 4;
            int var7 = 5;

            for (int var8 = var2 - var6; var8 <= var2 + var6; var8++) {
                for (int var9 = var4 - var6; var9 <= var4 + var6; var9++) {
                    for (int var10 = var3 - 1; var10 <= var3 + 1; var10++) {
                        if (var1.getBlock(var8, var10, var9) == this.id && --var7 <= 0) {
                            return;
                        }
                    }
                }
            }

            int var12 = var2 + var5.nextInt(3) - 1;
            int var13 = var3 + var5.nextInt(2) - var5.nextInt(2);
            int var14 = var4 + var5.nextInt(3) - 1;

            for (int var11 = 0; var11 < 4; var11++) {
                if (var1.isAir(var12, var13, var14) && this.canSurvive(var1, var12, var13, var14)) {
                    var2 = var12;
                    var3 = var13;
                    var4 = var14;
                }

                var12 = var2 + var5.nextInt(3) - 1;
                var13 = var3 + var5.nextInt(2) - var5.nextInt(2);
                var14 = var4 + var5.nextInt(3) - 1;
            }

            if (var1.isAir(var12, var13, var14) && this.canSurvive(var1, var12, var13, var14)) {
                var1.setBlock(var12, var13, var14, this.id);
            }
        }
    }

    @Override
    public boolean canBePlaced(World var1, int var2, int var3, int var4) {
        return super.canBePlaced(var1, var2, var3, var4) && this.canSurvive(var1, var2, var3, var4);
    }

    @Override
    protected boolean canBePlacedOn(int var1) {
        return Block.IS_SOLID_RENDER[var1];
    }

    @Override
    public boolean canSurvive(World var1, int var2, int var3, int var4) {
        if (var3 >= 0 && var3 < 256) {
            int var5 = var1.getBlock(var2, var3 - 1, var4);
            return var5 == Block.MYCELIUM.id || var1.getActualLight(var2, var3, var4) < 13 && this.canBePlacedOn(var5);
        } else {
            return false;
        }
    }

    public boolean grow(World var1, int var2, int var3, int var4, Random var5) {
        int var6 = var1.getBlockMetadata(var2, var3, var4);
        var1.removeBlock(var2, var3, var4);
        HugeMushroomFeature var7 = null;
        if (this.id == Block.BROWN_MUSHROOM.id) {
            var7 = new HugeMushroomFeature(0);
        } else if (this.id == Block.RED_MUSHROOM.id) {
            var7 = new HugeMushroomFeature(1);
        }

        if (var7 != null && var7.place(var1, var5, var2, var3, var4)) {
            return true;
        }

        var1.setBlockWithMetadata(var2, var3, var4, this.id, var6, 3);
        return false;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerSprites(SpriteRegistry var1) {
        this.sprite = var1.registerSprite(this.spriteName);
    }
}


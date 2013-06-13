package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.client.render.texture.SpriteRegistry;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;

public class FarmlandBlock extends Block {
    @Environment(EnvType.CLIENT)
    private Sprite spriteWet;
    @Environment(EnvType.CLIENT)
    private Sprite spriteDry;

    protected FarmlandBlock(int var1) {
        super(var1, Material.DIRT);
        this.setTicksRandomly(true);
        this.setShape(0.0F, 0.0F, 0.0F, 1.0F, 0.9375F, 1.0F);
        this.setOpacity(255);
    }

    @Override
    public Box getCollisionShape(World var1, int var2, int var3, int var4) {
        return Box.getPool().create(var2 + 0, var3 + 0, var4 + 0, var2 + 1, var3 + 1, var4 + 1);
    }

    @Override
    public boolean isSolidRender() {
        return false;
    }

    @Override
    public boolean isCube() {
        return false;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Sprite getSprite(int var1, int var2) {
        if (var1 == 1) {
            return var2 > 0 ? this.spriteWet : this.spriteDry;
        } else {
            return Block.DIRT.getSprite(var1);
        }
    }

    @Override
    public void tick(World var1, int var2, int var3, int var4, Random var5) {
        if (!this.isNearWater(var1, var2, var3, var4) && !var1.isRaining(var2, var3 + 1, var4)) {
            int var6 = var1.getBlockMetadata(var2, var3, var4);
            if (var6 > 0) {
                var1.setBlockMetadata(var2, var3, var4, var6 - 1, 2);
            } else if (!this.isUnderCrop(var1, var2, var3, var4)) {
                var1.setBlock(var2, var3, var4, Block.DIRT.id);
            }
        } else {
            var1.setBlockMetadata(var2, var3, var4, 7, 2);
        }
    }

    @Override
    public void onFallenOn(World var1, int var2, int var3, int var4, Entity var5, float var6) {
        if (!var1.isMultiplayer && var1.random.nextFloat() < var6 - 0.5F) {
            if (!(var5 instanceof PlayerEntity) && !var1.getGameRules().getBoolean("mobGriefing")) {
                return;
            }

            var1.setBlock(var2, var3, var4, Block.DIRT.id);
        }
    }

    private boolean isUnderCrop(World var1, int var2, int var3, int var4) {
        byte var5 = 0;

        for (int var6 = var2 - var5; var6 <= var2 + var5; var6++) {
            for (int var7 = var4 - var5; var7 <= var4 + var5; var7++) {
                int var8 = var1.getBlock(var6, var3 + 1, var7);
                if (var8 == Block.WHEAT.id
                    || var8 == Block.MELON_STEM.id
                    || var8 == Block.PUMPKIN_STEM.id
                    || var8 == Block.POTATOES.id
                    || var8 == Block.CARROTS.id) {
                    return true;
                }
            }
        }

        return false;
    }

    private boolean isNearWater(World var1, int var2, int var3, int var4) {
        for (int var5 = var2 - 4; var5 <= var2 + 4; var5++) {
            for (int var6 = var3; var6 <= var3 + 1; var6++) {
                for (int var7 = var4 - 4; var7 <= var4 + 4; var7++) {
                    if (var1.getMaterial(var5, var6, var7) == Material.WATER) {
                        return true;
                    }
                }
            }
        }

        return false;
    }

    @Override
    public void neighborChanged(World var1, int var2, int var3, int var4, int var5) {
        super.neighborChanged(var1, var2, var3, var4, var5);
        Material var6 = var1.getMaterial(var2, var3 + 1, var4);
        if (var6.isSolid()) {
            var1.setBlock(var2, var3, var4, Block.DIRT.id);
        }
    }

    @Override
    public int getDropItem(int var1, Random var2, int var3) {
        return Block.DIRT.getDropItem(0, var2, var3);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getPickItem(World var1, int var2, int var3, int var4) {
        return Block.DIRT.id;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerSprites(SpriteRegistry var1) {
        this.spriteWet = var1.registerSprite(this.getSpriteName() + "_wet");
        this.spriteDry = var1.registerSprite(this.getSpriteName() + "_dry");
    }
}


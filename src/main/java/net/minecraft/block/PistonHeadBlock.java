package net.minecraft.block;

import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.client.render.texture.SpriteRegistry;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Directions;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class PistonHeadBlock extends Block {
    @Environment(EnvType.CLIENT)
    private Sprite forcedSprite;

    public PistonHeadBlock() {
        super(Material.PISTON);
        this.setSounds(STONE_SOUNDS);
        this.setStrength(0.5F);
    }

    @Environment(EnvType.CLIENT)
    public void setForcedSprite(Sprite var1) {
        this.forcedSprite = var1;
    }

    @Environment(EnvType.CLIENT)
    public void clearForcedSprite() {
        this.forcedSprite = null;
    }

    @Override
    public void beforeMinedByPlayer(World var1, int var2, int var3, int var4, int var5, PlayerEntity var6) {
        if (var6.abilities.creativeMode) {
            int var7 = getFacing(var5);
            Block var8 = var1.getBlock(var2 - Directions.X_OFFSET[var7], var3 - Directions.Y_OFFSET[var7], var4 - Directions.Z_OFFSET[var7]);
            if (var8 == Blocks.PISTON || var8 == Blocks.STICKY_PISTON) {
                var1.removeBlock(var2 - Directions.X_OFFSET[var7], var3 - Directions.Y_OFFSET[var7], var4 - Directions.Z_OFFSET[var7]);
            }
        }

        super.beforeMinedByPlayer(var1, var2, var3, var4, var5, var6);
    }

    @Override
    public void onRemoved(World var1, int var2, int var3, int var4, Block var5, int var6) {
        super.onRemoved(var1, var2, var3, var4, var5, var6);
        int var7 = Directions.OPPOSITE[getFacing(var6)];
        var2 += Directions.X_OFFSET[var7];
        var3 += Directions.Y_OFFSET[var7];
        var4 += Directions.Z_OFFSET[var7];
        Block var8 = var1.getBlock(var2, var3, var4);
        if (var8 == Blocks.PISTON || var8 == Blocks.STICKY_PISTON) {
            var6 = var1.getBlockMetadata(var2, var3, var4);
            if (PistonBaseBlock.isExtended(var6)) {
                var8.dropItems(var1, var2, var3, var4, var6, 0);
                var1.removeBlock(var2, var3, var4);
            }
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Sprite getSprite(int var1, int var2) {
        int var3 = getFacing(var2);
        if (var1 == var3) {
            if (this.forcedSprite != null) {
                return this.forcedSprite;
            } else {
                return (var2 & 8) != 0 ? PistonBaseBlock.getSprites("piston_top_sticky") : PistonBaseBlock.getSprites("piston_top_normal");
            }
        } else {
            return var3 < 6 && var1 == Directions.OPPOSITE[var3] ? PistonBaseBlock.getSprites("piston_top_normal") : PistonBaseBlock.getSprites("piston_side");
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerSprites(SpriteRegistry var1) {
    }

    @Override
    public int getRenderType() {
        return 17;
    }

    @Override
    public boolean isSolidRender() {
        return false;
    }

    @Override
    public boolean isCube() {
        return false;
    }

    @Override
    public boolean canBePlaced(World var1, int var2, int var3, int var4) {
        return false;
    }

    @Override
    public boolean canBePlaced(World var1, int var2, int var3, int var4, int var5) {
        return false;
    }

    @Override
    public int getBaseDropCount(Random var1) {
        return 0;
    }

    @Override
    public void addCollisions(World var1, int var2, int var3, int var4, Box var5, List var6, Entity var7) {
        int var8 = var1.getBlockMetadata(var2, var3, var4);
        float var9 = 0.25F;
        float var10 = 0.375F;
        float var11 = 0.625F;
        float var12 = 0.25F;
        float var13 = 0.75F;
        switch (getFacing(var8)) {
            case 0:
                this.setShape(0.0F, 0.0F, 0.0F, 1.0F, 0.25F, 1.0F);
                super.addCollisions(var1, var2, var3, var4, var5, var6, var7);
                this.setShape(0.375F, 0.25F, 0.375F, 0.625F, 1.0F, 0.625F);
                super.addCollisions(var1, var2, var3, var4, var5, var6, var7);
                break;
            case 1:
                this.setShape(0.0F, 0.75F, 0.0F, 1.0F, 1.0F, 1.0F);
                super.addCollisions(var1, var2, var3, var4, var5, var6, var7);
                this.setShape(0.375F, 0.0F, 0.375F, 0.625F, 0.75F, 0.625F);
                super.addCollisions(var1, var2, var3, var4, var5, var6, var7);
                break;
            case 2:
                this.setShape(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 0.25F);
                super.addCollisions(var1, var2, var3, var4, var5, var6, var7);
                this.setShape(0.25F, 0.375F, 0.25F, 0.75F, 0.625F, 1.0F);
                super.addCollisions(var1, var2, var3, var4, var5, var6, var7);
                break;
            case 3:
                this.setShape(0.0F, 0.0F, 0.75F, 1.0F, 1.0F, 1.0F);
                super.addCollisions(var1, var2, var3, var4, var5, var6, var7);
                this.setShape(0.25F, 0.375F, 0.0F, 0.75F, 0.625F, 0.75F);
                super.addCollisions(var1, var2, var3, var4, var5, var6, var7);
                break;
            case 4:
                this.setShape(0.0F, 0.0F, 0.0F, 0.25F, 1.0F, 1.0F);
                super.addCollisions(var1, var2, var3, var4, var5, var6, var7);
                this.setShape(0.375F, 0.25F, 0.25F, 0.625F, 0.75F, 1.0F);
                super.addCollisions(var1, var2, var3, var4, var5, var6, var7);
                break;
            case 5:
                this.setShape(0.75F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
                super.addCollisions(var1, var2, var3, var4, var5, var6, var7);
                this.setShape(0.0F, 0.375F, 0.25F, 0.75F, 0.625F, 0.75F);
                super.addCollisions(var1, var2, var3, var4, var5, var6, var7);
        }

        this.setShape(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
    }

    @Override
    public void updateShape(WorldView var1, int var2, int var3, int var4) {
        int var5 = var1.getBlockMetadata(var2, var3, var4);
        float var6 = 0.25F;
        switch (getFacing(var5)) {
            case 0:
                this.setShape(0.0F, 0.0F, 0.0F, 1.0F, 0.25F, 1.0F);
                break;
            case 1:
                this.setShape(0.0F, 0.75F, 0.0F, 1.0F, 1.0F, 1.0F);
                break;
            case 2:
                this.setShape(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 0.25F);
                break;
            case 3:
                this.setShape(0.0F, 0.0F, 0.75F, 1.0F, 1.0F, 1.0F);
                break;
            case 4:
                this.setShape(0.0F, 0.0F, 0.0F, 0.25F, 1.0F, 1.0F);
                break;
            case 5:
                this.setShape(0.75F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
        }
    }

    @Override
    public void neighborChanged(World var1, int var2, int var3, int var4, Block var5) {
        int var6 = getFacing(var1.getBlockMetadata(var2, var3, var4));
        Block var7 = var1.getBlock(var2 - Directions.X_OFFSET[var6], var3 - Directions.Y_OFFSET[var6], var4 - Directions.Z_OFFSET[var6]);
        if (var7 != Blocks.PISTON && var7 != Blocks.STICKY_PISTON) {
            var1.removeBlock(var2, var3, var4);
        } else {
            var7.neighborChanged(var1, var2 - Directions.X_OFFSET[var6], var3 - Directions.Y_OFFSET[var6], var4 - Directions.Z_OFFSET[var6], var5);
        }
    }

    public static int getFacing(int var0) {
        return var0 & 7;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Item getPickItem(World var1, int var2, int var3, int var4) {
        int var5 = var1.getBlockMetadata(var2, var3, var4);
        return (var5 & 8) != 0 ? Item.byBlock(Blocks.STICKY_PISTON) : Item.byBlock(Blocks.PISTON);
    }
}


package net.minecraft.block;

import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.EndPortalBlockEntity;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.client.render.texture.SpriteRegistry;
import net.minecraft.entity.Entity;
import net.minecraft.item.Item;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class EndPortalBlock extends BlockWithBlockEntity {
    public static boolean forcePlace;

    protected EndPortalBlock(Material var1) {
        super(var1);
        this.setLight(1.0F);
    }

    @Override
    public BlockEntity createBlockEntity(World var1, int var2) {
        return new EndPortalBlockEntity();
    }

    @Override
    public void updateShape(WorldView var1, int var2, int var3, int var4) {
        float var5 = 0.0625F;
        this.setShape(0.0F, 0.0F, 0.0F, 1.0F, var5, 1.0F);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean shouldRenderFace(WorldView var1, int var2, int var3, int var4, int var5) {
        return var5 != 0 ? false : super.shouldRenderFace(var1, var2, var3, var4, var5);
    }

    @Override
    public void addCollisions(World var1, int var2, int var3, int var4, Box var5, List var6, Entity var7) {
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
    public int getBaseDropCount(Random var1) {
        return 0;
    }

    @Override
    public void onEntityCollision(World var1, int var2, int var3, int var4, Entity var5) {
        if (var5.vehicle == null && var5.rider == null && !var1.isMultiplayer) {
            var5.changeDimension(1);
        }
    }

    @Override
    public int getRenderType() {
        return -1;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void randomDisplayTick(World var1, int var2, int var3, int var4, Random var5) {
        double var6 = var2 + var5.nextFloat();
        double var8 = var3 + 0.8F;
        double var10 = var4 + var5.nextFloat();
        double var12 = 0.0;
        double var14 = 0.0;
        double var16 = 0.0;
        var1.addParticle("smoke", var6, var8, var10, var12, var14, var16);
    }

    @Override
    public void onAdded(World var1, int var2, int var3, int var4) {
        if (!forcePlace) {
            if (var1.dimension.id != 0) {
                var1.removeBlock(var2, var3, var4);
            }
        }
    }

    @Override
    public MapColor getMapColor(int var1) {
        return MapColor.SPRUCE;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Item getPickItem(World var1, int var2, int var3, int var4) {
        return Item.byId(0);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerSprites(SpriteRegistry var1) {
        this.sprite = var1.registerSprite("portal");
    }
}


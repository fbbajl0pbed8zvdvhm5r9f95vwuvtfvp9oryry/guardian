package net.minecraft.block;

import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.EndPortalBlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.block.material.MaterialColor;
import net.minecraft.client.TextureRegistry;
import net.minecraft.entity.Entity;
import net.minecraft.item.Item;
import net.minecraft.util.math.Box;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

public class EndPortalBlock extends BlockWithEntity {
    public static boolean field_331;

    protected EndPortalBlock(Material var1) {
        super(var1);
        this.setLightLevel(1.0F);
    }

    @Override
    public BlockEntity createBlockEntity(World var1, int var2) {
        return new EndPortalBlockEntity();
    }

    @Override
    public void onRender(BlockView var1, int var2, int var3, int var4) {
        float var5 = 0.0625F;
        this.setBoundingBox(0.0F, 0.0F, 0.0F, 1.0F, var5, 1.0F);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean shouldRenderSide(BlockView var1, int var2, int var3, int var4, int var5) {
        return var5 != 0 ? false : super.shouldRenderSide(var1, var2, var3, var4, var5);
    }

    @Override
    public void appendCollisionBoxes(World var1, int var2, int var3, int var4, Box var5, List var6, Entity var7) {
    }

    @Override
    public boolean hasTransparency() {
        return false;
    }

    @Override
    public boolean renderAsNormalBlock() {
        return false;
    }

    @Override
    public int getDropCount(Random var1) {
        return 0;
    }

    @Override
    public void onEntityCollision(World var1, int var2, int var3, int var4, Entity var5) {
        if (var5.vehicle == null && var5.rider == null && !var1.isClient) {
            var5.teleportToDimension(1);
        }
    }

    @Override
    public int getBlockType() {
        return -1;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void spawnParticles(World var1, int var2, int var3, int var4, Random var5) {
        double var6 = var2 + var5.nextFloat();
        double var8 = var3 + 0.8F;
        double var10 = var4 + var5.nextFloat();
        double var12 = 0.0;
        double var14 = 0.0;
        double var16 = 0.0;
        var1.spawnParticle("smoke", var6, var8, var10, var12, var14, var16);
    }

    @Override
    public void breakNaturally(World var1, int var2, int var3, int var4) {
        if (!field_331) {
            if (var1.dimension.dimensionType != 0) {
                var1.method_4722(var2, var3, var4);
            }
        }
    }

    @Override
    public MaterialColor getMapColor(int var1) {
        return MaterialColor.SPRUCE;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Item method_407(World var1, int var2, int var3, int var4) {
        return Item.byRawId(0);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerTextures(TextureRegistry var1) {
        this.side = var1.registerTexture("portal");
    }
}


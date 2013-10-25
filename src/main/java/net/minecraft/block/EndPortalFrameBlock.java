package net.minecraft.block;

import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.client.Texture;
import net.minecraft.client.TextureRegistry;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class EndPortalFrameBlock extends Block {
    @Environment(EnvType.CLIENT)
    private Texture top;
    @Environment(EnvType.CLIENT)
    private Texture eye;

    public EndPortalFrameBlock() {
        super(Material.STONE);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Texture getTexture(int var1, int var2) {
        if (var1 == 1) {
            return this.top;
        } else {
            return var1 == 0 ? Blocks.END_STONE.getSideTexture(var1) : this.side;
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerTextures(TextureRegistry var1) {
        this.side = var1.registerTexture(this.getTextureName() + "_side");
        this.top = var1.registerTexture(this.getTextureName() + "_top");
        this.eye = var1.registerTexture(this.getTextureName() + "_eye");
    }

    @Environment(EnvType.CLIENT)
    public Texture getEyeTexture() {
        return this.eye;
    }

    @Override
    public boolean hasTransparency() {
        return false;
    }

    @Override
    public int getBlockType() {
        return 26;
    }

    @Override
    public void setBlockItemBounds() {
        this.setBoundingBox(0.0F, 0.0F, 0.0F, 1.0F, 0.8125F, 1.0F);
    }

    @Override
    public void appendCollisionBoxes(World var1, int var2, int var3, int var4, Box var5, List var6, Entity var7) {
        this.setBoundingBox(0.0F, 0.0F, 0.0F, 1.0F, 0.8125F, 1.0F);
        super.appendCollisionBoxes(var1, var2, var3, var4, var5, var6, var7);
        int var8 = var1.getBlockData(var2, var3, var4);
        if (method_389(var8)) {
            this.setBoundingBox(0.3125F, 0.8125F, 0.3125F, 0.6875F, 1.0F, 0.6875F);
            super.appendCollisionBoxes(var1, var2, var3, var4, var5, var6, var7);
        }

        this.setBlockItemBounds();
    }

    public static boolean method_389(int var0) {
        return (var0 & 4) != 0;
    }

    @Override
    public Item method_398(int var1, Random var2, int var3) {
        return null;
    }

    @Override
    public void onBreak(World var1, int var2, int var3, int var4, LivingEntity var5, ItemStack var6) {
        int var7 = ((MathHelper.floor(var5.yaw * 4.0F / 360.0F + 0.5) & 3) + 2) % 4;
        var1.method_4718(var2, var3, var4, var7, 2);
    }

    @Override
    public boolean hasComparatorOutput() {
        return true;
    }

    @Override
    public int method_4793(World var1, int var2, int var3, int var4, int var5) {
        int var6 = var1.getBlockData(var2, var3, var4);
        return method_389(var6) ? 15 : 0;
    }
}


package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.EnderChestBlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.client.render.texture.SpriteRegistry;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.inventory.EnderChestInventory;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class EnderChestBlock extends BlockWithBlockEntity {
    protected EnderChestBlock() {
        super(Material.STONE);
        this.setCreativeModeTab(CreativeModeTab.DECORATIONS);
        this.setShape(0.0625F, 0.0F, 0.0625F, 0.9375F, 0.875F, 0.9375F);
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
    public int getRenderType() {
        return 22;
    }

    @Override
    public Item getDropItem(int var1, Random var2, int var3) {
        return Item.byBlock(Blocks.OBSIDIAN);
    }

    @Override
    public int getBaseDropCount(Random var1) {
        return 8;
    }

    @Override
    protected boolean hasSilkTouchDrops() {
        return true;
    }

    @Override
    public void onPlaced(World var1, int var2, int var3, int var4, LivingEntity var5, ItemStack var6) {
        byte var7 = 0;
        int var8 = MathHelper.floor(var5.yaw * 4.0F / 360.0F + 0.5) & 3;
        if (var8 == 0) {
            var7 = 2;
        }

        if (var8 == 1) {
            var7 = 5;
        }

        if (var8 == 2) {
            var7 = 3;
        }

        if (var8 == 3) {
            var7 = 4;
        }

        var1.setBlockMetadata(var2, var3, var4, var7, 2);
    }

    @Override
    public boolean use(World var1, int var2, int var3, int var4, PlayerEntity var5, int var6, float var7, float var8, float var9) {
        EnderChestInventory var10 = var5.getEnderChestInventory();
        EnderChestBlockEntity var11 = (EnderChestBlockEntity)var1.getBlockEntity(var2, var3, var4);
        if (var10 != null && var11 != null) {
            if (var1.getBlock(var2, var3 + 1, var4).isSolid()) {
                return true;
            }

            if (var1.isMultiplayer) {
                return true;
            }

            var10.setCurrentBlockEntity(var11);
            var5.openChestMenu(var10);
            return true;
        } else {
            return true;
        }
    }

    @Override
    public BlockEntity createBlockEntity(World var1, int var2) {
        return new EnderChestBlockEntity();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void randomDisplayTick(World var1, int var2, int var3, int var4, Random var5) {
        for (int var6 = 0; var6 < 3; var6++) {
            double var7 = var2 + var5.nextFloat();
            double var9 = var3 + var5.nextFloat();
            double var11 = var4 + var5.nextFloat();
            double var13 = 0.0;
            double var15 = 0.0;
            double var17 = 0.0;
            int var19 = var5.nextInt(2) * 2 - 1;
            int var20 = var5.nextInt(2) * 2 - 1;
            var13 = (var5.nextFloat() - 0.5) * 0.125;
            var15 = (var5.nextFloat() - 0.5) * 0.125;
            var17 = (var5.nextFloat() - 0.5) * 0.125;
            var11 = var4 + 0.5 + 0.25 * var20;
            var17 = var5.nextFloat() * 1.0F * var20;
            var7 = var2 + 0.5 + 0.25 * var19;
            var13 = var5.nextFloat() * 1.0F * var19;
            var1.addParticle("portal", var7, var9, var11, var13, var15, var17);
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerSprites(SpriteRegistry var1) {
        this.sprite = var1.registerSprite("obsidian");
    }
}


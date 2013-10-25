package net.minecraft.block;

import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BrewingStandBlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.client.Texture;
import net.minecraft.client.TextureRegistry;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;

public class BrewingStandBlock extends BlockWithEntity {
    private Random field_272 = new Random();
    @Environment(EnvType.CLIENT)
    private Texture field_5522;

    public BrewingStandBlock() {
        super(Material.IRON);
    }

    @Override
    public boolean hasTransparency() {
        return false;
    }

    @Override
    public int getBlockType() {
        return 25;
    }

    @Override
    public BlockEntity createBlockEntity(World var1, int var2) {
        return new BrewingStandBlockEntity();
    }

    @Override
    public boolean renderAsNormalBlock() {
        return false;
    }

    @Override
    public void appendCollisionBoxes(World var1, int var2, int var3, int var4, Box var5, List var6, Entity var7) {
        this.setBoundingBox(0.4375F, 0.0F, 0.4375F, 0.5625F, 0.875F, 0.5625F);
        super.appendCollisionBoxes(var1, var2, var3, var4, var5, var6, var7);
        this.setBlockItemBounds();
        super.appendCollisionBoxes(var1, var2, var3, var4, var5, var6, var7);
    }

    @Override
    public void setBlockItemBounds() {
        this.setBoundingBox(0.0F, 0.0F, 0.0F, 1.0F, 0.125F, 1.0F);
    }

    @Override
    public boolean onActivated(World var1, int var2, int var3, int var4, PlayerEntity var5, int var6, float var7, float var8, float var9) {
        if (var1.isClient) {
            return true;
        }

        BrewingStandBlockEntity var10 = (BrewingStandBlockEntity)var1.getBlockEntity(var2, var3, var4);
        if (var10 != null) {
            var5.method_3154(var10);
        }

        return true;
    }

    @Override
    public void onBreak(World var1, int var2, int var3, int var4, LivingEntity var5, ItemStack var6) {
        if (var6.hasCustomName()) {
            ((BrewingStandBlockEntity)var1.getBlockEntity(var2, var3, var4)).setCustomName(var6.getCustomName());
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void spawnParticles(World var1, int var2, int var3, int var4, Random var5) {
        double var6 = var2 + 0.4F + var5.nextFloat() * 0.2F;
        double var8 = var3 + 0.7F + var5.nextFloat() * 0.3F;
        double var10 = var4 + 0.4F + var5.nextFloat() * 0.2F;
        var1.spawnParticle("smoke", var6, var8, var10, 0.0, 0.0, 0.0);
    }

    @Override
    public void method_411(World var1, int var2, int var3, int var4, Block var5, int var6) {
        BlockEntity var7 = var1.getBlockEntity(var2, var3, var4);
        if (var7 instanceof BrewingStandBlockEntity) {
            BrewingStandBlockEntity var8 = (BrewingStandBlockEntity)var7;

            for (int var9 = 0; var9 < var8.getInvSize(); var9++) {
                ItemStack var10 = var8.getInvStack(var9);
                if (var10 != null) {
                    float var11 = this.field_272.nextFloat() * 0.8F + 0.1F;
                    float var12 = this.field_272.nextFloat() * 0.8F + 0.1F;
                    float var13 = this.field_272.nextFloat() * 0.8F + 0.1F;

                    while (var10.count > 0) {
                        int var14 = this.field_272.nextInt(21) + 10;
                        if (var14 > var10.count) {
                            var14 = var10.count;
                        }

                        var10.count -= var14;
                        ItemEntity var15 = new ItemEntity(
                            var1, var2 + var11, var3 + var12, var4 + var13, new ItemStack(var10.getItem(), var14, var10.getData())
                        );
                        float var16 = 0.05F;
                        var15.velocityX = (float)this.field_272.nextGaussian() * var16;
                        var15.velocityY = (float)this.field_272.nextGaussian() * var16 + 0.2F;
                        var15.velocityZ = (float)this.field_272.nextGaussian() * var16;
                        var1.spawnEntity(var15);
                    }
                }
            }
        }

        super.method_411(var1, var2, var3, var4, var5, var6);
    }

    @Override
    public Item method_398(int var1, Random var2, int var3) {
        return Items.BREWING_STAND;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Item method_407(World var1, int var2, int var3, int var4) {
        return Items.BREWING_STAND;
    }

    @Override
    public boolean hasComparatorOutput() {
        return true;
    }

    @Override
    public int method_4793(World var1, int var2, int var3, int var4, int var5) {
        return ScreenHandler.calculateComparatorOutput((Inventory)var1.getBlockEntity(var2, var3, var4));
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerTextures(TextureRegistry var1) {
        super.registerTextures(var1);
        this.field_5522 = var1.registerTexture(this.getTextureName() + "_base");
    }

    @Environment(EnvType.CLIENT)
    public Texture method_4744() {
        return this.field_5522;
    }
}


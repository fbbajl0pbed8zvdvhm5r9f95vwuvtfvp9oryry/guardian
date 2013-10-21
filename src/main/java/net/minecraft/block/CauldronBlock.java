package net.minecraft.block;

import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.client.render.texture.SpriteRegistry;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.ArmorItem__Tier;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class CauldronBlock extends Block {
    @Environment(EnvType.CLIENT)
    private Sprite spriteInner;
    @Environment(EnvType.CLIENT)
    private Sprite spriteTop;
    @Environment(EnvType.CLIENT)
    private Sprite spriteBottom;

    public CauldronBlock() {
        super(Material.IRON);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Sprite getSprite(int var1, int var2) {
        if (var1 == 1) {
            return this.spriteTop;
        } else {
            return var1 == 0 ? this.spriteBottom : this.sprite;
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerSprites(SpriteRegistry var1) {
        this.spriteInner = var1.registerSprite(this.getSpriteName() + "_" + "inner");
        this.spriteTop = var1.registerSprite(this.getSpriteName() + "_top");
        this.spriteBottom = var1.registerSprite(this.getSpriteName() + "_" + "bottom");
        this.sprite = var1.registerSprite(this.getSpriteName() + "_side");
    }

    @Environment(EnvType.CLIENT)
    public static Sprite getHorizontalSprite(String var0) {
        if (var0.equals("inner")) {
            return Blocks.CAULDRON.spriteInner;
        } else {
            return var0.equals("bottom") ? Blocks.CAULDRON.spriteBottom : null;
        }
    }

    @Override
    public void addCollisions(World var1, int var2, int var3, int var4, Box var5, List var6, Entity var7) {
        this.setShape(0.0F, 0.0F, 0.0F, 1.0F, 0.3125F, 1.0F);
        super.addCollisions(var1, var2, var3, var4, var5, var6, var7);
        float var8 = 0.125F;
        this.setShape(0.0F, 0.0F, 0.0F, var8, 1.0F, 1.0F);
        super.addCollisions(var1, var2, var3, var4, var5, var6, var7);
        this.setShape(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, var8);
        super.addCollisions(var1, var2, var3, var4, var5, var6, var7);
        this.setShape(1.0F - var8, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
        super.addCollisions(var1, var2, var3, var4, var5, var6, var7);
        this.setShape(0.0F, 0.0F, 1.0F - var8, 1.0F, 1.0F, 1.0F);
        super.addCollisions(var1, var2, var3, var4, var5, var6, var7);
        this.resetShape();
    }

    @Override
    public void resetShape() {
        this.setShape(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
    }

    @Override
    public boolean isSolidRender() {
        return false;
    }

    @Override
    public int getRenderType() {
        return 24;
    }

    @Override
    public boolean isCube() {
        return false;
    }

    @Override
    public void onEntityCollision(World var1, int var2, int var3, int var4, Entity var5) {
        int var6 = getLevel(var1.getBlockMetadata(var2, var3, var4));
        float var7 = var3 + (6.0F + 3 * var6) / 16.0F;
        if (!var1.isMultiplayer && var5.isOnFire() && var6 > 0 && var5.shape.minY <= var7) {
            var5.extinguish();
            this.setLevel(var1, var2, var3, var4, var6 - 1);
        }
    }

    @Override
    public boolean use(World var1, int var2, int var3, int var4, PlayerEntity var5, int var6, float var7, float var8, float var9) {
        if (var1.isMultiplayer) {
            return true;
        }

        ItemStack var10 = var5.inventory.getSelectedItem();
        if (var10 == null) {
            return true;
        }

        int var11 = var1.getBlockMetadata(var2, var3, var4);
        int var12 = getLevel(var11);
        if (var10.getItem() == Items.WATER_BUCKET) {
            if (var12 < 3) {
                if (!var5.abilities.creativeMode) {
                    var5.inventory.setItem(var5.inventory.selectedSlot, new ItemStack(Items.BUCKET));
                }

                this.setLevel(var1, var2, var3, var4, 3);
            }

            return true;
        } else {
            if (var10.getItem() == Items.GLASS_BOTTLE) {
                if (var12 > 0) {
                    if (!var5.abilities.creativeMode) {
                        ItemStack var13 = new ItemStack(Items.POTION, 1, 0);
                        if (!var5.inventory.addItem(var13)) {
                            var1.addEntity(new ItemEntity(var1, var2 + 0.5, var3 + 1.5, var4 + 0.5, var13));
                        } else if (var5 instanceof ServerPlayerEntity) {
                            ((ServerPlayerEntity)var5).setMenu(var5.playerMenu);
                        }

                        var10.size--;
                        if (var10.size <= 0) {
                            var5.inventory.setItem(var5.inventory.selectedSlot, null);
                        }
                    }

                    this.setLevel(var1, var2, var3, var4, var12 - 1);
                }
            } else if (var12 > 0 && var10.getItem() instanceof ArmorItem && ((ArmorItem)var10.getItem()).getTier() == ArmorItem__Tier.CLOTH) {
                ArmorItem var14 = (ArmorItem)var10.getItem();
                var14.removeColor(var10);
                this.setLevel(var1, var2, var3, var4, var12 - 1);
                return true;
            }

            return false;
        }
    }

    public void setLevel(World var1, int var2, int var3, int var4, int var5) {
        var1.setBlockMetadata(var2, var3, var4, MathHelper.clamp(var5, 0, 3), 2);
        var1.updateNeighborComparators(var2, var3, var4, this);
    }

    @Override
    public void randomPrecipitationTick(World var1, int var2, int var3, int var4) {
        if (var1.random.nextInt(20) == 1) {
            int var5 = var1.getBlockMetadata(var2, var3, var4);
            if (var5 < 3) {
                var1.setBlockMetadata(var2, var3, var4, var5 + 1, 2);
            }
        }
    }

    @Override
    public Item getDropItem(int var1, Random var2, int var3) {
        return Items.CAULDRON;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Item getPickItem(World var1, int var2, int var3, int var4) {
        return Items.CAULDRON;
    }

    @Override
    public boolean isAnalogSignalSource() {
        return true;
    }

    @Override
    public int getAnalogSignal(World var1, int var2, int var3, int var4, int var5) {
        int var6 = var1.getBlockMetadata(var2, var3, var4);
        return getLevel(var6);
    }

    public static int getLevel(int var0) {
        return var0;
    }

    @Environment(EnvType.CLIENT)
    public static float getHeightOfLevel(int var0) {
        int var1 = MathHelper.clamp(var0, 0, 3);
        return (6 + 3 * var1) / 16.0F;
    }
}


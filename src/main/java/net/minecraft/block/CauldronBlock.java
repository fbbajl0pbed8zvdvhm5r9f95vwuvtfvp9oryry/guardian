package net.minecraft.block;

import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.client.Texture;
import net.minecraft.client.TextureRegistry;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.ArmorMaterial;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;

public class CauldronBlock extends Block {
    @Environment(EnvType.CLIENT)
    private Texture field_5529;
    @Environment(EnvType.CLIENT)
    private Texture field_5530;
    @Environment(EnvType.CLIENT)
    private Texture field_5531;

    public CauldronBlock(int var1) {
        super(var1, Material.IRON);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Texture getTexture(int var1, int var2) {
        if (var1 == 1) {
            return this.field_5530;
        } else {
            return var1 == 0 ? this.field_5531 : this.side;
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerTextures(TextureRegistry var1) {
        this.field_5529 = var1.registerTexture(this.getTextureName() + "_" + "inner");
        this.field_5530 = var1.registerTexture(this.getTextureName() + "_top");
        this.field_5531 = var1.registerTexture(this.getTextureName() + "_" + "bottom");
        this.side = var1.registerTexture(this.getTextureName() + "_side");
    }

    @Environment(EnvType.CLIENT)
    public static Texture method_4745(String var0) {
        if (var0.equals("inner")) {
            return Block.CAULDRON.field_5529;
        } else {
            return var0.equals("bottom") ? Block.CAULDRON.field_5531 : null;
        }
    }

    @Override
    public void appendCollisionBoxes(World var1, int var2, int var3, int var4, Box var5, List var6, Entity var7) {
        this.setBoundingBox(0.0F, 0.0F, 0.0F, 1.0F, 0.3125F, 1.0F);
        super.appendCollisionBoxes(var1, var2, var3, var4, var5, var6, var7);
        float var8 = 0.125F;
        this.setBoundingBox(0.0F, 0.0F, 0.0F, var8, 1.0F, 1.0F);
        super.appendCollisionBoxes(var1, var2, var3, var4, var5, var6, var7);
        this.setBoundingBox(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, var8);
        super.appendCollisionBoxes(var1, var2, var3, var4, var5, var6, var7);
        this.setBoundingBox(1.0F - var8, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
        super.appendCollisionBoxes(var1, var2, var3, var4, var5, var6, var7);
        this.setBoundingBox(0.0F, 0.0F, 1.0F - var8, 1.0F, 1.0F, 1.0F);
        super.appendCollisionBoxes(var1, var2, var3, var4, var5, var6, var7);
        this.setBlockItemBounds();
    }

    @Override
    public void setBlockItemBounds() {
        this.setBoundingBox(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
    }

    @Override
    public boolean hasTransparency() {
        return false;
    }

    @Override
    public int getBlockType() {
        return 24;
    }

    @Override
    public boolean renderAsNormalBlock() {
        return false;
    }

    @Override
    public boolean onActivated(World var1, int var2, int var3, int var4, PlayerEntity var5, int var6, float var7, float var8, float var9) {
        if (var1.isClient) {
            return true;
        }

        ItemStack var10 = var5.inventory.getMainHandStack();
        if (var10 == null) {
            return true;
        }

        int var11 = var1.getBlockData(var2, var3, var4);
        int var12 = method_5539(var11);
        if (var10.id == Item.WATER_BUCKET.id) {
            if (var12 < 3) {
                if (!var5.abilities.creativeMode) {
                    var5.inventory.setInvStack(var5.inventory.selectedSlot, new ItemStack(Item.BUCKET));
                }

                var1.method_4718(var2, var3, var4, 3, 2);
                var1.method_4725(var2, var3, var4, this.id);
            }

            return true;
        } else {
            if (var10.id == Item.GLASS_BOTTLE.id) {
                if (var12 > 0) {
                    ItemStack var13 = new ItemStack(Item.POTION, 1, 0);
                    if (!var5.inventory.insertStack(var13)) {
                        var1.spawnEntity(new ItemEntity(var1, var2 + 0.5, var3 + 1.5, var4 + 0.5, var13));
                    } else if (var5 instanceof ServerPlayerEntity) {
                        ((ServerPlayerEntity)var5).refreshScreenHandler(var5.playerScreenHandler);
                    }

                    var10.count--;
                    if (var10.count <= 0) {
                        var5.inventory.setInvStack(var5.inventory.selectedSlot, null);
                    }

                    var1.method_4718(var2, var3, var4, var12 - 1, 2);
                    var1.method_4725(var2, var3, var4, this.id);
                }
            } else if (var12 > 0 && var10.getItem() instanceof ArmorItem && ((ArmorItem)var10.getItem()).method_4602() == ArmorMaterial.CLOTH) {
                ArmorItem var14 = (ArmorItem)var10.getItem();
                var14.removeColor(var10);
                var1.method_4718(var2, var3, var4, var12 - 1, 2);
                var1.method_4725(var2, var3, var4, this.id);
                return true;
            }

            return true;
        }
    }

    @Override
    public void method_457(World var1, int var2, int var3, int var4) {
        if (var1.random.nextInt(20) == 1) {
            int var5 = var1.getBlockData(var2, var3, var4);
            if (var5 < 3) {
                var1.method_4718(var2, var3, var4, var5 + 1, 2);
            }
        }
    }

    @Override
    public int method_398(int var1, Random var2, int var3) {
        return Item.CAULDRON.id;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int method_407(World var1, int var2, int var3, int var4) {
        return Item.CAULDRON.id;
    }

    @Override
    public boolean hasComparatorOutput() {
        return true;
    }

    @Override
    public int method_4793(World var1, int var2, int var3, int var4, int var5) {
        int var6 = var1.getBlockData(var2, var3, var4);
        return method_5539(var6);
    }

    public static int method_5539(int var0) {
        return var0;
    }
}


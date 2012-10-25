package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

public class FlowerPotBlock extends Block {
    public FlowerPotBlock(int var1) {
        super(var1, Material.DECORATION);
        this.field_439 = 186;
        this.setBlockItemBounds();
        this.method_472();
    }

    @Override
    public void setBlockItemBounds() {
        float var1 = 0.375F;
        float var2 = var1 / 2.0F;
        this.setBoundingBox(0.5F - var2, 0.0F, 0.5F - var2, 0.5F + var2, var1, 0.5F + var2);
    }

    @Override
    public boolean hasTransparency() {
        return false;
    }

    @Override
    public int getBlockType() {
        return 33;
    }

    @Override
    public boolean renderAsNormalBlock() {
        return false;
    }

    @Override
    public boolean onActivated(World var1, int var2, int var3, int var4, PlayerEntity var5, int var6, float var7, float var8, float var9) {
        ItemStack var10 = var5.inventory.getMainHandStack();
        if (var10 == null) {
            return false;
        }

        if (var1.getBlockData(var2, var3, var4) != 0) {
            return false;
        }

        int var11 = method_4171(var10);
        if (var11 > 0) {
            var1.method_3672(var2, var3, var4, var11);
            if (!var5.abilities.creativeMode && --var10.count <= 0) {
                var5.inventory.setInvStack(var5.inventory.selectedSlot, null);
            }

            return true;
        } else {
            return false;
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int method_407(World var1, int var2, int var3, int var4) {
        ItemStack var5 = method_4172(var1.getBlockData(var2, var3, var4));
        return var5 == null ? Item.FLOWER_POT.id : var5.id;
    }

    @Override
    public int method_463(World var1, int var2, int var3, int var4) {
        ItemStack var5 = method_4172(var1.getBlockData(var2, var3, var4));
        return var5 == null ? Item.FLOWER_POT.id : var5.getData();
    }

    @Override
    public boolean canPlaceBlockAt(World var1, int var2, int var3, int var4) {
        return super.canPlaceBlockAt(var1, var2, var3, var4) && var1.isTopSolid(var2, var3 - 1, var4);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean isFlowerPot() {
        return true;
    }

    @Override
    public void onNeighborUpdate(World var1, int var2, int var3, int var4, int var5) {
        if (!var1.isTopSolid(var2, var3 - 1, var4)) {
            this.canStayPlaced(var1, var2, var3, var4, var1.getBlockData(var2, var3, var4), 0);
            var1.method_3690(var2, var3, var4, 0);
        }
    }

    @Override
    public void method_410(World var1, int var2, int var3, int var4, int var5, float var6, int var7) {
        super.method_410(var1, var2, var3, var4, var5, var6, var7);
        if (var5 > 0) {
            ItemStack var8 = method_4172(var5);
            if (var8 != null) {
                this.method_422(var1, var2, var3, var4, var8);
            }
        }
    }

    @Override
    public int method_398(int var1, Random var2, int var3) {
        return Item.FLOWER_POT.id;
    }

    public static ItemStack method_4172(int var0) {
        switch (var0) {
            case 1:
                return new ItemStack(Block.RED_FLOWER);
            case 2:
                return new ItemStack(Block.YELLOW_FLOWER);
            case 3:
                return new ItemStack(Block.SAPLING, 1, 0);
            case 4:
                return new ItemStack(Block.SAPLING, 1, 1);
            case 5:
                return new ItemStack(Block.SAPLING, 1, 2);
            case 6:
                return new ItemStack(Block.SAPLING, 1, 3);
            case 7:
                return new ItemStack(Block.RED_MUSHROOM);
            case 8:
                return new ItemStack(Block.BROWN_MUSHROOM);
            case 9:
                return new ItemStack(Block.CACTUS);
            case 10:
                return new ItemStack(Block.DEADBUSH);
            case 11:
                return new ItemStack(Block.TALLGRASS, 1, 2);
            default:
                return null;
        }
    }

    public static int method_4171(ItemStack var0) {
        int var1 = var0.getItem().id;
        if (var1 == Block.RED_FLOWER.id) {
            return 1;
        }

        if (var1 == Block.YELLOW_FLOWER.id) {
            return 2;
        }

        if (var1 == Block.CACTUS.id) {
            return 9;
        }

        if (var1 == Block.BROWN_MUSHROOM.id) {
            return 8;
        }

        if (var1 == Block.RED_MUSHROOM.id) {
            return 7;
        }

        if (var1 == Block.DEADBUSH.id) {
            return 10;
        }

        if (var1 == Block.SAPLING.id) {
            switch (var0.getData()) {
                case 0:
                    return 3;
                case 1:
                    return 4;
                case 2:
                    return 5;
                case 3:
                    return 6;
            }
        }

        if (var1 == Block.TALLGRASS.id) {
            switch (var0.getData()) {
                case 2:
                    return 11;
            }
        }

        return 0;
    }
}


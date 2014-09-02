package net.minecraft.item;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_4559;
import net.minecraft.block.DispenserBlock;
import net.minecraft.block.dispenser.DispenserBehavior;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.world.World;

public class ArmorItem extends Item {
    private static final int[] BASE_DURABILITY = new int[]{11, 16, 15, 13};
    public static final String[] EMPTY = new String[]{
        "minecraft:items/empty_armor_slot_helmet",
        "minecraft:items/empty_armor_slot_chestplate",
        "minecraft:items/empty_armor_slot_leggings",
        "minecraft:items/empty_armor_slot_boots"
    };
    private static final DispenserBehavior ARMOR_DISPENSER_BEHAVIOR = new class_4559();
    public final int slot;
    public final int protection;
    public final int materialId;
    private final ArmorMaterial material;

    public ArmorItem(ArmorMaterial var1, int var2, int var3) {
        this.material = var1;
        this.slot = var3;
        this.materialId = var2;
        this.protection = var1.method_3307(var3);
        this.setMaxDamage(var1.method_3306(var3));
        this.maxCount = 1;
        this.setItemGroup(ItemGroup.COMBAT);
        DispenserBlock.SPECIAL_ITEMS.put(this, ARMOR_DISPENSER_BEHAVIOR);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getDisplayColor(ItemStack var1, int var2) {
        if (var2 > 0) {
            return 16777215;
        }

        int var3 = this.getColor(var1);
        if (var3 < 0) {
            var3 = 16777215;
        }

        return var3;
    }

    @Override
    public int getEnchantability() {
        return this.material.method_3305();
    }

    public ArmorMaterial method_4602() {
        return this.material;
    }

    public boolean hasColor(ItemStack var1) {
        if (this.material != ArmorMaterial.LEATHER) {
            return false;
        } else if (!var1.hasNbt()) {
            return false;
        } else {
            return !var1.getNbt().contains("display", 10) ? false : var1.getNbt().getCompound("display").contains("color", 3);
        }
    }

    public int getColor(ItemStack var1) {
        if (this.material != ArmorMaterial.LEATHER) {
            return -1;
        }

        NbtCompound var2 = var1.getNbt();
        if (var2 != null) {
            NbtCompound var3 = var2.getCompound("display");
            if (var3 != null && var3.contains("color", 3)) {
                return var3.getInt("color");
            }
        }

        return 10511680;
    }

    public void removeColor(ItemStack var1) {
        if (this.material == ArmorMaterial.LEATHER) {
            NbtCompound var2 = var1.getNbt();
            if (var2 != null) {
                NbtCompound var3 = var2.getCompound("display");
                if (var3.contains("color")) {
                    var3.remove("color");
                }
            }
        }
    }

    public void setColor(ItemStack var1, int var2) {
        if (this.material != ArmorMaterial.LEATHER) {
            throw new UnsupportedOperationException("Can't dye non-leather!");
        }

        NbtCompound var3 = var1.getNbt();
        if (var3 == null) {
            var3 = new NbtCompound();
            var1.setNbt(var3);
        }

        NbtCompound var4 = var3.getCompound("display");
        if (!var3.contains("display", 10)) {
            var3.put("display", var4);
        }

        var4.putInt("color", var2);
    }

    @Override
    public boolean canRepair(ItemStack var1, ItemStack var2) {
        return this.material.method_6339() == var2.getItem() ? true : super.canRepair(var1, var2);
    }

    @Override
    public ItemStack onStartUse(ItemStack var1, World var2, PlayerEntity var3) {
        int var4 = MobEntity.getEquipableSlot(var1) - 1;
        ItemStack var5 = var3.getArmorSlot(var4);
        if (var5 == null) {
            var3.setArmorSlot(var4, var1.copy());
            var1.count = 0;
        }

        return var1;
    }
}


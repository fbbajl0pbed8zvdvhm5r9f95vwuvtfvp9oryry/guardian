package net.minecraft.item;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.nbt.NbtCompound;

public class ArmorItem extends Item {
    private static final int[] BASE_DURABILITY = new int[]{11, 16, 15, 13};
    public final int slot;
    public final int protection;
    public final int materialId;
    private final ArmorMaterial material;

    public ArmorItem(int var1, ArmorMaterial var2, int var3, int var4) {
        super(var1);
        this.material = var2;
        this.slot = var4;
        this.materialId = var3;
        this.protection = var2.method_3307(var4);
        this.setMaxDamage(var2.method_3306(var4));
        this.maxCount = 1;
        this.setItemGroup(ItemGroup.COMBAT);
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

    @Environment(EnvType.CLIENT)
    @Override
    public boolean method_3397() {
        return this.material == ArmorMaterial.CLOTH;
    }

    @Override
    public int getEnchantability() {
        return this.material.method_3305();
    }

    public ArmorMaterial method_4602() {
        return this.material;
    }

    public boolean hasColor(ItemStack var1) {
        if (this.material != ArmorMaterial.CLOTH) {
            return false;
        } else if (!var1.hasNbt()) {
            return false;
        } else {
            return !var1.getNbt().contains("display") ? false : var1.getNbt().getCompound("display").contains("color");
        }
    }

    public int getColor(ItemStack var1) {
        if (this.material != ArmorMaterial.CLOTH) {
            return -1;
        } else {
            NbtCompound var2 = var1.getNbt();
            if (var2 == null) {
                return 10511680;
            } else {
                NbtCompound var3 = var2.getCompound("display");
                if (var3 == null) {
                    return 10511680;
                } else {
                    return var3.contains("color") ? var3.getInt("color") : 10511680;
                }
            }
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int method_3369(int var1, int var2) {
        return var2 == 1 ? this.field_4310 + 144 : super.method_3369(var1, var2);
    }

    public void removeColor(ItemStack var1) {
        if (this.material == ArmorMaterial.CLOTH) {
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
        if (this.material != ArmorMaterial.CLOTH) {
            throw new UnsupportedOperationException("Can't dye non-leather!");
        }

        NbtCompound var3 = var1.getNbt();
        if (var3 == null) {
            var3 = new NbtCompound();
            var1.setNbt(var3);
        }

        NbtCompound var4 = var3.getCompound("display");
        if (!var3.contains("display")) {
            var3.put("display", var4);
        }

        var4.putInt("color", var2);
    }

    @Override
    public boolean canRepair(ItemStack var1, ItemStack var2) {
        return this.material.getRepairMaterial() == var2.id ? true : super.canRepair(var1, var2);
    }
}


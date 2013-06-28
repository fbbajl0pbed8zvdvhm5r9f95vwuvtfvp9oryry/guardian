package net.minecraft.item;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.DispenserBlock;
import net.minecraft.block.dispenser.ArmorDispenserBehavior;
import net.minecraft.block.dispenser.DispenserBehavior;
import net.minecraft.client.Texture;
import net.minecraft.client.TextureRegistry;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.world.World;

public class ArmorItem extends Item {
    private static final int[] BASE_DURABILITY = new int[]{11, 16, 15, 13};
    private static final String[] field_6164 = new String[]{
        "leather_helmet_overlay", "leather_chestplate_overlay", "leather_leggings_overlay", "leather_boots_overlay"
    };
    public static final String[] EMPTY = new String[]{
        "empty_armor_slot_helmet", "empty_armor_slot_chestplate", "empty_armor_slot_leggings", "empty_armor_slot_boots"
    };
    private static final DispenserBehavior ARMOR_DISPENSER_BEHAVIOR = new ArmorDispenserBehavior();
    public final int slot;
    public final int protection;
    public final int materialId;
    private final ArmorMaterial material;
    @Environment(EnvType.CLIENT)
    private Texture field_6166;
    @Environment(EnvType.CLIENT)
    private Texture field_6167;

    public ArmorItem(int var1, ArmorMaterial var2, int var3, int var4) {
        super(var1);
        this.material = var2;
        this.slot = var4;
        this.materialId = var3;
        this.protection = var2.method_3307(var4);
        this.setMaxDamage(var2.method_3306(var4));
        this.maxCount = 1;
        this.setItemGroup(ItemGroup.COMBAT);
        DispenserBlock.BEHAVIOR_REGISTRY.put(this, ARMOR_DISPENSER_BEHAVIOR);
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
    public Texture method_3369(int var1, int var2) {
        return var2 == 1 ? this.field_6166 : super.method_3369(var1, var2);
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

    @Override
    public ItemStack onStartUse(ItemStack var1, World var2, PlayerEntity var3) {
        int var4 = MobEntity.method_4471(var1) - 1;
        ItemStack var5 = var3.method_4485(var4);
        if (var5 == null) {
            var3.setArmorSlot(var4, var1.copy());
            var1.count = 0;
        }

        return var1;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerTextures(TextureRegistry var1) {
        super.registerTextures(var1);
        if (this.material == ArmorMaterial.CLOTH) {
            this.field_6166 = var1.registerTexture(field_6164[this.slot]);
        }

        this.field_6167 = var1.registerTexture(EMPTY[this.slot]);
    }

    @Environment(EnvType.CLIENT)
    public static Texture method_5457(int var0) {
        switch (var0) {
            case 0:
                return Item.DIAMOND_HELMET.field_6167;
            case 1:
                return Item.DIAMOND_CHESTPLATE.field_6167;
            case 2:
                return Item.DIAMOND_LEGGINGS.field_6167;
            case 3:
                return Item.DIAMOND_BOOTS.field_6167;
            default:
                return null;
        }
    }
}


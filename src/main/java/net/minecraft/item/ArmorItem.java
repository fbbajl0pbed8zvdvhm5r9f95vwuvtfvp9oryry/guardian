package net.minecraft.item;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.client.render.texture.SpriteRegistry;
import net.minecraft.nbt.NbtCompound;

public class ArmorItem extends Item {
    private static final int[] BASE_DURABILITY = new int[]{11, 16, 15, 13};
    private static final String[] OVERLAYS = new String[]{"helmetCloth_overlay", "chestplateCloth_overlay", "leggingsCloth_overlay", "bootsCloth_overlay"};
    public static final String[] EMPTY_SLOTS = new String[]{"slot_empty_helmet", "slot_empty_chestplate", "slot_empty_leggings", "slot_empty_boots"};
    public final int slot;
    public final int protection;
    public final int material;
    private final ArmorItem__Tier tier;
    @Environment(EnvType.CLIENT)
    private Sprite overlaySprite;
    @Environment(EnvType.CLIENT)
    private Sprite sprite;

    public ArmorItem(int var1, ArmorItem__Tier var2, int var3, int var4) {
        super(var1);
        this.tier = var2;
        this.slot = var4;
        this.material = var3;
        this.protection = var2.getProtection(var4);
        this.setMaxDamage(var2.getDurability(var4));
        this.maxStackSize = 1;
        this.setCreativeModeTab(CreativeModeTab.COMBAT);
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
    public boolean isLayered() {
        return this.tier == ArmorItem__Tier.CLOTH;
    }

    @Override
    public int getEnchantability() {
        return this.tier.getEnchantability();
    }

    public ArmorItem__Tier getTier() {
        return this.tier;
    }

    public boolean hasColor(ItemStack var1) {
        if (this.tier != ArmorItem__Tier.CLOTH) {
            return false;
        } else if (!var1.hasNbt()) {
            return false;
        } else {
            return !var1.getNbt().contains("display") ? false : var1.getNbt().getCompound("display").contains("color");
        }
    }

    public int getColor(ItemStack var1) {
        if (this.tier != ArmorItem__Tier.CLOTH) {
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
    public Sprite getSprite(int var1, int var2) {
        return var2 == 1 ? this.overlaySprite : super.getSprite(var1, var2);
    }

    public void removeColor(ItemStack var1) {
        if (this.tier == ArmorItem__Tier.CLOTH) {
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
        if (this.tier != ArmorItem__Tier.CLOTH) {
            throw new UnsupportedOperationException("Can't dye non-leather!");
        }

        NbtCompound var3 = var1.getNbt();
        if (var3 == null) {
            var3 = new NbtCompound();
            var1.setNbt(var3);
        }

        NbtCompound var4 = var3.getCompound("display");
        if (!var3.contains("display")) {
            var3.putCompound("display", var4);
        }

        var4.putInt("color", var2);
    }

    @Override
    public boolean isRepairable(ItemStack var1, ItemStack var2) {
        return this.tier.getRepairIngredient() == var2.id ? true : super.isRepairable(var1, var2);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerSprites(SpriteRegistry var1) {
        super.registerSprites(var1);
        if (this.tier == ArmorItem__Tier.CLOTH) {
            this.overlaySprite = var1.registerSprite(OVERLAYS[this.slot]);
        }

        this.sprite = var1.registerSprite(EMPTY_SLOTS[this.slot]);
    }

    @Environment(EnvType.CLIENT)
    public static Sprite getTexture(int var0) {
        switch (var0) {
            case 0:
                return Item.DIAMOND_HELMET.sprite;
            case 1:
                return Item.DIAMOND_CHESTPLATE.sprite;
            case 2:
                return Item.DIAMOND_LEGGINGS.sprite;
            case 3:
                return Item.DIAMOND_BOOTS.sprite;
            default:
                return null;
        }
    }
}


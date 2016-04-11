package net.minecraft.entity.living.mob.passive.animal;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

public enum HorseArmorTier {
    NONE(0),
    IRON(5, "iron", "meo"),
    GOLD(7, "gold", "goo"),
    DIAMOND(11, "diamond", "dio");

    private final String texturePath;
    private final String key;
    private final int bonus;

    HorseArmorTier(int i) {
        this.bonus = i;
        this.texturePath = null;
        this.key = "";
    }

    HorseArmorTier(int i, String string, String string2) {
        this.bonus = i;
        this.texturePath = "textures/entity/horse/armor/horse_armor_" + string + ".png";
        this.key = string2;
    }

    public int getId() {
        return this.ordinal();
    }

    @Environment(EnvType.CLIENT)
    public String getKey() {
        return this.key;
    }

    public int getBonus() {
        return this.bonus;
    }

    public static HorseArmorTier byId(int i) {
        return values()[i];
    }

    @Nullable
    @Environment(EnvType.CLIENT)
    public String getTexturePath() {
        return this.texturePath;
    }

    public static HorseArmorTier byItem(@Nullable ItemStack itemStack) {
        return itemStack == null ? NONE : byItem(itemStack.getItem());
    }

    public static HorseArmorTier byItem(@Nullable Item item) {
        if (item == Items.IRON_HORSE_ARMOR) {
            return IRON;
        } else if (item == Items.GOLDEN_HORSE_ARMOR) {
            return GOLD;
        } else {
            return item == Items.DIAMOND_HORSE_ARMOR ? DIAMOND : NONE;
        }
    }

    public static boolean isArmor(@Nullable Item item) {
        return byItem(item) != NONE;
    }
}


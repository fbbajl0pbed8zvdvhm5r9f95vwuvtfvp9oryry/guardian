package net.minecraft.item;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.locale.I18n;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtIntArray;

public class FireworksChargeItem extends Item {
    @Environment(EnvType.CLIENT)
    @Override
    public int getDisplayColor(ItemStack itemStack, int i) {
        if (i != 1) {
            return super.getDisplayColor(itemStack, i);
        }

        NbtElement nbtElement = getExplosionNbt(itemStack, "Colors");
        if (!(nbtElement instanceof NbtIntArray)) {
            return 9079434;
        }

        NbtIntArray nbtIntArray = (NbtIntArray)nbtElement;
        int[] is = nbtIntArray.getIntArray();
        if (is.length == 1) {
            return is[0];
        }

        int j = 0;
        int k = 0;
        int l = 0;

        for (int o : is) {
            j += (o & 0xFF0000) >> 16;
            k += (o & 0xFF00) >> 8;
            l += (o & 0xFF) >> 0;
        }

        j /= is.length;
        k /= is.length;
        l /= is.length;
        return j << 16 | k << 8 | l;
    }

    @Environment(EnvType.CLIENT)
    public static NbtElement getExplosionNbt(ItemStack itemStack, String string) {
        if (itemStack.hasNbt()) {
            NbtCompound nbtCompound = itemStack.getNbt().getCompound("Explosion");
            if (nbtCompound != null) {
                return nbtCompound.get(string);
            }
        }

        return null;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void addHoverText(ItemStack itemStack, PlayerEntity playerEntity, List<String> list, boolean bl) {
        if (itemStack.hasNbt()) {
            NbtCompound nbtCompound = itemStack.getNbt().getCompound("Explosion");
            if (nbtCompound != null) {
                addExplosionInfo(nbtCompound, list);
            }
        }
    }

    @Environment(EnvType.CLIENT)
    public static void addExplosionInfo(NbtCompound nbtCompound, List<String> list) {
        byte b = nbtCompound.getByte("Type");
        if (b >= 0 && b <= 4) {
            list.add(I18n.translate("item.fireworksCharge.type." + b).trim());
        } else {
            list.add(I18n.translate("item.fireworksCharge.type").trim());
        }

        int[] is = nbtCompound.getIntArray("Colors");
        if (is.length > 0) {
            boolean bl = true;
            String string = "";

            for (int k : is) {
                if (!bl) {
                    string = string + ", ";
                }

                bl = false;
                boolean bl2 = false;

                for (int l = 0; l < DyeItem.COLORS.length; l++) {
                    if (k == DyeItem.COLORS[l]) {
                        bl2 = true;
                        string = string + I18n.translate("item.fireworksCharge." + DyeColor.byMetadata(l).getName());
                        break;
                    }
                }

                if (!bl2) {
                    string = string + I18n.translate("item.fireworksCharge.customColor");
                }
            }

            list.add(string);
        }

        int[] ks = nbtCompound.getIntArray("FadeColors");
        if (ks.length > 0) {
            boolean bl3 = true;
            String string2 = I18n.translate("item.fireworksCharge.fadeTo") + " ";

            for (int o : ks) {
                if (!bl3) {
                    string2 = string2 + ", ";
                }

                bl3 = false;
                boolean bl4 = false;

                for (int p = 0; p < 16; p++) {
                    if (o == DyeItem.COLORS[p]) {
                        bl4 = true;
                        string2 = string2 + I18n.translate("item.fireworksCharge." + DyeColor.byMetadata(p).getName());
                        break;
                    }
                }

                if (!bl4) {
                    string2 = string2 + I18n.translate("item.fireworksCharge.customColor");
                }
            }

            list.add(string2);
        }

        boolean bl5 = nbtCompound.getBoolean("Trail");
        if (bl5) {
            list.add(I18n.translate("item.fireworksCharge.trail"));
        }

        boolean bl6 = nbtCompound.getBoolean("Flicker");
        if (bl6) {
            list.add(I18n.translate("item.fireworksCharge.flicker"));
        }
    }
}


package net.minecraft.item;

import java.util.List;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.locale.I18n;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.world.World;

public class FireworksChargeItem extends Item {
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
    public void addHoverText(ItemStack itemStack, @Nullable World world, List<String> list, TooltipFlag tooltipFlag) {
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

            for (int i : is) {
                if (!bl) {
                    string = string + ", ";
                }

                bl = false;
                boolean bl2 = false;

                for (int j = 0; j < DyeItem.COLORS.length; j++) {
                    if (i == DyeItem.COLORS[j]) {
                        bl2 = true;
                        string = string + I18n.translate("item.fireworksCharge." + DyeColor.byMetadata(j).getName());
                        break;
                    }
                }

                if (!bl2) {
                    string = string + I18n.translate("item.fireworksCharge.customColor");
                }
            }

            list.add(string);
        }

        int[] js = nbtCompound.getIntArray("FadeColors");
        if (js.length > 0) {
            boolean bl3 = true;
            String string2 = I18n.translate("item.fireworksCharge.fadeTo") + " ";

            for (int k : js) {
                if (!bl3) {
                    string2 = string2 + ", ";
                }

                bl3 = false;
                boolean bl4 = false;

                for (int l = 0; l < 16; l++) {
                    if (k == DyeItem.COLORS[l]) {
                        bl4 = true;
                        string2 = string2 + I18n.translate("item.fireworksCharge." + DyeColor.byMetadata(l).getName());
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


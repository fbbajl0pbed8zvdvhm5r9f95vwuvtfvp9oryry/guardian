package net.minecraft.item;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Texture;
import net.minecraft.client.TextureRegistry;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtIntArray;
import net.minecraft.util.CommonI18n;

public class FireworkChargeItem extends Item {
    @Environment(EnvType.CLIENT)
    private Texture field_6173;

    @Environment(EnvType.CLIENT)
    @Override
    public Texture method_3369(int var1, int var2) {
        return var2 > 0 ? this.field_6173 : super.method_3369(var1, var2);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getDisplayColor(ItemStack var1, int var2) {
        if (var2 != 1) {
            return super.getDisplayColor(var1, var2);
        }

        NbtElement var3 = getExplosionNbt(var1, "Colors");
        if (var3 != null && var3 instanceof NbtIntArray) {
            NbtIntArray var4 = (NbtIntArray)var3;
            int[] var5 = var4.getIntArray();
            if (var5.length == 1) {
                return var5[0];
            }

            int var6 = 0;
            int var7 = 0;
            int var8 = 0;

            for (int var12 : var5) {
                var6 += (var12 & 0xFF0000) >> 16;
                var7 += (var12 & 0xFF00) >> 8;
                var8 += (var12 & 0xFF) >> 0;
            }

            var6 /= var5.length;
            var7 /= var5.length;
            var8 /= var5.length;
            return var6 << 16 | var7 << 8 | var8;
        } else {
            return 9079434;
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean method_3397() {
        return true;
    }

    @Environment(EnvType.CLIENT)
    public static NbtElement getExplosionNbt(ItemStack var0, String var1) {
        if (var0.hasNbt()) {
            NbtCompound var2 = var0.getNbt().getCompound("Explosion");
            if (var2 != null) {
                return var2.get(var1);
            }
        }

        return null;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void appendTooltip(ItemStack var1, PlayerEntity var2, List var3, boolean var4) {
        if (var1.hasNbt()) {
            NbtCompound var5 = var1.getNbt().getCompound("Explosion");
            if (var5 != null) {
                addExplosionInfo(var5, var3);
            }
        }
    }

    @Environment(EnvType.CLIENT)
    public static void addExplosionInfo(NbtCompound var0, List var1) {
        byte var2 = var0.getByte("Type");
        if (var2 >= 0 && var2 <= 4) {
            var1.add(CommonI18n.translate("item.fireworksCharge.type." + var2).trim());
        } else {
            var1.add(CommonI18n.translate("item.fireworksCharge.type").trim());
        }

        int[] var3 = var0.getIntArray("Colors");
        if (var3.length > 0) {
            boolean var4 = true;
            String var5 = "";

            for (int var9 : var3) {
                if (!var4) {
                    var5 = var5 + ", ";
                }

                var4 = false;
                boolean var10 = false;

                for (int var11 = 0; var11 < 16; var11++) {
                    if (var9 == DyeItem.COLORS[var11]) {
                        var10 = true;
                        var5 = var5 + CommonI18n.translate("item.fireworksCharge." + DyeItem.field_4196[var11]);
                        break;
                    }
                }

                if (!var10) {
                    var5 = var5 + CommonI18n.translate("item.fireworksCharge.customColor");
                }
            }

            var1.add(var5);
        }

        int[] var13 = var0.getIntArray("FadeColors");
        if (var13.length > 0) {
            boolean var14 = true;
            String var16 = CommonI18n.translate("item.fireworksCharge.fadeTo") + " ";

            for (int var21 : var13) {
                if (!var14) {
                    var16 = var16 + ", ";
                }

                var14 = false;
                boolean var22 = false;

                for (int var12 = 0; var12 < 16; var12++) {
                    if (var21 == DyeItem.COLORS[var12]) {
                        var22 = true;
                        var16 = var16 + CommonI18n.translate("item.fireworksCharge." + DyeItem.field_4196[var12]);
                        break;
                    }
                }

                if (!var22) {
                    var16 = var16 + CommonI18n.translate("item.fireworksCharge.customColor");
                }
            }

            var1.add(var16);
        }

        boolean var15 = var0.getBoolean("Trail");
        if (var15) {
            var1.add(CommonI18n.translate("item.fireworksCharge.trail"));
        }

        boolean var17 = var0.getBoolean("Flicker");
        if (var17) {
            var1.add(CommonI18n.translate("item.fireworksCharge.flicker"));
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerTextures(TextureRegistry var1) {
        super.registerTextures(var1);
        this.field_6173 = var1.registerTexture(this.getTextureName() + "_overlay");
    }
}


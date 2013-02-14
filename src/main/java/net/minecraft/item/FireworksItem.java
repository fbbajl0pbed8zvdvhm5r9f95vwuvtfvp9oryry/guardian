package net.minecraft.item;

import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.FireworksEntity;
import net.minecraft.entity.mob.player.PlayerEntity;
import net.minecraft.locale.I18n;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.world.World;

public class FireworksItem extends Item {
    public FireworksItem(int var1) {
        super(var1);
    }

    @Override
    public boolean useOn(ItemStack var1, PlayerEntity var2, World var3, int var4, int var5, int var6, int var7, float var8, float var9, float var10) {
        if (!var3.isMultiplayer) {
            FireworksEntity var11 = new FireworksEntity(var3, var4 + var8, var5 + var9, var6 + var10, var1);
            var3.addEntity(var11);
            if (!var2.abilities.creativeMode) {
                var1.size--;
            }

            return true;
        } else {
            return false;
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void addHoverText(ItemStack var1, PlayerEntity var2, List<String> var3, boolean var4) {
        if (var1.hasNbt()) {
            NbtCompound var5 = var1.getNbt().getCompound("Fireworks");
            if (var5 != null) {
                if (var5.contains("Flight")) {
                    var3.add(I18n.translate("item.fireworks.flight") + " " + var5.getByte("Flight"));
                }

                NbtList var6 = var5.getList("Explosions");
                if (var6 != null && var6.size() > 0) {
                    for (int var7 = 0; var7 < var6.size(); var7++) {
                        NbtCompound var8 = (NbtCompound)var6.get(var7);
                        ArrayList var9 = new ArrayList();
                        FireworksChargeItem.addExplosionInfo(var8, var9);
                        if (var9.size() > 0) {
                            for (int var10 = 1; var10 < var9.size(); var10++) {
                                var9.set(var10, "  " + (String)var9.get(var10));
                            }

                            var3.addAll(var9);
                        }
                    }
                }
            }
        }
    }
}


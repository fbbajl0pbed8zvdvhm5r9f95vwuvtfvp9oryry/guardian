package net.minecraft.item;

import com.google.common.collect.Lists;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.FireworksEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.locale.I18n;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class FireworksItem extends Item {
    @Override
    public boolean useOn(ItemStack var1, PlayerEntity var2, World var3, BlockPos var4, Direction var5, float var6, float var7, float var8) {
        if (!var3.isClient) {
            FireworksEntity var9 = new FireworksEntity(var3, var4.getX() + var6, var4.getY() + var7, var4.getZ() + var8, var1);
            var3.addEntity(var9);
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
    public void addHoverText(ItemStack var1, PlayerEntity var2, List var3, boolean var4) {
        if (var1.hasNbt()) {
            NbtCompound var5 = var1.getNbt().getCompound("Fireworks");
            if (var5 != null) {
                if (var5.contains("Flight", 99)) {
                    var3.add(I18n.translate("item.fireworks.flight") + " " + var5.getByte("Flight"));
                }

                NbtList var6 = var5.getList("Explosions", 10);
                if (var6 != null && var6.size() > 0) {
                    for (int var7 = 0; var7 < var6.size(); var7++) {
                        NbtCompound var8 = var6.getCompound(var7);
                        ArrayList var9 = Lists.newArrayList();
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


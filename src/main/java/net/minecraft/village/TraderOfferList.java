package net.minecraft.village;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.util.ArrayList;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.network.Packet;

public class TraderOfferList extends ArrayList {
    public TraderOfferList() {
    }

    public TraderOfferList(NbtCompound var1) {
        this.fromNbt(var1);
    }

    public TradeOffer getValidRecipe(ItemStack var1, ItemStack var2, int var3) {
        if (var3 > 0 && var3 < this.size()) {
            TradeOffer var4 = (TradeOffer)this.get(var3);
            if (var1.id == var4.getFirstStack().id
                && (var2 == null && !var4.hasSecondStack() || var4.hasSecondStack() && var2 != null && var4.getSecondStack().id == var2.id)) {
                return var1.count < var4.getFirstStack().count || var4.hasSecondStack() && var2.count < var4.getSecondStack().count ? null : var4;
            }
        }

        for (int var6 = 0; var6 < this.size(); var6++) {
            TradeOffer var5 = (TradeOffer)this.get(var6);
            if (var1.id == var5.getFirstStack().id
                && var1.count >= var5.getFirstStack().count
                && (
                    !var5.hasSecondStack() && var2 == null
                        || var5.hasSecondStack() && var2 != null && var5.getSecondStack().id == var2.id && var2.count >= var5.getSecondStack().count
                )) {
                return var5;
            }
        }

        return null;
    }

    public void method_3562(TradeOffer var1) {
        for (int var2 = 0; var2 < this.size(); var2++) {
            TradeOffer var3 = (TradeOffer)this.get(var2);
            if (var1.method_3549(var3)) {
                if (var1.method_3551(var3)) {
                    this.set(var2, var1);
                }

                return;
            }
        }

        this.add(var1);
    }

    public void method_3560(DataOutputStream var1) {
        var1.writeByte((byte)(this.size() & 0xFF));

        for (int var2 = 0; var2 < this.size(); var2++) {
            TradeOffer var3 = (TradeOffer)this.get(var2);
            Packet.writeItemStack(var3.getFirstStack(), var1);
            Packet.writeItemStack(var3.getResult(), var1);
            ItemStack var4 = var3.getSecondStack();
            var1.writeBoolean(var4 != null);
            if (var4 != null) {
                Packet.writeItemStack(var4, var1);
            }
        }
    }

    @Environment(EnvType.CLIENT)
    public static TraderOfferList method_3559(DataInputStream var0) {
        TraderOfferList var1 = new TraderOfferList();
        int var2 = var0.readByte() & 255;

        for (int var3 = 0; var3 < var2; var3++) {
            ItemStack var4 = Packet.readItemStack(var0);
            ItemStack var5 = Packet.readItemStack(var0);
            ItemStack var6 = null;
            if (var0.readBoolean()) {
                var6 = Packet.readItemStack(var0);
            }

            var1.add(new TradeOffer(var4, var6, var5));
        }

        return var1;
    }

    public void fromNbt(NbtCompound var1) {
        NbtList var2 = var1.getList("Recipes");

        for (int var3 = 0; var3 < var2.size(); var3++) {
            NbtCompound var4 = (NbtCompound)var2.getItem(var3);
            this.add(new TradeOffer(var4));
        }
    }

    public NbtCompound toNbt() {
        NbtCompound var1 = new NbtCompound();
        NbtList var2 = new NbtList("Recipes");

        for (int var3 = 0; var3 < this.size(); var3++) {
            TradeOffer var4 = (TradeOffer)this.get(var3);
            var2.addItem(var4.toNbt());
        }

        var1.put("Recipes", var2);
        return var1;
    }
}


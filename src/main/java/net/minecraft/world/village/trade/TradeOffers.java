package net.minecraft.world.village.trade;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.util.ArrayList;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.network.packet.Packet;

public class TradeOffers extends ArrayList {
    public TradeOffers() {
    }

    public TradeOffers(NbtCompound var1) {
        this.readNbt(var1);
    }

    public TradeOffer get(ItemStack var1, ItemStack var2, int var3) {
        if (var3 > 0 && var3 < this.size()) {
            TradeOffer var4 = (TradeOffer)this.get(var3);
            if (var1.id == var4.getPrimaryPayment().id
                && (var2 == null && !var4.hasSecondaryPayment() || var4.hasSecondaryPayment() && var2 != null && var4.getSecondaryPayment().id == var2.id)) {
                return var1.size < var4.getPrimaryPayment().size || var4.hasSecondaryPayment() && var2.size < var4.getSecondaryPayment().size ? null : var4;
            }
        }

        for (int var6 = 0; var6 < this.size(); var6++) {
            TradeOffer var5 = (TradeOffer)this.get(var6);
            if (var1.id == var5.getPrimaryPayment().id
                && var1.size >= var5.getPrimaryPayment().size
                && (
                    !var5.hasSecondaryPayment() && var2 == null
                        || var5.hasSecondaryPayment()
                            && var2 != null
                            && var5.getSecondaryPayment().id == var2.id
                            && var2.size >= var5.getSecondaryPayment().size
                )) {
                return var5;
            }
        }

        return null;
    }

    public void improve(TradeOffer var1) {
        for (int var2 = 0; var2 < this.size(); var2++) {
            TradeOffer var3 = (TradeOffer)this.get(var2);
            if (var1.matchesPaymentItems(var3)) {
                if (var1.isCheaperThan(var3)) {
                    this.set(var2, var1);
                }

                return;
            }
        }

        this.add(var1);
    }

    public void serialize(DataOutputStream var1) {
        var1.writeByte((byte)(this.size() & 0xFF));

        for (int var2 = 0; var2 < this.size(); var2++) {
            TradeOffer var3 = (TradeOffer)this.get(var2);
            Packet.writeItem(var3.getPrimaryPayment(), var1);
            Packet.writeItem(var3.getResult(), var1);
            ItemStack var4 = var3.getSecondaryPayment();
            var1.writeBoolean(var4 != null);
            if (var4 != null) {
                Packet.writeItem(var4, var1);
            }
        }
    }

    @Environment(EnvType.CLIENT)
    public static TradeOffers deserialize(DataInputStream var0) {
        TradeOffers var1 = new TradeOffers();
        int var2 = var0.readByte() & 255;

        for (int var3 = 0; var3 < var2; var3++) {
            ItemStack var4 = Packet.readItem(var0);
            ItemStack var5 = Packet.readItem(var0);
            ItemStack var6 = null;
            if (var0.readBoolean()) {
                var6 = Packet.readItem(var0);
            }

            var1.add(new TradeOffer(var4, var6, var5));
        }

        return var1;
    }

    public void readNbt(NbtCompound var1) {
        NbtList var2 = var1.getList("Recipes");

        for (int var3 = 0; var3 < var2.size(); var3++) {
            NbtCompound var4 = (NbtCompound)var2.get(var3);
            this.add(new TradeOffer(var4));
        }
    }

    public NbtCompound toNbt() {
        NbtCompound var1 = new NbtCompound();
        NbtList var2 = new NbtList("Recipes");

        for (int var3 = 0; var3 < this.size(); var3++) {
            TradeOffer var4 = (TradeOffer)this.get(var3);
            var2.addElement(var4.toNbt());
        }

        var1.put("Recipes", var2);
        return var1;
    }
}


package net.minecraft.world.village.trade;

import java.util.ArrayList;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.PacketByteBuf;

public class TradeOffers extends ArrayList {
    public TradeOffers() {
    }

    public TradeOffers(NbtCompound var1) {
        this.readNbt(var1);
    }

    public TradeOffer get(ItemStack var1, ItemStack var2, int var3) {
        if (var3 > 0 && var3 < this.size()) {
            TradeOffer var6 = (TradeOffer)this.get(var3);
            return !this.acceptsPayment(var1, var6.getPrimaryPayment())
                    || (var2 != null || var6.hasSecondaryPayment()) && (!var6.hasSecondaryPayment() || !this.acceptsPayment(var2, var6.getSecondaryPayment()))
                    || var1.size < var6.getPrimaryPayment().size
                    || var6.hasSecondaryPayment() && var2.size < var6.getSecondaryPayment().size
                ? null
                : var6;
        }

        for (int var4 = 0; var4 < this.size(); var4++) {
            TradeOffer var5 = (TradeOffer)this.get(var4);
            if (this.acceptsPayment(var1, var5.getPrimaryPayment())
                && var1.size >= var5.getPrimaryPayment().size
                && (
                    !var5.hasSecondaryPayment() && var2 == null
                        || var5.hasSecondaryPayment() && this.acceptsPayment(var2, var5.getSecondaryPayment()) && var2.size >= var5.getSecondaryPayment().size
                )) {
                return var5;
            }
        }

        return null;
    }

    private boolean acceptsPayment(ItemStack var1, ItemStack var2) {
        return ItemStack.matchesItem(var1, var2) && (!var2.hasNbt() || var1.hasNbt() && NbtUtils.matches(var2.getNbt(), var1.getNbt(), false));
    }

    public void serialize(PacketByteBuf var1) {
        var1.writeByte((byte)(this.size() & 0xFF));

        for (int var2 = 0; var2 < this.size(); var2++) {
            TradeOffer var3 = (TradeOffer)this.get(var2);
            var1.writeItem(var3.getPrimaryPayment());
            var1.writeItem(var3.getResult());
            ItemStack var4 = var3.getSecondaryPayment();
            var1.writeBoolean(var4 != null);
            if (var4 != null) {
                var1.writeItem(var4);
            }

            var1.writeBoolean(var3.isDisabled());
            var1.writeInt(var3.getUses());
            var1.writeInt(var3.getMaxUses());
        }
    }

    @Environment(EnvType.CLIENT)
    public static TradeOffers deserialize(PacketByteBuf var0) {
        TradeOffers var1 = new TradeOffers();
        int var2 = var0.readByte() & 255;

        for (int var3 = 0; var3 < var2; var3++) {
            ItemStack var4 = var0.readItem();
            ItemStack var5 = var0.readItem();
            ItemStack var6 = null;
            if (var0.readBoolean()) {
                var6 = var0.readItem();
            }

            boolean var7 = var0.readBoolean();
            int var8 = var0.readInt();
            int var9 = var0.readInt();
            TradeOffer var10 = new TradeOffer(var4, var6, var5, var8, var9);
            if (var7) {
                var10.clearUses();
            }

            var1.add(var10);
        }

        return var1;
    }

    public void readNbt(NbtCompound var1) {
        NbtList var2 = var1.getList("Recipes", 10);

        for (int var3 = 0; var3 < var2.size(); var3++) {
            NbtCompound var4 = var2.getCompound(var3);
            this.add(new TradeOffer(var4));
        }
    }

    public NbtCompound toNbt() {
        NbtCompound var1 = new NbtCompound();
        NbtList var2 = new NbtList();

        for (int var3 = 0; var3 < this.size(); var3++) {
            TradeOffer var4 = (TradeOffer)this.get(var3);
            var2.addElement(var4.toNbt());
        }

        var1.put("Recipes", var2);
        return var1;
    }
}


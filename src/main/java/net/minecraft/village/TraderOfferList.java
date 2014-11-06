package net.minecraft.village;

import java.util.ArrayList;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtHelper;
import net.minecraft.nbt.NbtList;
import net.minecraft.util.PacketByteBuf;

public class TraderOfferList extends ArrayList {
    public TraderOfferList() {
    }

    public TraderOfferList(NbtCompound var1) {
        this.fromNbt(var1);
    }

    public TradeOffer getValidRecipe(ItemStack var1, ItemStack var2, int var3) {
        if (var3 > 0 && var3 < this.size()) {
            TradeOffer var6 = (TradeOffer)this.get(var3);
            return !this.method_8454(var1, var6.getFirstStack())
                    || (var2 != null || var6.hasSecondStack()) && (!var6.hasSecondStack() || !this.method_8454(var2, var6.getSecondStack()))
                    || var1.count < var6.getFirstStack().count
                    || var6.hasSecondStack() && var2.count < var6.getSecondStack().count
                ? null
                : var6;
        }

        for (int var4 = 0; var4 < this.size(); var4++) {
            TradeOffer var5 = (TradeOffer)this.get(var4);
            if (this.method_8454(var1, var5.getFirstStack())
                && var1.count >= var5.getFirstStack().count
                && (
                    !var5.hasSecondStack() && var2 == null
                        || var5.hasSecondStack() && this.method_8454(var2, var5.getSecondStack()) && var2.count >= var5.getSecondStack().count
                )) {
                return var5;
            }
        }

        return null;
    }

    private boolean method_8454(ItemStack var1, ItemStack var2) {
        return ItemStack.equalsIgnoreNbt(var1, var2) && (!var2.hasNbt() || var1.hasNbt() && NbtHelper.matches(var2.getNbt(), var1.getNbt(), false));
    }

    public void toPacket(PacketByteBuf var1) {
        var1.writeByte((byte)(this.size() & 0xFF));

        for (int var2 = 0; var2 < this.size(); var2++) {
            TradeOffer var3 = (TradeOffer)this.get(var2);
            var1.writeItemStack(var3.getFirstStack());
            var1.writeItemStack(var3.getResult());
            ItemStack var4 = var3.getSecondStack();
            var1.writeBoolean(var4 != null);
            if (var4 != null) {
                var1.writeItemStack(var4);
            }

            var1.writeBoolean(var3.isDisabled());
            var1.writeInt(var3.getUses());
            var1.writeInt(var3.getMaxUses());
        }
    }

    @Environment(EnvType.CLIENT)
    public static TraderOfferList fromPacket(PacketByteBuf var0) {
        TraderOfferList var1 = new TraderOfferList();
        int var2 = var0.readByte() & 255;

        for (int var3 = 0; var3 < var2; var3++) {
            ItemStack var4 = var0.readItemStack();
            ItemStack var5 = var0.readItemStack();
            ItemStack var6 = null;
            if (var0.readBoolean()) {
                var6 = var0.readItemStack();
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

    public void fromNbt(NbtCompound var1) {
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
            var2.add(var4.toNbt());
        }

        var1.put("Recipes", var2);
        return var1;
    }
}


package net.minecraft.world.village.trade;

import java.util.ArrayList;
import javax.annotation.Nullable;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.network.PacketByteBuf;

public class TradeOffers extends ArrayList<TradeOffer> {
    public TradeOffers() {
    }

    public TradeOffers(NbtCompound nbtCompound) {
        NbtList nbtList = nbtCompound.getList("Recipes", 10);

        for (int i = 0; i < nbtList.size(); i++) {
            this.add(new TradeOffer(nbtList.getCompound(i)));
        }
    }

    @Nullable
    public TradeOffer get(ItemStack itemStack, ItemStack itemStack2, int i) {
        if (i > 0 && i < this.size()) {
            TradeOffer tradeOffer = this.get(i);
            return tradeOffer.m_50372240(itemStack, itemStack2) ? tradeOffer : null;
        }

        for (int j = 0; j < this.size(); j++) {
            TradeOffer tradeOffer2 = this.get(j);
            if (tradeOffer2.m_50372240(itemStack, itemStack2)) {
                return tradeOffer2;
            }
        }

        return null;
    }

    public void serialize(PacketByteBuf packetByteBuf) {
        packetByteBuf.writeByte((byte)(this.size() & 0xFF));

        for (int i = 0; i < this.size(); i++) {
            TradeOffer tradeOffer = this.get(i);
            packetByteBuf.writeItem(tradeOffer.getPrimaryPayment());
            packetByteBuf.writeItem(tradeOffer.getResult());
            ItemStack itemStack = tradeOffer.getSecondaryPayment();
            packetByteBuf.writeBoolean(!itemStack.isEmpty());
            if (!itemStack.isEmpty()) {
                packetByteBuf.writeItem(itemStack);
            }

            packetByteBuf.writeBoolean(tradeOffer.isDisabled());
            packetByteBuf.writeInt(tradeOffer.getUses());
            packetByteBuf.writeInt(tradeOffer.getMaxUses());
            packetByteBuf.writeInt(tradeOffer.m_38277586());
            packetByteBuf.writeInt(tradeOffer.m_38016539());
            packetByteBuf.writeFloat(tradeOffer.m_95281353());
            packetByteBuf.writeInt(tradeOffer.m_36271262());
        }
    }

    public static TradeOffers deserialize(PacketByteBuf packetByteBuf) {
        TradeOffers tradeOffers = new TradeOffers();
        int i = packetByteBuf.readByte() & 255;

        for (int j = 0; j < i; j++) {
            ItemStack itemStack = packetByteBuf.readItem();
            ItemStack itemStack2 = packetByteBuf.readItem();
            ItemStack itemStack3 = ItemStack.EMPTY;
            if (packetByteBuf.readBoolean()) {
                itemStack3 = packetByteBuf.readItem();
            }

            boolean bl = packetByteBuf.readBoolean();
            int k = packetByteBuf.readInt();
            int l = packetByteBuf.readInt();
            int m = packetByteBuf.readInt();
            int n = packetByteBuf.readInt();
            float f = packetByteBuf.readFloat();
            int o = packetByteBuf.readInt();
            TradeOffer tradeOffer = new TradeOffer(itemStack, itemStack3, itemStack2, k, l, m, f, o);
            if (bl) {
                tradeOffer.clearUses();
            }

            tradeOffer.m_75197814(n);
            tradeOffers.add(tradeOffer);
        }

        return tradeOffers;
    }

    public NbtCompound toNbt() {
        NbtCompound nbtCompound = new NbtCompound();
        NbtList nbtList = new NbtList();

        for (int i = 0; i < this.size(); i++) {
            TradeOffer tradeOffer = this.get(i);
            nbtList.add(tradeOffer.toNbt());
        }

        nbtCompound.put("Recipes", nbtList);
        return nbtCompound;
    }
}


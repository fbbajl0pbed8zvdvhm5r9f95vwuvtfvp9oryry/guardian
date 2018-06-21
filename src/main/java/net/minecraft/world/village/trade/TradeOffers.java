package net.minecraft.world.village.trade;

import java.io.IOException;
import java.util.ArrayList;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.PacketByteBuf;

public class TradeOffers extends ArrayList<TradeOffer> {
    public TradeOffers() {
    }

    public TradeOffers(NbtCompound nbtCompound) {
        this.readNbt(nbtCompound);
    }

    @Nullable
    public TradeOffer get(ItemStack itemStack, ItemStack itemStack2, int i) {
        if (i > 0 && i < this.size()) {
            TradeOffer tradeOffer = this.get(i);
            return !this.acceptsPayment(itemStack, tradeOffer.getPrimaryPayment())
                    || (!itemStack2.isEmpty() || tradeOffer.hasSecondaryPayment())
                        && (!tradeOffer.hasSecondaryPayment() || !this.acceptsPayment(itemStack2, tradeOffer.getSecondaryPayment()))
                    || itemStack.getSize() < tradeOffer.getPrimaryPayment().getSize()
                    || tradeOffer.hasSecondaryPayment() && itemStack2.getSize() < tradeOffer.getSecondaryPayment().getSize()
                ? null
                : tradeOffer;
        }

        for (int j = 0; j < this.size(); j++) {
            TradeOffer tradeOffer2 = this.get(j);
            if (this.acceptsPayment(itemStack, tradeOffer2.getPrimaryPayment())
                && itemStack.getSize() >= tradeOffer2.getPrimaryPayment().getSize()
                && (
                    !tradeOffer2.hasSecondaryPayment() && itemStack2.isEmpty()
                        || tradeOffer2.hasSecondaryPayment()
                            && this.acceptsPayment(itemStack2, tradeOffer2.getSecondaryPayment())
                            && itemStack2.getSize() >= tradeOffer2.getSecondaryPayment().getSize()
                )) {
                return tradeOffer2;
            }
        }

        return null;
    }

    private boolean acceptsPayment(ItemStack itemStack, ItemStack itemStack2) {
        ItemStack itemStack3 = itemStack.copy();
        if (itemStack3.getItem().isDamageable()) {
            itemStack3.setDamage(itemStack3.getDamage());
        }

        return ItemStack.matchesItem(itemStack3, itemStack2)
            && (!itemStack2.hasNbt() || itemStack3.hasNbt() && NbtUtils.matches(itemStack2.getNbt(), itemStack3.getNbt(), false));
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
        }
    }

    @Environment(EnvType.CLIENT)
    public static TradeOffers deserialize(PacketByteBuf packetByteBuf) throws IOException {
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
            TradeOffer tradeOffer = new TradeOffer(itemStack, itemStack3, itemStack2, k, l);
            if (bl) {
                tradeOffer.clearUses();
            }

            tradeOffers.add(tradeOffer);
        }

        return tradeOffers;
    }

    public void readNbt(NbtCompound nbtCompound) {
        NbtList nbtList = nbtCompound.getList("Recipes", 10);

        for (int i = 0; i < nbtList.size(); i++) {
            NbtCompound nbtCompound2 = nbtList.getCompound(i);
            this.add(new TradeOffer(nbtCompound2));
        }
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


package net.minecraft.world.item.trading;

import java.util.ArrayList;
import javax.annotation.Nullable;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.item.ItemStack;

public class MerchantOffers extends ArrayList<MerchantOffer> {
    public MerchantOffers() {
    }

    public MerchantOffers(CompoundTag compoundTag) {
        ListTag listTag = compoundTag.getList("Recipes", 10);

        for (int i = 0; i < listTag.size(); i++) {
            this.add(new MerchantOffer(listTag.getCompound(i)));
        }
    }

    @Nullable
    public MerchantOffer getRecipeFor(ItemStack itemStack, ItemStack itemStack2, int i) {
        if (i > 0 && i < this.size()) {
            MerchantOffer merchantOffer = this.get(i);
            return merchantOffer.satisfiedBy(itemStack, itemStack2) ? merchantOffer : null;
        }

        for (int j = 0; j < this.size(); j++) {
            MerchantOffer merchantOffer2 = this.get(j);
            if (merchantOffer2.satisfiedBy(itemStack, itemStack2)) {
                return merchantOffer2;
            }
        }

        return null;
    }

    public void writeToStream(FriendlyByteBuf buffer) {
        buffer.writeByte((byte)(this.size() & 0xFF));

        for (int i = 0; i < this.size(); i++) {
            MerchantOffer merchantOffer = this.get(i);
            buffer.writeItem(merchantOffer.getBaseCostA());
            buffer.writeItem(merchantOffer.getResult());
            ItemStack itemStack = merchantOffer.getCostB();
            buffer.writeBoolean(!itemStack.isEmpty());
            if (!itemStack.isEmpty()) {
                buffer.writeItem(itemStack);
            }

            buffer.writeBoolean(merchantOffer.isOutOfStock());
            buffer.writeInt(merchantOffer.getUses());
            buffer.writeInt(merchantOffer.getMaxUses());
            buffer.writeInt(merchantOffer.getXp());
            buffer.writeInt(merchantOffer.getSpecialPriceDiff());
            buffer.writeFloat(merchantOffer.getPriceMultiplier());
            buffer.writeInt(merchantOffer.getDemand());
        }
    }

    public static MerchantOffers createFromStream(FriendlyByteBuf buffer) {
        MerchantOffers merchantOffers = new MerchantOffers();
        int i = buffer.readByte() & 255;

        for (int j = 0; j < i; j++) {
            ItemStack itemStack = buffer.readItem();
            ItemStack itemStack2 = buffer.readItem();
            ItemStack itemStack3 = ItemStack.EMPTY;
            if (buffer.readBoolean()) {
                itemStack3 = buffer.readItem();
            }

            boolean bl = buffer.readBoolean();
            int k = buffer.readInt();
            int l = buffer.readInt();
            int m = buffer.readInt();
            int n = buffer.readInt();
            float f = buffer.readFloat();
            int o = buffer.readInt();
            MerchantOffer merchantOffer = new MerchantOffer(itemStack, itemStack3, itemStack2, k, l, m, f, o);
            if (bl) {
                merchantOffer.setToOutOfStock();
            }

            merchantOffer.setSpecialPriceDiff(n);
            merchantOffers.add(merchantOffer);
        }

        return merchantOffers;
    }

    public CompoundTag createTag() {
        CompoundTag compoundTag = new CompoundTag();
        ListTag listTag = new ListTag();

        for (int i = 0; i < this.size(); i++) {
            MerchantOffer merchantOffer = this.get(i);
            listTag.add(merchantOffer.createTag());
        }

        compoundTag.put("Recipes", listTag);
        return compoundTag;
    }
}


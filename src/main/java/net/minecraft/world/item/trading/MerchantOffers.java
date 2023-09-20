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

    private MerchantOffers(int size) {
        super(size);
    }

    public MerchantOffers(CompoundTag compoundTag) {
        ListTag listTag = compoundTag.getList("Recipes", 10);

        for (int i = 0; i < listTag.size(); i++) {
            this.add(new MerchantOffer(listTag.getCompound(i)));
        }
    }

    @Nullable
    public MerchantOffer getRecipeFor(ItemStack stackA, ItemStack stackB, int index) {
        if (index > 0 && index < this.size()) {
            MerchantOffer merchantOffer = this.get(index);
            return merchantOffer.satisfiedBy(stackA, stackB) ? merchantOffer : null;
        }

        for (int i = 0; i < this.size(); i++) {
            MerchantOffer merchantOffer2 = this.get(i);
            if (merchantOffer2.satisfiedBy(stackA, stackB)) {
                return merchantOffer2;
            }
        }

        return null;
    }

    public void writeToStream(FriendlyByteBuf buffer) {
        buffer.writeCollection(this, (friendlyByteBuf, merchantOffer) -> {
            friendlyByteBuf.writeItem(merchantOffer.getBaseCostA());
            friendlyByteBuf.writeItem(merchantOffer.getResult());
            friendlyByteBuf.writeItem(merchantOffer.getCostB());
            friendlyByteBuf.writeBoolean(merchantOffer.isOutOfStock());
            friendlyByteBuf.writeInt(merchantOffer.getUses());
            friendlyByteBuf.writeInt(merchantOffer.getMaxUses());
            friendlyByteBuf.writeInt(merchantOffer.getXp());
            friendlyByteBuf.writeInt(merchantOffer.getSpecialPriceDiff());
            friendlyByteBuf.writeFloat(merchantOffer.getPriceMultiplier());
            friendlyByteBuf.writeInt(merchantOffer.getDemand());
        });
    }

    public static MerchantOffers createFromStream(FriendlyByteBuf buffer) {
        return buffer.readCollection(MerchantOffers::new, friendlyByteBuf -> {
            ItemStack itemStack = friendlyByteBuf.readItem();
            ItemStack itemStack2 = friendlyByteBuf.readItem();
            ItemStack itemStack3 = friendlyByteBuf.readItem();
            boolean bl = friendlyByteBuf.readBoolean();
            int i = friendlyByteBuf.readInt();
            int j = friendlyByteBuf.readInt();
            int k = friendlyByteBuf.readInt();
            int l = friendlyByteBuf.readInt();
            float f = friendlyByteBuf.readFloat();
            int m = friendlyByteBuf.readInt();
            MerchantOffer merchantOffer = new MerchantOffer(itemStack, itemStack3, itemStack2, i, j, k, f, m);
            if (bl) {
                merchantOffer.setToOutOfStock();
            }

            merchantOffer.setSpecialPriceDiff(l);
            return merchantOffer;
        });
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

    public MerchantOffers copy() {
        MerchantOffers merchantOffers = new MerchantOffers(this.size());

        for (MerchantOffer merchantOffer : this) {
            merchantOffers.add(merchantOffer.copy());
        }

        return merchantOffers;
    }
}


package net.minecraft.world;

import com.mojang.serialization.Codec;
import net.minecraft.advancements.critereon.ItemPredicate;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.world.item.ItemStack;

public record LockCode(ItemPredicate predicate) {
    public static final LockCode NO_LOCK = new LockCode(ItemPredicate.Builder.item().build());
    public static final Codec<LockCode> CODEC = ItemPredicate.CODEC.xmap(LockCode::new, LockCode::predicate);
    public static final String TAG_LOCK = "lock";

    public boolean unlocksWith(ItemStack itemStack) {
        return this.predicate.test(itemStack);
    }

    public void addToTag(CompoundTag compoundTag, HolderLookup.Provider provider) {
        if (this != NO_LOCK) {
            compoundTag.store("lock", CODEC, provider.createSerializationContext(NbtOps.INSTANCE), this);
        }
    }

    public static LockCode fromTag(CompoundTag compoundTag, HolderLookup.Provider provider) {
        return compoundTag.read("lock", CODEC, provider.createSerializationContext(NbtOps.INSTANCE)).orElse(NO_LOCK);
    }
}


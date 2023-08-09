package net.minecraft.world.level.storage.loot.providers.nbt;

import com.mojang.serialization.Codec;

public record LootNbtProviderType(Codec<? extends NbtProvider> codec) {
    public LootNbtProviderType(Codec<? extends NbtProvider> codec) {
        this.codec = codec;
    }

    public Codec<? extends NbtProvider> codec() {
        return this.codec;
    }
}


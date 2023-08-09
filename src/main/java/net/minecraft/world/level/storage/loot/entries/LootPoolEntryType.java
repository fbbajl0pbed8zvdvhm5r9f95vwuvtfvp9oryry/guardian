package net.minecraft.world.level.storage.loot.entries;

import com.mojang.serialization.Codec;

public record LootPoolEntryType(Codec<? extends LootPoolEntryContainer> codec) {
    public LootPoolEntryType(Codec<? extends LootPoolEntryContainer> codec) {
        this.codec = codec;
    }

    public Codec<? extends LootPoolEntryContainer> codec() {
        return this.codec;
    }
}


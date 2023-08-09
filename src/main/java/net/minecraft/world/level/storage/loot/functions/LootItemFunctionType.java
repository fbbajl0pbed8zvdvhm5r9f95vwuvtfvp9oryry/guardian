package net.minecraft.world.level.storage.loot.functions;

import com.mojang.serialization.Codec;

public record LootItemFunctionType(Codec<? extends LootItemFunction> codec) {
    public LootItemFunctionType(Codec<? extends LootItemFunction> codec) {
        this.codec = codec;
    }

    public Codec<? extends LootItemFunction> codec() {
        return this.codec;
    }
}


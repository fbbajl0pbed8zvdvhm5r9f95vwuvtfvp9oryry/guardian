package net.minecraft.world.level.storage.loot.predicates;

import com.mojang.serialization.Codec;

public record LootItemConditionType(Codec<? extends LootItemCondition> codec) {
    public LootItemConditionType(Codec<? extends LootItemCondition> codec) {
        this.codec = codec;
    }

    public Codec<? extends LootItemCondition> codec() {
        return this.codec;
    }
}


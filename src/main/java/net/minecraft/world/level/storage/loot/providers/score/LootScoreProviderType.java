package net.minecraft.world.level.storage.loot.providers.score;

import com.mojang.serialization.Codec;

public record LootScoreProviderType(Codec<? extends ScoreboardNameProvider> codec) {
    public LootScoreProviderType(Codec<? extends ScoreboardNameProvider> codec) {
        this.codec = codec;
    }

    public Codec<? extends ScoreboardNameProvider> codec() {
        return this.codec;
    }
}


package net.minecraft.world.level.storage.loot.providers.score;

import com.google.common.collect.ImmutableSet;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Set;
import java.util.function.Function;
import javax.annotation.Nullable;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParam;

public record FixedScoreboardNameProvider(String name) implements ScoreboardNameProvider {
    public static final Codec<FixedScoreboardNameProvider> CODEC = RecordCodecBuilder.create((instance) -> {
        return instance.group(Codec.STRING.fieldOf("name").forGetter(FixedScoreboardNameProvider::name)).apply(instance, (Function)(FixedScoreboardNameProvider::new));
    });

    public FixedScoreboardNameProvider(String string) {
        this.name = string;
    }

    public static ScoreboardNameProvider forName(String string) {
        return new FixedScoreboardNameProvider(string);
    }

    public LootScoreProviderType getType() {
        return ScoreboardNameProviders.FIXED;
    }

    @Nullable
    public String getScoreboardName(LootContext lootContext) {
        return this.name;
    }

    public Set<LootContextParam<?>> getReferencedContextParams() {
        return ImmutableSet.of();
    }

    public String name() {
        return this.name;
    }
}


package net.minecraft.world.level.storage.loot.providers.score;

import com.google.common.collect.ImmutableSet;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Set;
import java.util.function.Function;
import javax.annotation.Nullable;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParam;

public record ContextScoreboardNameProvider(LootContext.EntityTarget target) implements ScoreboardNameProvider {
    public static final Codec<ContextScoreboardNameProvider> CODEC = RecordCodecBuilder.create((instance) -> {
        return instance.group(LootContext.EntityTarget.CODEC.fieldOf("target").forGetter(ContextScoreboardNameProvider::target)).apply(instance, (Function)(ContextScoreboardNameProvider::new));
    });
    public static final Codec<ContextScoreboardNameProvider> INLINE_CODEC;

    public ContextScoreboardNameProvider(LootContext.EntityTarget entityTarget) {
        this.target = entityTarget;
    }

    public static ScoreboardNameProvider forTarget(LootContext.EntityTarget entityTarget) {
        return new ContextScoreboardNameProvider(entityTarget);
    }

    public LootScoreProviderType getType() {
        return ScoreboardNameProviders.CONTEXT;
    }

    @Nullable
    public String getScoreboardName(LootContext lootContext) {
        Entity entity = (Entity)lootContext.getParamOrNull(this.target.getParam());
        return entity != null ? entity.getScoreboardName() : null;
    }

    public Set<LootContextParam<?>> getReferencedContextParams() {
        return ImmutableSet.of(this.target.getParam());
    }

    public LootContext.EntityTarget target() {
        return this.target;
    }

    static {
        INLINE_CODEC = LootContext.EntityTarget.CODEC.xmap(ContextScoreboardNameProvider::new, ContextScoreboardNameProvider::target);
    }
}


package net.minecraft.world.level.storage.loot.providers.nbt;

import com.google.common.collect.ImmutableSet;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Set;
import java.util.function.Function;
import javax.annotation.Nullable;
import net.minecraft.advancements.critereon.NbtPredicate;
import net.minecraft.nbt.Tag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParam;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;

public class ContextNbtProvider implements NbtProvider {
    private static final String BLOCK_ENTITY_ID = "block_entity";
    private static final Getter BLOCK_ENTITY_PROVIDER = new Getter() {
        public Tag get(LootContext lootContext) {
            BlockEntity blockEntity = (BlockEntity)lootContext.getParamOrNull(LootContextParams.BLOCK_ENTITY);
            return blockEntity != null ? blockEntity.saveWithFullMetadata() : null;
        }

        public String getId() {
            return "block_entity";
        }

        public Set<LootContextParam<?>> getReferencedContextParams() {
            return ImmutableSet.of(LootContextParams.BLOCK_ENTITY);
        }
    };
    public static final ContextNbtProvider BLOCK_ENTITY;
    private static final Codec<Getter> GETTER_CODEC;
    public static final Codec<ContextNbtProvider> CODEC;
    public static final Codec<ContextNbtProvider> INLINE_CODEC;
    private final Getter getter;

    private static Getter forEntity(final LootContext.EntityTarget entityTarget) {
        return new Getter() {
            @Nullable
            public Tag get(LootContext lootContext) {
                Entity entity = (Entity)lootContext.getParamOrNull(entityTarget.getParam());
                return entity != null ? NbtPredicate.getEntityTagToCompare(entity) : null;
            }

            public String getId() {
                return entityTarget.name();
            }

            public Set<LootContextParam<?>> getReferencedContextParams() {
                return ImmutableSet.of(entityTarget.getParam());
            }
        };
    }

    private ContextNbtProvider(Getter getter) {
        this.getter = getter;
    }

    public LootNbtProviderType getType() {
        return NbtProviders.CONTEXT;
    }

    @Nullable
    public Tag get(LootContext lootContext) {
        return this.getter.get(lootContext);
    }

    public Set<LootContextParam<?>> getReferencedContextParams() {
        return this.getter.getReferencedContextParams();
    }

    public static NbtProvider forContextEntity(LootContext.EntityTarget entityTarget) {
        return new ContextNbtProvider(forEntity(entityTarget));
    }

    static {
        BLOCK_ENTITY = new ContextNbtProvider(BLOCK_ENTITY_PROVIDER);
        GETTER_CODEC = Codec.STRING.xmap((string) -> {
            if (string.equals("block_entity")) {
                return BLOCK_ENTITY_PROVIDER;
            } else {
                LootContext.EntityTarget entityTarget = LootContext.EntityTarget.getByName(string);
                return forEntity(entityTarget);
            }
        }, Getter::getId);
        CODEC = RecordCodecBuilder.create((instance) -> {
            return instance.group(GETTER_CODEC.fieldOf("target").forGetter((contextNbtProvider) -> {
                return contextNbtProvider.getter;
            })).apply(instance, (Function)(ContextNbtProvider::new));
        });
        INLINE_CODEC = GETTER_CODEC.xmap(ContextNbtProvider::new, (contextNbtProvider) -> {
            return contextNbtProvider.getter;
        });
    }

    interface Getter {
        @Nullable
        Tag get(LootContext var1);

        String getId();

        Set<LootContextParam<?>> getReferencedContextParams();
    }
}


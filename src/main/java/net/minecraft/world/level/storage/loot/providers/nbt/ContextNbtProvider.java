package net.minecraft.world.level.storage.loot.providers.nbt;

import com.google.common.collect.ImmutableSet;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import com.google.gson.JsonSerializationContext;
import java.util.Set;
import javax.annotation.Nullable;
import net.minecraft.advancements.critereon.NbtPredicate;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.storage.loot.GsonAdapterFactory;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParam;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;

public class ContextNbtProvider implements NbtProvider {
    private static final String BLOCK_ENTITY_ID = "block_entity";
    private static final Getter BLOCK_ENTITY_PROVIDER = new Getter() {
        public Tag get(LootContext lootContext) {
            BlockEntity blockEntity = (BlockEntity)lootContext.getParamOrNull(LootContextParams.BLOCK_ENTITY);
            return blockEntity != null ? blockEntity.save(new CompoundTag()) : null;
        }

        public String getId() {
            return "block_entity";
        }

        public Set<LootContextParam<?>> getReferencedContextParams() {
            return ImmutableSet.of(LootContextParams.BLOCK_ENTITY);
        }
    };
    public static final ContextNbtProvider BLOCK_ENTITY;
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

    private static ContextNbtProvider createFromContext(String string) {
        if (string.equals("block_entity")) {
            return new ContextNbtProvider(BLOCK_ENTITY_PROVIDER);
        } else {
            LootContext.EntityTarget entityTarget = LootContext.EntityTarget.getByName(string);
            return new ContextNbtProvider(forEntity(entityTarget));
        }
    }

    static {
        BLOCK_ENTITY = new ContextNbtProvider(BLOCK_ENTITY_PROVIDER);
    }

    public static class InlineSerializer implements GsonAdapterFactory.InlineSerializer<ContextNbtProvider> {
        public JsonElement serialize(ContextNbtProvider contextNbtProvider, JsonSerializationContext jsonSerializationContext) {
            return new JsonPrimitive(contextNbtProvider.getter.getId());
        }

        public ContextNbtProvider deserialize(JsonElement jsonElement, JsonDeserializationContext jsonDeserializationContext) {
            String string = jsonElement.getAsString();
            return ContextNbtProvider.createFromContext(string);
        }
    }

    public static class Serializer implements net.minecraft.world.level.storage.loot.Serializer<ContextNbtProvider> {
        public void serialize(JsonObject jsonObject, ContextNbtProvider contextNbtProvider, JsonSerializationContext jsonSerializationContext) {
            jsonObject.addProperty("target", contextNbtProvider.getter.getId());
        }

        public ContextNbtProvider deserialize(JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext) {
            String string = GsonHelper.getAsString(jsonObject, "target");
            return ContextNbtProvider.createFromContext(string);
        }
    }

    interface Getter {
        @Nullable
        Tag get(LootContext var1);

        String getId();

        Set<LootContextParam<?>> getReferencedContextParams();
    }
}


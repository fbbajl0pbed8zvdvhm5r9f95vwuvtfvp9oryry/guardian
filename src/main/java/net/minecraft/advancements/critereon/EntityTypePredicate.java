package net.minecraft.advancements.critereon;

import com.google.common.base.Joiner;
import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import com.google.gson.JsonPrimitive;
import com.google.gson.JsonSyntaxException;
import javax.annotation.Nullable;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.SerializationTags;
import net.minecraft.tags.Tag;
import net.minecraft.tags.TagContainer;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.entity.EntityType;

public abstract class EntityTypePredicate {
    public static final EntityTypePredicate ANY = new EntityTypePredicate() {
        public boolean matches(EntityType<?> entityType) {
            return true;
        }

        public JsonElement serializeToJson() {
            return JsonNull.INSTANCE;
        }
    };
    private static final Joiner COMMA_JOINER = Joiner.on(", ");

    public abstract boolean matches(EntityType<?> var1);

    public abstract JsonElement serializeToJson();

    public static EntityTypePredicate fromJson(@Nullable JsonElement jsonElement) {
        if (jsonElement != null && !jsonElement.isJsonNull()) {
            String string = GsonHelper.convertToString(jsonElement, "type");
            ResourceLocation resourceLocation2;
            if (string.startsWith("#")) {
                resourceLocation2 = new ResourceLocation(string.substring(1));
                return new TagPredicate(SerializationTags.getInstance().getTagOrThrow(Registry.ENTITY_TYPE_REGISTRY, resourceLocation2, (resourceLocation) -> {
                    return new JsonSyntaxException("Unknown entity tag '" + resourceLocation + "'");
                }));
            } else {
                resourceLocation2 = new ResourceLocation(string);
                EntityType<?> entityType = (EntityType)Registry.ENTITY_TYPE.getOptional(resourceLocation2).orElseThrow(() -> {
                    return new JsonSyntaxException("Unknown entity type '" + resourceLocation2 + "', valid types are: " + COMMA_JOINER.join((Iterable)Registry.ENTITY_TYPE.keySet()));
                });
                return new TypePredicate(entityType);
            }
        } else {
            return ANY;
        }
    }

    public static EntityTypePredicate of(EntityType<?> entityType) {
        return new TypePredicate(entityType);
    }

    public static EntityTypePredicate of(Tag<EntityType<?>> tag) {
        return new TagPredicate(tag);
    }

    private static class TagPredicate extends EntityTypePredicate {
        private final Tag<EntityType<?>> tag;

        public TagPredicate(Tag<EntityType<?>> tag) {
            this.tag = tag;
        }

        public boolean matches(EntityType<?> entityType) {
            return entityType.is(this.tag);
        }

        public JsonElement serializeToJson() {
            TagContainer var10002 = SerializationTags.getInstance();
            ResourceKey var10003 = Registry.ENTITY_TYPE_REGISTRY;
            Tag var10004 = this.tag;
            return new JsonPrimitive("#" + var10002.getIdOrThrow(var10003, var10004, () -> {
                return new IllegalStateException("Unknown entity type tag");
            }));
        }
    }

    private static class TypePredicate extends EntityTypePredicate {
        private final EntityType<?> type;

        public TypePredicate(EntityType<?> entityType) {
            this.type = entityType;
        }

        public boolean matches(EntityType<?> entityType) {
            return this.type == entityType;
        }

        public JsonElement serializeToJson() {
            return new JsonPrimitive(Registry.ENTITY_TYPE.getKey(this.type).toString());
        }
    }
}


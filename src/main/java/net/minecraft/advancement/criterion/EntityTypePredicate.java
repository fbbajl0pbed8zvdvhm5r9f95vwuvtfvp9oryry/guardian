package net.minecraft.advancement.criterion;

import com.google.common.base.Joiner;
import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import com.google.gson.JsonPrimitive;
import com.google.gson.JsonSyntaxException;
import javax.annotation.Nullable;
import net.minecraft.entity.EntityType;
import net.minecraft.resource.Identifier;
import net.minecraft.tag.Tag;
import net.minecraft.unmapped.C_9856223;
import net.minecraft.util.JsonUtils;
import net.minecraft.util.registry.Registry;

public abstract class EntityTypePredicate {
    public static final EntityTypePredicate ANY = new EntityTypePredicate() {
        @Override
        public boolean matches(EntityType<?> entityType) {
            return true;
        }

        @Override
        public JsonElement toJson() {
            return JsonNull.INSTANCE;
        }
    };
    private static final Joiner COMMA_JOINER = Joiner.on(", ");

    public abstract boolean matches(EntityType<?> entityType);

    public abstract JsonElement toJson();

    public static EntityTypePredicate fromJson(@Nullable JsonElement jsonElement) {
        if (jsonElement != null && !jsonElement.isJsonNull()) {
            String string = JsonUtils.asString(jsonElement, "type");
            if (string.startsWith("#")) {
                Identifier identifier = new Identifier(string.substring(1));
                Tag<EntityType<?>> tag = C_9856223.m_4289498().getOrEmpty(identifier);
                return new EntityTypePredicate.C_5847631(tag);
            } else {
                Identifier identifier2 = new Identifier(string);
                EntityType<?> entityType = Registry.ENTITY_TYPE.getOrDefault(identifier2);
                if (entityType == null) {
                    throw new JsonSyntaxException(
                        "Unknown entity type '" + identifier2 + "', valid types are: " + COMMA_JOINER.join(Registry.ENTITY_TYPE.keySet())
                    );
                } else {
                    return new EntityTypePredicate.C_6130421(entityType);
                }
            }
        } else {
            return ANY;
        }
    }

    public static EntityTypePredicate m_5576626(EntityType<?> entityType) {
        return new EntityTypePredicate.C_6130421(entityType);
    }

    public static EntityTypePredicate m_0444659(Tag<EntityType<?>> tag) {
        return new EntityTypePredicate.C_5847631(tag);
    }

    static class C_5847631 extends EntityTypePredicate {
        private final Tag<EntityType<?>> f_1025983;

        public C_5847631(Tag<EntityType<?>> tag) {
            this.f_1025983 = tag;
        }

        @Override
        public boolean matches(EntityType<?> entityType) {
            return this.f_1025983.contains(entityType);
        }

        @Override
        public JsonElement toJson() {
            return new JsonPrimitive("#" + this.f_1025983.getId().toString());
        }
    }

    static class C_6130421 extends EntityTypePredicate {
        private final EntityType<?> f_6395218;

        public C_6130421(EntityType<?> entityType) {
            this.f_6395218 = entityType;
        }

        @Override
        public boolean matches(EntityType<?> entityType) {
            return this.f_6395218 == entityType;
        }

        @Override
        public JsonElement toJson() {
            return new JsonPrimitive(Registry.ENTITY_TYPE.getKey(this.f_6395218).toString());
        }
    }
}


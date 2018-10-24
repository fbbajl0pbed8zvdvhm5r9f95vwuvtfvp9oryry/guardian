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
import net.minecraft.unmapped.C_41742216;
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
                Tag<EntityType<?>> tag = C_41742216.m_19386046().getOrEmpty(identifier);
                return new EntityTypePredicate.C_95171994(tag);
            } else {
                Identifier identifier2 = new Identifier(string);
                EntityType<?> entityType = Registry.ENTITY_TYPE.getOrDefault(identifier2);
                if (entityType == null) {
                    throw new JsonSyntaxException(
                        "Unknown entity type '" + identifier2 + "', valid types are: " + COMMA_JOINER.join(Registry.ENTITY_TYPE.keySet())
                    );
                } else {
                    return new EntityTypePredicate.C_78508330(entityType);
                }
            }
        } else {
            return ANY;
        }
    }

    public static EntityTypePredicate m_98566789(EntityType<?> entityType) {
        return new EntityTypePredicate.C_78508330(entityType);
    }

    public static EntityTypePredicate m_16893240(Tag<EntityType<?>> tag) {
        return new EntityTypePredicate.C_95171994(tag);
    }

    static class C_78508330 extends EntityTypePredicate {
        private final EntityType<?> f_53368873;

        public C_78508330(EntityType<?> entityType) {
            this.f_53368873 = entityType;
        }

        @Override
        public boolean matches(EntityType<?> entityType) {
            return this.f_53368873 == entityType;
        }

        @Override
        public JsonElement toJson() {
            return new JsonPrimitive(Registry.ENTITY_TYPE.getKey(this.f_53368873).toString());
        }
    }

    static class C_95171994 extends EntityTypePredicate {
        private final Tag<EntityType<?>> f_51662206;

        public C_95171994(Tag<EntityType<?>> tag) {
            this.f_51662206 = tag;
        }

        @Override
        public boolean matches(EntityType<?> entityType) {
            return this.f_51662206.contains(entityType);
        }

        @Override
        public JsonElement toJson() {
            return new JsonPrimitive("#" + this.f_51662206.getId().toString());
        }
    }
}


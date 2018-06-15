package net.minecraft.advancement.criterion;

import com.google.common.base.Joiner;
import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import com.google.gson.JsonPrimitive;
import com.google.gson.JsonSyntaxException;
import javax.annotation.Nullable;
import net.minecraft.entity.EntityType;
import net.minecraft.resource.Identifier;
import net.minecraft.util.JsonUtils;

public class EntityTypePredicate {
    public static final EntityTypePredicate ANY = new EntityTypePredicate();
    private static final Joiner COMMA_JOINER = Joiner.on(", ");
    @Nullable
    private final EntityType<?> type;

    public EntityTypePredicate(EntityType<?> entityType) {
        this.type = entityType;
    }

    private EntityTypePredicate() {
        this.type = null;
    }

    public boolean matches(EntityType<?> entityType) {
        return this.type == null || this.type == entityType;
    }

    public static EntityTypePredicate fromJson(@Nullable JsonElement jsonElement) {
        if (jsonElement != null && !jsonElement.isJsonNull()) {
            String string = JsonUtils.asString(jsonElement, "type");
            Identifier identifier = new Identifier(string);
            EntityType<?> entityType = EntityType.REGISTRY.get(identifier);
            if (entityType == null) {
                throw new JsonSyntaxException("Unknown entity type '" + identifier + "', valid types are: " + COMMA_JOINER.join(EntityType.REGISTRY.entrySet()));
            } else {
                return new EntityTypePredicate(entityType);
            }
        } else {
            return ANY;
        }
    }

    public JsonElement toJson() {
        return this.type == null ? JsonNull.INSTANCE : new JsonPrimitive(EntityType.REGISTRY.getKey(this.type).toString());
    }
}


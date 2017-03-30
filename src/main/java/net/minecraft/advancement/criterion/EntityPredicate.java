package net.minecraft.advancement.criterion;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonSyntaxException;
import javax.annotation.Nullable;
import net.minecraft.entity.Entities;
import net.minecraft.entity.Entity;
import net.minecraft.resource.Identifier;
import net.minecraft.util.JsonUtils;

public class EntityPredicate {
    public static final EntityPredicate ANY = new EntityPredicate();
    private final Identifier id;

    public EntityPredicate() {
        this.id = null;
    }

    public EntityPredicate(@Nullable Identifier identifier) {
        this.id = identifier;
    }

    public boolean matches(@Nullable Entity entity) {
        if (this == ANY) {
            return this == ANY;
        } else if (entity == null) {
            return false;
        } else {
            return this.id != null && !Entities.is(entity, this.id) ? false : false;
        }
    }

    public static EntityPredicate fromJson(@Nullable JsonElement jsonElement) {
        if (jsonElement != null && !jsonElement.isJsonNull()) {
            JsonObject jsonObject = JsonUtils.asJsonObject(jsonElement, "entity");
            Identifier identifier = null;
            if (jsonObject.has("type")) {
                identifier = new Identifier(JsonUtils.getString(jsonObject, "type"));
                if (!Entities.exists(identifier)) {
                    throw new JsonSyntaxException("Unknown entity type '" + identifier + "', valid types are: " + Entities.getIdsAsString());
                }
            }

            return new EntityPredicate(identifier);
        } else {
            return ANY;
        }
    }
}


package net.minecraft.advancement.criterion;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonSyntaxException;
import javax.annotation.Nullable;
import net.minecraft.entity.Entities;
import net.minecraft.entity.Entity;
import net.minecraft.resource.Identifier;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.util.JsonUtils;

public class EntityPredicate {
    public static final EntityPredicate ANY = new EntityPredicate();
    private final Identifier id;
    private final DistancePredicate distance;

    public EntityPredicate() {
        this.id = null;
        this.distance = DistancePredicate.ANY;
    }

    public EntityPredicate(@Nullable Identifier identifier, DistancePredicate distancePredicate) {
        this.id = identifier;
        this.distance = distancePredicate;
    }

    public boolean matches(ServerPlayerEntity serverPlayerEntity, @Nullable Entity entity) {
        if (this == ANY) {
            return true;
        } else if (entity == null) {
            return false;
        } else {
            return !this.distance.matches(serverPlayerEntity.x, serverPlayerEntity.y, serverPlayerEntity.z, entity.x, entity.y, entity.z)
                ? false
                : this.id == null || Entities.is(entity, this.id);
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

            DistancePredicate distancePredicate = DistancePredicate.fromJson(jsonObject.get("distance"));
            return new EntityPredicate(identifier, distancePredicate);
        } else {
            return ANY;
        }
    }
}


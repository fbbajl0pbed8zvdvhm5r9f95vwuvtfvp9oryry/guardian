package net.minecraft.advancement.criterion;

import com.google.common.base.Joiner;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonSyntaxException;
import java.util.Objects;
import javax.annotation.Nullable;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.resource.Identifier;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.util.JsonUtils;

public class EntityPredicate {
    public static final EntityPredicate ANY = new EntityPredicate(null, DistancePredicate.ANY, LocationPredicate.ANY, EffectsPredicate.ANY, NbtPredicate.ANY);
    private static final Joiner f_19310064 = Joiner.on(", ");
    private final EntityType<?> id;
    private final DistancePredicate distance;
    private final LocationPredicate location;
    private final EffectsPredicate effects;
    private final NbtPredicate nbt;

    public EntityPredicate(
        @Nullable Identifier identifier,
        DistancePredicate distancePredicate,
        LocationPredicate locationPredicate,
        EffectsPredicate effectsPredicate,
        NbtPredicate nbtPredicate
    ) {
        this.id = EntityType.REGISTRY.get(identifier);
        this.distance = distancePredicate;
        this.location = locationPredicate;
        this.effects = effectsPredicate;
        this.nbt = nbtPredicate;
    }

    public boolean matches(ServerPlayerEntity serverPlayerEntity, @Nullable Entity entity) {
        if (this == ANY) {
            return true;
        } else if (entity == null) {
            return false;
        } else if (!Objects.equals(entity.getType(), this.id)) {
            return false;
        } else if (!this.distance.matches(serverPlayerEntity.x, serverPlayerEntity.y, serverPlayerEntity.z, entity.x, entity.y, entity.z)) {
            return false;
        } else if (!this.location.matches(serverPlayerEntity.getServerWorld(), entity.x, entity.y, entity.z)) {
            return false;
        } else {
            return !this.effects.matches(entity) ? false : this.nbt.matches(entity);
        }
    }

    public static EntityPredicate fromJson(@Nullable JsonElement jsonElement) {
        if (jsonElement != null && !jsonElement.isJsonNull()) {
            JsonObject jsonObject = JsonUtils.asJsonObject(jsonElement, "entity");
            Identifier identifier = null;
            if (jsonObject.has("type")) {
                identifier = new Identifier(JsonUtils.getString(jsonObject, "type"));
                if (!EntityType.REGISTRY.containsKey(identifier)) {
                    throw new JsonSyntaxException(
                        "Unknown entity type '" + identifier + "', valid types are: " + f_19310064.join(EntityType.REGISTRY.m_64981899())
                    );
                }
            }

            DistancePredicate distancePredicate = DistancePredicate.fromJson(jsonObject.get("distance"));
            LocationPredicate locationPredicate = LocationPredicate.fromJson(jsonObject.get("location"));
            EffectsPredicate effectsPredicate = EffectsPredicate.fromJson(jsonObject.get("effects"));
            NbtPredicate nbtPredicate = NbtPredicate.fromJson(jsonObject.get("nbt"));
            return new EntityPredicate(identifier, distancePredicate, locationPredicate, effectsPredicate, nbtPredicate);
        } else {
            return ANY;
        }
    }
}


package net.minecraft.advancements.critereon;

import com.google.common.collect.BiMap;
import com.google.common.collect.ImmutableBiMap;
import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import com.google.gson.JsonObject;
import com.google.gson.JsonSyntaxException;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.Cat;
import net.minecraft.world.entity.animal.CatVariant;
import net.minecraft.world.entity.animal.FrogVariant;
import net.minecraft.world.entity.animal.frog.Frog;
import net.minecraft.world.phys.Vec3;

public interface EntitySubPredicate {
    EntitySubPredicate ANY = new EntitySubPredicate() {
        public boolean matches(Entity entity, ServerLevel serverLevel, @Nullable Vec3 vec3) {
            return true;
        }

        public JsonObject serializeCustomData() {
            return new JsonObject();
        }

        public Type type() {
            return EntitySubPredicate.Types.ANY;
        }
    };

    static EntitySubPredicate fromJson(@Nullable JsonElement jsonElement) {
        if (jsonElement != null && !jsonElement.isJsonNull()) {
            JsonObject jsonObject = GsonHelper.convertToJsonObject(jsonElement, "type_specific");
            String string = GsonHelper.getAsString(jsonObject, "type", (String)null);
            if (string == null) {
                return ANY;
            } else {
                Type type = (Type)EntitySubPredicate.Types.TYPES.get(string);
                if (type == null) {
                    throw new JsonSyntaxException("Unknown sub-predicate type: " + string);
                } else {
                    return type.deserialize(jsonObject);
                }
            }
        } else {
            return ANY;
        }
    }

    boolean matches(Entity var1, ServerLevel var2, @Nullable Vec3 var3);

    JsonObject serializeCustomData();

    default JsonElement serialize() {
        if (this.type() == EntitySubPredicate.Types.ANY) {
            return JsonNull.INSTANCE;
        } else {
            JsonObject jsonObject = this.serializeCustomData();
            String string = (String)EntitySubPredicate.Types.TYPES.inverse().get(this.type());
            jsonObject.addProperty("type", string);
            return jsonObject;
        }
    }

    Type type();

    static EntitySubPredicate variant(CatVariant catVariant) {
        return EntitySubPredicate.Types.CAT.createPredicate(catVariant);
    }

    static EntitySubPredicate variant(FrogVariant frogVariant) {
        return EntitySubPredicate.Types.FROG.createPredicate(frogVariant);
    }

    public static final class Types {
        public static final Type ANY = (jsonObject) -> {
            return EntitySubPredicate.ANY;
        };
        public static final Type LIGHTNING = LighthingBoltPredicate::fromJson;
        public static final Type FISHING_HOOK = FishingHookPredicate::fromJson;
        public static final Type PLAYER = PlayerPredicate::fromJson;
        public static final Type SLIME = SlimePredicate::fromJson;
        public static final EntityVariantPredicate<CatVariant> CAT;
        public static final EntityVariantPredicate<FrogVariant> FROG;
        public static final BiMap<String, Type> TYPES;

        static {
            CAT = EntityVariantPredicate.create(BuiltInRegistries.CAT_VARIANT, (entity) -> {
                Optional var10000;
                if (entity instanceof Cat cat) {
                    var10000 = Optional.of(cat.getCatVariant());
                } else {
                    var10000 = Optional.empty();
                }

                return var10000;
            });
            FROG = EntityVariantPredicate.create(BuiltInRegistries.FROG_VARIANT, (entity) -> {
                Optional var10000;
                if (entity instanceof Frog frog) {
                    var10000 = Optional.of(frog.getVariant());
                } else {
                    var10000 = Optional.empty();
                }

                return var10000;
            });
            TYPES = ImmutableBiMap.of("any", ANY, "lightning", LIGHTNING, "fishing_hook", FISHING_HOOK, "player", PLAYER, "slime", SLIME, "cat", CAT.type(), "frog", FROG.type());
        }
    }

    public interface Type {
        EntitySubPredicate deserialize(JsonObject var1);
    }
}


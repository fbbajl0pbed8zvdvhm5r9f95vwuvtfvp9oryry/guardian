package net.minecraft.advancements.critereon;

import com.google.common.collect.Maps;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonPrimitive;
import it.unimi.dsi.fastutil.objects.Object2BooleanMap;
import it.unimi.dsi.fastutil.objects.Object2BooleanOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import java.util.Iterator;
import java.util.Map;
import java.util.Objects;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementProgress;
import net.minecraft.advancements.CriterionProgress;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.PlayerAdvancements;
import net.minecraft.server.ServerAdvancementManager;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.RecipeBook;
import net.minecraft.stats.Stat;
import net.minecraft.stats.StatType;
import net.minecraft.stats.StatsCounter;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class PlayerPredicate implements EntitySubPredicate {
    public static final int LOOKING_AT_RANGE = 100;
    private final MinMaxBounds.Ints level;
    @Nullable
    private final GameType gameType;
    private final Map<Stat<?>, MinMaxBounds.Ints> stats;
    private final Object2BooleanMap<ResourceLocation> recipes;
    private final Map<ResourceLocation, AdvancementPredicate> advancements;
    private final EntityPredicate lookingAt;

    private static AdvancementPredicate advancementPredicateFromJson(JsonElement jsonElement) {
        if (jsonElement.isJsonPrimitive()) {
            boolean bl = jsonElement.getAsBoolean();
            return new AdvancementDonePredicate(bl);
        } else {
            Object2BooleanMap<String> object2BooleanMap = new Object2BooleanOpenHashMap();
            JsonObject jsonObject = GsonHelper.convertToJsonObject(jsonElement, "criterion data");
            jsonObject.entrySet().forEach((entry) -> {
                boolean bl = GsonHelper.convertToBoolean((JsonElement)entry.getValue(), "criterion test");
                object2BooleanMap.put((String)entry.getKey(), bl);
            });
            return new AdvancementCriterionsPredicate(object2BooleanMap);
        }
    }

    PlayerPredicate(MinMaxBounds.Ints ints, @Nullable GameType gameType, Map<Stat<?>, MinMaxBounds.Ints> map, Object2BooleanMap<ResourceLocation> object2BooleanMap, Map<ResourceLocation, AdvancementPredicate> map2, EntityPredicate entityPredicate) {
        this.level = ints;
        this.gameType = gameType;
        this.stats = map;
        this.recipes = object2BooleanMap;
        this.advancements = map2;
        this.lookingAt = entityPredicate;
    }

    public boolean matches(Entity entity, ServerLevel serverLevel, @Nullable Vec3 vec3) {
        if (!(entity instanceof ServerPlayer serverPlayer)) {
            return false;
        } else if (!this.level.matches(serverPlayer.experienceLevel)) {
            return false;
        } else if (this.gameType != null && this.gameType != serverPlayer.gameMode.getGameModeForPlayer()) {
            return false;
        } else {
            StatsCounter statsCounter = serverPlayer.getStats();
            Iterator var6 = this.stats.entrySet().iterator();

            while(var6.hasNext()) {
                Map.Entry<Stat<?>, MinMaxBounds.Ints> entry = (Map.Entry)var6.next();
                int i = statsCounter.getValue((Stat)entry.getKey());
                if (!((MinMaxBounds.Ints)entry.getValue()).matches(i)) {
                    return false;
                }
            }

            RecipeBook recipeBook = serverPlayer.getRecipeBook();
            ObjectIterator var13 = this.recipes.object2BooleanEntrySet().iterator();

            while(var13.hasNext()) {
                Object2BooleanMap.Entry<ResourceLocation> entry2 = (Object2BooleanMap.Entry)var13.next();
                if (recipeBook.contains((ResourceLocation)entry2.getKey()) != entry2.getBooleanValue()) {
                    return false;
                }
            }

            if (!this.advancements.isEmpty()) {
                label88: {
                    PlayerAdvancements playerAdvancements = serverPlayer.getAdvancements();
                    ServerAdvancementManager serverAdvancementManager = serverPlayer.getServer().getAdvancements();
                    Iterator var9 = this.advancements.entrySet().iterator();

                    Map.Entry entry3;
                    Advancement advancement;
                    do {
                        if (!var9.hasNext()) {
                            break label88;
                        }

                        entry3 = (Map.Entry)var9.next();
                        advancement = serverAdvancementManager.getAdvancement((ResourceLocation)entry3.getKey());
                    } while(advancement != null && ((AdvancementPredicate)entry3.getValue()).test(playerAdvancements.getOrStartProgress(advancement)));

                    return false;
                }
            }

            if (this.lookingAt != EntityPredicate.ANY) {
                Vec3 vec32 = serverPlayer.getEyePosition();
                Vec3 vec33 = serverPlayer.getViewVector(1.0F);
                Vec3 vec34 = vec32.add(vec33.x * 100.0, vec33.y * 100.0, vec33.z * 100.0);
                EntityHitResult entityHitResult = ProjectileUtil.getEntityHitResult(serverPlayer.level(), serverPlayer, vec32, vec34, (new AABB(vec32, vec34)).inflate(1.0), (entityx) -> {
                    return !entityx.isSpectator();
                }, 0.0F);
                if (entityHitResult != null && entityHitResult.getType() == HitResult.Type.ENTITY) {
                    Entity entity2 = entityHitResult.getEntity();
                    if (this.lookingAt.matches(serverPlayer, entity2) && serverPlayer.hasLineOfSight(entity2)) {
                        return true;
                    } else {
                        return false;
                    }
                } else {
                    return false;
                }
            } else {
                return true;
            }
        }
    }

    public static PlayerPredicate fromJson(JsonObject jsonObject) {
        MinMaxBounds.Ints ints = MinMaxBounds.Ints.fromJson(jsonObject.get("level"));
        String string = GsonHelper.getAsString(jsonObject, "gamemode", "");
        GameType gameType = GameType.byName(string, (GameType)null);
        Map<Stat<?>, MinMaxBounds.Ints> map = Maps.newHashMap();
        JsonArray jsonArray = GsonHelper.getAsJsonArray(jsonObject, "stats", (JsonArray)null);
        if (jsonArray != null) {
            Iterator var6 = jsonArray.iterator();

            while(var6.hasNext()) {
                JsonElement jsonElement = (JsonElement)var6.next();
                JsonObject jsonObject2 = GsonHelper.convertToJsonObject(jsonElement, "stats entry");
                ResourceLocation resourceLocation = new ResourceLocation(GsonHelper.getAsString(jsonObject2, "type"));
                StatType<?> statType = (StatType)BuiltInRegistries.STAT_TYPE.get(resourceLocation);
                if (statType == null) {
                    throw new JsonParseException("Invalid stat type: " + resourceLocation);
                }

                ResourceLocation resourceLocation2 = new ResourceLocation(GsonHelper.getAsString(jsonObject2, "stat"));
                Stat<?> stat = getStat(statType, resourceLocation2);
                MinMaxBounds.Ints ints2 = MinMaxBounds.Ints.fromJson(jsonObject2.get("value"));
                map.put(stat, ints2);
            }
        }

        Object2BooleanMap<ResourceLocation> object2BooleanMap = new Object2BooleanOpenHashMap();
        JsonObject jsonObject3 = GsonHelper.getAsJsonObject(jsonObject, "recipes", new JsonObject());
        Iterator var16 = jsonObject3.entrySet().iterator();

        while(var16.hasNext()) {
            Map.Entry<String, JsonElement> entry = (Map.Entry)var16.next();
            ResourceLocation resourceLocation3 = new ResourceLocation((String)entry.getKey());
            boolean bl = GsonHelper.convertToBoolean((JsonElement)entry.getValue(), "recipe present");
            object2BooleanMap.put(resourceLocation3, bl);
        }

        Map<ResourceLocation, AdvancementPredicate> map2 = Maps.newHashMap();
        JsonObject jsonObject4 = GsonHelper.getAsJsonObject(jsonObject, "advancements", new JsonObject());
        Iterator var21 = jsonObject4.entrySet().iterator();

        while(var21.hasNext()) {
            Map.Entry<String, JsonElement> entry2 = (Map.Entry)var21.next();
            ResourceLocation resourceLocation4 = new ResourceLocation((String)entry2.getKey());
            AdvancementPredicate advancementPredicate = advancementPredicateFromJson((JsonElement)entry2.getValue());
            map2.put(resourceLocation4, advancementPredicate);
        }

        EntityPredicate entityPredicate = EntityPredicate.fromJson(jsonObject.get("looking_at"));
        return new PlayerPredicate(ints, gameType, map, object2BooleanMap, map2, entityPredicate);
    }

    private static <T> Stat<T> getStat(StatType<T> statType, ResourceLocation resourceLocation) {
        Registry<T> registry = statType.getRegistry();
        T object = registry.get(resourceLocation);
        if (object == null) {
            throw new JsonParseException("Unknown object " + resourceLocation + " for stat type " + BuiltInRegistries.STAT_TYPE.getKey(statType));
        } else {
            return statType.get(object);
        }
    }

    private static <T> ResourceLocation getStatValueId(Stat<T> stat) {
        return stat.getType().getRegistry().getKey(stat.getValue());
    }

    public JsonObject serializeCustomData() {
        JsonObject jsonObject = new JsonObject();
        jsonObject.add("level", this.level.serializeToJson());
        if (this.gameType != null) {
            jsonObject.addProperty("gamemode", this.gameType.getName());
        }

        if (!this.stats.isEmpty()) {
            JsonArray jsonArray = new JsonArray();
            this.stats.forEach((stat, ints) -> {
                JsonObject jsonObject = new JsonObject();
                jsonObject.addProperty("type", BuiltInRegistries.STAT_TYPE.getKey(stat.getType()).toString());
                jsonObject.addProperty("stat", getStatValueId(stat).toString());
                jsonObject.add("value", ints.serializeToJson());
                jsonArray.add((JsonElement)jsonObject);
            });
            jsonObject.add("stats", jsonArray);
        }

        JsonObject jsonObject3;
        if (!this.recipes.isEmpty()) {
            jsonObject3 = new JsonObject();
            this.recipes.forEach((resourceLocation, boolean_) -> {
                jsonObject3.addProperty(resourceLocation.toString(), boolean_);
            });
            jsonObject.add("recipes", jsonObject3);
        }

        if (!this.advancements.isEmpty()) {
            jsonObject3 = new JsonObject();
            this.advancements.forEach((resourceLocation, advancementPredicate) -> {
                jsonObject3.add(resourceLocation.toString(), advancementPredicate.toJson());
            });
            jsonObject.add("advancements", jsonObject3);
        }

        jsonObject.add("looking_at", this.lookingAt.serializeToJson());
        return jsonObject;
    }

    public EntitySubPredicate.Type type() {
        return EntitySubPredicate.Types.PLAYER;
    }

    private static class AdvancementDonePredicate implements AdvancementPredicate {
        private final boolean state;

        public AdvancementDonePredicate(boolean bl) {
            this.state = bl;
        }

        public JsonElement toJson() {
            return new JsonPrimitive(this.state);
        }

        public boolean test(AdvancementProgress advancementProgress) {
            return advancementProgress.isDone() == this.state;
        }
    }

    private static class AdvancementCriterionsPredicate implements AdvancementPredicate {
        private final Object2BooleanMap<String> criterions;

        public AdvancementCriterionsPredicate(Object2BooleanMap<String> object2BooleanMap) {
            this.criterions = object2BooleanMap;
        }

        public JsonElement toJson() {
            JsonObject jsonObject = new JsonObject();
            Object2BooleanMap var10000 = this.criterions;
            Objects.requireNonNull(jsonObject);
            var10000.forEach(jsonObject::addProperty);
            return jsonObject;
        }

        public boolean test(AdvancementProgress advancementProgress) {
            ObjectIterator var2 = this.criterions.object2BooleanEntrySet().iterator();

            Object2BooleanMap.Entry entry;
            CriterionProgress criterionProgress;
            do {
                if (!var2.hasNext()) {
                    return true;
                }

                entry = (Object2BooleanMap.Entry)var2.next();
                criterionProgress = advancementProgress.getCriterion((String)entry.getKey());
            } while(criterionProgress != null && criterionProgress.isDone() == entry.getBooleanValue());

            return false;
        }
    }

    private interface AdvancementPredicate extends Predicate<AdvancementProgress> {
        JsonElement toJson();
    }

    public static class Builder {
        private MinMaxBounds.Ints level;
        @Nullable
        private GameType gameType;
        private final Map<Stat<?>, MinMaxBounds.Ints> stats;
        private final Object2BooleanMap<ResourceLocation> recipes;
        private final Map<ResourceLocation, AdvancementPredicate> advancements;
        private EntityPredicate lookingAt;

        public Builder() {
            this.level = MinMaxBounds.Ints.ANY;
            this.stats = Maps.newHashMap();
            this.recipes = new Object2BooleanOpenHashMap();
            this.advancements = Maps.newHashMap();
            this.lookingAt = EntityPredicate.ANY;
        }

        public static Builder player() {
            return new Builder();
        }

        public Builder setLevel(MinMaxBounds.Ints ints) {
            this.level = ints;
            return this;
        }

        public Builder addStat(Stat<?> stat, MinMaxBounds.Ints ints) {
            this.stats.put(stat, ints);
            return this;
        }

        public Builder addRecipe(ResourceLocation resourceLocation, boolean bl) {
            this.recipes.put(resourceLocation, bl);
            return this;
        }

        public Builder setGameType(GameType gameType) {
            this.gameType = gameType;
            return this;
        }

        public Builder setLookingAt(EntityPredicate entityPredicate) {
            this.lookingAt = entityPredicate;
            return this;
        }

        public Builder checkAdvancementDone(ResourceLocation resourceLocation, boolean bl) {
            this.advancements.put(resourceLocation, new AdvancementDonePredicate(bl));
            return this;
        }

        public Builder checkAdvancementCriterions(ResourceLocation resourceLocation, Map<String, Boolean> map) {
            this.advancements.put(resourceLocation, new AdvancementCriterionsPredicate(new Object2BooleanOpenHashMap(map)));
            return this;
        }

        public PlayerPredicate build() {
            return new PlayerPredicate(this.level, this.gameType, this.stats, this.recipes, this.advancements, this.lookingAt);
        }
    }
}


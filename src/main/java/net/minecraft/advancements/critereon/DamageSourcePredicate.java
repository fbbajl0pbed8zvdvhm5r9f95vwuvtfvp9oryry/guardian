package net.minecraft.advancements.critereon;

import com.google.common.collect.ImmutableList;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.phys.Vec3;

public class DamageSourcePredicate {
    public static final DamageSourcePredicate ANY = DamageSourcePredicate.Builder.damageType().build();
    private final List<TagPredicate<DamageType>> tags;
    private final EntityPredicate directEntity;
    private final EntityPredicate sourceEntity;

    public DamageSourcePredicate(List<TagPredicate<DamageType>> tags, EntityPredicate directEntity, EntityPredicate sourceEntity) {
        this.tags = tags;
        this.directEntity = directEntity;
        this.sourceEntity = sourceEntity;
    }

    public boolean matches(ServerPlayer player, DamageSource source) {
        return this.matches(player.serverLevel(), player.position(), source);
    }

    public boolean matches(ServerLevel level, Vec3 position, DamageSource source) {
        if (this == ANY) {
            return true;
        }

        for (TagPredicate<DamageType> tagPredicate : this.tags) {
            if (!tagPredicate.matches(source.typeHolder())) {
                return false;
            }
        }

        return !this.directEntity.matches(level, position, source.getDirectEntity()) ? false : this.sourceEntity.matches(level, position, source.getEntity());
    }

    public static DamageSourcePredicate fromJson(@Nullable JsonElement json) {
        if (json != null && !json.isJsonNull()) {
            JsonObject jsonObject = GsonHelper.convertToJsonObject(json, "damage type");
            JsonArray jsonArray = GsonHelper.getAsJsonArray(jsonObject, "tags", null);
            List<TagPredicate<DamageType>> list;
            if (jsonArray != null) {
                list = new ArrayList<>(jsonArray.size());

                for (JsonElement jsonElement : jsonArray) {
                    list.add(TagPredicate.fromJson(jsonElement, Registries.DAMAGE_TYPE));
                }
            } else {
                list = List.of();
            }

            EntityPredicate entityPredicate = EntityPredicate.fromJson(jsonObject.get("direct_entity"));
            EntityPredicate entityPredicate2 = EntityPredicate.fromJson(jsonObject.get("source_entity"));
            return new DamageSourcePredicate(list, entityPredicate, entityPredicate2);
        } else {
            return ANY;
        }
    }

    public JsonElement serializeToJson() {
        if (this == ANY) {
            return JsonNull.INSTANCE;
        }

        JsonObject jsonObject = new JsonObject();
        if (!this.tags.isEmpty()) {
            JsonArray jsonArray = new JsonArray(this.tags.size());

            for (int i = 0; i < this.tags.size(); i++) {
                jsonArray.add(this.tags.get(i).serializeToJson());
            }

            jsonObject.add("tags", jsonArray);
        }

        jsonObject.add("direct_entity", this.directEntity.serializeToJson());
        jsonObject.add("source_entity", this.sourceEntity.serializeToJson());
        return jsonObject;
    }

    public static class Builder {
        private final ImmutableList.Builder<TagPredicate<DamageType>> tags = ImmutableList.builder();
        private EntityPredicate directEntity = EntityPredicate.ANY;
        private EntityPredicate sourceEntity = EntityPredicate.ANY;

        public static DamageSourcePredicate.Builder damageType() {
            return new DamageSourcePredicate.Builder();
        }

        public DamageSourcePredicate.Builder tag(TagPredicate<DamageType> tag) {
            this.tags.add(tag);
            return this;
        }

        public DamageSourcePredicate.Builder direct(EntityPredicate directEntity) {
            this.directEntity = directEntity;
            return this;
        }

        public DamageSourcePredicate.Builder direct(EntityPredicate.Builder directEntity) {
            this.directEntity = directEntity.build();
            return this;
        }

        public DamageSourcePredicate.Builder source(EntityPredicate sourceEntity) {
            this.sourceEntity = sourceEntity;
            return this;
        }

        public DamageSourcePredicate.Builder source(EntityPredicate.Builder sourceEntity) {
            this.sourceEntity = sourceEntity.build();
            return this;
        }

        public DamageSourcePredicate build() {
            return new DamageSourcePredicate(this.tags.build(), this.directEntity, this.sourceEntity);
        }
    }
}


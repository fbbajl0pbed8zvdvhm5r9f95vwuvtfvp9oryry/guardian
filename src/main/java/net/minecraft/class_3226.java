package net.minecraft;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.advancement.AdvancementFile;
import net.minecraft.advancement.criterion.AbstractCriterionInstance;
import net.minecraft.advancement.criterion.Criterion;
import net.minecraft.entity.Entity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.json.EntityJson;

public class class_3226 implements Criterion<class_3226.class_3228> {
    private static final Identifier field_15802 = new Identifier("player_hurt_entity");
    private final Map<AdvancementFile, class_3226.class_3227> field_15803 = Maps.newHashMap();

    @Override
    public Identifier getIdentifier() {
        return field_15802;
    }

    @Override
    public void method_14973(AdvancementFile file, Criterion.class_3353<class_3226.class_3228> lvt2) {
        class_3226.class_3227 lvt3 = this.field_15803.get(file);
        if (lvt3 == null) {
            lvt3 = new class_3226.class_3227(file);
            this.field_15803.put(file, lvt3);
        }

        lvt3.method_14384(lvt2);
    }

    @Override
    public void method_14974(AdvancementFile file, Criterion.class_3353<class_3226.class_3228> lvt2) {
        class_3226.class_3227 lvt3 = this.field_15803.get(file);
        if (lvt3 != null) {
            lvt3.method_14385(lvt2);
            if (lvt3.method_14382()) {
                this.field_15803.remove(file);
            }
        }
    }

    @Override
    public void removeAdvancementFile(AdvancementFile file) {
        this.field_15803.remove(file);
    }

    public class_3226.class_3228 fromJson(JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext) {
        class_3160 lvt3 = class_3160.method_14116(jsonObject.get("damage"));
        EntityJson entityJson = EntityJson.fromJson(jsonObject.get("entity"));
        return new class_3226.class_3228(lvt3, entityJson);
    }

    public void method_14379(ServerPlayerEntity serverPlayerEntity, Entity entity, DamageSource damageSource, float f, float g, boolean bl) {
        class_3226.class_3227 lvt7 = this.field_15803.get(serverPlayerEntity.getAdvancementFile());
        if (lvt7 != null) {
            lvt7.method_14383(serverPlayerEntity, entity, damageSource, f, g, bl);
        }
    }

    static class class_3227 {
        private final AdvancementFile field_15804;
        private final Set<Criterion.class_3353<class_3226.class_3228>> field_15805 = Sets.newHashSet();

        public class_3227(AdvancementFile advancementFile) {
            this.field_15804 = advancementFile;
        }

        public boolean method_14382() {
            return this.field_15805.isEmpty();
        }

        public void method_14384(Criterion.class_3353<class_3226.class_3228> lvt1) {
            this.field_15805.add(lvt1);
        }

        public void method_14385(Criterion.class_3353<class_3226.class_3228> lvt1) {
            this.field_15805.remove(lvt1);
        }

        public void method_14383(ServerPlayerEntity serverPlayerEntity, Entity entity, DamageSource damageSource, float f, float g, boolean bl) {
            List<Criterion.class_3353<class_3226.class_3228>> list = null;

            for (Criterion.class_3353<class_3226.class_3228> lvt9 : this.field_15805) {
                if (lvt9.method_14975().method_14386(serverPlayerEntity, entity, damageSource, f, g, bl)) {
                    if (list == null) {
                        list = Lists.newArrayList();
                    }

                    list.add(lvt9);
                }
            }

            if (list != null) {
                for (Criterion.class_3353<class_3226.class_3228> lvt9 : list) {
                    lvt9.method_14976(this.field_15804);
                }
            }
        }
    }

    public static class class_3228 extends AbstractCriterionInstance {
        private final class_3160 field_15806;
        private final EntityJson field_15807;

        public class_3228(class_3160 lvt1, EntityJson entityJson) {
            super(class_3226.field_15802);
            this.field_15806 = lvt1;
            this.field_15807 = entityJson;
        }

        public boolean method_14386(ServerPlayerEntity serverPlayerEntity, Entity entity, DamageSource damageSource, float f, float g, boolean bl) {
            return !this.field_15806.method_14117(serverPlayerEntity, damageSource, f, g, bl)
                ? false
                : this.field_15807.method_14237(serverPlayerEntity, entity);
        }
    }
}


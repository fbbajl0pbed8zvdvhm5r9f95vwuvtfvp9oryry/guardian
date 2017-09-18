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
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.json.EntityJson;

public class class_3235 implements Criterion<class_3235.class_3237> {
    private static final Identifier field_15818 = new Identifier("tame_animal");
    private final Map<AdvancementFile, class_3235.class_3236> field_15819 = Maps.newHashMap();

    @Override
    public Identifier getIdentifier() {
        return field_15818;
    }

    @Override
    public void method_14973(AdvancementFile file, Criterion.class_3353<class_3235.class_3237> lvt2) {
        class_3235.class_3236 lvt3 = this.field_15819.get(file);
        if (lvt3 == null) {
            lvt3 = new class_3235.class_3236(file);
            this.field_15819.put(file, lvt3);
        }

        lvt3.method_14410(lvt2);
    }

    @Override
    public void method_14974(AdvancementFile file, Criterion.class_3353<class_3235.class_3237> lvt2) {
        class_3235.class_3236 lvt3 = this.field_15819.get(file);
        if (lvt3 != null) {
            lvt3.method_14411(lvt2);
            if (lvt3.method_14408()) {
                this.field_15819.remove(file);
            }
        }
    }

    @Override
    public void removeAdvancementFile(AdvancementFile file) {
        this.field_15819.remove(file);
    }

    public class_3235.class_3237 fromJson(JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext) {
        EntityJson entityJson = EntityJson.fromJson(jsonObject.get("entity"));
        return new class_3235.class_3237(entityJson);
    }

    public void method_14405(ServerPlayerEntity serverPlayerEntity, AnimalEntity animalEntity) {
        class_3235.class_3236 lvt3 = this.field_15819.get(serverPlayerEntity.getAdvancementFile());
        if (lvt3 != null) {
            lvt3.method_14409(serverPlayerEntity, animalEntity);
        }
    }

    static class class_3236 {
        private final AdvancementFile field_15820;
        private final Set<Criterion.class_3353<class_3235.class_3237>> field_15821 = Sets.newHashSet();

        public class_3236(AdvancementFile advancementFile) {
            this.field_15820 = advancementFile;
        }

        public boolean method_14408() {
            return this.field_15821.isEmpty();
        }

        public void method_14410(Criterion.class_3353<class_3235.class_3237> lvt1) {
            this.field_15821.add(lvt1);
        }

        public void method_14411(Criterion.class_3353<class_3235.class_3237> lvt1) {
            this.field_15821.remove(lvt1);
        }

        public void method_14409(ServerPlayerEntity serverPlayerEntity, AnimalEntity animalEntity) {
            List<Criterion.class_3353<class_3235.class_3237>> list = null;

            for (Criterion.class_3353<class_3235.class_3237> lvt5 : this.field_15821) {
                if (lvt5.method_14975().method_14412(serverPlayerEntity, animalEntity)) {
                    if (list == null) {
                        list = Lists.newArrayList();
                    }

                    list.add(lvt5);
                }
            }

            if (list != null) {
                for (Criterion.class_3353<class_3235.class_3237> lvt5 : list) {
                    lvt5.method_14976(this.field_15820);
                }
            }
        }
    }

    public static class class_3237 extends AbstractCriterionInstance {
        private final EntityJson field_15822;

        public class_3237(EntityJson entityJson) {
            super(class_3235.field_15818);
            this.field_15822 = entityJson;
        }

        public boolean method_14412(ServerPlayerEntity serverPlayerEntity, AnimalEntity animalEntity) {
            return this.field_15822.method_14237(serverPlayerEntity, animalEntity);
        }
    }
}


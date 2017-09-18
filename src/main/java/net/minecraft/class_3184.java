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
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.util.Identifier;

public class class_3184 implements Criterion<class_3184.class_3186> {
    private static final Identifier field_15660 = new Identifier("entity_hurt_player");
    private final Map<AdvancementFile, class_3184.class_3185> field_15661 = Maps.newHashMap();

    @Override
    public Identifier getIdentifier() {
        return field_15660;
    }

    @Override
    public void method_14973(AdvancementFile file, Criterion.class_3353<class_3184.class_3186> lvt2) {
        class_3184.class_3185 lvt3 = this.field_15661.get(file);
        if (lvt3 == null) {
            lvt3 = new class_3184.class_3185(file);
            this.field_15661.put(file, lvt3);
        }

        lvt3.method_14229(lvt2);
    }

    @Override
    public void method_14974(AdvancementFile file, Criterion.class_3353<class_3184.class_3186> lvt2) {
        class_3184.class_3185 lvt3 = this.field_15661.get(file);
        if (lvt3 != null) {
            lvt3.method_14230(lvt2);
            if (lvt3.method_14227()) {
                this.field_15661.remove(file);
            }
        }
    }

    @Override
    public void removeAdvancementFile(AdvancementFile file) {
        this.field_15661.remove(file);
    }

    public class_3184.class_3186 fromJson(JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext) {
        class_3160 lvt3 = class_3160.method_14116(jsonObject.get("damage"));
        return new class_3184.class_3186(lvt3);
    }

    public void method_14224(ServerPlayerEntity serverPlayerEntity, DamageSource damageSource, float f, float g, boolean bl) {
        class_3184.class_3185 lvt6 = this.field_15661.get(serverPlayerEntity.getAdvancementFile());
        if (lvt6 != null) {
            lvt6.method_14228(serverPlayerEntity, damageSource, f, g, bl);
        }
    }

    static class class_3185 {
        private final AdvancementFile field_15662;
        private final Set<Criterion.class_3353<class_3184.class_3186>> field_15663 = Sets.newHashSet();

        public class_3185(AdvancementFile advancementFile) {
            this.field_15662 = advancementFile;
        }

        public boolean method_14227() {
            return this.field_15663.isEmpty();
        }

        public void method_14229(Criterion.class_3353<class_3184.class_3186> lvt1) {
            this.field_15663.add(lvt1);
        }

        public void method_14230(Criterion.class_3353<class_3184.class_3186> lvt1) {
            this.field_15663.remove(lvt1);
        }

        public void method_14228(ServerPlayerEntity serverPlayerEntity, DamageSource damageSource, float f, float g, boolean bl) {
            List<Criterion.class_3353<class_3184.class_3186>> list = null;

            for (Criterion.class_3353<class_3184.class_3186> lvt8 : this.field_15663) {
                if (lvt8.method_14975().method_14231(serverPlayerEntity, damageSource, f, g, bl)) {
                    if (list == null) {
                        list = Lists.newArrayList();
                    }

                    list.add(lvt8);
                }
            }

            if (list != null) {
                for (Criterion.class_3353<class_3184.class_3186> lvt8 : list) {
                    lvt8.method_14976(this.field_15662);
                }
            }
        }
    }

    public static class class_3186 extends AbstractCriterionInstance {
        private final class_3160 field_15664;

        public class_3186(class_3160 lvt1) {
            super(class_3184.field_15660);
            this.field_15664 = lvt1;
        }

        public boolean method_14231(ServerPlayerEntity serverPlayerEntity, DamageSource damageSource, float f, float g, boolean bl) {
            return this.field_15664.method_14117(serverPlayerEntity, damageSource, f, g, bl);
        }
    }
}


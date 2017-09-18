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
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;

public class class_3247 implements Criterion<class_3247.class_3249> {
    private static final Identifier field_15856 = new Identifier("used_totem");
    private final Map<AdvancementFile, class_3247.class_3248> field_15857 = Maps.newHashMap();

    @Override
    public Identifier getIdentifier() {
        return field_15856;
    }

    @Override
    public void method_14973(AdvancementFile file, Criterion.class_3353<class_3247.class_3249> lvt2) {
        class_3247.class_3248 lvt3 = this.field_15857.get(file);
        if (lvt3 == null) {
            lvt3 = new class_3247.class_3248(file);
            this.field_15857.put(file, lvt3);
        }

        lvt3.method_14441(lvt2);
    }

    @Override
    public void method_14974(AdvancementFile file, Criterion.class_3353<class_3247.class_3249> lvt2) {
        class_3247.class_3248 lvt3 = this.field_15857.get(file);
        if (lvt3 != null) {
            lvt3.method_14442(lvt2);
            if (lvt3.method_14439()) {
                this.field_15857.remove(file);
            }
        }
    }

    @Override
    public void removeAdvancementFile(AdvancementFile file) {
        this.field_15857.remove(file);
    }

    public class_3247.class_3249 fromJson(JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext) {
        class_3200 lvt3 = class_3200.method_14295(jsonObject.get("item"));
        return new class_3247.class_3249(lvt3);
    }

    public void method_14436(ServerPlayerEntity serverPlayerEntity, ItemStack itemStack) {
        class_3247.class_3248 lvt3 = this.field_15857.get(serverPlayerEntity.getAdvancementFile());
        if (lvt3 != null) {
            lvt3.method_14440(itemStack);
        }
    }

    static class class_3248 {
        private final AdvancementFile field_15858;
        private final Set<Criterion.class_3353<class_3247.class_3249>> field_15859 = Sets.newHashSet();

        public class_3248(AdvancementFile advancementFile) {
            this.field_15858 = advancementFile;
        }

        public boolean method_14439() {
            return this.field_15859.isEmpty();
        }

        public void method_14441(Criterion.class_3353<class_3247.class_3249> lvt1) {
            this.field_15859.add(lvt1);
        }

        public void method_14442(Criterion.class_3353<class_3247.class_3249> lvt1) {
            this.field_15859.remove(lvt1);
        }

        public void method_14440(ItemStack itemStack) {
            List<Criterion.class_3353<class_3247.class_3249>> list = null;

            for (Criterion.class_3353<class_3247.class_3249> lvt4 : this.field_15859) {
                if (lvt4.method_14975().method_14443(itemStack)) {
                    if (list == null) {
                        list = Lists.newArrayList();
                    }

                    list.add(lvt4);
                }
            }

            if (list != null) {
                for (Criterion.class_3353<class_3247.class_3249> lvt4 : list) {
                    lvt4.method_14976(this.field_15858);
                }
            }
        }
    }

    public static class class_3249 extends AbstractCriterionInstance {
        private final class_3200 field_15860;

        public class_3249(class_3200 lvt1) {
            super(class_3247.field_15856);
            this.field_15860 = lvt1;
        }

        public boolean method_14443(ItemStack itemStack) {
            return this.field_15860.method_14294(itemStack);
        }
    }
}


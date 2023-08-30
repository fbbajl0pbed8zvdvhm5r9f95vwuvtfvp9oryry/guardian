package net.minecraft.advancements;

import com.google.gson.JsonObject;
import net.minecraft.advancements.critereon.DeserializationContext;
import net.minecraft.server.PlayerAdvancements;

public interface CriterionTrigger<T extends CriterionTriggerInstance> {
    void addPlayerListener(PlayerAdvancements var1, Listener<T> var2);

    void removePlayerListener(PlayerAdvancements var1, Listener<T> var2);

    void removePlayerListeners(PlayerAdvancements var1);

    T createInstance(JsonObject var1, DeserializationContext var2);

    default Criterion<T> createCriterion(T criterionTriggerInstance) {
        return new Criterion(this, criterionTriggerInstance);
    }

    public static record Listener<T extends CriterionTriggerInstance>(T trigger, AdvancementHolder advancement, String criterion) {
        public Listener(T criterionTriggerInstance, AdvancementHolder advancementHolder, String string) {
            this.trigger = criterionTriggerInstance;
            this.advancement = advancementHolder;
            this.criterion = string;
        }

        public void run(PlayerAdvancements playerAdvancements) {
            playerAdvancements.award(this.advancement, this.criterion);
        }

        public T trigger() {
            return this.trigger;
        }

        public AdvancementHolder advancement() {
            return this.advancement;
        }

        public String criterion() {
            return this.criterion;
        }
    }
}


package net.minecraft.advancements;

import com.google.gson.JsonObject;
import net.minecraft.advancements.critereon.DeserializationContext;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.PlayerAdvancements;

public interface CriterionTrigger<T extends CriterionTriggerInstance> {
    ResourceLocation getId();

    void addPlayerListener(PlayerAdvancements var1, Listener<T> var2);

    void removePlayerListener(PlayerAdvancements var1, Listener<T> var2);

    void removePlayerListeners(PlayerAdvancements var1);

    T createInstance(JsonObject var1, DeserializationContext var2);

    public static class Listener<T extends CriterionTriggerInstance> {
        private final T trigger;
        private final Advancement advancement;
        private final String criterion;

        public Listener(T criterionTriggerInstance, Advancement advancement, String string) {
            this.trigger = criterionTriggerInstance;
            this.advancement = advancement;
            this.criterion = string;
        }

        public T getTriggerInstance() {
            return this.trigger;
        }

        public void run(PlayerAdvancements playerAdvancements) {
            playerAdvancements.award(this.advancement, this.criterion);
        }

        public boolean equals(Object object) {
            if (this == object) {
                return true;
            } else if (object != null && this.getClass() == object.getClass()) {
                Listener<?> listener = (Listener)object;
                if (!this.trigger.equals(listener.trigger)) {
                    return false;
                } else {
                    return !this.advancement.equals(listener.advancement) ? false : this.criterion.equals(listener.criterion);
                }
            } else {
                return false;
            }
        }

        public int hashCode() {
            int i = this.trigger.hashCode();
            i = 31 * i + this.advancement.hashCode();
            i = 31 * i + this.criterion.hashCode();
            return i;
        }
    }
}


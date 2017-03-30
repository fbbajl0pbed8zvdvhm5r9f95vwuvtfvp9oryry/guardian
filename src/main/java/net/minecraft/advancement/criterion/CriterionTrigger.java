package net.minecraft.advancement.criterion;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import net.minecraft.advancement.Advancement;
import net.minecraft.advancement.PlayerAdvancements;
import net.minecraft.resource.Identifier;

public interface CriterionTrigger<T extends CriterionTriggerInstance> {
    Identifier getId();

    void addListener(PlayerAdvancements playerAdvancements, CriterionTrigger.Listener<T> listener);

    void removeListener(PlayerAdvancements playerAdvancements, CriterionTrigger.Listener<T> listener);

    void clearListeners(PlayerAdvancements playerAdvancements);

    T deserialize(JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext);

    class Listener<T extends CriterionTriggerInstance> {
        private final T trigger;
        private final Advancement advancement;
        private final String criterion;

        public Listener(T criterionTriggerInstance, Advancement advancement, String string) {
            this.trigger = criterionTriggerInstance;
            this.advancement = advancement;
            this.criterion = string;
        }

        public T getTrigger() {
            return this.trigger;
        }

        public void run(PlayerAdvancements playerAdvancements) {
            playerAdvancements.award(this.advancement, this.criterion);
        }

        @Override
        public boolean equals(Object object) {
            if (this == object) {
                return true;
            }

            if (object != null && this.getClass() == object.getClass()) {
                CriterionTrigger.Listener<?> listener = (CriterionTrigger.Listener<?>)object;
                if (!this.trigger.equals(listener.trigger)) {
                    return false;
                } else {
                    return !this.advancement.equals(listener.advancement) ? false : this.criterion.equals(listener.criterion);
                }
            } else {
                return false;
            }
        }

        @Override
        public int hashCode() {
            int i = this.trigger.hashCode();
            i = 31 * i + this.advancement.hashCode();
            return 31 * i + this.criterion.hashCode();
        }
    }
}


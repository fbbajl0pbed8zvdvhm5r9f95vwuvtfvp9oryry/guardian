package net.minecraft.world.gen.loot.properties;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import java.util.function.Predicate;
import net.minecraft.resource.Identifier;
import net.minecraft.unmapped.C_17664873;
import net.minecraft.unmapped.C_37488498;
import net.minecraft.unmapped.C_85110590;
import net.minecraft.world.gen.loot.LootContext;

@FunctionalInterface
public interface LootEntityProperty extends C_17664873, Predicate<LootContext> {
    abstract class C_76358819<T extends LootEntityProperty> {
        private final Identifier f_78651520;
        private final Class<T> f_86334637;

        protected C_76358819(Identifier identifier, Class<T> class_) {
            this.f_78651520 = identifier;
            this.f_86334637 = class_;
        }

        public Identifier m_66280839() {
            return this.f_78651520;
        }

        public Class<T> m_33581848() {
            return this.f_86334637;
        }

        public abstract void m_97904703(JsonObject jsonObject, T lootEntityProperty, JsonSerializationContext jsonSerializationContext);

        public abstract T m_57436728(JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext);
    }

    @FunctionalInterface
    interface C_99902508 {
        LootEntityProperty m_77536444();

        default LootEntityProperty.C_99902508 m_01016753() {
            return C_37488498.m_84983728(this);
        }

        default C_85110590.C_56911819 m_48750296(LootEntityProperty.C_99902508 c_99902508) {
            return C_85110590.m_34747656(this, c_99902508);
        }
    }
}


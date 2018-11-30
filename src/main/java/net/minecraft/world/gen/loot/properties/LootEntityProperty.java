package net.minecraft.world.gen.loot.properties;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import java.util.function.Predicate;
import net.minecraft.resource.Identifier;
import net.minecraft.unmapped.C_1019343;
import net.minecraft.unmapped.C_7908918;
import net.minecraft.unmapped.C_8700495;
import net.minecraft.world.gen.loot.LootContext;

@FunctionalInterface
public interface LootEntityProperty extends C_7908918, Predicate<LootContext> {
    @FunctionalInterface
    interface C_4630898 {
        LootEntityProperty build();

        default LootEntityProperty.C_4630898 m_7027678() {
            return C_1019343.m_8939612(this);
        }

        default C_8700495.C_3677767 m_8399160(LootEntityProperty.C_4630898 c_4630898) {
            return C_8700495.m_3992811(this, c_4630898);
        }
    }

    abstract class C_8711434<T extends LootEntityProperty> {
        private final Identifier f_1449249;
        private final Class<T> f_2347652;

        protected C_8711434(Identifier identifier, Class<T> class_) {
            this.f_1449249 = identifier;
            this.f_2347652 = class_;
        }

        public Identifier m_2945603() {
            return this.f_1449249;
        }

        public Class<T> m_8275887() {
            return this.f_2347652;
        }

        public abstract void m_7088413(JsonObject jsonObject, T lootEntityProperty, JsonSerializationContext jsonSerializationContext);

        public abstract T m_6542729(JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext);
    }
}


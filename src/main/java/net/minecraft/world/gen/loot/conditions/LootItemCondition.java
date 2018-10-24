package net.minecraft.world.gen.loot.conditions;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import net.minecraft.item.ItemStack;
import net.minecraft.resource.Identifier;
import net.minecraft.unmapped.C_7908918;
import net.minecraft.world.gen.loot.LootContext;

public interface LootItemCondition extends C_7908918, BiFunction<ItemStack, LootContext, ItemStack> {
    static Consumer<ItemStack> m_4611274(BiFunction<ItemStack, LootContext, ItemStack> biFunction, Consumer<ItemStack> consumer, LootContext lootContext) {
        return itemStack -> consumer.accept(biFunction.apply(itemStack, lootContext));
    }

    abstract class C_2492545<T extends LootItemCondition> {
        private final Identifier f_0388231;
        private final Class<T> f_3950430;

        protected C_2492545(Identifier identifier, Class<T> class_) {
            this.f_0388231 = identifier;
            this.f_3950430 = class_;
        }

        public Identifier m_2280717() {
            return this.f_0388231;
        }

        public Class<T> m_9145146() {
            return this.f_3950430;
        }

        public abstract void m_3867471(JsonObject jsonObject, T lootItemCondition, JsonSerializationContext jsonSerializationContext);

        public abstract T m_1604062(JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext);
    }

    interface C_8596756 {
        LootItemCondition m_4840689();
    }
}


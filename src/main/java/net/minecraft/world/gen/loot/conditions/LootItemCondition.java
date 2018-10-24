package net.minecraft.world.gen.loot.conditions;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import net.minecraft.item.ItemStack;
import net.minecraft.resource.Identifier;
import net.minecraft.unmapped.C_17664873;
import net.minecraft.world.gen.loot.LootContext;

public interface LootItemCondition extends C_17664873, BiFunction<ItemStack, LootContext, ItemStack> {
    static Consumer<ItemStack> m_85963548(BiFunction<ItemStack, LootContext, ItemStack> biFunction, Consumer<ItemStack> consumer, LootContext lootContext) {
        return itemStack -> consumer.accept(biFunction.apply(itemStack, lootContext));
    }

    interface C_08154023 {
        LootItemCondition m_85566975();
    }

    abstract class C_14810642<T extends LootItemCondition> {
        private final Identifier f_38420357;
        private final Class<T> f_93721537;

        protected C_14810642(Identifier identifier, Class<T> class_) {
            this.f_38420357 = identifier;
            this.f_93721537 = class_;
        }

        public Identifier m_64880151() {
            return this.f_38420357;
        }

        public Class<T> m_92055396() {
            return this.f_93721537;
        }

        public abstract void m_62133965(JsonObject jsonObject, T lootItemCondition, JsonSerializationContext jsonSerializationContext);

        public abstract T m_33571652(JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext);
    }
}


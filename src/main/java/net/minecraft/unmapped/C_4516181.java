package net.minecraft.unmapped;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import java.util.function.Consumer;
import net.minecraft.item.ItemStack;
import net.minecraft.resource.Identifier;
import net.minecraft.util.JsonUtils;
import net.minecraft.world.gen.loot.LootContext;
import net.minecraft.world.gen.loot.conditions.LootItemCondition;
import net.minecraft.world.gen.loot.properties.LootEntityProperty;

public class C_4516181 extends C_9043935 {
    public static final Identifier f_3227328 = new Identifier("dynamic");
    private final Identifier f_7989127;

    private C_4516181(Identifier identifier, int i, int j, LootEntityProperty[] lootEntityPropertys, LootItemCondition[] lootItemConditions) {
        super(i, j, lootEntityPropertys, lootItemConditions);
        this.f_7989127 = identifier;
    }

    @Override
    public void m_7840150(Consumer<ItemStack> consumer, LootContext lootContext) {
        lootContext.m_9546216(this.f_7989127, consumer);
    }

    public static C_9043935.C_2530295<?> m_2555964(Identifier identifier) {
        return m_7705867((i, j, lootEntityPropertys, lootItemConditions) -> new C_4516181(identifier, i, j, lootEntityPropertys, lootItemConditions));
    }

    public static class C_1353076 extends C_9043935.C_6635697<C_4516181> {
        public C_1353076() {
            super(new Identifier("dynamic"), C_4516181.class);
        }

        public void m_7975295(JsonObject jsonObject, C_4516181 c_4516181, JsonSerializationContext jsonSerializationContext) {
            super.m_7975295(jsonObject, c_4516181, jsonSerializationContext);
            jsonObject.addProperty("name", c_4516181.f_7989127.toString());
        }

        protected C_4516181 m_3918793(
            JsonObject jsonObject,
            JsonDeserializationContext jsonDeserializationContext,
            int i,
            int j,
            LootEntityProperty[] lootEntityPropertys,
            LootItemCondition[] lootItemConditions
        ) {
            Identifier identifier = new Identifier(JsonUtils.getString(jsonObject, "name"));
            return new C_4516181(identifier, i, j, lootEntityPropertys, lootItemConditions);
        }
    }
}


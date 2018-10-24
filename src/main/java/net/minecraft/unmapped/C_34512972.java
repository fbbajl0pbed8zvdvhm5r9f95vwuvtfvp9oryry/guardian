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

public class C_34512972 extends C_45632107 {
    public static final Identifier f_40625916 = new Identifier("dynamic");
    private final Identifier f_46977671;

    private C_34512972(Identifier identifier, int i, int j, LootEntityProperty[] lootEntityPropertys, LootItemCondition[] lootItemConditions) {
        super(i, j, lootEntityPropertys, lootItemConditions);
        this.f_46977671 = identifier;
    }

    @Override
    public void m_68996349(Consumer<ItemStack> consumer, LootContext lootContext) {
        lootContext.m_33400648(this.f_46977671, consumer);
    }

    public static C_45632107.C_52270626<?> m_16447286(Identifier identifier) {
        return m_74389053((i, j, lootEntityPropertys, lootItemConditions) -> new C_34512972(identifier, i, j, lootEntityPropertys, lootItemConditions));
    }

    public static class C_93620897 extends C_45632107.C_63459144<C_34512972> {
        public C_93620897() {
            super(new Identifier("dynamic"), C_34512972.class);
        }

        public void m_67966913(JsonObject jsonObject, C_34512972 c_34512972, JsonSerializationContext jsonSerializationContext) {
            super.m_84310135(jsonObject, c_34512972, jsonSerializationContext);
            jsonObject.addProperty("name", c_34512972.f_46977671.toString());
        }

        protected C_34512972 m_93774763(
            JsonObject jsonObject,
            JsonDeserializationContext jsonDeserializationContext,
            int i,
            int j,
            LootEntityProperty[] lootEntityPropertys,
            LootItemCondition[] lootItemConditions
        ) {
            Identifier identifier = new Identifier(JsonUtils.getString(jsonObject, "name"));
            return new C_34512972(identifier, i, j, lootEntityPropertys, lootItemConditions);
        }
    }
}


package net.minecraft.unmapped;

import com.google.common.collect.ImmutableSet;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import java.util.Set;
import net.minecraft.advancement.criterion.ItemPredicate;
import net.minecraft.item.ItemStack;
import net.minecraft.resource.Identifier;
import net.minecraft.world.gen.loot.LootContext;
import net.minecraft.world.gen.loot.LootContextParameter;
import net.minecraft.world.gen.loot.LootContextParameters;
import net.minecraft.world.gen.loot.properties.LootEntityProperty;

public class C_9871839 implements LootEntityProperty {
    private final ItemPredicate f_6238217;

    public C_9871839(ItemPredicate itemPredicate) {
        this.f_6238217 = itemPredicate;
    }

    @Override
    public Set<LootContextParameter<?>> m_1947393() {
        return ImmutableSet.of(LootContextParameters.TOOL);
    }

    public boolean test(LootContext lootContext) {
        ItemStack itemStack = lootContext.m_9437712(LootContextParameters.TOOL);
        return itemStack != null && this.f_6238217.matches(itemStack);
    }

    public static LootEntityProperty.C_4630898 m_5398114(ItemPredicate.Builder builder) {
        return () -> new C_9871839(builder.build());
    }

    public static class C_0534864 extends LootEntityProperty.C_8711434<C_9871839> {
        protected C_0534864() {
            super(new Identifier("match_tool"), C_9871839.class);
        }

        public void m_7088413(JsonObject jsonObject, C_9871839 c_9871839, JsonSerializationContext jsonSerializationContext) {
            jsonObject.add("predicate", c_9871839.f_6238217.toJson());
        }

        public C_9871839 m_6542729(JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext) {
            ItemPredicate itemPredicate = ItemPredicate.fromJson(jsonObject.get("predicate"));
            return new C_9871839(itemPredicate);
        }
    }
}


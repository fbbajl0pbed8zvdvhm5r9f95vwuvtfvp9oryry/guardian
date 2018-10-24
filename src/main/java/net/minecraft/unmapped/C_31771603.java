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

public class C_31771603 implements LootEntityProperty {
    private final ItemPredicate f_88972259;

    public C_31771603(ItemPredicate itemPredicate) {
        this.f_88972259 = itemPredicate;
    }

    @Override
    public Set<LootContextParameter<?>> m_82123560() {
        return ImmutableSet.of(LootContextParameters.TOOL);
    }

    public boolean test(LootContext lootContext) {
        ItemStack itemStack = lootContext.m_16290666(LootContextParameters.TOOL);
        return itemStack != null && this.f_88972259.matches(itemStack);
    }

    public static LootEntityProperty.C_99902508 m_46056789(ItemPredicate.Builder builder) {
        return () -> new C_31771603(builder.build());
    }

    public static class C_45267378 extends LootEntityProperty.C_76358819<C_31771603> {
        protected C_45267378() {
            super(new Identifier("match_tool"), C_31771603.class);
        }

        public void m_69862997(JsonObject jsonObject, C_31771603 c_31771603, JsonSerializationContext jsonSerializationContext) {
            jsonObject.add("predicate", c_31771603.f_88972259.toJson());
        }

        public C_31771603 m_36219622(JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext) {
            ItemPredicate itemPredicate = ItemPredicate.fromJson(jsonObject.get("predicate"));
            return new C_31771603(itemPredicate);
        }
    }
}


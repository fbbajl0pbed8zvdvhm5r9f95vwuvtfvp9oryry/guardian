package net.minecraft.unmapped;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import java.util.Random;
import net.minecraft.item.ItemStack;
import net.minecraft.resource.Identifier;
import net.minecraft.world.gen.loot.LootContext;
import net.minecraft.world.gen.loot.LootContextParameters;
import net.minecraft.world.gen.loot.functions.LootItemFunction;
import net.minecraft.world.gen.loot.properties.LootEntityProperty;

public class C_74391760 extends LootItemFunction {
    private C_74391760(LootEntityProperty[] lootEntityPropertys) {
        super(lootEntityPropertys);
    }

    @Override
    public ItemStack run(ItemStack itemStack, LootContext lootContext) {
        Float float_ = lootContext.m_16290666(LootContextParameters.EXPLOSION_RADIUS);
        if (float_ != null) {
            Random random = lootContext.getRandom();
            float f = 1.0F / float_;
            int i = itemStack.getSize();
            int j = 0;

            for (int k = 0; k < i; k++) {
                if (random.nextFloat() <= f) {
                    j++;
                }
            }

            itemStack.setSize(j);
        }

        return itemStack;
    }

    public static LootItemFunction.C_16118229<?> m_47290374() {
        return m_79190698(C_74391760::new);
    }

    public static class C_05062147 extends LootItemFunction.C_95443618<C_74391760> {
        protected C_05062147() {
            super(new Identifier("explosion_decay"), C_74391760.class);
        }

        public C_74391760 m_69969484(JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext, LootEntityProperty[] lootEntityPropertys) {
            return new C_74391760(lootEntityPropertys);
        }
    }
}


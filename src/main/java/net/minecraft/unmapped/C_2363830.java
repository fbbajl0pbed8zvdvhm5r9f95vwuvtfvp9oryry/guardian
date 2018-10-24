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

public class C_2363830 extends LootItemFunction {
    private C_2363830(LootEntityProperty[] lootEntityPropertys) {
        super(lootEntityPropertys);
    }

    @Override
    public ItemStack run(ItemStack itemStack, LootContext lootContext) {
        Float float_ = lootContext.m_9437712(LootContextParameters.EXPLOSION_RADIUS);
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

    public static LootItemFunction.C_0997128<?> m_0022691() {
        return m_8166050(C_2363830::new);
    }

    public static class C_6031240 extends LootItemFunction.C_2184782<C_2363830> {
        protected C_6031240() {
            super(new Identifier("explosion_decay"), C_2363830.class);
        }

        public C_2363830 m_2226714(JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext, LootEntityProperty[] lootEntityPropertys) {
            return new C_2363830(lootEntityPropertys);
        }
    }
}


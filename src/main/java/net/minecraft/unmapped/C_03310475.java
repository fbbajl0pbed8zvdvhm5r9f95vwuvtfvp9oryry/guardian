package net.minecraft.unmapped;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonSerializationContext;
import java.util.function.Consumer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.resource.Identifier;
import net.minecraft.tag.ItemTags;
import net.minecraft.tag.Tag;
import net.minecraft.util.JsonUtils;
import net.minecraft.world.gen.loot.LootContext;
import net.minecraft.world.gen.loot.conditions.LootItemCondition;
import net.minecraft.world.gen.loot.properties.LootEntityProperty;

public class C_03310475 extends C_45632107 {
    private final Tag<Item> f_26385982;
    private final boolean f_98880436;

    private C_03310475(Tag<Item> tag, boolean bl, int i, int j, LootEntityProperty[] lootEntityPropertys, LootItemCondition[] lootItemConditions) {
        super(i, j, lootEntityPropertys, lootItemConditions);
        this.f_26385982 = tag;
        this.f_98880436 = bl;
    }

    @Override
    public void m_68996349(Consumer<ItemStack> consumer, LootContext lootContext) {
        this.f_26385982.values().forEach(item -> consumer.accept(new ItemStack(item)));
    }

    private boolean m_88420438(LootContext lootContext, Consumer<C_55419898> consumer) {
        if (!this.m_04068947(lootContext)) {
            return false;
        }

        for (final Item item : this.f_26385982.values()) {
            consumer.accept(new C_45632107.C_29063559() {
                @Override
                public void m_45755635(Consumer<ItemStack> consumer, LootContext lootContextx) {
                    consumer.accept(new ItemStack(item));
                }
            });
        }

        return true;
    }

    @Override
    public boolean m_25495678(LootContext lootContext, Consumer<C_55419898> consumer) {
        return this.f_98880436 ? this.m_88420438(lootContext, consumer) : super.m_25495678(lootContext, consumer);
    }

    public static C_45632107.C_52270626<?> m_98599380(Tag<Item> tag) {
        return m_74389053((i, j, lootEntityPropertys, lootItemConditions) -> new C_03310475(tag, true, i, j, lootEntityPropertys, lootItemConditions));
    }

    public static class C_57571633 extends C_45632107.C_63459144<C_03310475> {
        public C_57571633() {
            super(new Identifier("tag"), C_03310475.class);
        }

        public void m_62661271(JsonObject jsonObject, C_03310475 c_03310475, JsonSerializationContext jsonSerializationContext) {
            super.m_84310135(jsonObject, c_03310475, jsonSerializationContext);
            jsonObject.addProperty("name", c_03310475.f_26385982.getId().toString());
            jsonObject.addProperty("expand", c_03310475.f_98880436);
        }

        protected C_03310475 m_82487956(
            JsonObject jsonObject,
            JsonDeserializationContext jsonDeserializationContext,
            int i,
            int j,
            LootEntityProperty[] lootEntityPropertys,
            LootItemCondition[] lootItemConditions
        ) {
            Identifier identifier = new Identifier(JsonUtils.getString(jsonObject, "name"));
            Tag<Item> tag = ItemTags.getAll().get(identifier);
            if (tag == null) {
                throw new JsonParseException("Can't find tag: " + identifier);
            }

            boolean bl = JsonUtils.getBoolean(jsonObject, "expand");
            return new C_03310475(tag, bl, i, j, lootEntityPropertys, lootItemConditions);
        }
    }
}


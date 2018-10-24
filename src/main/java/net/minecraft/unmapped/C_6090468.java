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

public class C_6090468 extends C_9043935 {
    private final Tag<Item> f_6232286;
    private final boolean f_1273443;

    private C_6090468(Tag<Item> tag, boolean bl, int i, int j, LootEntityProperty[] lootEntityPropertys, LootItemCondition[] lootItemConditions) {
        super(i, j, lootEntityPropertys, lootItemConditions);
        this.f_6232286 = tag;
        this.f_1273443 = bl;
    }

    @Override
    public void m_7840150(Consumer<ItemStack> consumer, LootContext lootContext) {
        this.f_6232286.values().forEach(item -> consumer.accept(new ItemStack(item)));
    }

    private boolean m_2328871(LootContext lootContext, Consumer<C_2686562> consumer) {
        if (!this.m_3873381(lootContext)) {
            return false;
        }

        for (final Item item : this.f_6232286.values()) {
            consumer.accept(new C_9043935.C_6874312() {
                @Override
                public void m_9680062(Consumer<ItemStack> consumer, LootContext lootContextx) {
                    consumer.accept(new ItemStack(item));
                }
            });
        }

        return true;
    }

    @Override
    public boolean expand(LootContext lootContext, Consumer<C_2686562> consumer) {
        return this.f_1273443 ? this.m_2328871(lootContext, consumer) : super.expand(lootContext, consumer);
    }

    public static C_9043935.C_2530295<?> m_8467069(Tag<Item> tag) {
        return m_7705867((i, j, lootEntityPropertys, lootItemConditions) -> new C_6090468(tag, true, i, j, lootEntityPropertys, lootItemConditions));
    }

    public static class C_7681848 extends C_9043935.C_6635697<C_6090468> {
        public C_7681848() {
            super(new Identifier("tag"), C_6090468.class);
        }

        public void m_7975295(JsonObject jsonObject, C_6090468 c_6090468, JsonSerializationContext jsonSerializationContext) {
            super.m_7975295(jsonObject, c_6090468, jsonSerializationContext);
            jsonObject.addProperty("name", c_6090468.f_6232286.getId().toString());
            jsonObject.addProperty("expand", c_6090468.f_1273443);
        }

        protected C_6090468 m_3918793(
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
            return new C_6090468(tag, bl, i, j, lootEntityPropertys, lootItemConditions);
        }
    }
}


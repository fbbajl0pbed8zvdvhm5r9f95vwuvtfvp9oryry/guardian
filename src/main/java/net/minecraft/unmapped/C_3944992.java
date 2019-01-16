package net.minecraft.unmapped;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import java.util.function.Consumer;
import javax.annotation.Nullable;
import net.minecraft.advancement.Advancement;
import net.minecraft.advancement.AdvancementRewards;
import net.minecraft.advancement.RequirementsStrategy;
import net.minecraft.advancement.criterion.CriterionTriggerInstance;
import net.minecraft.advancement.criterion.RecipeUnlockedTrigger;
import net.minecraft.crafting.recipe.Ingredient;
import net.minecraft.crafting.recipe.RecipeSerializers;
import net.minecraft.item.Item;
import net.minecraft.item.ItemLike;
import net.minecraft.resource.Identifier;
import net.minecraft.tag.Tag;
import net.minecraft.util.registry.Registry;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class C_3944992 {
    private static final Logger f_2951380 = LogManager.getLogger();
    private final Item f_9339937;
    private final int f_0937381;
    private final List<String> f_6547915 = Lists.newArrayList();
    private final Map<Character, Ingredient> f_2402697 = Maps.newLinkedHashMap();
    private final Advancement.Builder f_1940552 = Advancement.Builder.create();
    private String f_0544790;

    public C_3944992(ItemLike itemLike, int i) {
        this.f_9339937 = itemLike.asItem();
        this.f_0937381 = i;
    }

    public static C_3944992 m_5320595(ItemLike itemLike) {
        return m_8302682(itemLike, 1);
    }

    public static C_3944992 m_8302682(ItemLike itemLike, int i) {
        return new C_3944992(itemLike, i);
    }

    public C_3944992 m_7322304(Character character, Tag<Item> tag) {
        return this.m_7921200(character, Ingredient.of(tag));
    }

    public C_3944992 m_4915488(Character character, ItemLike itemLike) {
        return this.m_7921200(character, Ingredient.of(itemLike));
    }

    public C_3944992 m_7921200(Character character, Ingredient ingredient) {
        if (this.f_2402697.containsKey(character)) {
            throw new IllegalArgumentException("Symbol '" + character + "' is already defined!");
        }

        if (character == ' ') {
            throw new IllegalArgumentException("Symbol ' ' (whitespace) is reserved and cannot be defined");
        }

        this.f_2402697.put(character, ingredient);
        return this;
    }

    public C_3944992 m_9416427(String string) {
        if (!this.f_6547915.isEmpty() && string.length() != this.f_6547915.get(0).length()) {
            throw new IllegalArgumentException("Pattern must be the same width on every line!");
        }

        this.f_6547915.add(string);
        return this;
    }

    public C_3944992 m_9422627(String string, CriterionTriggerInstance criterionTriggerInstance) {
        this.f_1940552.criterion(string, criterionTriggerInstance);
        return this;
    }

    public C_3944992 m_8894323(String string) {
        this.f_0544790 = string;
        return this;
    }

    public void m_5257642(Consumer<C_3539396> consumer) {
        this.m_6368759(consumer, Registry.ITEM.getKey(this.f_9339937));
    }

    public void m_3483509(Consumer<C_3539396> consumer, String string) {
        Identifier identifier = Registry.ITEM.getKey(this.f_9339937);
        if (new Identifier(string).equals(identifier)) {
            throw new IllegalStateException("Shaped Recipe " + string + " should remove its 'save' argument");
        }

        this.m_6368759(consumer, new Identifier(string));
    }

    public void m_6368759(Consumer<C_3539396> consumer, Identifier identifier) {
        this.m_1317506(identifier);
        this.f_1940552
            .parentId(new Identifier("recipes/root"))
            .criterion("has_the_recipe", new RecipeUnlockedTrigger.Instance(identifier))
            .rewards(AdvancementRewards.Builder.recipe(identifier))
            .strategy(RequirementsStrategy.OR);
        consumer.accept(
            new C_3944992.C_4294676(
                identifier,
                this.f_9339937,
                this.f_0937381,
                this.f_0544790 == null ? "" : this.f_0544790,
                this.f_6547915,
                this.f_2402697,
                this.f_1940552,
                new Identifier(identifier.getNamespace(), "recipes/" + this.f_9339937.getCreativeModeTab().getRecipeFolderName() + "/" + identifier.getPath())
            )
        );
    }

    private void m_1317506(Identifier identifier) {
        if (this.f_6547915.isEmpty()) {
            throw new IllegalStateException("No pattern is defined for shaped recipe " + identifier + "!");
        }

        Set<Character> set = Sets.newHashSet(this.f_2402697.keySet());
        set.remove(' ');

        for (String string : this.f_6547915) {
            for (int i = 0; i < string.length(); i++) {
                char c = string.charAt(i);
                if (!this.f_2402697.containsKey(c) && c != ' ') {
                    throw new IllegalStateException("Pattern in recipe " + identifier + " uses undefined symbol '" + c + "'");
                }

                set.remove(c);
            }
        }

        if (!set.isEmpty()) {
            throw new IllegalStateException("Ingredients are defined but not used in pattern for recipe " + identifier);
        }

        if (this.f_6547915.size() == 1 && this.f_6547915.get(0).length() == 1) {
            throw new IllegalStateException("Shaped recipe " + identifier + " only takes in a single item - should it be a shapeless recipe instead?");
        }

        if (this.f_1940552.getCriteria().isEmpty()) {
            throw new IllegalStateException("No way of obtaining recipe " + identifier);
        }
    }

    class C_4294676 implements C_3539396 {
        private final Identifier f_3852066;
        private final Item f_9637820;
        private final int f_7751053;
        private final String f_4144697;
        private final List<String> f_5620597;
        private final Map<Character, Ingredient> f_7246152;
        private final Advancement.Builder f_0728490;
        private final Identifier f_1233268;

        public C_4294676(
            Identifier identifier,
            Item item,
            int i,
            String string,
            List<String> list,
            Map<Character, Ingredient> map,
            Advancement.Builder builder,
            Identifier identifier2
        ) {
            this.f_3852066 = identifier;
            this.f_9637820 = item;
            this.f_7751053 = i;
            this.f_4144697 = string;
            this.f_5620597 = list;
            this.f_7246152 = map;
            this.f_0728490 = builder;
            this.f_1233268 = identifier2;
        }

        @Override
        public void m_4348867(JsonObject jsonObject) {
            if (!this.f_4144697.isEmpty()) {
                jsonObject.addProperty("group", this.f_4144697);
            }

            JsonArray jsonArray = new JsonArray();

            for (String string : this.f_5620597) {
                jsonArray.add(string);
            }

            jsonObject.add("pattern", jsonArray);
            JsonObject jsonObject2 = new JsonObject();

            for (Entry<Character, Ingredient> entry : this.f_7246152.entrySet()) {
                jsonObject2.add(String.valueOf(entry.getKey()), entry.getValue().toJson());
            }

            jsonObject.add("key", jsonObject2);
            JsonObject jsonObject3 = new JsonObject();
            jsonObject3.addProperty("item", Registry.ITEM.getKey(this.f_9637820).toString());
            if (this.f_7751053 > 1) {
                jsonObject3.addProperty("count", this.f_7751053);
            }

            jsonObject.add("result", jsonObject3);
        }

        @Override
        public RecipeSerializers<?> m_0270947() {
            return RecipeSerializers.SHAPED_RECIPE;
        }

        @Override
        public Identifier m_9683583() {
            return this.f_3852066;
        }

        @Nullable
        @Override
        public JsonObject m_3561945() {
            return this.f_0728490.toJson();
        }

        @Nullable
        @Override
        public Identifier m_6423619() {
            return this.f_1233268;
        }
    }
}


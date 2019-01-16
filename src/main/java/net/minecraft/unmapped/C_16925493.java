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

public class C_16925493 {
    private static final Logger f_99297534 = LogManager.getLogger();
    private final Item f_08674088;
    private final int f_60397753;
    private final List<String> f_59517031 = Lists.newArrayList();
    private final Map<Character, Ingredient> f_24033314 = Maps.newLinkedHashMap();
    private final Advancement.Builder f_45785835 = Advancement.Builder.create();
    private String f_52717472;

    public C_16925493(ItemLike itemLike, int i) {
        this.f_08674088 = itemLike.asItem();
        this.f_60397753 = i;
    }

    public static C_16925493 m_82278975(ItemLike itemLike) {
        return m_28651643(itemLike, 1);
    }

    public static C_16925493 m_28651643(ItemLike itemLike, int i) {
        return new C_16925493(itemLike, i);
    }

    public C_16925493 m_13762063(Character character, Tag<Item> tag) {
        return this.m_56144271(character, Ingredient.of(tag));
    }

    public C_16925493 m_43077635(Character character, ItemLike itemLike) {
        return this.m_56144271(character, Ingredient.of(itemLike));
    }

    public C_16925493 m_56144271(Character character, Ingredient ingredient) {
        if (this.f_24033314.containsKey(character)) {
            throw new IllegalArgumentException("Symbol '" + character + "' is already defined!");
        }

        if (character == ' ') {
            throw new IllegalArgumentException("Symbol ' ' (whitespace) is reserved and cannot be defined");
        }

        this.f_24033314.put(character, ingredient);
        return this;
    }

    public C_16925493 m_40798787(String string) {
        if (!this.f_59517031.isEmpty() && string.length() != this.f_59517031.get(0).length()) {
            throw new IllegalArgumentException("Pattern must be the same width on every line!");
        }

        this.f_59517031.add(string);
        return this;
    }

    public C_16925493 m_16651950(String string, CriterionTriggerInstance criterionTriggerInstance) {
        this.f_45785835.criterion(string, criterionTriggerInstance);
        return this;
    }

    public C_16925493 m_62035420(String string) {
        this.f_52717472 = string;
        return this;
    }

    public void m_41812560(Consumer<C_23159014> consumer) {
        this.m_50332451(consumer, Registry.ITEM.getKey(this.f_08674088));
    }

    public void m_53696885(Consumer<C_23159014> consumer, String string) {
        Identifier identifier = Registry.ITEM.getKey(this.f_08674088);
        if (new Identifier(string).equals(identifier)) {
            throw new IllegalStateException("Shaped Recipe " + string + " should remove its 'save' argument");
        }

        this.m_50332451(consumer, new Identifier(string));
    }

    public void m_50332451(Consumer<C_23159014> consumer, Identifier identifier) {
        this.m_89718764(identifier);
        this.f_45785835
            .parentId(new Identifier("recipes/root"))
            .criterion("has_the_recipe", new RecipeUnlockedTrigger.Instance(identifier))
            .rewards(AdvancementRewards.Builder.recipe(identifier))
            .strategy(RequirementsStrategy.OR);
        consumer.accept(
            new C_16925493.C_40899150(
                identifier,
                this.f_08674088,
                this.f_60397753,
                this.f_52717472 == null ? "" : this.f_52717472,
                this.f_59517031,
                this.f_24033314,
                this.f_45785835,
                new Identifier(identifier.getNamespace(), "recipes/" + this.f_08674088.getCreativeModeTab().getRecipeFolderName() + "/" + identifier.getPath())
            )
        );
    }

    private void m_89718764(Identifier identifier) {
        if (this.f_59517031.isEmpty()) {
            throw new IllegalStateException("No pattern is defined for shaped recipe " + identifier + "!");
        }

        Set<Character> set = Sets.newHashSet(this.f_24033314.keySet());
        set.remove(' ');

        for (String string : this.f_59517031) {
            for (int i = 0; i < string.length(); i++) {
                char c = string.charAt(i);
                if (!this.f_24033314.containsKey(c) && c != ' ') {
                    throw new IllegalStateException("Pattern in recipe " + identifier + " uses undefined symbol '" + c + "'");
                }

                set.remove(c);
            }
        }

        if (!set.isEmpty()) {
            throw new IllegalStateException("Ingredients are defined but not used in pattern for recipe " + identifier);
        }

        if (this.f_59517031.size() == 1 && this.f_59517031.get(0).length() == 1) {
            throw new IllegalStateException("Shaped recipe " + identifier + " only takes in a single item - should it be a shapeless recipe instead?");
        }

        if (this.f_45785835.getCriteria().isEmpty()) {
            throw new IllegalStateException("No way of obtaining recipe " + identifier);
        }
    }

    class C_40899150 implements C_23159014 {
        private final Identifier f_25059956;
        private final Item f_31532764;
        private final int f_37830553;
        private final String f_36996676;
        private final List<String> f_82825041;
        private final Map<Character, Ingredient> f_31794078;
        private final Advancement.Builder f_13156122;
        private final Identifier f_20783334;

        public C_40899150(
            Identifier identifier,
            Item item,
            int i,
            String string,
            List<String> list,
            Map<Character, Ingredient> map,
            Advancement.Builder builder,
            Identifier identifier2
        ) {
            this.f_25059956 = identifier;
            this.f_31532764 = item;
            this.f_37830553 = i;
            this.f_36996676 = string;
            this.f_82825041 = list;
            this.f_31794078 = map;
            this.f_13156122 = builder;
            this.f_20783334 = identifier2;
        }

        @Override
        public void m_13901626(JsonObject jsonObject) {
            if (!this.f_36996676.isEmpty()) {
                jsonObject.addProperty("group", this.f_36996676);
            }

            JsonArray jsonArray = new JsonArray();

            for (String string : this.f_82825041) {
                jsonArray.add(string);
            }

            jsonObject.add("pattern", jsonArray);
            JsonObject jsonObject2 = new JsonObject();

            for (Entry<Character, Ingredient> entry : this.f_31794078.entrySet()) {
                jsonObject2.add(String.valueOf(entry.getKey()), entry.getValue().toJson());
            }

            jsonObject.add("key", jsonObject2);
            JsonObject jsonObject3 = new JsonObject();
            jsonObject3.addProperty("item", Registry.ITEM.getKey(this.f_31532764).toString());
            if (this.f_37830553 > 1) {
                jsonObject3.addProperty("count", this.f_37830553);
            }

            jsonObject.add("result", jsonObject3);
        }

        @Override
        public RecipeSerializers<?> m_03606002() {
            return RecipeSerializers.SHAPED_RECIPE;
        }

        @Override
        public Identifier m_80989661() {
            return this.f_25059956;
        }

        @Nullable
        @Override
        public JsonObject m_38911806() {
            return this.f_13156122.toJson();
        }

        @Nullable
        @Override
        public Identifier m_66233363() {
            return this.f_20783334;
        }
    }
}


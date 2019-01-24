package net.minecraft.unmapped;

import com.google.gson.JsonObject;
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
import net.minecraft.util.registry.Registry;

public class C_3234215 {
    private final Item f_6472913;
    private final Ingredient f_8879656;
    private final int f_5562073;
    private final Advancement.Builder f_9526649 = Advancement.Builder.create();
    private String f_6100077;
    private final RecipeSerializers<?> f_7508881;

    public C_3234215(RecipeSerializers<?> recipeSerializers, Ingredient ingredient, ItemLike itemLike, int i) {
        this.f_7508881 = recipeSerializers;
        this.f_6472913 = itemLike.asItem();
        this.f_8879656 = ingredient;
        this.f_5562073 = i;
    }

    public static C_3234215 m_6980261(Ingredient ingredient, ItemLike itemLike) {
        return new C_3234215(RecipeSerializers.STONECUTTER, ingredient, itemLike, 1);
    }

    public static C_3234215 m_7942148(Ingredient ingredient, ItemLike itemLike, int i) {
        return new C_3234215(RecipeSerializers.STONECUTTER, ingredient, itemLike, i);
    }

    public C_3234215 m_2992599(String string, CriterionTriggerInstance criterionTriggerInstance) {
        this.f_9526649.criterion(string, criterionTriggerInstance);
        return this;
    }

    public void m_9541290(Consumer<C_3539396> consumer, String string) {
        Identifier identifier = Registry.ITEM.getKey(this.f_6472913);
        if (new Identifier(string).equals(identifier)) {
            throw new IllegalStateException("Single Item Recipe " + string + " should remove its 'save' argument");
        }

        this.m_4361780(consumer, new Identifier(string));
    }

    public void m_4361780(Consumer<C_3539396> consumer, Identifier identifier) {
        this.m_6842837(identifier);
        this.f_9526649
            .parentId(new Identifier("recipes/root"))
            .criterion("has_the_recipe", new RecipeUnlockedTrigger.Instance(identifier))
            .rewards(AdvancementRewards.Builder.recipe(identifier))
            .strategy(RequirementsStrategy.OR);
        consumer.accept(
            new C_3234215.C_1862588(
                identifier,
                this.f_7508881,
                this.f_6100077 == null ? "" : this.f_6100077,
                this.f_8879656,
                this.f_6472913,
                this.f_5562073,
                this.f_9526649,
                new Identifier(identifier.getNamespace(), "recipes/" + this.f_6472913.getCreativeModeTab().getRecipeFolderName() + "/" + identifier.getPath())
            )
        );
    }

    private void m_6842837(Identifier identifier) {
        if (this.f_9526649.getCriteria().isEmpty()) {
            throw new IllegalStateException("No way of obtaining recipe " + identifier);
        }
    }

    public static class C_1862588 implements C_3539396 {
        private final Identifier f_9488065;
        private final String f_1705526;
        private final Ingredient f_7719984;
        private final Item f_3870773;
        private final int f_0633130;
        private final Advancement.Builder f_9567901;
        private final Identifier f_7592586;
        private final RecipeSerializers<?> f_7136777;

        public C_1862588(
            Identifier identifier,
            RecipeSerializers<?> recipeSerializers,
            String string,
            Ingredient ingredient,
            Item item,
            int i,
            Advancement.Builder builder,
            Identifier identifier2
        ) {
            this.f_9488065 = identifier;
            this.f_7136777 = recipeSerializers;
            this.f_1705526 = string;
            this.f_7719984 = ingredient;
            this.f_3870773 = item;
            this.f_0633130 = i;
            this.f_9567901 = builder;
            this.f_7592586 = identifier2;
        }

        @Override
        public void m_4348867(JsonObject jsonObject) {
            if (!this.f_1705526.isEmpty()) {
                jsonObject.addProperty("group", this.f_1705526);
            }

            jsonObject.add("ingredient", this.f_7719984.toJson());
            jsonObject.addProperty("result", Registry.ITEM.getKey(this.f_3870773).toString());
            jsonObject.addProperty("count", this.f_0633130);
        }

        @Override
        public Identifier m_9683583() {
            return this.f_9488065;
        }

        @Override
        public RecipeSerializers<?> m_0270947() {
            return this.f_7136777;
        }

        @Nullable
        @Override
        public JsonObject m_3561945() {
            return this.f_9567901.toJson();
        }

        @Nullable
        @Override
        public Identifier m_6423619() {
            return this.f_7592586;
        }
    }
}


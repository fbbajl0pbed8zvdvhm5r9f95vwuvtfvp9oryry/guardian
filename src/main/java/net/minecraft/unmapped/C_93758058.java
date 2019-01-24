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

public class C_93758058 {
    private final Item f_38246494;
    private final Ingredient f_28789829;
    private final int f_05294523;
    private final Advancement.Builder f_41594796 = Advancement.Builder.create();
    private String f_53116410;
    private final RecipeSerializers<?> f_77401973;

    public C_93758058(RecipeSerializers<?> recipeSerializers, Ingredient ingredient, ItemLike itemLike, int i) {
        this.f_77401973 = recipeSerializers;
        this.f_38246494 = itemLike.asItem();
        this.f_28789829 = ingredient;
        this.f_05294523 = i;
    }

    public static C_93758058 m_05071778(Ingredient ingredient, ItemLike itemLike) {
        return new C_93758058(RecipeSerializers.STONECUTTER, ingredient, itemLike, 1);
    }

    public static C_93758058 m_21186597(Ingredient ingredient, ItemLike itemLike, int i) {
        return new C_93758058(RecipeSerializers.STONECUTTER, ingredient, itemLike, i);
    }

    public C_93758058 m_47554903(String string, CriterionTriggerInstance criterionTriggerInstance) {
        this.f_41594796.criterion(string, criterionTriggerInstance);
        return this;
    }

    public void m_93021517(Consumer<C_23159014> consumer, String string) {
        Identifier identifier = Registry.ITEM.getKey(this.f_38246494);
        if (new Identifier(string).equals(identifier)) {
            throw new IllegalStateException("Single Item Recipe " + string + " should remove its 'save' argument");
        }

        this.m_06336089(consumer, new Identifier(string));
    }

    public void m_06336089(Consumer<C_23159014> consumer, Identifier identifier) {
        this.m_86131796(identifier);
        this.f_41594796
            .parentId(new Identifier("recipes/root"))
            .criterion("has_the_recipe", new RecipeUnlockedTrigger.Instance(identifier))
            .rewards(AdvancementRewards.Builder.recipe(identifier))
            .strategy(RequirementsStrategy.OR);
        consumer.accept(
            new C_93758058.C_88525516(
                identifier,
                this.f_77401973,
                this.f_53116410 == null ? "" : this.f_53116410,
                this.f_28789829,
                this.f_38246494,
                this.f_05294523,
                this.f_41594796,
                new Identifier(identifier.getNamespace(), "recipes/" + this.f_38246494.getCreativeModeTab().getRecipeFolderName() + "/" + identifier.getPath())
            )
        );
    }

    private void m_86131796(Identifier identifier) {
        if (this.f_41594796.getCriteria().isEmpty()) {
            throw new IllegalStateException("No way of obtaining recipe " + identifier);
        }
    }

    public static class C_88525516 implements C_23159014 {
        private final Identifier f_71854562;
        private final String f_94833901;
        private final Ingredient f_99379571;
        private final Item f_20696452;
        private final int f_97345925;
        private final Advancement.Builder f_23140620;
        private final Identifier f_82103623;
        private final RecipeSerializers<?> f_70079933;

        public C_88525516(
            Identifier identifier,
            RecipeSerializers<?> recipeSerializers,
            String string,
            Ingredient ingredient,
            Item item,
            int i,
            Advancement.Builder builder,
            Identifier identifier2
        ) {
            this.f_71854562 = identifier;
            this.f_70079933 = recipeSerializers;
            this.f_94833901 = string;
            this.f_99379571 = ingredient;
            this.f_20696452 = item;
            this.f_97345925 = i;
            this.f_23140620 = builder;
            this.f_82103623 = identifier2;
        }

        @Override
        public void m_13901626(JsonObject jsonObject) {
            if (!this.f_94833901.isEmpty()) {
                jsonObject.addProperty("group", this.f_94833901);
            }

            jsonObject.add("ingredient", this.f_99379571.toJson());
            jsonObject.addProperty("result", Registry.ITEM.getKey(this.f_20696452).toString());
            jsonObject.addProperty("count", this.f_97345925);
        }

        @Override
        public Identifier m_80989661() {
            return this.f_71854562;
        }

        @Override
        public RecipeSerializers<?> m_03606002() {
            return this.f_70079933;
        }

        @Nullable
        @Override
        public JsonObject m_38911806() {
            return this.f_23140620.toJson();
        }

        @Nullable
        @Override
        public Identifier m_66233363() {
            return this.f_82103623;
        }
    }
}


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
import net.minecraft.item.Item;
import net.minecraft.item.ItemLike;
import net.minecraft.resource.Identifier;
import net.minecraft.util.registry.Registry;

public class C_01079313 {
    private final Item f_64811144;
    private final Ingredient f_39193625;
    private final float f_63371414;
    private final int f_92253769;
    private final Advancement.Builder f_77036383 = Advancement.Builder.create();
    private String f_16783884;

    public C_01079313(Ingredient ingredient, ItemLike itemLike, float f, int i) {
        this.f_64811144 = itemLike.asItem();
        this.f_39193625 = ingredient;
        this.f_63371414 = f;
        this.f_92253769 = i;
    }

    public static C_01079313 m_93051507(Ingredient ingredient, ItemLike itemLike, float f, int i) {
        return new C_01079313(ingredient, itemLike, f, i);
    }

    public C_01079313 m_12389717(String string, CriterionTriggerInstance criterionTriggerInstance) {
        this.f_77036383.criterion(string, criterionTriggerInstance);
        return this;
    }

    public void m_66499839(Consumer<C_23159014> consumer, String string, String string2) {
        Identifier identifier = Registry.ITEM.getKey(this.f_64811144);
        Identifier identifier2 = new Identifier(string + string2);
        if (identifier2.equals(identifier)) {
            throw new IllegalStateException("Recipe " + identifier2 + " should remove its 'save' argument");
        }

        this.m_07953382(identifier2);
        this.f_77036383
            .parentId(new Identifier("recipes/root"))
            .criterion("has_the_recipe", new RecipeUnlockedTrigger.Instance(identifier2))
            .rewards(AdvancementRewards.Builder.recipe(identifier2))
            .strategy(RequirementsStrategy.OR);
        consumer.accept(
            new C_01079313.C_90523874(
                identifier2,
                this.f_16783884 == null ? "" : this.f_16783884,
                this.f_39193625,
                this.f_64811144,
                this.f_63371414,
                this.f_92253769,
                this.f_77036383,
                new Identifier(
                    identifier2.getNamespace(), "recipes/" + this.f_64811144.getCreativeModeTab().getRecipeFolderName() + "/" + identifier2.getPath()
                ),
                string2
            )
        );
    }

    private void m_07953382(Identifier identifier) {
        if (this.f_77036383.getCriteria().isEmpty()) {
            throw new IllegalStateException("No way of obtaining recipe " + identifier);
        }
    }

    public static class C_90523874 implements C_23159014 {
        private final Identifier f_46280559;
        private final String f_96866391;
        private final Ingredient f_97177169;
        private final Item f_35616230;
        private final float f_06617404;
        private final int f_61769060;
        private final Advancement.Builder f_54374456;
        private final Identifier f_17829328;
        private final String f_22145628;

        public C_90523874(
            Identifier identifier,
            String string,
            Ingredient ingredient,
            Item item,
            float f,
            int i,
            Advancement.Builder builder,
            Identifier identifier2,
            String string2
        ) {
            this.f_46280559 = identifier;
            this.f_96866391 = string;
            this.f_97177169 = ingredient;
            this.f_35616230 = item;
            this.f_06617404 = f;
            this.f_61769060 = i;
            this.f_54374456 = builder;
            this.f_17829328 = identifier2;
            this.f_22145628 = string2;
        }

        @Override
        public JsonObject m_13901626() {
            JsonObject jsonObject = new JsonObject();
            jsonObject.addProperty("type", this.f_22145628);
            if (!this.f_96866391.isEmpty()) {
                jsonObject.addProperty("group", this.f_96866391);
            }

            jsonObject.add("ingredient", this.f_97177169.toJson());
            jsonObject.addProperty("result", Registry.ITEM.getKey(this.f_35616230).toString());
            jsonObject.addProperty("experience", this.f_06617404);
            jsonObject.addProperty("cookingtime", this.f_61769060);
            return jsonObject;
        }

        @Override
        public Identifier m_80989661() {
            return this.f_46280559;
        }

        @Nullable
        @Override
        public JsonObject m_38911806() {
            return this.f_54374456.toJson();
        }

        @Nullable
        @Override
        public Identifier m_66233363() {
            return this.f_17829328;
        }
    }
}


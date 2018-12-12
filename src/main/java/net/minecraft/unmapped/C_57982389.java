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

public class C_57982389 {
    private final Item f_06340943;
    private final Ingredient f_87923120;
    private final float f_08356187;
    private final int f_12653673;
    private final Advancement.Builder f_41859088 = Advancement.Builder.create();
    private String f_91933725;

    public C_57982389(Ingredient ingredient, ItemLike itemLike, float f, int i) {
        this.f_06340943 = itemLike.asItem();
        this.f_87923120 = ingredient;
        this.f_08356187 = f;
        this.f_12653673 = i;
    }

    public static C_57982389 m_69026004(Ingredient ingredient, ItemLike itemLike, float f, int i) {
        return new C_57982389(ingredient, itemLike, f, i);
    }

    public C_57982389 m_54759899(String string, CriterionTriggerInstance criterionTriggerInstance) {
        this.f_41859088.criterion(string, criterionTriggerInstance);
        return this;
    }

    public void m_54975656(Consumer<C_23159014> consumer, String string) {
        Identifier identifier = Registry.ITEM.getKey(this.f_06340943);
        if (new Identifier(string).equals(identifier)) {
            throw new IllegalStateException("Blasting Recipe " + string + " should remove its 'save' argument");
        }

        this.m_92007929(consumer, new Identifier(string));
    }

    public void m_92007929(Consumer<C_23159014> consumer, Identifier identifier) {
        this.m_30021776(identifier);
        this.f_41859088
            .parentId(new Identifier("recipes/root"))
            .criterion("has_the_recipe", new RecipeUnlockedTrigger.Instance(identifier))
            .rewards(AdvancementRewards.Builder.recipe(identifier))
            .strategy(RequirementsStrategy.OR);
        consumer.accept(
            new C_57982389.C_59315290(
                identifier,
                this.f_91933725 == null ? "" : this.f_91933725,
                this.f_87923120,
                this.f_06340943,
                this.f_08356187,
                this.f_12653673,
                this.f_41859088,
                new Identifier(identifier.getNamespace(), "recipes/" + this.f_06340943.getCreativeModeTab().getRecipeFolderName() + "/" + identifier.getPath())
            )
        );
    }

    private void m_30021776(Identifier identifier) {
        if (this.f_41859088.getCriteria().isEmpty()) {
            throw new IllegalStateException("No way of obtaining recipe " + identifier);
        }
    }

    public static class C_59315290 implements C_23159014 {
        private final Identifier f_94510795;
        private final String f_32538559;
        private final Ingredient f_08368018;
        private final Item f_66471644;
        private final float f_06592323;
        private final int f_29585315;
        private final Advancement.Builder f_65474648;
        private final Identifier f_44460420;

        public C_59315290(
            Identifier identifier, String string, Ingredient ingredient, Item item, float f, int i, Advancement.Builder builder, Identifier identifier2
        ) {
            this.f_94510795 = identifier;
            this.f_32538559 = string;
            this.f_08368018 = ingredient;
            this.f_66471644 = item;
            this.f_06592323 = f;
            this.f_29585315 = i;
            this.f_65474648 = builder;
            this.f_44460420 = identifier2;
        }

        @Override
        public JsonObject m_13901626() {
            JsonObject jsonObject = new JsonObject();
            jsonObject.addProperty("type", "blasting");
            if (!this.f_32538559.isEmpty()) {
                jsonObject.addProperty("group", this.f_32538559);
            }

            jsonObject.add("ingredient", this.f_08368018.toJson());
            jsonObject.addProperty("result", Registry.ITEM.getKey(this.f_66471644).toString());
            jsonObject.addProperty("experience", this.f_06592323);
            jsonObject.addProperty("cookingtime", this.f_29585315);
            return jsonObject;
        }

        @Override
        public Identifier m_80989661() {
            return this.f_94510795;
        }

        @Nullable
        @Override
        public JsonObject m_38911806() {
            return this.f_65474648.toJson();
        }

        @Nullable
        @Override
        public Identifier m_66233363() {
            return this.f_44460420;
        }
    }
}


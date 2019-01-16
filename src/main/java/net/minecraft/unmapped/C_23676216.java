package net.minecraft.unmapped;

import com.google.common.collect.Lists;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import java.util.List;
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

public class C_23676216 {
    private static final Logger f_56830466 = LogManager.getLogger();
    private final Item f_53405526;
    private final int f_07766790;
    private final List<Ingredient> f_54954590 = Lists.newArrayList();
    private final Advancement.Builder f_16731330 = Advancement.Builder.create();
    private String f_91949435;

    public C_23676216(ItemLike itemLike, int i) {
        this.f_53405526 = itemLike.asItem();
        this.f_07766790 = i;
    }

    public static C_23676216 m_70851175(ItemLike itemLike) {
        return new C_23676216(itemLike, 1);
    }

    public static C_23676216 m_31130411(ItemLike itemLike, int i) {
        return new C_23676216(itemLike, i);
    }

    public C_23676216 m_43504281(Tag<Item> tag) {
        return this.m_82052981(Ingredient.of(tag));
    }

    public C_23676216 m_79935164(ItemLike itemLike) {
        return this.m_84936714(itemLike, 1);
    }

    public C_23676216 m_84936714(ItemLike itemLike, int i) {
        for (int j = 0; j < i; j++) {
            this.m_82052981(Ingredient.of(itemLike));
        }

        return this;
    }

    public C_23676216 m_82052981(Ingredient ingredient) {
        return this.m_02275348(ingredient, 1);
    }

    public C_23676216 m_02275348(Ingredient ingredient, int i) {
        for (int j = 0; j < i; j++) {
            this.f_54954590.add(ingredient);
        }

        return this;
    }

    public C_23676216 m_88974789(String string, CriterionTriggerInstance criterionTriggerInstance) {
        this.f_16731330.criterion(string, criterionTriggerInstance);
        return this;
    }

    public C_23676216 m_44859339(String string) {
        this.f_91949435 = string;
        return this;
    }

    public void m_42333484(Consumer<C_23159014> consumer) {
        this.m_84732053(consumer, Registry.ITEM.getKey(this.f_53405526));
    }

    public void m_55464935(Consumer<C_23159014> consumer, String string) {
        Identifier identifier = Registry.ITEM.getKey(this.f_53405526);
        if (new Identifier(string).equals(identifier)) {
            throw new IllegalStateException("Shapeless Recipe " + string + " should remove its 'save' argument");
        }

        this.m_84732053(consumer, new Identifier(string));
    }

    public void m_84732053(Consumer<C_23159014> consumer, Identifier identifier) {
        this.m_04509023(identifier);
        this.f_16731330
            .parentId(new Identifier("recipes/root"))
            .criterion("has_the_recipe", new RecipeUnlockedTrigger.Instance(identifier))
            .rewards(AdvancementRewards.Builder.recipe(identifier))
            .strategy(RequirementsStrategy.OR);
        consumer.accept(
            new C_23676216.C_62046076(
                identifier,
                this.f_53405526,
                this.f_07766790,
                this.f_91949435 == null ? "" : this.f_91949435,
                this.f_54954590,
                this.f_16731330,
                new Identifier(identifier.getNamespace(), "recipes/" + this.f_53405526.getCreativeModeTab().getRecipeFolderName() + "/" + identifier.getPath())
            )
        );
    }

    private void m_04509023(Identifier identifier) {
        if (this.f_16731330.getCriteria().isEmpty()) {
            throw new IllegalStateException("No way of obtaining recipe " + identifier);
        }
    }

    public static class C_62046076 implements C_23159014 {
        private final Identifier f_43364600;
        private final Item f_04497380;
        private final int f_20361843;
        private final String f_60164704;
        private final List<Ingredient> f_65387022;
        private final Advancement.Builder f_39325438;
        private final Identifier f_52022775;

        public C_62046076(Identifier identifier, Item item, int i, String string, List<Ingredient> list, Advancement.Builder builder, Identifier identifier2) {
            this.f_43364600 = identifier;
            this.f_04497380 = item;
            this.f_20361843 = i;
            this.f_60164704 = string;
            this.f_65387022 = list;
            this.f_39325438 = builder;
            this.f_52022775 = identifier2;
        }

        @Override
        public void m_13901626(JsonObject jsonObject) {
            if (!this.f_60164704.isEmpty()) {
                jsonObject.addProperty("group", this.f_60164704);
            }

            JsonArray jsonArray = new JsonArray();

            for (Ingredient ingredient : this.f_65387022) {
                jsonArray.add(ingredient.toJson());
            }

            jsonObject.add("ingredients", jsonArray);
            JsonObject jsonObject2 = new JsonObject();
            jsonObject2.addProperty("item", Registry.ITEM.getKey(this.f_04497380).toString());
            if (this.f_20361843 > 1) {
                jsonObject2.addProperty("count", this.f_20361843);
            }

            jsonObject.add("result", jsonObject2);
        }

        @Override
        public RecipeSerializers<?> m_03606002() {
            return RecipeSerializers.SHAPELESS_RECIPE;
        }

        @Override
        public Identifier m_80989661() {
            return this.f_43364600;
        }

        @Nullable
        @Override
        public JsonObject m_38911806() {
            return this.f_39325438.toJson();
        }

        @Nullable
        @Override
        public Identifier m_66233363() {
            return this.f_52022775;
        }
    }
}


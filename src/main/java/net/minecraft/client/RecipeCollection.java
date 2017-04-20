package net.minecraft.client;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.Map.Entry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.crafting.CraftingManager;
import net.minecraft.crafting.recipe.Recipe;
import net.minecraft.item.ItemStack;
import net.minecraft.resource.Identifier;
import net.minecraft.unmapped.C_38822792;

@Environment(EnvType.CLIENT)
public class RecipeCollection implements Comparable<RecipeCollection> {
    private List<ItemStack> f_66953468 = Lists.newArrayList();
    private Map<Recipe, Boolean> f_82576463 = Maps.newHashMap();
    private boolean f_92129340;
    private List<Identifier> f_59170646 = Lists.newArrayList();
    private int f_20506569;

    public List<ItemStack> m_49283097() {
        return this.f_66953468;
    }

    public int m_20601995() {
        return this.f_82576463.size();
    }

    public Map<Recipe, Boolean> m_25069341() {
        return this.f_82576463;
    }

    public boolean m_10611987() {
        return this.f_92129340;
    }

    public void m_85772385(boolean bl) {
        this.f_92129340 = bl;
    }

    public List<Identifier> m_28401639() {
        return this.f_59170646;
    }

    public ItemStack m_64858846() {
        if (this.f_66953468.size() > 1) {
            int i = this.f_20506569++;
            if (this.f_20506569 >= this.f_66953468.size()) {
                this.f_20506569 = 0;
            }

            return this.f_66953468.get(i);
        } else {
            return this.f_66953468.get(0);
        }
    }

    public void m_44543870(Recipe recipe, boolean bl) {
        this.f_82576463.put(recipe, false);
        if (!bl) {
            this.f_59170646.add(recipe.getLocation());
        }

        if (this.f_66953468.isEmpty()
            || !this.f_66953468.contains(recipe.getResult())
                && !this.f_66953468.isEmpty()
                && !CraftingManager.m_79338785(this.f_66953468.get(0), recipe.getResult())) {
            this.f_66953468.add(recipe.getResult());
        }
    }

    public RecipeCollection m_60232825() {
        TreeMap<Recipe, Boolean> treeMap = Maps.newTreeMap(new C_38822792());
        treeMap.putAll(this.f_82576463);
        this.f_82576463.clear();

        for (Entry<Recipe, Boolean> entry : treeMap.entrySet()) {
            if (entry.getValue()) {
                this.f_82576463.put(entry.getKey(), entry.getValue());
            }
        }

        for (Entry<Recipe, Boolean> entry2 : treeMap.entrySet()) {
            if (!entry2.getValue()) {
                this.f_82576463.put(entry2.getKey(), entry2.getValue());
            }
        }

        return this;
    }

    public RecipeCollection m_00874544() {
        Map<Recipe, Boolean> map = Maps.newLinkedHashMap();
        map.putAll(this.f_82576463);
        RecipeCollection recipeCollection = new RecipeCollection();
        recipeCollection.f_82576463 = map;
        recipeCollection.f_59170646 = Lists.newArrayList(this.f_59170646);
        recipeCollection.f_92129340 = this.f_92129340;
        recipeCollection.f_66953468 = Lists.newArrayList(this.f_66953468);
        return recipeCollection;
    }

    public int compareTo(RecipeCollection recipeCollection) {
        return this.f_66953468.get(0).getItem().getTranslationKey().compareTo(recipeCollection.m_49283097().get(0).getItem().getTranslationKey());
    }
}


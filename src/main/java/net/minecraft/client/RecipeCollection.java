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
import net.minecraft.unmapped.C_7460620;

@Environment(EnvType.CLIENT)
public class RecipeCollection implements Comparable<RecipeCollection> {
    private List<ItemStack> f_9522726 = Lists.newArrayList();
    private Map<Recipe, Boolean> f_2715407 = Maps.newHashMap();
    private boolean f_4836173;
    private List<Identifier> f_7605822 = Lists.newArrayList();
    private int f_2683559;

    public List<ItemStack> m_3119197() {
        return this.f_9522726;
    }

    public int m_4537944() {
        return this.f_2715407.size();
    }

    public Map<Recipe, Boolean> m_4532853() {
        return this.f_2715407;
    }

    public boolean m_2841710() {
        return this.f_4836173;
    }

    public void m_8245161(boolean bl) {
        this.f_4836173 = bl;
    }

    public List<Identifier> m_5219683() {
        return this.f_7605822;
    }

    public ItemStack m_8524898() {
        if (this.f_9522726.size() > 1) {
            int i = this.f_2683559++;
            if (this.f_2683559 >= this.f_9522726.size()) {
                this.f_2683559 = 0;
            }

            return this.f_9522726.get(i);
        } else {
            return this.f_9522726.get(0);
        }
    }

    public void m_0853721(Recipe recipe, boolean bl) {
        this.f_2715407.put(recipe, false);
        if (!bl) {
            this.f_7605822.add(recipe.getLocation());
        }

        if (this.f_9522726.isEmpty()
            || !this.f_9522726.contains(recipe.getResult())
                && !this.f_9522726.isEmpty()
                && !CraftingManager.m_9667013(this.f_9522726.get(0), recipe.getResult())) {
            this.f_9522726.add(recipe.getResult());
        }
    }

    public RecipeCollection m_2485141() {
        TreeMap<Recipe, Boolean> treeMap = Maps.newTreeMap(new C_7460620());
        treeMap.putAll(this.f_2715407);
        this.f_2715407.clear();

        for (Entry<Recipe, Boolean> entry : treeMap.entrySet()) {
            if (entry.getValue()) {
                this.f_2715407.put(entry.getKey(), entry.getValue());
            }
        }

        for (Entry<Recipe, Boolean> entry2 : treeMap.entrySet()) {
            if (!entry2.getValue()) {
                this.f_2715407.put(entry2.getKey(), entry2.getValue());
            }
        }

        return this;
    }

    public RecipeCollection m_3738936() {
        Map<Recipe, Boolean> map = Maps.newLinkedHashMap();
        map.putAll(this.f_2715407);
        RecipeCollection recipeCollection = new RecipeCollection();
        recipeCollection.f_2715407 = map;
        recipeCollection.f_7605822 = Lists.newArrayList(this.f_7605822);
        recipeCollection.f_4836173 = this.f_4836173;
        recipeCollection.f_9522726 = Lists.newArrayList(this.f_9522726);
        return recipeCollection;
    }

    public int compareTo(RecipeCollection recipeCollection) {
        return this.f_9522726.get(0).getItem().getTranslationKey().compareTo(recipeCollection.m_3119197().get(0).getItem().getTranslationKey());
    }
}


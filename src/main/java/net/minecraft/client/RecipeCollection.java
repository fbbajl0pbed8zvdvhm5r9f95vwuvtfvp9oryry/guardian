package net.minecraft.client;

import com.google.common.collect.Lists;
import java.util.List;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.crafting.CraftingManager;
import net.minecraft.crafting.recipe.Recipe;
import net.minecraft.item.ItemStack;
import net.minecraft.item.StackedContents;

@Environment(EnvType.CLIENT)
public class RecipeCollection {
    private List<ItemStack> f_66953468 = Lists.newArrayList();
    private List<Recipe> f_39551513 = Lists.newArrayList();
    private List<Recipe> f_81273321 = Lists.newArrayList();
    private List<Recipe> f_59170646 = Lists.newArrayList();
    private int f_20506569;

    public List<ItemStack> m_49283097() {
        return this.f_66953468;
    }

    public int m_20601995() {
        return this.f_81273321.size();
    }

    public void m_85772385(Recipe recipe) {
        this.f_39551513.add(recipe);
    }

    public List<Recipe> m_68639197() {
        return this.f_39551513;
    }

    public List<Recipe> m_95202350() {
        return this.f_81273321;
    }

    @Nullable
    public Recipe m_16959597() {
        return this.f_81273321.isEmpty() ? null : this.f_81273321.get(0);
    }

    public boolean m_10611987() {
        return !this.f_39551513.isEmpty();
    }

    public List<Recipe> m_28401639() {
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
        this.f_81273321.add(recipe);
        if (bl) {
            this.f_59170646.add(recipe);
        }

        if (this.f_66953468.isEmpty()
            || !this.f_66953468.contains(recipe.getResult())
                && !this.f_66953468.isEmpty()
                && !CraftingManager.m_79338785(this.f_66953468.get(0), recipe.getResult())) {
            this.f_66953468.add(recipe.getResult());
        }
    }

    public void m_55400264(StackedContents stackedContents) {
        this.f_39551513.clear();

        for (Recipe recipe : this.f_81273321) {
            if (stackedContents.canCraft(recipe, null)) {
                this.f_39551513.add(recipe);
            }
        }
    }
}


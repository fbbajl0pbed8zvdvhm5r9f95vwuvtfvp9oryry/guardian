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
    private List<ItemStack> f_9522726 = Lists.newArrayList();
    private List<Recipe> f_0813324 = Lists.newArrayList();
    private List<Recipe> f_6943281 = Lists.newArrayList();
    private List<Recipe> f_7605822 = Lists.newArrayList();
    private int f_2683559;

    public List<ItemStack> m_3119197() {
        return this.f_9522726;
    }

    public int m_4537944() {
        return this.f_6943281.size();
    }

    public void m_8245161(Recipe recipe) {
        this.f_0813324.add(recipe);
    }

    public List<Recipe> m_9117256() {
        return this.f_0813324;
    }

    public List<Recipe> m_9458892() {
        return this.f_6943281;
    }

    @Nullable
    public Recipe m_6810576() {
        return this.f_6943281.isEmpty() ? null : this.f_6943281.get(0);
    }

    public boolean m_2841710() {
        return !this.f_0813324.isEmpty();
    }

    public List<Recipe> m_5219683() {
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
        this.f_6943281.add(recipe);
        if (bl) {
            this.f_7605822.add(recipe);
        }

        if (this.f_9522726.isEmpty()
            || !this.f_9522726.contains(recipe.getResult())
                && !this.f_9522726.isEmpty()
                && !CraftingManager.m_9667013(this.f_9522726.get(0), recipe.getResult())) {
            this.f_9522726.add(recipe.getResult());
        }
    }

    public void m_4553054(StackedContents stackedContents) {
        this.f_0813324.clear();

        for (Recipe recipe : this.f_6943281) {
            if (stackedContents.canCraft(recipe, null)) {
                this.f_0813324.add(recipe);
            }
        }
    }
}


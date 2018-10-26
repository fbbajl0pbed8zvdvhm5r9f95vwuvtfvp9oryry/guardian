package net.minecraft.client.gui.toast;

import com.google.common.collect.Lists;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Blocks;
import net.minecraft.client.render.platform.Lighting;
import net.minecraft.client.renderer.system.GlStateManager;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.crafting.recipe.Recipe;
import net.minecraft.crafting.recipe.SmeltingRecipe;
import net.minecraft.item.ItemStack;

@Environment(EnvType.CLIENT)
public class RecipeToast implements Toast {
    private final List<Recipe> icons = Lists.newArrayList();
    private long animationTime;
    private boolean changed;

    public RecipeToast(Recipe recipe) {
        this.icons.add(recipe);
    }

    @Override
    public Toast.Visibility render(ToastGui toastGui, long l) {
        if (this.changed) {
            this.animationTime = l;
            this.changed = false;
        }

        if (this.icons.isEmpty()) {
            return Toast.Visibility.HIDE;
        }

        toastGui.getMinecraft().getTextureManager().bind(TOASTS_LOCATION);
        GlStateManager.m_38257475(1.0F, 1.0F, 1.0F);
        toastGui.drawTexture(0, 0, 0, 32, 160, 32);
        toastGui.getMinecraft().textRenderer.draw(I18n.translate("recipe.toast.title"), 30.0F, 7.0F, -11534256);
        toastGui.getMinecraft().textRenderer.draw(I18n.translate("recipe.toast.description"), 30.0F, 18.0F, -16777216);
        Lighting.turnOnGui();
        Recipe recipe = this.icons.get((int)(l / (5000L / this.icons.size()) % this.icons.size()));
        ItemStack itemStack;
        if (recipe instanceof SmeltingRecipe) {
            itemStack = new ItemStack(Blocks.FURNACE);
        } else {
            itemStack = new ItemStack(Blocks.CRAFTING_TABLE);
        }

        GlStateManager.m_55305366();
        GlStateManager.m_77345436(0.6F, 0.6F, 1.0F);
        toastGui.getMinecraft().getItemRenderer().renderGuiItem(null, itemStack, 3, 3);
        GlStateManager.m_23590488();
        toastGui.getMinecraft().getItemRenderer().renderGuiItem(null, recipe.getResult(), 8, 8);
        return l - this.animationTime >= 5000L ? Toast.Visibility.HIDE : Toast.Visibility.SHOW;
    }

    public void addIcon(Recipe recipe) {
        if (this.icons.add(recipe)) {
            this.changed = true;
        }
    }

    public static void addOrUpdate(ToastGui toastGui, Recipe recipe) {
        RecipeToast recipeToast = toastGui.get(RecipeToast.class, NONE);
        if (recipeToast == null) {
            toastGui.add(new RecipeToast(recipe));
        } else {
            recipeToast.addIcon(recipe);
        }
    }
}


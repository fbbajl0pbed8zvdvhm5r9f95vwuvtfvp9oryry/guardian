package net.minecraft.client.gui.toast;

import com.google.common.collect.Lists;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.platform.Lighting;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.crafting.recipe.Recipe;
import net.minecraft.item.ItemStack;

@Environment(EnvType.CLIENT)
public class RecipeToast implements Toast {
    private final List<ItemStack> icons = Lists.newArrayList();
    private long animationTime;
    private boolean changed;

    public RecipeToast(ItemStack itemStack) {
        this.icons.add(itemStack);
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
        GlStateManager.color3f(1.0F, 1.0F, 1.0F);
        toastGui.drawTexture(0, 0, 0, 32, 160, 32);
        toastGui.getMinecraft().textRenderer.draw(I18n.translate("recipe.toast.title"), 30, 7, -11534256);
        toastGui.getMinecraft().textRenderer.draw(I18n.translate("recipe.toast.description"), 30, 18, -16777216);
        Lighting.turnOnGui();
        toastGui.getMinecraft().getItemRenderer().renderGuiItem(null, this.icons.get((int)(l / (5000L / this.icons.size()) % this.icons.size())), 8, 8);
        return l - this.animationTime >= 5000L ? Toast.Visibility.HIDE : Toast.Visibility.SHOW;
    }

    public void addIcon(ItemStack itemStack) {
        if (this.icons.add(itemStack)) {
            this.changed = true;
        }
    }

    public static void addOrUpdate(ToastGui toastGui, Recipe recipe) {
        RecipeToast recipeToast = toastGui.get(RecipeToast.class, NONE);
        if (recipeToast == null) {
            toastGui.add(new RecipeToast(recipe.getResult()));
        } else {
            recipeToast.addIcon(recipe.getResult());
        }
    }
}


package net.minecraft;

import com.google.common.collect.Lists;
import com.mojang.blaze3d.platform.GlStateManager;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.DiffuseLighting;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.item.ItemStack;
import net.minecraft.recipe.RecipeType;

@Environment(EnvType.CLIENT)
public class class_3259 implements class_3262 {
    private final List<ItemStack> field_15903 = Lists.newArrayList();
    private long field_15904;
    private boolean field_15905;

    public class_3259(ItemStack itemStack) {
        this.field_15903.add(itemStack);
    }

    @Override
    public class_3262.class_3263 method_14486(class_3264 drawableHelper, long l) {
        if (this.field_15905) {
            this.field_15904 = l;
            this.field_15905 = false;
        }

        if (this.field_15903.isEmpty()) {
            return class_3262.class_3263.HIDE;
        }

        drawableHelper.method_14494().getTextureManager().bindTexture(field_15914);
        GlStateManager.color(1.0F, 1.0F, 1.0F);
        drawableHelper.drawTexture(0, 0, 0, 32, 160, 32);
        drawableHelper.method_14494().textRenderer.draw(I18n.translate("recipe.toast.title"), 30, 7, -11534256);
        drawableHelper.method_14494().textRenderer.draw(I18n.translate("recipe.toast.description"), 30, 18, -16777216);
        DiffuseLighting.enable();
        drawableHelper.method_14494()
            .getItemRenderer()
            .method_10249(null, this.field_15903.get((int)(l / (5000L / this.field_15903.size()) % this.field_15903.size())), 8, 8);
        return l - this.field_15904 >= 5000L ? class_3262.class_3263.HIDE : class_3262.class_3263.SHOW;
    }

    public void method_14481(ItemStack itemStack) {
        if (this.field_15903.add(itemStack)) {
            this.field_15905 = true;
        }
    }

    public static void method_14482(class_3264 drawableHelper, RecipeType recipeType) {
        class_3259 lvt2 = drawableHelper.method_14493(class_3259.class, field_15915);
        if (lvt2 == null) {
            drawableHelper.method_14491(new class_3259(recipeType.getOutput()));
        } else {
            lvt2.method_14481(recipeType.getOutput());
        }
    }
}


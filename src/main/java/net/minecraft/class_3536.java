package net.minecraft;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.recipe.RecipeType;
import net.minecraft.screen.ScreenHandler;

public abstract class class_3536 extends ScreenHandler {
    public abstract void method_15978(class_3175 var1);

    public abstract void method_15980();

    public abstract boolean method_15979(RecipeType recipeType);

    public abstract int method_15981();

    public abstract int method_15982();

    public abstract int method_15983();

    @Environment(EnvType.CLIENT)
    public abstract int method_15984();
}


package net.minecraft.client.gui.screens.recipebook;

import com.google.common.collect.Lists;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.stats.RecipeBook;
import net.minecraft.util.Mth;
import net.minecraft.world.inventory.RecipeBookMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;

@Environment(EnvType.CLIENT)
public class RecipeButton extends AbstractWidget {
    private static final ResourceLocation RECIPE_BOOK_LOCATION = new ResourceLocation("textures/gui/recipe_book.png");
    private static final float ANIMATION_TIME = 15.0F;
    private static final int BACKGROUND_SIZE = 25;
    public static final int TICKS_TO_SWAP = 30;
    private static final Component MORE_RECIPES_TOOLTIP = new TranslatableComponent("gui.recipebook.moreRecipes");
    private RecipeBookMenu<?> menu;
    private RecipeBook book;
    private RecipeCollection collection;
    private float time;
    private float animationTime;
    private int currentIndex;

    public RecipeButton() {
        super(0, 0, 25, 25, TextComponent.EMPTY);
    }

    public void init(RecipeCollection collection, RecipeBookPage recipeBookPage) {
        this.collection = collection;
        this.menu = (RecipeBookMenu<?>)recipeBookPage.getMinecraft().player.containerMenu;
        this.book = recipeBookPage.getRecipeBook();
        List<Recipe<?>> list = collection.getRecipes(this.book.isFiltering(this.menu));

        for (Recipe<?> recipe : list) {
            if (this.book.willHighlight(recipe)) {
                recipeBookPage.recipesShown(list);
                this.animationTime = 15.0F;
                break;
            }
        }
    }

    public RecipeCollection getCollection() {
        return this.collection;
    }

    public void setPosition(int x, int y) {
        this.x = x;
        this.y = y;
    }

    @Override
    public void renderButton(PoseStack poseStack, int mouseX, int mouseY, float partialTick) {
        if (!Screen.hasControlDown()) {
            this.time += partialTick;
        }

        Minecraft minecraft = Minecraft.getInstance();
        RenderSystem.setShader(GameRenderer::getPositionTexShader);
        RenderSystem.setShaderTexture(0, RECIPE_BOOK_LOCATION);
        int i = 29;
        if (!this.collection.hasCraftable()) {
            i += 25;
        }

        int j = 206;
        if (this.collection.getRecipes(this.book.isFiltering(this.menu)).size() > 1) {
            j += 25;
        }

        boolean bl = this.animationTime > 0.0F;
        PoseStack poseStack2 = RenderSystem.getModelViewStack();
        if (bl) {
            float f = 1.0F + 0.1F * (float)Math.sin(this.animationTime / 15.0F * (float) Math.PI);
            poseStack2.pushPose();
            poseStack2.translate(this.x + 8, this.y + 12, 0.0);
            poseStack2.scale(f, f, 1.0F);
            poseStack2.translate(-(this.x + 8), -(this.y + 12), 0.0);
            RenderSystem.applyModelViewMatrix();
            this.animationTime -= partialTick;
        }

        this.blit(poseStack, this.x, this.y, i, j, this.width, this.height);
        List<Recipe<?>> list = this.getOrderedRecipes();
        this.currentIndex = Mth.floor(this.time / 30.0F) % list.size();
        ItemStack itemStack = list.get(this.currentIndex).getResultItem();
        int k = 4;
        if (this.collection.hasSingleResultItem() && this.getOrderedRecipes().size() > 1) {
            minecraft.getItemRenderer().renderAndDecorateItem(itemStack, this.x + k + 1, this.y + k + 1, 0, 10);
            k--;
        }

        minecraft.getItemRenderer().renderAndDecorateFakeItem(itemStack, this.x + k, this.y + k);
        if (bl) {
            poseStack2.popPose();
            RenderSystem.applyModelViewMatrix();
        }
    }

    private List<Recipe<?>> getOrderedRecipes() {
        List<Recipe<?>> list = this.collection.getDisplayRecipes(true);
        if (!this.book.isFiltering(this.menu)) {
            list.addAll(this.collection.getDisplayRecipes(false));
        }

        return list;
    }

    public boolean isOnlyOption() {
        return this.getOrderedRecipes().size() == 1;
    }

    public Recipe<?> getRecipe() {
        List<Recipe<?>> list = this.getOrderedRecipes();
        return list.get(this.currentIndex);
    }

    public List<Component> getTooltipText(Screen screen) {
        ItemStack itemStack = this.getOrderedRecipes().get(this.currentIndex).getResultItem();
        List<Component> list = Lists.newArrayList(screen.getTooltipFromItem(itemStack));
        if (this.collection.getRecipes(this.book.isFiltering(this.menu)).size() > 1) {
            list.add(MORE_RECIPES_TOOLTIP);
        }

        return list;
    }

    @Override
    public void updateNarration(NarrationElementOutput narrationElementOutput) {
        ItemStack itemStack = this.getOrderedRecipes().get(this.currentIndex).getResultItem();
        narrationElementOutput.add(NarratedElementType.TITLE, new TranslatableComponent("narration.recipe", itemStack.getHoverName()));
        if (this.collection.getRecipes(this.book.isFiltering(this.menu)).size() > 1) {
            narrationElementOutput.add(
                NarratedElementType.USAGE,
                new TranslatableComponent("narration.button.usage.hovered"),
                new TranslatableComponent("narration.recipe.usage.more")
            );
        } else {
            narrationElementOutput.add(NarratedElementType.USAGE, new TranslatableComponent("narration.button.usage.hovered"));
        }
    }

    @Override
    public int getWidth() {
        return 25;
    }

    @Override
    protected boolean isValidClickButton(int button) {
        return button == 0 || button == 1;
    }
}


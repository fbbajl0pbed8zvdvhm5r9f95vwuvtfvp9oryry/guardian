package net.minecraft.client.gui.screens.recipebook;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.ClientRecipeBook;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.StateSwitchingButton;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.crafting.ExtendedRecipeBookCategory;
import net.minecraft.world.item.crafting.display.RecipeDisplayEntry;

@Environment(EnvType.CLIENT)
public class RecipeBookTabButton extends StateSwitchingButton {
    private static final WidgetSprites SPRITES = new WidgetSprites(
        Identifier.withDefaultNamespace("recipe_book/tab"), Identifier.withDefaultNamespace("recipe_book/tab_selected")
    );
    private final RecipeBookComponent.TabInfo tabInfo;
    private static final float ANIMATION_TIME = 15.0F;
    private float animationTime;

    public RecipeBookTabButton(final RecipeBookComponent.TabInfo tabInfo) {
        super(0, 0, 35, 27, false);
        this.tabInfo = tabInfo;
        this.initTextureValues(SPRITES);
    }

    public void startAnimation(final ClientRecipeBook recipeBook, final boolean isFiltering) {
        RecipeCollection.CraftableStatus recipesToShow = isFiltering ? RecipeCollection.CraftableStatus.CRAFTABLE : RecipeCollection.CraftableStatus.ANY;

        for (RecipeCollection recipeCollection : recipeBook.getCollection(this.tabInfo.category())) {
            for (RecipeDisplayEntry recipe : recipeCollection.getSelectedRecipes(recipesToShow)) {
                if (recipeBook.willHighlight(recipe.id())) {
                    this.animationTime = 15.0F;
                    return;
                }
            }
        }
    }

    @Override
    public void renderWidget(final GuiGraphics graphics, final int mouseX, final int mouseY, final float a) {
        if (this.sprites != null) {
            if (this.animationTime > 0.0F) {
                float squeeze = 1.0F + 0.1F * (float)Math.sin(this.animationTime / 15.0F * (float) Math.PI);
                graphics.pose().pushMatrix();
                graphics.pose().translate(this.getX() + 8, this.getY() + 12);
                graphics.pose().scale(1.0F, squeeze);
                graphics.pose().translate(-(this.getX() + 8), -(this.getY() + 12));
            }

            Identifier sprite = this.sprites.get(true, this.isStateTriggered);
            int xPos = this.getX();
            if (this.isStateTriggered) {
                xPos -= 2;
            }

            graphics.blitSprite(RenderPipelines.GUI_TEXTURED, sprite, xPos, this.getY(), this.width, this.height);
            this.renderIcon(graphics);
            if (this.animationTime > 0.0F) {
                graphics.pose().popMatrix();
                this.animationTime -= a;
            }
        }
    }

    private void renderIcon(final GuiGraphics graphics) {
        int moveLeft = this.isStateTriggered ? -2 : 0;
        if (this.tabInfo.secondaryIcon().isPresent()) {
            graphics.renderFakeItem(this.tabInfo.primaryIcon(), this.getX() + 3 + moveLeft, this.getY() + 5);
            graphics.renderFakeItem(this.tabInfo.secondaryIcon().get(), this.getX() + 14 + moveLeft, this.getY() + 5);
        } else {
            graphics.renderFakeItem(this.tabInfo.primaryIcon(), this.getX() + 9 + moveLeft, this.getY() + 5);
        }
    }

    public ExtendedRecipeBookCategory getCategory() {
        return this.tabInfo.category();
    }

    public boolean updateVisibility(final ClientRecipeBook book) {
        List<RecipeCollection> collections = book.getCollection(this.tabInfo.category());
        this.visible = false;

        for (RecipeCollection collection : collections) {
            if (collection.hasAnySelected()) {
                this.visible = true;
                break;
            }
        }

        return this.visible;
    }
}


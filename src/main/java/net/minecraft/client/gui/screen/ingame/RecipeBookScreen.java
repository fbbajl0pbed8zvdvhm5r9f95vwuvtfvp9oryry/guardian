package net.minecraft.client.gui.screen.ingame;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_11905;
import net.minecraft.class_11908;
import net.minecraft.class_11909;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.ScreenPos;
import net.minecraft.client.gui.screen.recipebook.RecipeBookProvider;
import net.minecraft.client.gui.screen.recipebook.RecipeBookWidget;
import net.minecraft.client.gui.widget.TexturedButtonWidget;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.recipe.display.RecipeDisplay;
import net.minecraft.screen.AbstractRecipeScreenHandler;
import net.minecraft.screen.slot.Slot;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.text.Text;

@Environment(EnvType.CLIENT)
public abstract class RecipeBookScreen<T extends AbstractRecipeScreenHandler> extends HandledScreen<T> implements RecipeBookProvider {
    private final RecipeBookWidget<?> recipeBook;
    private boolean narrow;

    public RecipeBookScreen(T handler, RecipeBookWidget<?> recipeBook, PlayerInventory inventory, Text title) {
        super(handler, inventory, title);
        this.recipeBook = recipeBook;
    }

    @Override
    protected void init() {
        super.init();
        this.narrow = this.width < 379;
        this.recipeBook.initialize(this.width, this.height, this.client, this.narrow);
        this.x = this.recipeBook.findLeftEdge(this.width, this.backgroundWidth);
        this.addRecipeBook();
    }

    protected abstract ScreenPos getRecipeBookButtonPos();

    private void addRecipeBook() {
        ScreenPos screenPos = this.getRecipeBookButtonPos();
        this.addDrawableChild(new TexturedButtonWidget(screenPos.x(), screenPos.y(), 20, 18, RecipeBookWidget.BUTTON_TEXTURES, button -> {
            this.recipeBook.toggleOpen();
            this.x = this.recipeBook.findLeftEdge(this.width, this.backgroundWidth);
            ScreenPos screenPosx = this.getRecipeBookButtonPos();
            button.setPosition(screenPosx.x(), screenPosx.y());
            this.onRecipeBookToggled();
        }));
        this.addSelectableChild(this.recipeBook);
    }

    protected void onRecipeBookToggled() {
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float deltaTicks) {
        if (this.recipeBook.isOpen() && this.narrow) {
            this.renderBackground(context, mouseX, mouseY, deltaTicks);
        } else {
            super.renderMain(context, mouseX, mouseY, deltaTicks);
        }

        context.createNewRootLayer();
        this.recipeBook.render(context, mouseX, mouseY, deltaTicks);
        context.createNewRootLayer();
        this.renderCursorStack(context, mouseX, mouseY);
        this.renderLetGoTouchStack(context);
        this.drawMouseoverTooltip(context, mouseX, mouseY);
        this.recipeBook.drawTooltip(context, mouseX, mouseY, this.focusedSlot);
    }

    @Override
    protected void drawSlots(DrawContext context) {
        super.drawSlots(context);
        this.recipeBook.drawGhostSlots(context, this.shouldAddPaddingToGhostResult());
    }

    protected boolean shouldAddPaddingToGhostResult() {
        return true;
    }

    @Override
    public boolean charTyped(class_11905 record) {
        return this.recipeBook.charTyped(record) ? true : super.charTyped(record);
    }

    @Override
    public boolean keyPressed(class_11908 record) {
        return this.recipeBook.keyPressed(record) ? true : super.keyPressed(record);
    }

    @Override
    public boolean mouseClicked(class_11909 record, boolean bl) {
        if (this.recipeBook.mouseClicked(record, bl)) {
            this.setFocused(this.recipeBook);
            return true;
        } else {
            return this.narrow && this.recipeBook.isOpen() ? true : super.mouseClicked(record, bl);
        }
    }

    @Override
    public boolean mouseDragged(class_11909 record, double d, double e) {
        return this.recipeBook.mouseDragged(record, d, e) ? true : super.mouseDragged(record, d, e);
    }

    @Override
    protected boolean isPointWithinBounds(int x, int y, int width, int height, double pointX, double pointY) {
        return (!this.narrow || !this.recipeBook.isOpen()) && super.isPointWithinBounds(x, y, width, height, pointX, pointY);
    }

    @Override
    protected boolean isClickOutsideBounds(double mouseX, double mouseY, int left, int top) {
        boolean bl = mouseX < left || mouseY < top || mouseX >= left + this.backgroundWidth || mouseY >= top + this.backgroundHeight;
        return this.recipeBook.isClickOutsideBounds(mouseX, mouseY, this.x, this.y, this.backgroundWidth, this.backgroundHeight) && bl;
    }

    @Override
    protected void onMouseClick(Slot slot, int slotId, int button, SlotActionType actionType) {
        super.onMouseClick(slot, slotId, button, actionType);
        this.recipeBook.onMouseClick(slot);
    }

    @Override
    public void handledScreenTick() {
        super.handledScreenTick();
        this.recipeBook.update();
    }

    @Override
    public void refreshRecipeBook() {
        this.recipeBook.refresh();
    }

    @Override
    public void onCraftFailed(RecipeDisplay display) {
        this.recipeBook.onCraftFailed(display);
    }
}


package net.minecraft.client.gui.screen.inventory.menu;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.recipebook.RecipeBookGui;
import net.minecraft.client.gui.recipebook.RecipeUpdateListener;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TexturedButtonWidget;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.entity.living.player.PlayerInventory;
import net.minecraft.inventory.menu.ActionType;
import net.minecraft.inventory.menu.CraftingTableMenu;
import net.minecraft.inventory.slot.InventorySlot;
import net.minecraft.resource.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class CraftingTableScreen extends InventoryMenuScreen implements RecipeUpdateListener {
    private static final Identifier MENU_LOCATION = new Identifier("textures/gui/container/crafting_table.png");
    private TexturedButtonWidget recipeBookButton;
    private final RecipeBookGui recipeBook = new RecipeBookGui();
    private boolean f_39130147;

    public CraftingTableScreen(PlayerInventory playerInventory, World world) {
        this(playerInventory, world, BlockPos.ORIGIN);
    }

    public CraftingTableScreen(PlayerInventory playerInventory, World world, BlockPos blockPos) {
        super(new CraftingTableMenu(playerInventory, world, blockPos));
    }

    @Override
    public void init() {
        super.init();
        this.f_39130147 = this.width < 379;
        this.recipeBook.init(this.width, this.height, this.minecraft, this.f_39130147, ((CraftingTableMenu)this.menu).inventory);
        this.x = this.recipeBook.updatePosition(this.f_39130147, this.width, this.backgroundWidth);
        this.recipeBookButton = new TexturedButtonWidget(10, this.x + 5, this.height / 2 - 49, 20, 18, 0, 168, 19, MENU_LOCATION);
        this.buttons.add(this.recipeBookButton);
    }

    @Override
    public void tick() {
        super.tick();
        this.recipeBook.tick();
    }

    @Override
    public void render(int i, int j, float f) {
        this.renderBackground();
        if (this.recipeBook.isGuiOpen() && this.f_39130147) {
            this.renderMenuBackground(f, i, j);
            this.recipeBook.render(i, j, f);
        } else {
            this.recipeBook.render(i, j, f);
            super.render(i, j, f);
            this.recipeBook.renderGhostRecipe(this.x, this.y, true, f);
        }

        this.renderTooltip(i, j);
        this.recipeBook.renderTooltip(this.x, this.y, i, j);
    }

    @Override
    protected void renderLabels(int i, int j) {
        this.textRenderer.draw(I18n.translate("container.crafting"), 28, 6, 4210752);
        this.textRenderer.draw(I18n.translate("container.inventory"), 8, this.backgroundHeight - 96 + 2, 4210752);
    }

    @Override
    protected void renderMenuBackground(float f, int i, int j) {
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        this.minecraft.getTextureManager().bind(MENU_LOCATION);
        int k = this.x;
        int l = (this.height - this.backgroundHeight) / 2;
        this.drawTexture(k, l, 0, 0, this.backgroundWidth, this.backgroundHeight);
    }

    @Override
    protected boolean isMouseInRegion(int i, int j, int k, int l, int m, int n) {
        return (!this.f_39130147 || !this.recipeBook.isGuiOpen()) && super.isMouseInRegion(i, j, k, l, m, n);
    }

    @Override
    protected void mouseClicked(int i, int j, int k) {
        if (!this.recipeBook.mouseClicked(i, j, k)) {
            if (!this.f_39130147 || !this.recipeBook.isGuiOpen()) {
                super.mouseClicked(i, j, k);
            }
        }
    }

    @Override
    protected boolean hasClickedOutside(int i, int j, int k, int l) {
        boolean bl = i < k || j < l || i >= k + this.backgroundWidth || j >= l + this.backgroundHeight;
        return this.recipeBook.hasClickedOutside(i, j, this.x, this.y, this.backgroundWidth, this.backgroundHeight) && bl;
    }

    @Override
    protected void buttonClicked(ButtonWidget buttonWidget) {
        if (buttonWidget.id == 10) {
            this.recipeBook.initGui(this.f_39130147, ((CraftingTableMenu)this.menu).inventory);
            this.recipeBook.toggleGuiOpen();
            this.x = this.recipeBook.updatePosition(this.f_39130147, this.width, this.backgroundWidth);
            this.recipeBookButton.setPos(this.x + 5, this.height / 2 - 49);
        }
    }

    @Override
    protected void keyPressed(char c, int i) {
        if (!this.recipeBook.keyPressed(c, i)) {
            super.keyPressed(c, i);
        }
    }

    @Override
    protected void clickSlot(InventorySlot inventorySlot, int i, int j, ActionType actionType) {
        super.clickSlot(inventorySlot, i, j, actionType);
        this.recipeBook.clickSlot(inventorySlot);
    }

    @Override
    public void recipesUpdated() {
        this.recipeBook.recipesUpdated();
    }

    @Override
    public void removed() {
        this.recipeBook.removed();
        super.removed();
    }

    @Override
    public RecipeBookGui getRecipeBookGui() {
        return this.recipeBook;
    }
}


package net.minecraft.client.gui.screen.inventory.menu;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.GuiEventListener;
import net.minecraft.client.gui.recipebook.RecipeBookGui;
import net.minecraft.client.gui.recipebook.RecipeUpdateListener;
import net.minecraft.client.gui.widget.TexturedButtonWidget;
import net.minecraft.client.renderer.system.GlStateManager;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.entity.living.player.PlayerInventory;
import net.minecraft.inventory.menu.AbstractRecipeMenu;
import net.minecraft.inventory.menu.ActionType;
import net.minecraft.inventory.menu.CraftingTableMenu;
import net.minecraft.inventory.slot.InventorySlot;
import net.minecraft.resource.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class CraftingTableScreen extends InventoryMenuScreen implements RecipeUpdateListener {
    private static final Identifier MENU_LOCATION = new Identifier("textures/gui/container/crafting_table.png");
    private static final Identifier f_14515554 = new Identifier("textures/gui/recipe_button.png");
    private final RecipeBookGui recipeBook = new RecipeBookGui();
    private boolean f_39130147;
    private final PlayerInventory f_53675942;

    public CraftingTableScreen(PlayerInventory playerInventory, World world) {
        this(playerInventory, world, BlockPos.ORIGIN);
    }

    public CraftingTableScreen(PlayerInventory playerInventory, World world, BlockPos blockPos) {
        super(new CraftingTableMenu(playerInventory, world, blockPos));
        this.f_53675942 = playerInventory;
    }

    @Override
    protected void init() {
        super.init();
        this.f_39130147 = this.width < 379;
        this.recipeBook.init(this.width, this.height, this.minecraft, this.f_39130147, (AbstractRecipeMenu)this.menu);
        this.x = this.recipeBook.updatePosition(this.f_39130147, this.width, this.backgroundWidth);
        this.children.add(this.recipeBook);
        this.addButton(
            new TexturedButtonWidget(10, this.x + 5, this.height / 2 - 49, 20, 18, 0, 0, 19, f_14515554) {
                @Override
                public void click(double d, double e) {
                    CraftingTableScreen.this.recipeBook.initGui(CraftingTableScreen.this.f_39130147);
                    CraftingTableScreen.this.recipeBook.toggleGuiOpen();
                    CraftingTableScreen.this.x = CraftingTableScreen.this.recipeBook
                        .updatePosition(CraftingTableScreen.this.f_39130147, CraftingTableScreen.this.width, CraftingTableScreen.this.backgroundWidth);
                    this.setPos(CraftingTableScreen.this.x + 5, CraftingTableScreen.this.height / 2 - 49);
                }
            }
        );
    }

    @Nullable
    @Override
    public GuiEventListener getFocused() {
        return this.recipeBook;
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
        this.textRenderer.draw(I18n.translate("container.crafting"), 28.0F, 6.0F, 4210752);
        this.textRenderer.draw(this.f_53675942.getDisplayName().getFormattedString(), 8.0F, this.backgroundHeight - 96 + 2, 4210752);
    }

    @Override
    protected void renderMenuBackground(float f, int i, int j) {
        GlStateManager.m_64365553(1.0F, 1.0F, 1.0F, 1.0F);
        this.minecraft.getTextureManager().bind(MENU_LOCATION);
        int k = this.x;
        int l = (this.height - this.backgroundHeight) / 2;
        this.drawTexture(k, l, 0, 0, this.backgroundWidth, this.backgroundHeight);
    }

    @Override
    protected boolean isMouseInRegion(int i, int j, int k, int l, double d, double e) {
        return (!this.f_39130147 || !this.recipeBook.isGuiOpen()) && super.isMouseInRegion(i, j, k, l, d, e);
    }

    @Override
    public boolean mouseClicked(double d, double e, int i) {
        if (this.recipeBook.mouseClicked(d, e, i)) {
            return true;
        } else {
            return this.f_39130147 && this.recipeBook.isGuiOpen() ? true : super.mouseClicked(d, e, i);
        }
    }

    @Override
    protected boolean hasClickedOutside(double d, double e, int i, int j, int k) {
        boolean bl = d < i || e < j || d >= i + this.backgroundWidth || e >= j + this.backgroundHeight;
        return this.recipeBook.hasClickedOutside(d, e, this.x, this.y, this.backgroundWidth, this.backgroundHeight, k) && bl;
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


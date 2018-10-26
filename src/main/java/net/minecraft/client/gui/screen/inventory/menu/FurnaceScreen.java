package net.minecraft.client.gui.screen.inventory.menu;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.FurnaceBlockEntity;
import net.minecraft.client.gui.recipebook.RecipeBookGui;
import net.minecraft.client.gui.recipebook.RecipeUpdateListener;
import net.minecraft.client.gui.widget.TexturedButtonWidget;
import net.minecraft.client.renderer.system.GlStateManager;
import net.minecraft.entity.living.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.menu.AbstractRecipeMenu;
import net.minecraft.inventory.menu.ActionType;
import net.minecraft.inventory.menu.FurnaceMenu;
import net.minecraft.inventory.slot.InventorySlot;
import net.minecraft.resource.Identifier;
import net.minecraft.unmapped.C_17844470;

@Environment(EnvType.CLIENT)
public class FurnaceScreen extends InventoryMenuScreen implements RecipeUpdateListener {
    private static final Identifier MENU_LOCATION = new Identifier("textures/gui/container/furnace.png");
    private static final Identifier f_65614713 = new Identifier("textures/gui/recipe_button.png");
    private final PlayerInventory playerInventory;
    private final Inventory inventory;
    public final C_17844470 f_10895213 = new C_17844470();
    private boolean f_61061878;

    public FurnaceScreen(PlayerInventory playerInventory, Inventory inventory) {
        super(new FurnaceMenu(playerInventory, inventory));
        this.playerInventory = playerInventory;
        this.inventory = inventory;
    }

    @Override
    public void init() {
        super.init();
        this.f_61061878 = this.width < 379;
        this.f_10895213.init(this.width, this.height, this.minecraft, this.f_61061878, (AbstractRecipeMenu)this.menu);
        this.x = this.f_10895213.updatePosition(this.f_61061878, this.width, this.backgroundWidth);
        this.addButton(
            new TexturedButtonWidget(10, this.x + 20, this.height / 2 - 49, 20, 18, 0, 0, 19, f_65614713) {
                @Override
                public void click(double d, double e) {
                    FurnaceScreen.this.f_10895213.initGui(FurnaceScreen.this.f_61061878);
                    FurnaceScreen.this.f_10895213.toggleGuiOpen();
                    FurnaceScreen.this.x = FurnaceScreen.this.f_10895213
                        .updatePosition(FurnaceScreen.this.f_61061878, FurnaceScreen.this.width, FurnaceScreen.this.backgroundWidth);
                    this.setPos(FurnaceScreen.this.x + 20, FurnaceScreen.this.height / 2 - 49);
                }
            }
        );
    }

    @Override
    public void tick() {
        super.tick();
        this.f_10895213.tick();
    }

    @Override
    public void render(int i, int j, float f) {
        this.renderBackground();
        if (this.f_10895213.isGuiOpen() && this.f_61061878) {
            this.renderMenuBackground(f, i, j);
            this.f_10895213.render(i, j, f);
        } else {
            this.f_10895213.render(i, j, f);
            super.render(i, j, f);
            this.f_10895213.renderGhostRecipe(this.x, this.y, true, f);
        }

        this.renderTooltip(i, j);
        this.f_10895213.renderTooltip(this.x, this.y, i, j);
    }

    @Override
    protected void renderLabels(int i, int j) {
        String string = this.inventory.getDisplayName().getFormattedString();
        this.textRenderer.draw(string, this.backgroundWidth / 2 - this.textRenderer.getWidth(string) / 2, 6.0F, 4210752);
        this.textRenderer.draw(this.playerInventory.getDisplayName().getFormattedString(), 8.0F, this.backgroundHeight - 96 + 2, 4210752);
    }

    @Override
    protected void renderMenuBackground(float f, int i, int j) {
        GlStateManager.m_64365553(1.0F, 1.0F, 1.0F, 1.0F);
        this.minecraft.getTextureManager().bind(MENU_LOCATION);
        int k = this.x;
        int l = this.y;
        this.drawTexture(k, l, 0, 0, this.backgroundWidth, this.backgroundHeight);
        if (FurnaceBlockEntity.isLit(this.inventory)) {
            int m = this.getFireHeight(13);
            this.drawTexture(k + 56, l + 36 + 12 - m, 176, 12 - m, 14, m + 1);
        }

        int n = this.getArrowWidth(24);
        this.drawTexture(k + 79, l + 34, 176, 14, n + 1, 16);
    }

    @Override
    public boolean mouseClicked(double d, double e, int i) {
        if (this.f_10895213.mouseClicked(d, e, i)) {
            return true;
        } else {
            return this.f_61061878 && this.f_10895213.isGuiOpen() ? true : super.mouseClicked(d, e, i);
        }
    }

    @Override
    protected void clickSlot(InventorySlot inventorySlot, int i, int j, ActionType actionType) {
        super.clickSlot(inventorySlot, i, j, actionType);
        this.f_10895213.clickSlot(inventorySlot);
    }

    @Override
    public boolean keyPressed(int i, int j, int k) {
        return this.f_10895213.keyPressed(i, j, k) ? false : super.keyPressed(i, j, k);
    }

    @Override
    protected boolean hasClickedOutside(double d, double e, int i, int j, int k) {
        boolean bl = d < i || e < j || d >= i + this.backgroundWidth || e >= j + this.backgroundHeight;
        return this.f_10895213.hasClickedOutside(d, e, this.x, this.y, this.backgroundWidth, this.backgroundHeight, k) && bl;
    }

    @Override
    public boolean charTyped(char c, int i) {
        return this.f_10895213.charTyped(c, i) ? true : super.charTyped(c, i);
    }

    @Override
    public void recipesUpdated() {
        this.f_10895213.recipesUpdated();
    }

    @Override
    public RecipeBookGui getRecipeBookGui() {
        return this.f_10895213;
    }

    @Override
    public void removed() {
        this.f_10895213.removed();
        super.removed();
    }

    private int getArrowWidth(int i) {
        int j = this.inventory.getData(2);
        int k = this.inventory.getData(3);
        return k != 0 && j != 0 ? j * i / k : 0;
    }

    private int getFireHeight(int i) {
        int j = this.inventory.getData(1);
        if (j == 0) {
            j = 200;
        }

        return this.inventory.getData(0) * i / j;
    }
}


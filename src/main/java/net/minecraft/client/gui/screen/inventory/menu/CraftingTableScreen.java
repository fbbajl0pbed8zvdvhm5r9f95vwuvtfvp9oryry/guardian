package net.minecraft.client.gui.screen.inventory.menu;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.recipebook.RecipeUpdateListener;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TexturedButtonWidget;
import net.minecraft.client.render.Window;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.entity.living.player.PlayerInventory;
import net.minecraft.inventory.menu.ActionType;
import net.minecraft.inventory.menu.CraftingTableMenu;
import net.minecraft.inventory.slot.InventorySlot;
import net.minecraft.resource.Identifier;
import net.minecraft.unmapped.C_04160649;
import net.minecraft.unmapped.C_70266325;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class CraftingTableScreen extends InventoryMenuScreen implements RecipeUpdateListener {
    private static final Identifier MENU_LOCATION = new Identifier("textures/gui/container/crafting_table.png");
    private TexturedButtonWidget recipeBookButton;
    private C_04160649 recipeBook = new C_04160649();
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
        this.f_39130147 = C_70266325.m_12580110(this.width, this.height, new Window(this.minecraft).getScale());
        this.recipeBook
            .m_10536087(this.width, this.height, this.minecraft, this.textRenderer, this.f_39130147, this.menu, ((CraftingTableMenu)this.menu).inventory);
        this.x = C_70266325.m_18665901(this.recipeBook, this.f_39130147, this.width, this.backgroundWidth);
        this.recipeBookButton = new TexturedButtonWidget(10, this.x + 5, this.height / 2 - 49, 20, 18, 0, 168, 19, MENU_LOCATION);
        this.buttons.add(this.recipeBookButton);
    }

    @Override
    public void render(int i, int j, float f) {
        this.renderBackground();
        if (this.recipeBook.m_24986368() && this.f_39130147) {
            this.renderMenuBackground(f, i, j);
            this.recipeBook.m_12509802(i, j, f);
        } else {
            this.recipeBook.m_12509802(i, j, f);
            super.render(i, j, f);
            this.recipeBook.m_32864347(this.x, this.y, true, this.f_39130147);
        }

        this.renderTooltip(i, j);
        this.recipeBook.m_23499951(this.x, this.y, i, j);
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
        return (!this.f_39130147 || !this.recipeBook.m_24986368()) && super.isMouseInRegion(i, j, k, l, m, n);
    }

    @Override
    protected void mouseClicked(int i, int j, int k) {
        boolean bl = this.recipeBook.m_24986368();
        this.recipeBook.m_29145476(i, j, k);
        if (!this.f_39130147 || !bl) {
            super.mouseClicked(i, j, k);
        }
    }

    @Override
    protected void mouseReleased(int i, int j, int k) {
        this.recipeBook.m_25849253(i, j, k);
        if (!this.recipeBook.m_24986368()
            || !C_70266325.m_18109438(this.x, this.y, i, j, this.backgroundWidth, this.backgroundHeight, this.recipeBook.m_48434849(), this.minecraft)) {
            super.mouseReleased(i, j, k);
        }
    }

    @Override
    protected void buttonClicked(ButtonWidget buttonWidget) {
        if (buttonWidget.id == 10) {
            this.recipeBook.m_56363354();
            this.x = C_70266325.m_18665901(this.recipeBook, this.f_39130147, this.width, this.backgroundWidth);
            this.recipeBookButton.setPos(this.x + 5, this.height / 2 - 49);
        }
    }

    @Override
    protected void keyPressed(char c, int i) {
        boolean bl = this.recipeBook.m_58414993(c, i);
        if (!bl) {
            super.keyPressed(c, i);
        }
    }

    @Override
    protected void clickSlot(InventorySlot inventorySlot, int i, int j, ActionType actionType) {
        super.clickSlot(inventorySlot, i, j, actionType);
        this.recipeBook.m_26195852(inventorySlot);
    }

    @Override
    public void recipesUpdated() {
        this.recipeBook.m_37762076(this.width, this.height);
    }

    @Override
    public void removed() {
        this.recipeBook.m_64625976();
        super.removed();
    }
}


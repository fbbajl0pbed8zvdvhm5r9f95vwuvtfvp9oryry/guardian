package net.minecraft.client.gui.screen.inventory.menu;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.recipebook.RecipeUpdateListener;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TexturedButtonWidget;
import net.minecraft.client.render.Window;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.client.render.platform.GLX;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.platform.Lighting;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.inventory.menu.ActionType;
import net.minecraft.inventory.menu.PlayerMenu;
import net.minecraft.inventory.slot.InventorySlot;
import net.minecraft.unmapped.C_39620588;
import net.minecraft.unmapped.C_70266325;

@Environment(EnvType.CLIENT)
public class SurvivalInventoryScreen extends PlayerInventoryScreen implements RecipeUpdateListener {
    private static int f_54752544 = 10;
    private float mouseX;
    private float mouseY;
    private TexturedButtonWidget recipeBookButton;
    private C_39620588 recipeBookGui = new C_39620588();
    private boolean slim;

    public SurvivalInventoryScreen(PlayerEntity playerEntity) {
        super(playerEntity.playerMenu);
        this.passEvents = true;
    }

    @Override
    public void tick() {
        if (this.minecraft.interactionManager.hasCreativeInventory()) {
            this.minecraft.openScreen(new CreativeInventoryScreen(this.minecraft.player));
        }
    }

    @Override
    public void init() {
        this.buttons.clear();
        if (this.minecraft.interactionManager.hasCreativeInventory()) {
            this.minecraft.openScreen(new CreativeInventoryScreen(this.minecraft.player));
        } else {
            super.init();
        }

        this.slim = C_70266325.m_12580110(this.width, this.height, new Window(this.minecraft).getScale());
        this.recipeBookGui
            .m_10536087(this.width, this.height, this.minecraft, this.textRenderer, this.slim, this.menu, ((PlayerMenu)this.menu).craftingInventory);
        this.x = C_70266325.m_18665901(this.recipeBookGui, this.slim, this.width, this.backgroundWidth);
        this.recipeBookButton = new TexturedButtonWidget(f_54752544, this.x + 104, this.height / 2 - 22, 20, 18, 178, 0, 19, MENU_LOCATION);
        this.buttons.add(this.recipeBookButton);
    }

    @Override
    protected void renderLabels(int i, int j) {
        this.textRenderer.draw(I18n.translate("container.crafting"), 97, 8, 4210752);
    }

    @Override
    public void render(int i, int j, float f) {
        this.renderBackground();
        if (this.recipeBookGui.m_24986368()) {
            this.hasStatusEffect = false;
        } else {
            this.hasStatusEffect = true;
        }

        if (this.recipeBookGui.m_24986368() && this.slim) {
            this.renderMenuBackground(f, i, j);
            this.recipeBookGui.m_12509802(i, j, f);
        } else {
            this.recipeBookGui.m_12509802(i, j, f);
            super.render(i, j, f);
            this.recipeBookGui.m_32864347(this.x, this.y, false, this.slim);
        }

        this.renderTooltip(i, j);
        this.recipeBookGui.m_23499951(this.x, this.y, i, j);
        this.mouseX = i;
        this.mouseY = j;
    }

    @Override
    protected void renderMenuBackground(float f, int i, int j) {
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        this.minecraft.getTextureManager().bind(MENU_LOCATION);
        int k = this.x;
        int l = this.y;
        this.drawTexture(k, l, 0, 0, this.backgroundWidth, this.backgroundHeight);
        renderEntity(k + 51, l + 75, 30, k + 51 - this.mouseX, l + 75 - 50 - this.mouseY, this.minecraft.player);
    }

    public static void renderEntity(int i, int j, int k, float f, float g, LivingEntity livingEntity) {
        GlStateManager.enableColorMaterial();
        GlStateManager.pushMatrix();
        GlStateManager.translatef(i, j, 50.0F);
        GlStateManager.scalef(-k, k, k);
        GlStateManager.rotatef(180.0F, 0.0F, 0.0F, 1.0F);
        float h = livingEntity.bodyYaw;
        float l = livingEntity.yaw;
        float m = livingEntity.pitch;
        float n = livingEntity.lastHeadYaw;
        float o = livingEntity.headYaw;
        GlStateManager.rotatef(135.0F, 0.0F, 1.0F, 0.0F);
        Lighting.turnOn();
        GlStateManager.rotatef(-135.0F, 0.0F, 1.0F, 0.0F);
        GlStateManager.rotatef(-((float)Math.atan(g / 40.0F)) * 20.0F, 1.0F, 0.0F, 0.0F);
        livingEntity.bodyYaw = (float)Math.atan(f / 40.0F) * 20.0F;
        livingEntity.yaw = (float)Math.atan(f / 40.0F) * 40.0F;
        livingEntity.pitch = -((float)Math.atan(g / 40.0F)) * 20.0F;
        livingEntity.headYaw = livingEntity.yaw;
        livingEntity.lastHeadYaw = livingEntity.yaw;
        GlStateManager.translatef(0.0F, 0.0F, 0.0F);
        EntityRenderDispatcher entityRenderDispatcher = Minecraft.getInstance().getEntityRenderDispatcher();
        entityRenderDispatcher.setCameraYaw(180.0F);
        entityRenderDispatcher.setRenderShadow(false);
        entityRenderDispatcher.render(livingEntity, 0.0, 0.0, 0.0, 0.0F, 1.0F, false);
        entityRenderDispatcher.setRenderShadow(true);
        livingEntity.bodyYaw = h;
        livingEntity.yaw = l;
        livingEntity.pitch = m;
        livingEntity.lastHeadYaw = n;
        livingEntity.headYaw = o;
        GlStateManager.popMatrix();
        Lighting.turnOff();
        GlStateManager.disableRescaleNormal();
        GlStateManager.activeTexture(GLX.GL_TEXTURE1);
        GlStateManager.disableTexture();
        GlStateManager.activeTexture(GLX.GL_TEXTURE0);
    }

    @Override
    protected boolean isMouseInRegion(int i, int j, int k, int l, int m, int n) {
        return (!this.slim || !this.recipeBookGui.m_24986368()) && super.isMouseInRegion(i, j, k, l, m, n);
    }

    @Override
    protected void mouseClicked(int i, int j, int k) {
        this.recipeBookGui.m_29145476(i, j, k);
        if (!this.slim || !this.recipeBookGui.m_24986368()) {
            super.mouseClicked(i, j, k);
        }
    }

    @Override
    protected void mouseReleased(int i, int j, int k) {
        this.recipeBookGui.m_25849253(i, j, k);
        if (!this.recipeBookGui.m_24986368()
            || !C_70266325.m_18109438(this.x, this.y, i, j, this.backgroundWidth, this.backgroundHeight, this.recipeBookGui.m_48434849(), this.minecraft)) {
            super.mouseReleased(i, j, k);
        }
    }

    @Override
    protected void buttonClicked(ButtonWidget buttonWidget) {
        if (buttonWidget.id == f_54752544) {
            this.recipeBookGui.m_56363354();
            this.x = C_70266325.m_18665901(this.recipeBookGui, this.slim, this.width, this.backgroundWidth);
            this.recipeBookButton.setPos(this.x + 104, this.height / 2 - 22);
        }
    }

    @Override
    protected void keyPressed(char c, int i) {
        boolean bl = this.recipeBookGui.m_58414993(c, i);
        if (!bl) {
            super.keyPressed(c, i);
        }
    }

    @Override
    protected void clickSlot(InventorySlot inventorySlot, int i, int j, ActionType actionType) {
        super.clickSlot(inventorySlot, i, j, actionType);
        this.recipeBookGui.m_26195852(inventorySlot);
    }

    @Override
    public void recipesUpdated() {
        this.recipeBookGui.m_37762076(this.width, this.height);
    }

    @Override
    public void removed() {
        this.recipeBookGui.m_40515539();
        super.removed();
    }
}


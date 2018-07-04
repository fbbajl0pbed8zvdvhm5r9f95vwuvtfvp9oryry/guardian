package net.minecraft.client.gui.screen.inventory.menu;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiEventListener;
import net.minecraft.client.gui.recipebook.RecipeBookGui;
import net.minecraft.client.gui.recipebook.RecipeUpdateListener;
import net.minecraft.client.gui.widget.TexturedButtonWidget;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.client.render.platform.GLX;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.platform.Lighting;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.inventory.menu.AbstractRecipeMenu;
import net.minecraft.inventory.menu.ActionType;
import net.minecraft.inventory.slot.InventorySlot;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public class SurvivalInventoryScreen extends PlayerInventoryScreen implements RecipeUpdateListener {
    private static final Identifier RECIPE_BUTTON_LOCATION = new Identifier("textures/gui/recipe_button.png");
    private float mouseX;
    private float mouseY;
    private final RecipeBookGui recipeBookGui = new RecipeBookGui();
    private boolean slim;
    private boolean skipNextMouseRelease;

    public SurvivalInventoryScreen(PlayerEntity playerEntity) {
        super(playerEntity.playerMenu);
        this.passEvents = true;
    }

    @Override
    public void tick() {
        if (this.minecraft.interactionManager.hasCreativeInventory()) {
            this.minecraft.openScreen(new CreativeInventoryScreen(this.minecraft.player));
        } else {
            this.recipeBookGui.tick();
        }
    }

    @Override
    protected void init() {
        if (this.minecraft.interactionManager.hasCreativeInventory()) {
            this.minecraft.openScreen(new CreativeInventoryScreen(this.minecraft.player));
        } else {
            this.recipeBookGui.init(this.width, this.height, this.minecraft, this.slim, (AbstractRecipeMenu)this.menu);
            super.init();
            this.slim = this.width < 379;
            this.recipeBookGui.init(this.width, this.height, this.minecraft, this.slim, (AbstractRecipeMenu)this.menu);
            this.x = this.recipeBookGui.updatePosition(this.slim, this.width, this.backgroundWidth);
            this.children.add(this.recipeBookGui);
            this.addButton(
                new TexturedButtonWidget(10, this.x + 104, this.height / 2 - 22, 20, 18, 0, 0, 19, RECIPE_BUTTON_LOCATION) {
                    @Override
                    public void click(double d, double e) {
                        SurvivalInventoryScreen.this.recipeBookGui.initGui(SurvivalInventoryScreen.this.slim);
                        SurvivalInventoryScreen.this.recipeBookGui.toggleGuiOpen();
                        SurvivalInventoryScreen.this.x = SurvivalInventoryScreen.this.recipeBookGui
                            .updatePosition(SurvivalInventoryScreen.this.slim, SurvivalInventoryScreen.this.width, SurvivalInventoryScreen.this.backgroundWidth);
                        this.setPos(SurvivalInventoryScreen.this.x + 104, SurvivalInventoryScreen.this.height / 2 - 22);
                        SurvivalInventoryScreen.this.skipNextMouseRelease = true;
                    }
                }
            );
        }
    }

    @Nullable
    @Override
    public GuiEventListener getFocused() {
        return this.recipeBookGui;
    }

    @Override
    protected void renderLabels(int i, int j) {
        this.textRenderer.draw(I18n.translate("container.crafting"), 97.0F, 8.0F, 4210752);
    }

    @Override
    public void render(int i, int j, float f) {
        this.renderBackground();
        this.hasStatusEffect = !this.recipeBookGui.isGuiOpen();
        if (this.recipeBookGui.isGuiOpen() && this.slim) {
            this.renderMenuBackground(f, i, j);
            this.recipeBookGui.render(i, j, f);
        } else {
            this.recipeBookGui.render(i, j, f);
            super.render(i, j, f);
            this.recipeBookGui.renderGhostRecipe(this.x, this.y, false, f);
        }

        this.renderTooltip(i, j);
        this.recipeBookGui.renderTooltip(this.x, this.y, i, j);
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
    protected boolean isMouseInRegion(int i, int j, int k, int l, double d, double e) {
        return (!this.slim || !this.recipeBookGui.isGuiOpen()) && super.isMouseInRegion(i, j, k, l, d, e);
    }

    @Override
    public boolean mouseClicked(double d, double e, int i) {
        if (this.recipeBookGui.mouseClicked(d, e, i)) {
            return true;
        } else {
            return this.slim && this.recipeBookGui.isGuiOpen() ? false : super.mouseClicked(d, e, i);
        }
    }

    @Override
    public boolean mouseReleased(double d, double e, int i) {
        if (this.skipNextMouseRelease) {
            this.skipNextMouseRelease = false;
            return true;
        } else {
            return super.mouseReleased(d, e, i);
        }
    }

    @Override
    protected boolean hasClickedOutside(double d, double e, int i, int j, int k) {
        boolean bl = d < i || e < j || d >= i + this.backgroundWidth || e >= j + this.backgroundHeight;
        return this.recipeBookGui.hasClickedOutside(d, e, this.x, this.y, this.backgroundWidth, this.backgroundHeight, k) && bl;
    }

    @Override
    protected void clickSlot(InventorySlot inventorySlot, int i, int j, ActionType actionType) {
        super.clickSlot(inventorySlot, i, j, actionType);
        this.recipeBookGui.clickSlot(inventorySlot);
    }

    @Override
    public void recipesUpdated() {
        this.recipeBookGui.recipesUpdated();
    }

    @Override
    public void removed() {
        if (!this.minecraft.interactionManager.hasCreativeInventory()) {
            this.recipeBookGui.removed();
        }

        super.removed();
    }

    @Override
    public RecipeBookGui getRecipeBookGui() {
        return this.recipeBookGui;
    }
}


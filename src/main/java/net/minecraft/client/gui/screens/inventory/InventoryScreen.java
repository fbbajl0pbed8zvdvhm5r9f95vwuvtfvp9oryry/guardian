package net.minecraft.client.gui.screens.inventory;

import com.mojang.blaze3d.platform.Lighting;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.SpriteIconButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.navigation.ScreenPosition;
import net.minecraft.client.gui.screens.recipebook.CraftingRecipeBookComponent;
import net.minecraft.client.gui.screens.unlocks.PlayerUnlocksScreen;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.players.PlayerUnlocks;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.InventoryMenu;
import org.joml.Quaternionf;
import org.joml.Vector3f;

@Environment(EnvType.CLIENT)
public class InventoryScreen extends AbstractRecipeBookScreen<InventoryMenu> {
    private float xMouse;
    private float yMouse;
    private boolean buttonClicked;
    private final EffectsInInventory effects;
    final Button unlocksButton;

    public InventoryScreen(Player player) {
        super(player.inventoryMenu, new CraftingRecipeBookComponent(player.inventoryMenu), player.getInventory(), Component.empty());
        this.titleLabelX = 97;
        this.effects = new EffectsInInventory(this);
        this.unlocksButton = SpriteIconButton.builder(PlayerUnlocksScreen.TITLE, this::openUpgradeScreen, true)
            .sprite(ResourceLocation.withDefaultNamespace("icon/player_unlocks"), 24, 24)
            .size(24, 24)
            .tooltip(Tooltip.create(PlayerUnlocksScreen.TITLE))
            .build();
    }

    @Override
    public void containerTick() {
        super.containerTick();
        if (this.minecraft.player.hasInfiniteMaterials()) {
            this.minecraft
                .setScreen(
                    new CreativeModeInventoryScreen(
                        this.minecraft.player, this.minecraft.player.connection.enabledFeatures(), this.minecraft.options.operatorItemsTab().get()
                    )
                );
        }

        this.menu.menuTick(this.minecraft.player);
    }

    @Override
    protected void init() {
        if (this.minecraft.player.hasInfiniteMaterials()) {
            this.minecraft
                .setScreen(
                    new CreativeModeInventoryScreen(
                        this.minecraft.player, this.minecraft.player.connection.enabledFeatures(), this.minecraft.options.operatorItemsTab().get()
                    )
                );
        } else {
            super.init();
            this.addWidget(this.unlocksButton);
            boolean bl = this.minecraft.player.isActive(PlayerUnlocks.INVENTORY_CRAFTING);
            if (this.recipeBookButton != null) {
                this.recipeBookButton.visible = bl;
            }

            if (this.recipeBookComponent.isVisible() && !bl) {
                this.recipeBookComponent.toggleVisibility();
            }

            this.title = bl ? Component.translatable("container.crafting") : Component.empty();
        }
    }

    private void openUpgradeScreen(Button button) {
        this.minecraft.setScreen(new PlayerUnlocksScreen(this.minecraft.player.connection.getUnlocks(), this));
    }

    @Override
    protected ScreenPosition getRecipeBookButtonPosition() {
        return new ScreenPosition(this.leftPos + 104 + 48, this.height / 2 - 22);
    }

    @Override
    protected void onRecipeBookButtonClick() {
        this.buttonClicked = true;
    }

    @Override
    protected void renderLabels(GuiGraphics guiGraphics, int i, int j) {
        guiGraphics.drawString(this.font, this.title, this.titleLabelX, this.titleLabelY, 4210752, false);
    }

    @Override
    public void render(GuiGraphics guiGraphics, int i, int j, float f) {
        super.render(guiGraphics, i, j, f);
        this.unlocksButton.setPosition(this.leftPos + this.imageWidth, this.topPos - 22);
        this.unlocksButton.render(guiGraphics, i, j, f);
        this.effects.render(guiGraphics, i, j, f);
        this.xMouse = i;
        this.yMouse = j;
    }

    @Override
    public boolean showsActiveEffects() {
        return this.effects.canSeeEffects();
    }

    @Override
    protected boolean isBiggerResultSlot() {
        return false;
    }

    @Override
    protected void renderBg(GuiGraphics guiGraphics, float f, int i, int j) {
        int k = this.leftPos;
        int l = this.topPos;
        if (this.minecraft.player.isActive(PlayerUnlocks.INVENTORY_CRAFTING_3X3)) {
            guiGraphics.blit(RenderType::guiTextured, INVENTORY_LOCATION_3x3, k, l, 0.0F, 0.0F, this.imageWidth, this.imageHeight, 256, 256);
        } else if (this.minecraft.player.isActive(PlayerUnlocks.INVENTORY_CRAFTING)) {
            guiGraphics.blit(RenderType::guiTextured, INVENTORY_LOCATION, k, l, 0.0F, 0.0F, this.imageWidth, this.imageHeight, 256, 256);
        } else {
            guiGraphics.blit(RenderType::guiTextured, INVENTORY_LOCATION_NO_CRAFTING, k, l, 0.0F, 0.0F, this.imageWidth, this.imageHeight, 256, 256);
        }

        renderEntityInInventoryFollowsMouse(guiGraphics, k + 26, l + 8, k + 75, l + 78, 30, 0.0625F, this.xMouse, this.yMouse, this.minecraft.player);
    }

    public static void renderEntityInInventoryFollowsMouse(
        GuiGraphics guiGraphics, int i, int j, int k, int l, int m, float f, float g, float h, LivingEntity livingEntity
    ) {
        float n = (i + k) / 2.0F;
        float o = (j + l) / 2.0F;
        guiGraphics.enableScissor(i, j, k, l);
        float p = (float)Math.atan((n - g) / 40.0F);
        float q = (float)Math.atan((o - h) / 40.0F);
        Quaternionf quaternionf = new Quaternionf().rotateZ((float) Math.PI);
        Quaternionf quaternionf2 = new Quaternionf().rotateX(q * 20.0F * (float) (Math.PI / 180.0));
        quaternionf.mul(quaternionf2);
        float r = livingEntity.yBodyRot;
        float s = livingEntity.getYRot();
        float t = livingEntity.getXRot();
        float u = livingEntity.yHeadRotO;
        float v = livingEntity.yHeadRot;
        livingEntity.yBodyRot = 180.0F + p * 20.0F;
        livingEntity.setYRot(180.0F + p * 40.0F);
        livingEntity.setXRot(-q * 20.0F);
        livingEntity.yHeadRot = livingEntity.getYRot();
        livingEntity.yHeadRotO = livingEntity.getYRot();
        float w = livingEntity.getScale();
        Vector3f vector3f = new Vector3f(0.0F, livingEntity.getBbHeight() / 2.0F + f * w, 0.0F);
        float x = m / w;
        renderEntityInInventory(guiGraphics, n, o, x, vector3f, quaternionf, quaternionf2, livingEntity);
        livingEntity.yBodyRot = r;
        livingEntity.setYRot(s);
        livingEntity.setXRot(t);
        livingEntity.yHeadRotO = u;
        livingEntity.yHeadRot = v;
        guiGraphics.disableScissor();
    }

    public static void renderEntityInInventory(
        GuiGraphics guiGraphics,
        float f,
        float g,
        float h,
        Vector3f vector3f,
        Quaternionf quaternionf,
        @Nullable Quaternionf quaternionf2,
        LivingEntity livingEntity
    ) {
        guiGraphics.pose().pushPose();
        guiGraphics.pose().translate(f, g, 50.0);
        guiGraphics.pose().scale(h, h, -h);
        guiGraphics.pose().translate(vector3f.x, vector3f.y, vector3f.z);
        guiGraphics.pose().mulPose(quaternionf);
        guiGraphics.flush();
        Lighting.setupForEntityInInventory();
        EntityRenderDispatcher entityRenderDispatcher = Minecraft.getInstance().getEntityRenderDispatcher();
        if (quaternionf2 != null) {
            entityRenderDispatcher.overrideCameraOrientation(quaternionf2.conjugate(new Quaternionf()).rotateY((float) Math.PI));
        }

        entityRenderDispatcher.setRenderShadow(false);
        guiGraphics.drawSpecial(
            multiBufferSource -> entityRenderDispatcher.render(livingEntity, 0.0, 0.0, 0.0, 1.0F, guiGraphics.pose(), multiBufferSource, 15728880)
        );
        guiGraphics.flush();
        entityRenderDispatcher.setRenderShadow(true);
        guiGraphics.pose().popPose();
        Lighting.setupFor3DItems();
    }

    @Override
    public boolean mouseReleased(double d, double e, int i) {
        if (this.buttonClicked) {
            this.buttonClicked = false;
            return true;
        } else {
            return super.mouseReleased(d, e, i);
        }
    }
}


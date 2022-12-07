package net.minecraft.client.gui.components.spectator;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiComponent;
import net.minecraft.client.gui.spectator.SpectatorMenu;
import net.minecraft.client.gui.spectator.SpectatorMenuItem;
import net.minecraft.client.gui.spectator.SpectatorMenuListener;
import net.minecraft.client.gui.spectator.categories.SpectatorPage;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

@Environment(EnvType.CLIENT)
public class SpectatorGui extends GuiComponent implements SpectatorMenuListener {
    private static final ResourceLocation WIDGETS_LOCATION = new ResourceLocation("textures/gui/widgets.png");
    public static final ResourceLocation SPECTATOR_LOCATION = new ResourceLocation("textures/gui/spectator_widgets.png");
    private static final long FADE_OUT_DELAY = 5000L;
    private static final long FADE_OUT_TIME = 2000L;
    private final Minecraft minecraft;
    private long lastSelectionTime;
    @Nullable
    private SpectatorMenu menu;

    public SpectatorGui(Minecraft minecraft) {
        this.minecraft = minecraft;
    }

    public void onHotbarSelected(int slot) {
        this.lastSelectionTime = Util.getMillis();
        if (this.menu != null) {
            this.menu.selectSlot(slot);
        } else {
            this.menu = new SpectatorMenu(this);
        }
    }

    private float getHotbarAlpha() {
        long l = this.lastSelectionTime - Util.getMillis() + 5000L;
        return Mth.clamp((float)l / 2000.0F, 0.0F, 1.0F);
    }

    public void renderHotbar(PoseStack poseStack) {
        if (this.menu != null) {
            float f = this.getHotbarAlpha();
            if (f <= 0.0F) {
                this.menu.exit();
            } else {
                int i = this.minecraft.getWindow().getGuiScaledWidth() / 2;
                int j = this.getBlitOffset();
                this.setBlitOffset(-90);
                int k = Mth.floor(this.minecraft.getWindow().getGuiScaledHeight() - 22.0F * f);
                SpectatorPage spectatorPage = this.menu.getCurrentPage();
                this.renderPage(poseStack, f, i, k, spectatorPage);
                this.setBlitOffset(j);
            }
        }
    }

    protected void renderPage(PoseStack poseStack, float alpha, int x, int y, SpectatorPage spectatorPage) {
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, alpha);
        RenderSystem.setShaderTexture(0, WIDGETS_LOCATION);
        this.blit(poseStack, x - 91, y, 0, 0, 182, 22);
        if (spectatorPage.getSelectedSlot() >= 0) {
            this.blit(poseStack, x - 91 - 1 + spectatorPage.getSelectedSlot() * 20, y - 1, 0, 22, 24, 22);
        }

        for (int i = 0; i < 9; i++) {
            this.renderSlot(poseStack, i, this.minecraft.getWindow().getGuiScaledWidth() / 2 - 90 + i * 20 + 2, y + 3, alpha, spectatorPage.getItem(i));
        }

        RenderSystem.disableBlend();
    }

    private void renderSlot(PoseStack poseStack, int slot, int x, float y, float alpha, SpectatorMenuItem spectatorMenuItem) {
        RenderSystem.setShaderTexture(0, SPECTATOR_LOCATION);
        if (spectatorMenuItem != SpectatorMenu.EMPTY_SLOT) {
            int i = (int)(alpha * 255.0F);
            poseStack.pushPose();
            poseStack.translate(x, y, 0.0F);
            float f = spectatorMenuItem.isEnabled() ? 1.0F : 0.25F;
            RenderSystem.setShaderColor(f, f, f, alpha);
            spectatorMenuItem.renderIcon(poseStack, f, i);
            poseStack.popPose();
            if (i > 3 && spectatorMenuItem.isEnabled()) {
                Component component = this.minecraft.options.keyHotbarSlots[slot].getTranslatedKeyMessage();
                this.minecraft.font.drawShadow(poseStack, component, x + 19 - 2 - this.minecraft.font.width(component), y + 6.0F + 3.0F, 16777215 + (i << 24));
            }
        }
    }

    public void renderTooltip(PoseStack poseStack) {
        int i = (int)(this.getHotbarAlpha() * 255.0F);
        if (i > 3 && this.menu != null) {
            SpectatorMenuItem spectatorMenuItem = this.menu.getSelectedItem();
            Component component = spectatorMenuItem == SpectatorMenu.EMPTY_SLOT ? this.menu.getSelectedCategory().getPrompt() : spectatorMenuItem.getName();
            if (component != null) {
                int j = (this.minecraft.getWindow().getGuiScaledWidth() - this.minecraft.font.width(component)) / 2;
                int k = this.minecraft.getWindow().getGuiScaledHeight() - 35;
                RenderSystem.enableBlend();
                RenderSystem.defaultBlendFunc();
                this.minecraft.font.drawShadow(poseStack, component, j, k, 16777215 + (i << 24));
                RenderSystem.disableBlend();
            }
        }
    }

    @Override
    public void onSpectatorMenuClosed(SpectatorMenu menu) {
        this.menu = null;
        this.lastSelectionTime = 0L;
    }

    public boolean isMenuActive() {
        return this.menu != null;
    }

    public void onMouseScrolled(int amount) {
        int i = this.menu.getSelectedSlot() + amount;

        while (i >= 0 && i <= 8 && (this.menu.getItem(i) == SpectatorMenu.EMPTY_SLOT || !this.menu.getItem(i).isEnabled())) {
            i += amount;
        }

        if (i >= 0 && i <= 8) {
            this.menu.selectSlot(i);
            this.lastSelectionTime = Util.getMillis();
        }
    }

    public void onMouseMiddleClick() {
        this.lastSelectionTime = Util.getMillis();
        if (this.isMenuActive()) {
            int i = this.menu.getSelectedSlot();
            if (i != -1) {
                this.menu.selectSlot(i);
            }
        } else {
            this.menu = new SpectatorMenu(this);
        }
    }
}


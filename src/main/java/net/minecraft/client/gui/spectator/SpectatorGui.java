package net.minecraft.client.gui.spectator;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiElement;
import net.minecraft.client.render.platform.Lighting;
import net.minecraft.client.renderer.system.GlStateManager;
import net.minecraft.resource.Identifier;
import net.minecraft.util.Utils;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class SpectatorGui extends GuiElement implements SpectatorMenuListener {
    private static final Identifier WIDGETS_LOCATION = new Identifier("textures/gui/widgets.png");
    public static final Identifier SPECTATOR_WIDGETS_LOCATION = new Identifier("textures/gui/spectator_widgets.png");
    private final Minecraft minecraft;
    private long lastHotbarSelectTime;
    private SpectatorMenu menu;

    public SpectatorGui(Minecraft minecraft) {
        this.minecraft = minecraft;
    }

    public void selectSlot(int i) {
        this.lastHotbarSelectTime = Utils.getTimeMillis();
        if (this.menu != null) {
            this.menu.selectSlot(i);
        } else {
            this.menu = new SpectatorMenu(this);
        }
    }

    private float getHotbarAlpha() {
        long l = this.lastHotbarSelectTime - Utils.getTimeMillis() + 5000L;
        return MathHelper.clamp((float)l / 2000.0F, 0.0F, 1.0F);
    }

    public void renderHotbar(float f) {
        if (this.menu != null) {
            float g = this.getHotbarAlpha();
            if (g <= 0.0F) {
                this.menu.close();
            } else {
                int i = this.minecraft.window.getGuiScaledWidth() / 2;
                float h = this.drawOffset;
                this.drawOffset = -90.0F;
                float j = this.minecraft.window.getGuiScaledHeight() - 22.0F * g;
                SpectatorMenuPage spectatorMenuPage = this.menu.getSelectedPage();
                this.renderMenu(g, i, j, spectatorMenuPage);
                this.drawOffset = h;
            }
        }
    }

    protected void renderMenu(float f, int i, float g, SpectatorMenuPage spectatorMenuPage) {
        GlStateManager.enableRescaleNormal();
        GlStateManager.enableBlend();
        GlStateManager.blendFuncSeparate(
            GlStateManager.SourceFactor.SRC_ALPHA,
            GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA,
            GlStateManager.SourceFactor.ONE,
            GlStateManager.DestFactor.ZERO
        );
        GlStateManager.m_64365553(1.0F, 1.0F, 1.0F, f);
        this.minecraft.getTextureManager().bind(WIDGETS_LOCATION);
        this.drawTexture(i - 91, g, 0, 0, 182, 22);
        if (spectatorMenuPage.getSelectedSlot() >= 0) {
            this.drawTexture(i - 91 - 1 + spectatorMenuPage.getSelectedSlot() * 20, g - 1.0F, 0, 22, 24, 22);
        }

        Lighting.turnOnGui();

        for (int j = 0; j < 9; j++) {
            this.renderSlot(j, this.minecraft.window.getGuiScaledWidth() / 2 - 90 + j * 20 + 2, g + 3.0F, f, spectatorMenuPage.getItem(j));
        }

        Lighting.turnOff();
        GlStateManager.disableRescaleNormal();
        GlStateManager.disableBlend();
    }

    private void renderSlot(int i, int j, float f, float g, SpectatorMenuItem spectatorMenuItem) {
        this.minecraft.getTextureManager().bind(SPECTATOR_WIDGETS_LOCATION);
        if (spectatorMenuItem != SpectatorMenu.EMPTY_SLOT) {
            int k = (int)(g * 255.0F);
            GlStateManager.m_55305366();
            GlStateManager.m_36201038(j, f, 0.0F);
            float h = spectatorMenuItem.isEnabled() ? 1.0F : 0.25F;
            GlStateManager.m_64365553(h, h, h, g);
            spectatorMenuItem.render(h, k);
            GlStateManager.m_23590488();
            String string = String.valueOf(this.minecraft.options.hotbarKeyBindings[i].getDisplayName());
            if (k > 3 && spectatorMenuItem.isEnabled()) {
                this.minecraft
                    .textRenderer
                    .drawWithShadow(string, j + 19 - 2 - this.minecraft.textRenderer.getWidth(string), f + 6.0F + 3.0F, 16777215 + (k << 24));
            }
        }
    }

    public void renderTooltip() {
        int i = (int)(this.getHotbarAlpha() * 255.0F);
        if (i > 3 && this.menu != null) {
            SpectatorMenuItem spectatorMenuItem = this.menu.getSelectedItem();
            String string = spectatorMenuItem == SpectatorMenu.EMPTY_SLOT
                ? this.menu.getCategory().getPrompt().getFormattedString()
                : spectatorMenuItem.getDisplayName().getFormattedString();
            if (string != null) {
                int j = (this.minecraft.window.getGuiScaledWidth() - this.minecraft.textRenderer.getWidth(string)) / 2;
                int k = this.minecraft.window.getGuiScaledHeight() - 35;
                GlStateManager.m_55305366();
                GlStateManager.enableBlend();
                GlStateManager.blendFuncSeparate(
                    GlStateManager.SourceFactor.SRC_ALPHA,
                    GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA,
                    GlStateManager.SourceFactor.ONE,
                    GlStateManager.DestFactor.ZERO
                );
                this.minecraft.textRenderer.drawWithShadow(string, j, k, 16777215 + (i << 24));
                GlStateManager.disableBlend();
                GlStateManager.m_23590488();
            }
        }
    }

    @Override
    public void onSpectatorMenuClosed(SpectatorMenu spectatorMenu) {
        this.menu = null;
        this.lastHotbarSelectTime = 0L;
    }

    public boolean isMenuActive() {
        return this.menu != null;
    }

    public void mouseScrolled(double d) {
        int i = this.menu.getSelectedSlot() + (int)d;

        while (i >= 0 && i <= 8 && (this.menu.getItem(i) == SpectatorMenu.EMPTY_SLOT || !this.menu.getItem(i).isEnabled())) {
            i = (int)(i + d);
        }

        if (i >= 0 && i <= 8) {
            this.menu.selectSlot(i);
            this.lastHotbarSelectTime = Utils.getTimeMillis();
        }
    }

    public void mouseMiddleClicked() {
        this.lastHotbarSelectTime = Utils.getTimeMillis();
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


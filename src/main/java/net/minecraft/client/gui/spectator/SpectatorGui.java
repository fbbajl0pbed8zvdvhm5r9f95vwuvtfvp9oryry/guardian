package net.minecraft.client.gui.spectator;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiElement;
import net.minecraft.client.options.GameOptions;
import net.minecraft.client.render.Window;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.platform.Lighting;
import net.minecraft.resource.Identifier;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class SpectatorGui extends GuiElement implements SpectatorMenuListener {
    private static final Identifier WIDGETS_LOCATION = new Identifier("textures/gui/widgets.png");
    public static final Identifier SPECTATOR_WIDGETS_LOCATION = new Identifier("textures/gui/spectator_widgets.png");
    private final Minecraft minecraft;
    private long lastHotbarSelectTime;
    private SpectatorMenu menu;

    public SpectatorGui(Minecraft var1) {
        this.minecraft = var1;
    }

    public void selectSlot(int var1) {
        this.lastHotbarSelectTime = Minecraft.getTime();
        if (this.menu != null) {
            this.menu.selectSlot(var1);
        } else {
            this.menu = new SpectatorMenu(this);
        }
    }

    private float getHotbarAlpha() {
        long var1 = this.lastHotbarSelectTime - Minecraft.getTime() + 5000L;
        return MathHelper.clamp((float)var1 / 2000.0F, 0.0F, 1.0F);
    }

    public void renderHotbar(Window var1, float var2) {
        if (this.menu != null) {
            float var3 = this.getHotbarAlpha();
            if (var3 <= 0.0F) {
                this.menu.close();
            } else {
                int var4 = var1.getWidth() / 2;
                float var5 = this.drawOffset;
                this.drawOffset = -90.0F;
                float var6 = var1.getHeight() - 22.0F * var3;
                SpectatorMenuPage var7 = this.menu.getSelectedPage();
                this.renderMenu(var1, var3, var4, var6, var7);
                this.drawOffset = var5;
            }
        }
    }

    protected void renderMenu(Window var1, float var2, int var3, float var4, SpectatorMenuPage var5) {
        GlStateManager.enableRescaleNormal();
        GlStateManager.enableBlend();
        GlStateManager.blendFuncSeparate(770, 771, 1, 0);
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, var2);
        this.minecraft.getTextureManager().bind(WIDGETS_LOCATION);
        this.drawTexture(var3 - 91, var4, 0, 0, 182, 22);
        if (var5.getSelectedSlot() >= 0) {
            this.drawTexture(var3 - 91 - 1 + var5.getSelectedSlot() * 20, var4 - 1.0F, 0, 22, 24, 22);
        }

        Lighting.turnOnGui();

        for (int var6 = 0; var6 < 9; var6++) {
            this.renderSlot(var6, var1.getWidth() / 2 - 90 + var6 * 20 + 2, var4 + 3.0F, var2, var5.getItem(var6));
        }

        Lighting.turnOff();
        GlStateManager.disableRescaleNormal();
        GlStateManager.disableBlend();
    }

    private void renderSlot(int var1, int var2, float var3, float var4, SpectatorMenuItem var5) {
        this.minecraft.getTextureManager().bind(SPECTATOR_WIDGETS_LOCATION);
        if (var5 != SpectatorMenu.EMPTY_SLOT) {
            int var6 = (int)(var4 * 255.0F);
            GlStateManager.pushMatrix();
            GlStateManager.translatef(var2, var3, 0.0F);
            float var7 = var5.isEnabled() ? 1.0F : 0.25F;
            GlStateManager.color4f(var7, var7, var7, var4);
            var5.render(var7, var6);
            GlStateManager.popMatrix();
            String var8 = String.valueOf(GameOptions.getKeyName(this.minecraft.options.hotbarKeyBindings[var1].getKeyCode()));
            if (var6 > 3 && var5.isEnabled()) {
                this.minecraft
                    .textRenderer
                    .drawWithShadow(var8, var2 + 19 - 2 - this.minecraft.textRenderer.getWidth(var8), var3 + 6.0F + 3.0F, 16777215 + (var6 << 24));
            }
        }
    }

    public void renderTooltip(Window var1) {
        int var2 = (int)(this.getHotbarAlpha() * 255.0F);
        if (var2 > 3 && this.menu != null) {
            SpectatorMenuItem var3 = this.menu.getSelectedItem();
            String var4 = var3 != SpectatorMenu.EMPTY_SLOT
                ? var3.getDisplayName().getFormattedString()
                : this.menu.getCategory().getPrompt().getFormattedString();
            if (var4 != null) {
                int var5 = (var1.getWidth() - this.minecraft.textRenderer.getWidth(var4)) / 2;
                int var6 = var1.getHeight() - 35;
                GlStateManager.pushMatrix();
                GlStateManager.enableBlend();
                GlStateManager.blendFuncSeparate(770, 771, 1, 0);
                this.minecraft.textRenderer.drawWithShadow(var4, var5, var6, 16777215 + (var2 << 24));
                GlStateManager.disableBlend();
                GlStateManager.popMatrix();
            }
        }
    }

    @Override
    public void onSpectatorMenuClosed(SpectatorMenu var1) {
        this.menu = null;
        this.lastHotbarSelectTime = 0L;
    }

    public boolean isMenuActive() {
        return this.menu != null;
    }

    public void mouseScrolled(int var1) {
        int var2 = this.menu.getSelectedSlot() + var1;

        while (var2 >= 0 && var2 <= 8 && (this.menu.getItem(var2) == SpectatorMenu.EMPTY_SLOT || !this.menu.getItem(var2).isEnabled())) {
            var2 += var1;
        }

        if (var2 >= 0 && var2 <= 8) {
            this.menu.selectSlot(var2);
            this.lastHotbarSelectTime = Minecraft.getTime();
        }
    }

    public void mouseMiddleClicked() {
        this.lastHotbarSelectTime = Minecraft.getTime();
        if (this.isMenuActive()) {
            int var1 = this.menu.getSelectedSlot();
            if (var1 != -1) {
                this.menu.selectSlot(var1);
            }
        } else {
            this.menu = new SpectatorMenu(this);
        }
    }
}


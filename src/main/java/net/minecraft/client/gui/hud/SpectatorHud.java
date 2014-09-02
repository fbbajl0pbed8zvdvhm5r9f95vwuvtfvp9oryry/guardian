package net.minecraft.client.gui.hud;

import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawableHelper;
import net.minecraft.client.gui.hud.spectator.SpectatorMenu;
import net.minecraft.client.gui.hud.spectator.SpectatorMenuCloseCallback;
import net.minecraft.client.gui.hud.spectator.SpectatorMenuCommand;
import net.minecraft.client.gui.hud.spectator.SpectatorMenuState;
import net.minecraft.client.option.GameOptions;
import net.minecraft.client.render.DiffuseLighting;
import net.minecraft.client.util.Window;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class SpectatorHud extends DrawableHelper implements SpectatorMenuCloseCallback {
    private static final Identifier WIDGETS_TEXTURE = new Identifier("textures/gui/widgets.png");
    public static final Identifier SPECTATOR_TEXTURE = new Identifier("textures/gui/spectator_widgets.png");
    private final MinecraftClient client;
    private long lastInteractionTime;
    private SpectatorMenu spectatorMenu;

    public SpectatorHud(MinecraftClient var1) {
        this.client = var1;
    }

    public void selectSlot(int var1) {
        this.lastInteractionTime = MinecraftClient.getTime();
        if (this.spectatorMenu != null) {
            this.spectatorMenu.useCommand(var1);
        } else {
            this.spectatorMenu = new SpectatorMenu(this);
        }
    }

    private float getSpectatorMenuHeight() {
        long var1 = this.lastInteractionTime - MinecraftClient.getTime() + 5000L;
        return MathHelper.clamp((float)var1 / 2000.0F, 0.0F, 1.0F);
    }

    public void render(Window var1, float var2) {
        if (this.spectatorMenu != null) {
            float var3 = this.getSpectatorMenuHeight();
            if (var3 <= 0.0F) {
                this.spectatorMenu.close();
            } else {
                int var4 = var1.getWidth() / 2;
                float var5 = this.zOffset;
                this.zOffset = -90.0F;
                float var6 = var1.getHeight() - 22.0F * var3;
                SpectatorMenuState var7 = this.spectatorMenu.getCurrentState();
                this.renderSpectatorMenu(var1, var3, var4, var6, var7);
                this.zOffset = var5;
            }
        }
    }

    protected void renderSpectatorMenu(Window var1, float var2, int var3, float var4, SpectatorMenuState var5) {
        GlStateManager.enableRescaleNormal();
        GlStateManager.enableBlend();
        GlStateManager.blendFuncSeparate(770, 771, 1, 0);
        GlStateManager.color(1.0F, 1.0F, 1.0F, var2);
        this.client.getTextureManager().bindTexture(WIDGETS_TEXTURE);
        this.drawTexture(var3 - 91, var4, 0, 0, 182, 22);
        if (var5.getSelectedSlot() >= 0) {
            this.drawTexture(var3 - 91 - 1 + var5.getSelectedSlot() * 20, var4 - 1.0F, 0, 22, 24, 22);
        }

        DiffuseLighting.enable();

        for (int var6 = 0; var6 < 9; var6++) {
            this.renderSpectatorCommand(var6, var1.getWidth() / 2 - 90 + var6 * 20 + 2, var4 + 3.0F, var2, var5.getCommand(var6));
        }

        DiffuseLighting.disable();
        GlStateManager.disableRescaleNormal();
        GlStateManager.disableBlend();
    }

    private void renderSpectatorCommand(int var1, int var2, float var3, float var4, SpectatorMenuCommand var5) {
        this.client.getTextureManager().bindTexture(SPECTATOR_TEXTURE);
        if (var5 != SpectatorMenu.BLANK_COMMAND) {
            int var6 = (int)(var4 * 255.0F);
            GlStateManager.pushMatrix();
            GlStateManager.translate(var2, var3, 0.0F);
            float var7 = var5.isEnabled() ? 1.0F : 0.25F;
            GlStateManager.color(var7, var7, var7, var4);
            var5.renderIcon(var7, var6);
            GlStateManager.popMatrix();
            String var8 = String.valueOf(GameOptions.getFormattedNameForKeyCode(this.client.options.hotbarKeys[var1].getCode()));
            if (var6 > 3 && var5.isEnabled()) {
                this.client
                    .textRenderer
                    .drawWithShadow(var8, var2 + 19 - 2 - this.client.textRenderer.getStringWidth(var8), var3 + 6.0F + 3.0F, 16777215 + (var6 << 24));
            }
        }
    }

    public void render(Window var1) {
        int var2 = (int)(this.getSpectatorMenuHeight() * 255.0F);
        if (var2 > 3 && this.spectatorMenu != null) {
            SpectatorMenuCommand var3 = this.spectatorMenu.getSelectedCommand();
            String var4 = var3 != SpectatorMenu.BLANK_COMMAND
                ? var3.getName().asFormattedString()
                : this.spectatorMenu.getCurrentGroup().getPrompt().asFormattedString();
            if (var4 != null) {
                int var5 = (var1.getWidth() - this.client.textRenderer.getStringWidth(var4)) / 2;
                int var6 = var1.getHeight() - 35;
                GlStateManager.pushMatrix();
                GlStateManager.enableBlend();
                GlStateManager.blendFuncSeparate(770, 771, 1, 0);
                this.client.textRenderer.drawWithShadow(var4, var5, var6, 16777215 + (var2 << 24));
                GlStateManager.disableBlend();
                GlStateManager.popMatrix();
            }
        }
    }

    @Override
    public void close(SpectatorMenu var1) {
        this.spectatorMenu = null;
        this.lastInteractionTime = 0L;
    }

    public boolean isOpen() {
        return this.spectatorMenu != null;
    }

    public void cycleSlot(int var1) {
        int var2 = this.spectatorMenu.getSelectedSlot() + var1;

        while (
            var2 >= 0 && var2 <= 8 && (this.spectatorMenu.getCommand(var2) == SpectatorMenu.BLANK_COMMAND || !this.spectatorMenu.getCommand(var2).isEnabled())
        ) {
            var2 += var1;
        }

        if (var2 >= 0 && var2 <= 8) {
            this.spectatorMenu.useCommand(var2);
            this.lastInteractionTime = MinecraftClient.getTime();
        }
    }

    public void useSelectedCommand() {
        this.lastInteractionTime = MinecraftClient.getTime();
        if (this.isOpen()) {
            int var1 = this.spectatorMenu.getSelectedSlot();
            if (var1 != -1) {
                this.spectatorMenu.useCommand(var1);
            }
        } else {
            this.spectatorMenu = new SpectatorMenu(this);
        }
    }
}


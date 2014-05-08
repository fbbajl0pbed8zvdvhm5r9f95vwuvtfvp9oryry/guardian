package net.minecraft.client.gui.spectator;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiElement;
import net.minecraft.client.options.GameOptions;
import net.minecraft.client.render.Window;
import net.minecraft.client.render.platform.GLX;
import net.minecraft.client.render.platform.Lighting;
import net.minecraft.client.resource.Identifier;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.opengl.GL11;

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
                GL11.glColor4f(1.0F, 1.0F, 1.0F, var3);
                this.minecraft.getTextureManager().bind(WIDGETS_LOCATION);
                int var4 = var1.getWidth() / 2;
                float var5 = this.drawOffset;
                this.drawOffset = -90.0F;
                this.drawTexture(var4 - 91, var1.getHeight() - 22, 0, 0, 182, 22);
                if (this.menu.getSelectedSlot() >= 0) {
                    this.drawTexture(var4 - 91 - 1 + this.menu.getSelectedSlot() * 20, var1.getHeight() - 22 - 1, 0, 22, 24, 22);
                }

                this.drawOffset = var5;
                GL11.glEnable(32826);
                GL11.glEnable(3042);
                GLX.blendFuncSeparate(770, 771, 1, 0);
                Lighting.turnOnGui();

                for (int var6 = 0; var6 < 9; var6++) {
                    int var7 = var1.getWidth() / 2 - 90 + var6 * 20 + 2;
                    int var8 = var1.getHeight() - 16 - 3;
                    GL11.glColor4f(1.0F, 1.0F, 1.0F, var3);
                    this.renderSlot(var6, var7, var8, var3);
                }

                Lighting.turnOff();
                GL11.glDisable(32826);
                GL11.glDisable(3042);
            }
        }
    }

    private void renderSlot(int var1, int var2, int var3, float var4) {
        this.minecraft.getTextureManager().bind(SPECTATOR_WIDGETS_LOCATION);
        SpectatorMenuItem var5 = this.menu.getItem(var1);
        if (var5 != SpectatorMenu.EMPTY_SLOT) {
            int var6 = (int)(var4 * 255.0F);
            GL11.glPushMatrix();
            GL11.glTranslatef(var2, var3, 0.0F);
            var5.render(var6);
            GL11.glPopMatrix();
            String var7 = String.valueOf(GameOptions.getKeyName(this.minecraft.options.hotbarKeyBindings[var1].getKeyCode()));
            if (var6 > 3) {
                this.minecraft
                    .textRenderer
                    .drawWithShadow(var7, var2 + 19 - 2 - this.minecraft.textRenderer.getWidth(var7), var3 + 6 + 3, 16777215 + (var6 << 24));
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
                GL11.glPushMatrix();
                GL11.glEnable(3042);
                GLX.blendFuncSeparate(770, 771, 1, 0);
                this.minecraft.textRenderer.drawWithShadow(var4, var5, var6, 16777215 + (var2 << 24));
                GL11.glDisable(3042);
                GL11.glPopMatrix();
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

        while (var2 >= 0 && var2 <= 8 && this.menu.getItem(var2) == SpectatorMenu.EMPTY_SLOT) {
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


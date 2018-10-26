package net.minecraft.client.gui.screen;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.options.GameOptions;
import net.minecraft.client.renderer.system.GlStateManager;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.resource.Identifier;
import net.minecraft.util.Utils;

@Environment(EnvType.CLIENT)
public class DemoScreen extends Screen {
    private static final Identifier BACKGROUND_LOCATION = new Identifier("textures/gui/demo_background.png");

    @Override
    protected void init() {
        int i = -16;
        this.addButton(new ButtonWidget(1, this.width / 2 - 116, this.height / 2 + 62 + -16, 114, 20, I18n.translate("demo.help.buy")) {
            @Override
            public void click(double d, double e) {
                this.active = false;
                Utils.getOS().openUri("http://www.minecraft.net/store?source=demo");
            }
        });
        this.addButton(new ButtonWidget(2, this.width / 2 + 2, this.height / 2 + 62 + -16, 114, 20, I18n.translate("demo.help.later")) {
            @Override
            public void click(double d, double e) {
                DemoScreen.this.minecraft.openScreen(null);
                DemoScreen.this.minecraft.mouseHandler.grabMouse();
            }
        });
    }

    @Override
    public void renderBackground() {
        super.renderBackground();
        GlStateManager.m_64365553(1.0F, 1.0F, 1.0F, 1.0F);
        this.minecraft.getTextureManager().bind(BACKGROUND_LOCATION);
        int i = (this.width - 248) / 2;
        int j = (this.height - 166) / 2;
        this.drawTexture(i, j, 0, 0, 248, 166);
    }

    @Override
    public void render(int i, int j, float f) {
        this.renderBackground();
        int k = (this.width - 248) / 2 + 10;
        int l = (this.height - 166) / 2 + 8;
        this.textRenderer.draw(I18n.translate("demo.help.title"), k, l, 2039583);
        l += 12;
        GameOptions gameOptions = this.minecraft.options;
        this.textRenderer
            .draw(
                I18n.translate(
                    "demo.help.movementShort",
                    gameOptions.forwardKey.getDisplayName(),
                    gameOptions.leftKey.getDisplayName(),
                    gameOptions.backKey.getDisplayName(),
                    gameOptions.rightKey.getDisplayName()
                ),
                k,
                l,
                5197647
            );
        this.textRenderer.draw(I18n.translate("demo.help.movementMouse"), k, l + 12, 5197647);
        this.textRenderer.draw(I18n.translate("demo.help.jump", gameOptions.jumpKey.getDisplayName()), k, l + 24, 5197647);
        this.textRenderer.draw(I18n.translate("demo.help.inventory", gameOptions.inventoryKey.getDisplayName()), k, l + 36, 5197647);
        this.textRenderer.splitAndDraw(I18n.translate("demo.help.fullWrapped"), k, l + 68, 218, 2039583);
        super.render(i, j, f);
    }
}


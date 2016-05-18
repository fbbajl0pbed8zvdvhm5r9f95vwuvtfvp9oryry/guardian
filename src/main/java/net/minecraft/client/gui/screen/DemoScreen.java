package net.minecraft.client.gui.screen;

import java.net.URI;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.options.GameOptions;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.resource.Identifier;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class DemoScreen extends Screen {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final Identifier BACKGROUND_LOCATION = new Identifier("textures/gui/demo_background.png");

    @Override
    public void init() {
        this.buttons.clear();
        int i = -16;
        this.buttons.add(new ButtonWidget(1, this.width / 2 - 116, this.height / 2 + 62 + -16, 114, 20, I18n.translate("demo.help.buy")));
        this.buttons.add(new ButtonWidget(2, this.width / 2 + 2, this.height / 2 + 62 + -16, 114, 20, I18n.translate("demo.help.later")));
    }

    @Override
    protected void buttonClicked(ButtonWidget buttonWidget) {
        switch (buttonWidget.id) {
            case 1:
                buttonWidget.active = false;

                try {
                    Class<?> class_ = Class.forName("java.awt.Desktop");
                    Object object = class_.getMethod("getDesktop").invoke(null);
                    class_.getMethod("browse", URI.class).invoke(object, new URI("http://www.minecraft.net/store?source=demo"));
                } catch (Throwable throwable) {
                    LOGGER.error("Couldn't open link", throwable);
                }
                break;
            case 2:
                this.minecraft.openScreen(null);
                this.minecraft.lockMouse();
        }
    }

    @Override
    public void tick() {
        super.tick();
    }

    @Override
    public void renderBackground() {
        super.renderBackground();
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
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
                    GameOptions.getKeyName(gameOptions.forwardKey.getKeyCode()),
                    GameOptions.getKeyName(gameOptions.leftKey.getKeyCode()),
                    GameOptions.getKeyName(gameOptions.backKey.getKeyCode()),
                    GameOptions.getKeyName(gameOptions.rightKey.getKeyCode())
                ),
                k,
                l,
                5197647
            );
        this.textRenderer.draw(I18n.translate("demo.help.movementMouse"), k, l + 12, 5197647);
        this.textRenderer.draw(I18n.translate("demo.help.jump", GameOptions.getKeyName(gameOptions.jumpKey.getKeyCode())), k, l + 24, 5197647);
        this.textRenderer.draw(I18n.translate("demo.help.inventory", GameOptions.getKeyName(gameOptions.inventoryKey.getKeyCode())), k, l + 36, 5197647);
        this.textRenderer.splitAndDraw(I18n.translate("demo.help.fullWrapped"), k, l + 68, 218, 2039583);
        super.render(i, j, f);
    }
}


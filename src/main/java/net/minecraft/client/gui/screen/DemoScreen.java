package net.minecraft.client.gui.screen;

import java.net.URI;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.options.GameOptions;
import net.minecraft.client.resource.Identifier;
import net.minecraft.client.resource.language.I18n;
import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class DemoScreen extends Screen {
    private static final Identifier BACKGROUND_LOCATION = new Identifier("textures/gui/demo_background.png");

    @Override
    public void init() {
        this.buttons.clear();
        byte var1 = -16;
        this.buttons.add(new ButtonWidget(1, this.width / 2 - 116, this.height / 2 + 62 + var1, 114, 20, I18n.translate("demo.help.buy")));
        this.buttons.add(new ButtonWidget(2, this.width / 2 + 2, this.height / 2 + 62 + var1, 114, 20, I18n.translate("demo.help.later")));
    }

    @Override
    protected void buttonClicked(ButtonWidget var1) {
        switch (var1.id) {
            case 1:
                var1.active = false;

                try {
                    Class var2 = Class.forName("java.awt.Desktop");
                    Object var3 = var2.getMethod("getDesktop").invoke(null);
                    var2.getMethod("browse", URI.class).invoke(var3, new URI("http://www.minecraft.net/store?source=demo"));
                } catch (Throwable var4) {
                    var4.printStackTrace();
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
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        this.minecraft.getTextureManager().bind(BACKGROUND_LOCATION);
        int var1 = (this.width - 248) / 2;
        int var2 = (this.height - 166) / 2;
        this.drawTexture(var1, var2, 0, 0, 248, 166);
    }

    @Override
    public void render(int var1, int var2, float var3) {
        this.renderBackground();
        int var4 = (this.width - 248) / 2 + 10;
        int var5 = (this.height - 166) / 2 + 8;
        this.textRenderer.draw(I18n.translate("demo.help.title"), var4, var5, 2039583);
        var5 += 12;
        GameOptions var7 = this.minecraft.options;
        String var6 = I18n.translate("demo.help.movementShort");
        var6 = String.format(
            var6,
            Keyboard.getKeyName(var7.forwardKey.keyCode),
            Keyboard.getKeyName(var7.leftKey.keyCode),
            Keyboard.getKeyName(var7.backKey.keyCode),
            Keyboard.getKeyName(var7.rightKey.keyCode)
        );
        this.textRenderer.draw(var6, var4, var5, 5197647);
        var6 = I18n.translate("demo.help.movementMouse");
        this.textRenderer.draw(var6, var4, var5 + 12, 5197647);
        var6 = I18n.translate("demo.help.jump");
        var6 = String.format(var6, Keyboard.getKeyName(var7.jumpKey.keyCode));
        this.textRenderer.draw(var6, var4, var5 + 24, 5197647);
        var6 = I18n.translate("demo.help.inventory");
        var6 = String.format(var6, Keyboard.getKeyName(var7.inventoryKey.keyCode));
        this.textRenderer.draw(var6, var4, var5 + 36, 5197647);
        this.textRenderer.splitAndDraw(I18n.translate("demo.help.fullWrapped"), var4, var5 + 68, 218, 2039583);
        super.render(var1, var2, var3);
    }
}


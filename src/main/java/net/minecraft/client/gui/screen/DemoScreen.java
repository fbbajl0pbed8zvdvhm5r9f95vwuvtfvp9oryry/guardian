package net.minecraft.client.gui.screen;

import java.net.URI;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.option.GameOptions;
import net.minecraft.util.CommonI18n;
import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class DemoScreen extends Screen {
    @Override
    public void init() {
        this.buttons.clear();
        byte var1 = -16;
        this.buttons.add(new ButtonWidget(1, this.width / 2 - 116, this.height / 2 + 62 + var1, 114, 20, CommonI18n.translate("demo.help.buy")));
        this.buttons.add(new ButtonWidget(2, this.width / 2 + 2, this.height / 2 + 62 + var1, 114, 20, CommonI18n.translate("demo.help.later")));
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
                this.mc.openScreen(null);
                this.mc.closeScreen();
        }
    }

    @Override
    public void tick() {
        super.tick();
    }

    @Override
    public void renderBackground() {
        super.renderBackground();
        int var1 = this.mc.textureManager.getTextureFromPath("/gui/demo_bg.png");
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        this.mc.textureManager.bindTexture(var1);
        int var2 = (this.width - 248) / 2;
        int var3 = (this.height - 166) / 2;
        this.drawTexture(var2, var3, 0, 0, 248, 166);
    }

    @Override
    public void render(int var1, int var2, float var3) {
        this.renderBackground();
        int var4 = (this.width - 248) / 2 + 10;
        int var5 = (this.height - 166) / 2 + 8;
        this.textRenderer.draw(CommonI18n.translate("demo.help.title"), var4, var5, 2039583);
        var5 += 12;
        GameOptions var7 = this.mc.options;
        String var6 = CommonI18n.translate("demo.help.movementShort");
        var6 = String.format(
            var6,
            Keyboard.getKeyName(var7.forwardKey.code),
            Keyboard.getKeyName(var7.leftKey.code),
            Keyboard.getKeyName(var7.backKey.code),
            Keyboard.getKeyName(var7.rightKey.code)
        );
        this.textRenderer.draw(var6, var4, var5, 5197647);
        var6 = CommonI18n.translate("demo.help.movementMouse");
        this.textRenderer.draw(var6, var4, var5 + 12, 5197647);
        var6 = CommonI18n.translate("demo.help.jump");
        var6 = String.format(var6, Keyboard.getKeyName(var7.jumpKey.code));
        this.textRenderer.draw(var6, var4, var5 + 24, 5197647);
        var6 = CommonI18n.translate("demo.help.inventory");
        var6 = String.format(var6, Keyboard.getKeyName(var7.inventoryKey.code));
        this.textRenderer.draw(var6, var4, var5 + 36, 5197647);
        this.textRenderer.drawTrimmed(CommonI18n.translate("demo.help.fullWrapped"), var4, var5 + 68, 218, 2039583);
        super.render(var1, var2, var3);
    }
}


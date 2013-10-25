package net.minecraft.client.gui.screen;

import java.net.URI;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.option.GameOptions;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.util.Identifier;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class DemoScreen extends Screen {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final Identifier BACKGROUND_TEXTURE = new Identifier("textures/gui/demo_background.png");

    @Override
    public void method_21947() {
        this.field_22537.clear();
        byte var1 = -16;
        this.field_22537.add(new ButtonWidget(1, this.field_22535 / 2 - 116, this.field_22536 / 2 + 62 + var1, 114, 20, I18n.translate("demo.help.buy")));
        this.field_22537.add(new ButtonWidget(2, this.field_22535 / 2 + 2, this.field_22536 / 2 + 62 + var1, 114, 20, I18n.translate("demo.help.later")));
    }

    @Override
    protected void method_21930(ButtonWidget var1) {
        switch (var1.id) {
            case 1:
                var1.field_22511 = false;

                try {
                    Class var2 = Class.forName("java.awt.Desktop");
                    Object var3 = var2.getMethod("getDesktop").invoke(null);
                    var2.getMethod("browse", URI.class).invoke(var3, new URI("http://www.minecraft.net/store?source=demo"));
                } catch (Throwable var4) {
                    LOGGER.error("Couldn't open link", var4);
                }
                break;
            case 2:
                this.field_22534.setScreen(null);
                this.field_22534.closeScreen();
        }
    }

    @Override
    public void method_21936() {
        super.method_21936();
    }

    @Override
    public void method_21946() {
        super.method_21946();
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        this.field_22534.getTextureManager().bindTexture(BACKGROUND_TEXTURE);
        int var1 = (this.field_22535 - 248) / 2;
        int var2 = (this.field_22536 - 166) / 2;
        this.method_21883(var1, var2, 0, 0, 248, 166);
    }

    @Override
    public void method_21925(int var1, int var2, float var3) {
        this.method_21946();
        int var4 = (this.field_22535 - 248) / 2 + 10;
        int var5 = (this.field_22536 - 166) / 2 + 8;
        this.field_22540.draw(I18n.translate("demo.help.title"), var4, var5, 2039583);
        var5 += 12;
        GameOptions var6 = this.field_22534.options;
        this.field_22540
            .draw(
                I18n.translate(
                    "demo.help.movementShort",
                    GameOptions.getFormattedNameForKeyCode(var6.forwardKey.getCode()),
                    GameOptions.getFormattedNameForKeyCode(var6.leftKey.getCode()),
                    GameOptions.getFormattedNameForKeyCode(var6.backKey.getCode()),
                    GameOptions.getFormattedNameForKeyCode(var6.rightKey.getCode())
                ),
                var4,
                var5,
                5197647
            );
        this.field_22540.draw(I18n.translate("demo.help.movementMouse"), var4, var5 + 12, 5197647);
        this.field_22540.draw(I18n.translate("demo.help.jump", GameOptions.getFormattedNameForKeyCode(var6.jumpKey.getCode())), var4, var5 + 24, 5197647);
        this.field_22540
            .draw(I18n.translate("demo.help.inventory", GameOptions.getFormattedNameForKeyCode(var6.inventoryKey.getCode())), var4, var5 + 36, 5197647);
        this.field_22540.drawTrimmed(I18n.translate("demo.help.fullWrapped"), var4, var5 + 68, 218, 2039583);
        super.method_21925(var1, var2, var3);
    }
}


package net.minecraft.client;

import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.resource.language.I18n;
import org.lwjgl.input.Keyboard;

@Environment(EnvType.CLIENT)
public class class_1486 extends Screen {
    private TextFieldWidget field_5780;
    private class_1513 field_5781;
    private final Screen field_5782;
    private final class_1480 field_5783;
    private final int field_5784 = 0;
    private final int field_5785 = 1;
    private String field_5786 = "Could not invite the provided name";
    private String field_5787;
    private boolean field_5788;

    public class_1486(Screen var1, class_1480 var2, class_1513 var3) {
        this.field_5782 = var1;
        this.field_5783 = var2;
        this.field_5781 = var3;
    }

    @Override
    public void tick() {
        this.field_5780.tick();
    }

    @Override
    public void init() {
        Keyboard.enableRepeatEvents(true);
        this.buttons.clear();
        this.buttons.add(new ButtonWidget(0, this.width / 2 - 100, this.height / 4 + 96 + 12, I18n.method_5933("mco.configure.world.buttons.invite")));
        this.buttons.add(new ButtonWidget(1, this.width / 2 - 100, this.height / 4 + 120 + 12, I18n.method_5933("gui.cancel")));
        this.field_5780 = new TextFieldWidget(this.textRenderer, this.width / 2 - 100, 66, 200, 20);
        this.field_5780.setFocused(true);
    }

    @Override
    public void removed() {
        Keyboard.enableRepeatEvents(false);
    }

    @Override
    protected void buttonClicked(ButtonWidget var1) {
        if (var1.active) {
            if (var1.id == 1) {
                this.client.setScreen(this.field_5783);
            } else if (var1.id == 0) {
                class_1506 var2 = new class_1506(this.client.getSession());
                if (this.field_5780.getText() == null || this.field_5780.getText().isEmpty()) {
                    return;
                }

                try {
                    class_1513 var3 = var2.method_5088(this.field_5781.field_5904, this.field_5780.getText());
                    if (var3 != null) {
                        this.field_5781.field_5909 = var3.field_5909;
                        this.client.setScreen(new class_1480(this.field_5782, this.field_5781));
                    } else {
                        this.method_4969(this.field_5786);
                    }
                } catch (class_1516 var4) {
                    this.client.getLogManager().severe(var4.toString());
                    this.method_4969(var4.field_5924);
                } catch (IOException var5) {
                    this.client.getLogManager().warn("Realms: could not parse response");
                    this.method_4969(this.field_5786);
                }
            }
        }
    }

    private void method_4969(String var1) {
        this.field_5788 = true;
        this.field_5787 = var1;
    }

    @Override
    protected void keyPressed(char var1, int var2) {
        this.field_5780.keyPressed(var1, var2);
        if (var2 == 15) {
            if (this.field_5780.isFocused()) {
                this.field_5780.setFocused(false);
            } else {
                this.field_5780.setFocused(true);
            }
        }

        if (var2 == 28) {
            this.buttonClicked((ButtonWidget)this.buttons.get(0));
        }
    }

    @Override
    protected void mouseClicked(int var1, int var2, int var3) {
        super.mouseClicked(var1, var2, var3);
        this.field_5780.mouseClicked(var1, var2, var3);
    }

    @Override
    public void render(int var1, int var2, float var3) {
        this.renderBackground();
        this.drawWithShadow(this.textRenderer, I18n.method_5933("mco.configure.world.invite.profile.name"), this.width / 2 - 100, 53, 10526880);
        if (this.field_5788) {
            this.drawCenteredString(this.textRenderer, this.field_5787, this.width / 2, 100, 16711680);
        }

        this.field_5780.render();
        super.render(var1, var2, var3);
    }
}


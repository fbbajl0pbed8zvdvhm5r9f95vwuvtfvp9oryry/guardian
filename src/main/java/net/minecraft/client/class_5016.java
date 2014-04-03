package net.minecraft.client;

import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.client.util.Session;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.input.Keyboard;

@Environment(EnvType.CLIENT)
public class class_5016 extends Screen {
    private static final Logger field_22628 = LogManager.getLogger();
    private TextFieldWidget field_22629;
    private class_5067 field_22630;
    private final Screen field_22631;
    private final class_5009 field_22632;
    private final int field_22633 = 0;
    private final int field_22634 = 1;
    private String field_22635 = "Could not invite the provided name";
    private String field_22636;
    private boolean field_22637;

    public class_5016(Screen var1, class_5009 var2, class_5067 var3) {
        this.field_22631 = var1;
        this.field_22632 = var2;
        this.field_22630 = var3;
    }

    @Override
    public void method_21936() {
        this.field_22629.tick();
    }

    @Override
    public void method_21947() {
        Keyboard.enableRepeatEvents(true);
        this.field_22537.clear();
        this.field_22537
            .add(new ButtonWidget(0, this.field_22535 / 2 - 100, this.field_22536 / 4 + 96 + 12, I18n.translate("mco.configure.world.buttons.invite")));
        this.field_22537.add(new ButtonWidget(1, this.field_22535 / 2 - 100, this.field_22536 / 4 + 120 + 12, I18n.translate("gui.cancel")));
        this.field_22629 = new TextFieldWidget(this.field_22540, this.field_22535 / 2 - 100, 66, 200, 20);
        this.field_22629.setFocused(true);
    }

    @Override
    public void method_21933() {
        Keyboard.enableRepeatEvents(false);
    }

    @Override
    protected void method_21930(ButtonWidget var1) {
        if (var1.field_22511) {
            if (var1.id == 1) {
                this.field_22534.setScreen(this.field_22632);
            } else if (var1.id == 0) {
                Session var2 = this.field_22534.getSession();
                class_5058 var3 = new class_5058(var2.getSessionId(), var2.getUsername(), "1.7.6-pre1", MinecraftClient.getInstance().getNetworkProxy());
                if (this.field_22629.getText() == null || this.field_22629.getText().isEmpty()) {
                    return;
                }

                try {
                    class_5067 var4 = var3.method_22265(this.field_22630.field_22850, this.field_22629.getText());
                    if (var4 != null) {
                        this.field_22630.field_22856 = var4.field_22856;
                        this.field_22534.setScreen(new class_5009(this.field_22631, this.field_22630));
                    } else {
                        this.method_22041(this.field_22635);
                    }
                } catch (class_5084 var5) {
                    field_22628.error("Couldn't invite user");
                    this.method_22041(var5.field_22906);
                } catch (IOException var6) {
                    field_22628.error("Couldn't parse response inviting user", var6);
                    this.method_22041(this.field_22635);
                }
            }
        }
    }

    private void method_22041(String var1) {
        this.field_22637 = true;
        this.field_22636 = var1;
    }

    @Override
    protected void method_21924(char var1, int var2) {
        this.field_22629.keyPressed(var1, var2);
        if (var2 == 15) {
            if (this.field_22629.isFocused()) {
                this.field_22629.setFocused(false);
            } else {
                this.field_22629.setFocused(true);
            }
        }

        if (var2 == 28 || var2 == 156) {
            this.method_21930((ButtonWidget)this.field_22537.get(0));
        }

        if (var2 == 1) {
            this.field_22534.setScreen(this.field_22632);
        }
    }

    @Override
    protected void method_21926(int var1, int var2, int var3) {
        super.method_21926(var1, var2, var3);
        this.field_22629.mouseClicked(var1, var2, var3);
    }

    @Override
    public void method_21925(int var1, int var2, float var3) {
        this.method_21946();
        this.method_21884(this.field_22540, I18n.translate("mco.configure.world.invite.profile.name"), this.field_22535 / 2 - 100, 53, 10526880);
        if (this.field_22637) {
            this.method_21881(this.field_22540, this.field_22636, this.field_22535 / 2, 100, 16711680);
        }

        this.field_22629.render();
        super.method_21925(var1, var2, var3);
    }
}


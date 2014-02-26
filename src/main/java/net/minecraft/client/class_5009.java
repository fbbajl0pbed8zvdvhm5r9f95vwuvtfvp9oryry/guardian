package net.minecraft.client;

import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_5025;
import net.minecraft.class_5054;
import net.minecraft.client.gui.screen.ConfirmScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.client.util.Session;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.input.Keyboard;

@Environment(EnvType.CLIENT)
public class class_5009 extends Screen {
    private static final Logger field_22582 = LogManager.getLogger();
    private final Screen field_22586;
    private class_5067 field_22587;
    private class_5011 field_22588;
    private int field_22589;
    private int field_22590;
    private int field_22591;
    private int field_22592 = -1;
    private String field_22593;
    private ButtonWidget field_22594;
    private ButtonWidget field_22595;
    private ButtonWidget field_22913;
    private ButtonWidget field_22914;
    private ButtonWidget field_22575;
    private ButtonWidget field_22576;
    private ButtonWidget field_22577;
    private boolean field_22578;
    private ButtonWidget field_22912;

    public class_5009(Screen var1, class_5067 var2) {
        this.field_22586 = var1;
        this.field_22587 = var2;
    }

    @Override
    public void method_21936() {
    }

    @Override
    public void method_21947() {
        this.field_22589 = this.field_22535 / 2 - 150;
        this.field_22590 = 150;
        this.field_22591 = this.field_22535 / 2 + 2;
        Keyboard.enableRepeatEvents(true);
        this.field_22537.clear();
        if (this.field_22587.field_22854 == class_5070.CLOSED) {
            this.field_22912 = new ButtonWidget(
                0, this.field_22589, this.method_21992(12), this.field_22590 - 8, 20, I18n.translate("mco.configure.world.buttons.open")
            );
            this.field_22537.add(this.field_22912);
            this.field_22912.field_22511 = !this.field_22587.field_22858;
        } else {
            this.field_22912 = new ButtonWidget(
                1, this.field_22589, this.method_21992(12), this.field_22590 - 8, 20, I18n.translate("mco.configure.world.buttons.close")
            );
            this.field_22537.add(this.field_22912);
            this.field_22912.field_22511 = !this.field_22587.field_22858;
        }

        this.field_22537
            .add(
                this.field_22575 = new ButtonWidget(
                    8, this.field_22591, this.method_21992(7), this.field_22590, 20, I18n.translate("mco.configure.world.buttons.startMiniGame")
                )
            );
        this.field_22537
            .add(
                this.field_22576 = new ButtonWidget(
                    7, this.field_22591, this.method_21992(9), this.field_22590, 20, I18n.translate("mco.configure.world.buttons.subscription")
                )
            );
        this.field_22537
            .add(
                this.field_22594 = new ButtonWidget(
                    5, this.field_22591, this.method_21992(3), this.field_22590, 20, I18n.translate("mco.configure.world.buttons.edit")
                )
            );
        this.field_22537
            .add(
                this.field_22577 = new ButtonWidget(
                    9, this.field_22591, this.method_21992(5), this.field_22590 / 2 - 2, 20, I18n.translate("mco.configure.world.buttons.backup")
                )
            );
        this.field_22537
            .add(
                this.field_22595 = new ButtonWidget(
                    6,
                    this.field_22591 + this.field_22590 / 2 + 3,
                    this.method_21992(5),
                    this.field_22590 / 2 - 2,
                    20,
                    I18n.translate("mco.configure.world.buttons.reset")
                )
            );
        this.field_22537
            .add(
                this.field_22913 = new ButtonWidget(
                    4, this.field_22589, this.method_21992(10), this.field_22590 / 2 - 5, 20, I18n.translate("mco.configure.world.buttons.invite")
                )
            );
        this.field_22537
            .add(
                this.field_22914 = new ButtonWidget(
                    3,
                    this.field_22589 + this.field_22590 / 2 - 3,
                    this.method_21992(10),
                    this.field_22590 / 2 - 5,
                    20,
                    I18n.translate("mco.configure.world.buttons.uninvite")
                )
            );
        this.field_22537
            .add(
                new ButtonWidget(
                    10, this.field_22591 + this.field_22590 / 2 + 2, this.method_21992(12), this.field_22590 / 2 - 2, 20, I18n.translate("gui.back")
                )
            );
        this.field_22588 = new class_5011(this);
        this.field_22594.field_22511 = !this.field_22587.field_22858;
        this.field_22595.field_22511 = !this.field_22587.field_22858;
        this.field_22913.field_22511 = !this.field_22587.field_22858;
        this.field_22575.field_22511 = !this.field_22587.field_22858;
        this.field_22914.field_22511 = !this.field_22587.field_22858 && this.field_22592 >= 0;
        boolean var1 = this.field_22587.field_22859;
        if (var1) {
            this.field_22575.field_22510 = I18n.translate("mco.configure.world.buttons.modifyMiniGame");
            this.field_22594.field_22511 = false;
            this.field_22595.field_22511 = false;
            this.field_22577.field_22511 = false;
        }
    }

    private int method_21992(int var1) {
        return 40 + var1 * 13;
    }

    @Override
    public void method_21933() {
        Keyboard.enableRepeatEvents(false);
    }

    @Override
    protected void method_21930(ButtonWidget var1) {
        if (var1.field_22511) {
            if (var1.id == 10) {
                if (this.field_22578) {
                    ((class_5029)this.field_22586).method_22149();
                }

                this.field_22534.setScreen(this.field_22586);
            } else if (var1.id == 5) {
                this.field_22534.setScreen(new class_5015(this, this.field_22586, this.field_22587));
            } else if (var1.id == 1) {
                String var2 = I18n.translate("mco.configure.world.close.question.line1");
                String var3 = I18n.translate("mco.configure.world.close.question.line2");
                this.field_22534.setScreen(new class_5017(this, class_5018.INFO, var2, var3, 1));
            } else if (var1.id == 0) {
                this.method_22029();
            } else if (var1.id == 4) {
                this.field_22534.setScreen(new class_5016(this.field_22586, this, this.field_22587));
            } else if (var1.id == 3) {
                this.method_22031();
            } else if (var1.id == 6) {
                this.field_22534.setScreen(new class_5051(this, this.field_22587));
            } else if (var1.id == 8) {
                if (this.field_22587.field_22859) {
                    this.field_22534.setScreen(new class_5025(this, this.field_22587));
                } else {
                    this.field_22534.setScreen(new class_5054(this, this.field_22587));
                }
            } else if (var1.id == 7) {
                this.field_22534.setScreen(new class_5056(this, this.field_22587));
            } else if (var1.id == 9) {
                this.field_22534.setScreen(new class_5002(this, this.field_22587.field_22850, this.field_22587.field_22858));
            }
        }
    }

    private void method_22029() {
        Session var1 = this.field_22534.getSession();
        class_5058 var2 = new class_5058(var1.getSessionId(), var1.getUsername(), "1.7.5", MinecraftClient.getInstance().getNetworkProxy());

        try {
            Boolean var3 = var2.method_22284(this.field_22587.field_22850);
            if (var3) {
                this.field_22578 = true;
                this.field_22587.field_22854 = class_5070.OPEN;
                this.method_21947();
            }
        } catch (class_5084 var4) {
            field_22582.error("Couldn't open world");
        } catch (IOException var5) {
            field_22582.error("Could not parse response opening world");
        }
    }

    private void method_22030() {
        Session var1 = this.field_22534.getSession();
        class_5058 var2 = new class_5058(var1.getSessionId(), var1.getUsername(), "1.7.5", MinecraftClient.getInstance().getNetworkProxy());

        try {
            boolean var3 = var2.method_22287(this.field_22587.field_22850);
            if (var3) {
                this.field_22578 = true;
                this.field_22587.field_22854 = class_5070.CLOSED;
                this.method_21947();
            }
        } catch (class_5084 var4) {
            field_22582.error("Couldn't close world");
        } catch (IOException var5) {
            field_22582.error("Could not parse response closing world");
        }
    }

    private void method_22031() {
        if (this.field_22592 >= 0 && this.field_22592 < this.field_22587.field_22856.size()) {
            this.field_22593 = (String)this.field_22587.field_22856.get(this.field_22592);
            ConfirmScreen var1 = new ConfirmScreen(this, "Question", I18n.translate("mco.configure.world.uninvite.question") + " '" + this.field_22593 + "'", 3);
            this.field_22534.setScreen(var1);
        }
    }

    @Override
    public void method_22355(boolean var1, int var2) {
        if (var2 == 3) {
            if (var1) {
                Session var3 = this.field_22534.getSession();
                class_5058 var4 = new class_5058(var3.getSessionId(), var3.getUsername(), "1.7.5", MinecraftClient.getInstance().getNetworkProxy());

                try {
                    var4.method_22258(this.field_22587.field_22850, this.field_22593);
                } catch (class_5084 var6) {
                    field_22582.error("Couldn't uninvite user");
                }

                this.method_22004(this.field_22592);
                this.field_22914.field_22511 = false;
            }

            this.field_22534.setScreen(new class_5009(this.field_22586, this.field_22587));
        } else if (var2 == 1) {
            if (var1) {
                this.method_22030();
            }

            this.field_22534.setScreen(this);
        }
    }

    private void method_22004(int var1) {
        this.field_22587.field_22856.remove(var1);
    }

    @Override
    protected void method_21924(char var1, int var2) {
    }

    @Override
    protected void method_21926(int var1, int var2, int var3) {
        super.method_21926(var1, var2, var3);
    }

    @Override
    public void method_21925(int var1, int var2, float var3) {
        this.method_21946();
        this.field_22588.method_22099(var1, var2, var3);
        this.method_21881(this.field_22540, I18n.translate("mco.configure.world.title"), this.field_22535 / 2, 17, 16777215);
        this.method_21881(this.field_22540, this.field_22587.method_22322(), this.field_22535 / 2, 30, 8388479);
        this.method_21884(this.field_22540, I18n.translate("mco.configure.world.status"), this.field_22591, this.method_21992(1), 10526880);
        this.method_21884(this.field_22540, this.method_22359(), this.field_22591, this.method_21992(2), 16777215);
        this.method_21884(this.field_22540, I18n.translate("mco.configure.world.invited"), this.field_22589, this.method_21992(1), 10526880);
        super.method_21925(var1, var2, var3);
    }

    private String method_22359() {
        if (this.field_22587.field_22858) {
            return "Expired";
        }

        String var1 = this.field_22587.field_22854.name().toLowerCase();
        return Character.toUpperCase(var1.charAt(0)) + var1.substring(1);
    }
}


package net.minecraft.client;

import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.ConfirmScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.util.Language;
import org.lwjgl.input.Keyboard;

@Environment(EnvType.CLIENT)
public class class_1480 extends Screen {
    private final Screen field_5734;
    private class_1513 field_5735;
    private class_1481 field_5736;
    private int field_5737;
    private int field_5738;
    private int field_5739;
    private int field_5740 = -1;
    private String field_5741;
    private ButtonWidget field_5742;
    private ButtonWidget field_5743;
    private ButtonWidget field_5744;
    private ButtonWidget field_5745;
    private ButtonWidget field_5746;
    private ButtonWidget field_5747;
    private ButtonWidget field_5748;
    private boolean field_5749;

    public class_1480(Screen var1, class_1513 var2) {
        this.field_5734 = var1;
        this.field_5735 = var2;
    }

    @Override
    public void tick() {
    }

    @Override
    public void init() {
        Language var1 = Language.getInstance();
        this.field_5737 = this.width / 2 - 200;
        this.field_5738 = 180;
        this.field_5739 = this.width / 2;
        Keyboard.enableRepeatEvents(true);
        this.buttons.clear();
        if (this.field_5735.field_5907.equals("CLOSED")) {
            this.buttons
                .add(
                    this.field_5742 = new ButtonWidget(
                        0, this.field_5737, this.method_4948(12), this.field_5738 / 2 - 2, 20, var1.translate("mco.configure.world.buttons.open")
                    )
                );
            this.field_5742.active = !this.field_5735.field_5911;
        } else {
            this.buttons
                .add(
                    this.field_5743 = new ButtonWidget(
                        1, this.field_5737, this.method_4948(12), this.field_5738 / 2 - 2, 20, var1.translate("mco.configure.world.buttons.close")
                    )
                );
            this.field_5743.active = !this.field_5735.field_5911;
        }

        this.buttons
            .add(
                this.field_5748 = new ButtonWidget(
                    7,
                    this.field_5737 + this.field_5738 / 2 + 2,
                    this.method_4948(12),
                    this.field_5738 / 2 - 2,
                    20,
                    var1.translate("mco.configure.world.buttons.subscription")
                )
            );
        this.buttons
            .add(
                this.field_5744 = new ButtonWidget(
                    5, this.field_5737, this.method_4948(10), this.field_5738 / 2 - 2, 20, var1.translate("mco.configure.world.buttons.edit")
                )
            );
        this.buttons
            .add(
                this.field_5745 = new ButtonWidget(
                    6,
                    this.field_5737 + this.field_5738 / 2 + 2,
                    this.method_4948(10),
                    this.field_5738 / 2 - 2,
                    20,
                    var1.translate("mco.configure.world.buttons.reset")
                )
            );
        this.buttons
            .add(
                this.field_5746 = new ButtonWidget(
                    4, this.field_5739, this.method_4948(10), this.field_5738 / 2 - 2, 20, var1.translate("mco.configure.world.buttons.invite")
                )
            );
        this.buttons
            .add(
                this.field_5747 = new ButtonWidget(
                    3,
                    this.field_5739 + this.field_5738 / 2 + 2,
                    this.method_4948(10),
                    this.field_5738 / 2 - 2,
                    20,
                    var1.translate("mco.configure.world.buttons.uninvite")
                )
            );
        this.buttons.add(new ButtonWidget(10, this.field_5739, this.method_4948(12), this.field_5738, 20, var1.translate("gui.back")));
        this.field_5736 = new class_1481(this);
        this.field_5744.active = !this.field_5735.field_5911;
        this.field_5745.active = !this.field_5735.field_5911;
        this.field_5746.active = !this.field_5735.field_5911;
        this.field_5747.active = !this.field_5735.field_5911;
    }

    private int method_4948(int var1) {
        return 40 + var1 * 13;
    }

    @Override
    public void removed() {
        Keyboard.enableRepeatEvents(false);
    }

    @Override
    protected void buttonClicked(ButtonWidget var1) {
        if (var1.active) {
            if (var1.id == 10) {
                if (this.field_5749) {
                    ((class_1498)this.field_5734).method_5028(this.field_5735.field_5904);
                }

                this.mc.openScreen(this.field_5734);
            } else if (var1.id == 5) {
                this.mc.openScreen(new class_1485(this, this.field_5734, this.field_5735));
            } else if (var1.id == 1) {
                Language var2 = Language.getInstance();
                String var3 = var2.translate("mco.configure.world.close.question.line1");
                String var4 = var2.translate("mco.configure.world.close.question.line2");
                this.mc.openScreen(new class_1487(this, "Warning!", var3, var4, 1));
            } else if (var1.id == 0) {
                this.method_4958();
            } else if (var1.id == 4) {
                this.mc.openScreen(new class_1486(this.field_5734, this, this.field_5735));
            } else if (var1.id == 3) {
                this.method_4960();
            } else if (var1.id == 6) {
                this.mc.openScreen(new class_1503(this, this.field_5735));
            } else if (var1.id == 7) {
                this.mc.openScreen(new class_1505(this, this.field_5735));
            }
        }
    }

    private void method_4958() {
        class_1506 var1 = new class_1506(this.mc.session);

        try {
            Boolean var2 = var1.method_5090(this.field_5735.field_5904);
            if (var2) {
                this.field_5749 = true;
                this.field_5735.field_5907 = "OPEN";
                this.init();
            }
        } catch (class_1516 var3) {
        } catch (IOException var4) {
        }
    }

    private void method_4959() {
        class_1506 var1 = new class_1506(this.mc.session);

        try {
            boolean var2 = var1.method_5092(this.field_5735.field_5904);
            if (var2) {
                this.field_5749 = true;
                this.field_5735.field_5907 = "CLOSED";
                this.init();
            }
        } catch (class_1516 var3) {
        } catch (IOException var4) {
        }
    }

    private void method_4960() {
        if (this.field_5740 >= 0 && this.field_5740 < this.field_5735.field_5909.size()) {
            this.field_5741 = (String)this.field_5735.field_5909.get(this.field_5740);
            Language var1 = Language.getInstance();
            ConfirmScreen var2 = new ConfirmScreen(this, "Warning!", var1.translate("mco.configure.world.uninvite.question") + " '" + this.field_5741 + "'", 3);
            this.mc.openScreen(var2);
        }
    }

    @Override
    public void confirmResult(boolean var1, int var2) {
        if (var2 == 3) {
            if (var1) {
                class_1506 var3 = new class_1506(this.mc.session);

                try {
                    var3.method_5081(this.field_5735.field_5904, this.field_5741);
                } catch (class_1516 var5) {
                    System.err.println("Could not uninvite the selected user");
                }

                this.method_4954(this.field_5740);
            }

            this.mc.openScreen(new class_1480(this.field_5734, this.field_5735));
        }

        if (var2 == 1) {
            if (var1) {
                this.method_4959();
            }

            this.mc.openScreen(this);
        }
    }

    private void method_4954(int var1) {
        this.field_5735.field_5909.remove(var1);
    }

    @Override
    protected void keyPressed(char var1, int var2) {
    }

    @Override
    protected void mouseClicked(int var1, int var2, int var3) {
        super.mouseClicked(var1, var2, var3);
    }

    @Override
    public void render(int var1, int var2, float var3) {
        Language var4 = Language.getInstance();
        this.renderBackground();
        this.field_5736.method_5014(var1, var2, var3);
        this.drawCenteredString(this.textRenderer, var4.translate("mco.configure.world.title"), this.width / 2, 17, 16777215);
        this.drawWithShadow(this.textRenderer, var4.translate("mco.configure.world.name"), this.field_5737, this.method_4948(1), 10526880);
        this.drawWithShadow(this.textRenderer, this.field_5735.method_5117(), this.field_5737, this.method_4948(2), 16777215);
        this.drawWithShadow(this.textRenderer, var4.translate("mco.configure.world.description"), this.field_5737, this.method_4948(4), 10526880);
        this.drawWithShadow(this.textRenderer, this.field_5735.method_5112(), this.field_5737, this.method_4948(5), 16777215);
        this.drawWithShadow(this.textRenderer, var4.translate("mco.configure.world.owner"), this.field_5737, this.method_4948(7), 10526880);
        this.drawWithShadow(this.textRenderer, this.field_5735.field_5908, this.field_5737, this.method_4948(8), 16777215);
        this.drawWithShadow(this.textRenderer, var4.translate("mco.configure.world.invited"), this.field_5739, this.method_4948(1), 10526880);
        super.render(var1, var2, var3);
    }
}


package net.minecraft.client;

import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.ConfirmScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.resource.language.I18n;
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
    private ButtonWidget field_6333;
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
        this.field_5737 = this.width / 2 - 200;
        this.field_5738 = 180;
        this.field_5739 = this.width / 2;
        Keyboard.enableRepeatEvents(true);
        this.buttons.clear();
        if (this.field_5735.field_5907.equals("CLOSED")) {
            this.buttons
                .add(
                    this.field_5742 = new ButtonWidget(
                        0, this.field_5737, this.method_4948(12), this.field_5738 / 2 - 2, 20, I18n.method_5933("mco.configure.world.buttons.open")
                    )
                );
            this.field_5742.active = !this.field_5735.field_5911;
        } else {
            this.buttons
                .add(
                    this.field_5743 = new ButtonWidget(
                        1, this.field_5737, this.method_4948(12), this.field_5738 / 2 - 2, 20, I18n.method_5933("mco.configure.world.buttons.close")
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
                    I18n.method_5933("mco.configure.world.buttons.subscription")
                )
            );
        this.buttons
            .add(
                this.field_5744 = new ButtonWidget(
                    5, this.field_5737, this.method_4948(10), this.field_5738 / 2 - 2, 20, I18n.method_5933("mco.configure.world.buttons.edit")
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
                    I18n.method_5933("mco.configure.world.buttons.reset")
                )
            );
        this.buttons
            .add(
                this.field_5746 = new ButtonWidget(
                    4, this.field_5739, this.method_4948(10), this.field_5738 / 2 - 2, 20, I18n.method_5933("mco.configure.world.buttons.invite")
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
                    I18n.method_5933("mco.configure.world.buttons.uninvite")
                )
            );
        this.buttons
            .add(
                this.field_6333 = new ButtonWidget(
                    8, this.field_5739, this.method_4948(12), this.field_5738 / 2 - 2, 20, I18n.method_5933("mco.configure.world.buttons.backup")
                )
            );
        this.buttons
            .add(
                new ButtonWidget(10, this.field_5739 + this.field_5738 / 2 + 2, this.method_4948(12), this.field_5738 / 2 - 2, 20, I18n.method_5933("gui.back"))
            );
        this.field_5736 = new class_1481(this);
        this.field_5744.active = !this.field_5735.field_5911;
        this.field_5745.active = !this.field_5735.field_5911;
        this.field_5746.active = !this.field_5735.field_5911;
        this.field_5747.active = !this.field_5735.field_5911;
        this.field_6333.active = !this.field_5735.field_5911;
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

                this.client.setScreen(this.field_5734);
            } else if (var1.id == 5) {
                this.client.setScreen(new class_1485(this, this.field_5734, this.field_5735));
            } else if (var1.id == 1) {
                String var2 = I18n.method_5933("mco.configure.world.close.question.line1");
                String var3 = I18n.method_5933("mco.configure.world.close.question.line2");
                this.client.setScreen(new class_1487(this, class_1608.INFO, var2, var3, 1));
            } else if (var1.id == 0) {
                this.method_4958();
            } else if (var1.id == 4) {
                this.client.setScreen(new class_1486(this.field_5734, this, this.field_5735));
            } else if (var1.id == 3) {
                this.method_4960();
            } else if (var1.id == 6) {
                this.client.setScreen(new class_1503(this, this.field_5735));
            } else if (var1.id == 7) {
                this.client.setScreen(new class_1505(this, this.field_5735));
            } else if (var1.id == 8) {
                this.client.setScreen(new class_1603(this, this.field_5735.field_5904));
            }
        }
    }

    private void method_4958() {
        class_1506 var1 = new class_1506(this.client.getSession());

        try {
            Boolean var2 = var1.method_5090(this.field_5735.field_5904);
            if (var2) {
                this.field_5749 = true;
                this.field_5735.field_5907 = "OPEN";
                this.init();
            }
        } catch (class_1516 var3) {
            this.client.getLogManager().severe(var3.toString());
        } catch (IOException var4) {
            this.client.getLogManager().warn("Realms: could not parse response");
        }
    }

    private void method_4959() {
        class_1506 var1 = new class_1506(this.client.getSession());

        try {
            boolean var2 = var1.method_5092(this.field_5735.field_5904);
            if (var2) {
                this.field_5749 = true;
                this.field_5735.field_5907 = "CLOSED";
                this.init();
            }
        } catch (class_1516 var3) {
            this.client.getLogManager().severe(var3.toString());
        } catch (IOException var4) {
            this.client.getLogManager().warn("Realms: could not parse response");
        }
    }

    private void method_4960() {
        if (this.field_5740 >= 0 && this.field_5740 < this.field_5735.field_5909.size()) {
            this.field_5741 = (String)this.field_5735.field_5909.get(this.field_5740);
            ConfirmScreen var1 = new ConfirmScreen(
                this, "Warning!", I18n.method_5933("mco.configure.world.uninvite.question") + " '" + this.field_5741 + "'", 3
            );
            this.client.setScreen(var1);
        }
    }

    @Override
    public void confirmResult(boolean var1, int var2) {
        if (var2 == 3) {
            if (var1) {
                class_1506 var3 = new class_1506(this.client.getSession());

                try {
                    var3.method_5081(this.field_5735.field_5904, this.field_5741);
                } catch (class_1516 var5) {
                    this.client.getLogManager().severe(var5.toString());
                }

                this.method_4954(this.field_5740);
            }

            this.client.setScreen(new class_1480(this.field_5734, this.field_5735));
        }

        if (var2 == 1) {
            if (var1) {
                this.method_4959();
            }

            this.client.setScreen(this);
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
        this.renderBackground();
        this.field_5736.method_5014(var1, var2, var3);
        this.drawCenteredString(this.textRenderer, I18n.method_5933("mco.configure.world.title"), this.width / 2, 17, 16777215);
        this.drawWithShadow(this.textRenderer, I18n.method_5933("mco.configure.world.name"), this.field_5737, this.method_4948(1), 10526880);
        this.drawWithShadow(this.textRenderer, this.field_5735.method_5117(), this.field_5737, this.method_4948(2), 16777215);
        this.drawWithShadow(this.textRenderer, I18n.method_5933("mco.configure.world.description"), this.field_5737, this.method_4948(4), 10526880);
        this.drawWithShadow(this.textRenderer, this.field_5735.method_5112(), this.field_5737, this.method_4948(5), 16777215);
        this.drawWithShadow(this.textRenderer, I18n.method_5933("mco.configure.world.status"), this.field_5737, this.method_4948(7), 10526880);
        this.drawWithShadow(this.textRenderer, this.method_4961(), this.field_5737, this.method_4948(8), 16777215);
        this.drawWithShadow(this.textRenderer, I18n.method_5933("mco.configure.world.invited"), this.field_5739, this.method_4948(1), 10526880);
        super.render(var1, var2, var3);
    }

    private String method_4961() {
        if (this.field_5735.field_5911) {
            return "Expired";
        }

        String var1 = this.field_5735.field_5907.toLowerCase();
        return Character.toUpperCase(var1.charAt(0)) + var1.substring(1);
    }
}


package net.minecraft.client;

import java.io.IOException;
import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_5010;
import net.minecraft.class_5025;
import net.minecraft.class_5054;
import net.minecraft.class_5076;
import net.minecraft.client.gui.screen.ConfirmScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.IdentifiableBooleanConsumer;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.client.util.Session;
import net.minecraft.util.Identifier;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class class_5009 extends Screen implements IdentifiableBooleanConsumer {
    private static final Logger field_22582 = LogManager.getLogger();
    private static final Identifier field_22583 = new Identifier("textures/gui/widgets.png");
    private static final Identifier field_22584 = new Identifier("textures/gui/icons.png");
    private String field_22585;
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
    private ButtonWidget field_22575;
    private ButtonWidget field_22576;
    private ButtonWidget field_22577;
    private boolean field_22578;
    private boolean field_22579 = false;
    private boolean field_22580 = false;
    private volatile Set field_22581;

    public class_5009(Screen var1, class_5067 var2) {
        this.field_22586 = var1;
        this.field_22587 = var2;
    }

    @Override
    public void method_21936() {
        super.method_21936();
    }

    @Override
    public void method_21947() {
        this.method_22014();
        this.field_22589 = this.field_22535 / 2 - 160;
        this.field_22590 = 150;
        this.field_22591 = this.field_22535 / 2 + 12;
        Keyboard.enableRepeatEvents(true);
        this.field_22537.clear();
        this.field_22537
            .add(
                this.field_22594 = new ButtonWidget(
                    5, this.field_22591, this.method_21992(4), this.field_22590, 20, I18n.translate("mco.configure.world.buttons.edit")
                )
            );
        this.field_22537
            .add(
                this.field_22577 = new ButtonWidget(
                    9, this.field_22591, this.method_21992(6), this.field_22590 / 2 - 2, 20, I18n.translate("mco.configure.world.buttons.backup")
                )
            );
        this.field_22537
            .add(
                this.field_22595 = new ButtonWidget(
                    6,
                    this.field_22591 + this.field_22590 / 2 + 3,
                    this.method_21992(6),
                    this.field_22590 / 2 - 2,
                    20,
                    I18n.translate("mco.configure.world.buttons.reset")
                )
            );
        this.field_22537
            .add(
                this.field_22575 = new ButtonWidget(
                    8, this.field_22591, this.method_21992(2), this.field_22590, 20, I18n.translate("mco.configure.world.buttons.startMiniGame")
                )
            );
        this.field_22537
            .add(
                this.field_22576 = new ButtonWidget(
                    7, this.field_22591, this.method_21992(8), this.field_22590, 20, I18n.translate("mco.configure.world.buttons.subscription")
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
        this.field_22575.field_22511 = !this.field_22587.field_22858;
        boolean var1 = this.field_22587.field_22859;
        if (var1) {
            this.field_22575.field_22510 = I18n.translate("mco.configure.world.buttons.modifyMiniGame");
            this.field_22594.field_22511 = false;
            this.field_22595.field_22511 = false;
            this.field_22577.field_22511 = false;
        }
    }

    private void method_22014() {
        new class_5010(this).start();
    }

    private int method_21992(int var1) {
        return 40 + var1 * 13;
    }

    @Override
    public void method_21933() {
        Keyboard.enableRepeatEvents(false);
    }

    @Override
    public void method_21930(ButtonWidget var1) {
        if (var1.field_22511) {
            if (var1.id == 10) {
                this.method_22017();
            } else if (var1.id == 5) {
                this.field_22534.setScreen(new class_5015(this, this.field_22586, this.field_22587));
            } else if (var1.id == 1) {
                String var2 = I18n.translate("mco.configure.world.close.question.line1");
                String var3 = I18n.translate("mco.configure.world.close.question.line2");
                this.field_22534.setScreen(new class_5017(this, class_5018.INFO, var2, var3, 1));
            } else if (var1.id == 0) {
                this.method_22029();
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

    @Override
    protected void method_21924(char var1, int var2) {
        if (var2 == 1) {
            this.method_22017();
        }
    }

    private void method_22017() {
        if (this.field_22578) {
            ((class_5029)this.field_22586).method_22149();
        }

        this.field_22534.setScreen(this.field_22586);
    }

    private void method_22027() {
        Session var1 = this.field_22534.getSession();
        class_5058 var2 = new class_5058(var1.getSessionId(), var1.getUsername(), "1.7.8", MinecraftClient.getInstance().getNetworkProxy());
        String var3 = ((class_5076)this.field_22587.field_22856.get(this.field_22592)).method_22334();

        try {
            var2.method_22276(this.field_22587.field_22850, var3);
            this.method_22014();
        } catch (class_5084 var5) {
            field_22582.error("Couldn't op the user");
        }
    }

    private void method_22028() {
        Session var1 = this.field_22534.getSession();
        class_5058 var2 = new class_5058(var1.getSessionId(), var1.getUsername(), "1.7.8", MinecraftClient.getInstance().getNetworkProxy());
        String var3 = ((class_5076)this.field_22587.field_22856.get(this.field_22592)).method_22334();

        try {
            var2.method_22279(this.field_22587.field_22850, var3);
            this.method_22014();
        } catch (class_5084 var5) {
            field_22582.error("Couldn't deop the user");
        }
    }

    private void method_22029() {
        Session var1 = this.field_22534.getSession();
        class_5058 var2 = new class_5058(var1.getSessionId(), var1.getUsername(), "1.7.8", MinecraftClient.getInstance().getNetworkProxy());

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
        class_5058 var2 = new class_5058(var1.getSessionId(), var1.getUsername(), "1.7.8", MinecraftClient.getInstance().getNetworkProxy());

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
            class_5076 var1 = (class_5076)this.field_22587.field_22856.get(this.field_22592);
            this.field_22593 = var1.method_22337();
            ConfirmScreen var2 = new ConfirmScreen(
                this, "Question", I18n.translate("mco.configure.world.uninvite.question") + " '" + var1.method_22334() + "'", 3
            );
            this.field_22534.setScreen(var2);
        }
    }

    @Override
    public void confirmResult(boolean var1, int var2) {
        if (var2 == 3) {
            if (var1) {
                Session var3 = this.field_22534.getSession();
                class_5058 var4 = new class_5058(var3.getSessionId(), var3.getUsername(), "1.7.8", MinecraftClient.getInstance().getNetworkProxy());

                try {
                    var4.method_22258(this.field_22587.field_22850, this.field_22593);
                } catch (class_5084 var6) {
                    field_22582.error("Couldn't uninvite user");
                }

                this.method_22004(this.field_22592);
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
    protected void method_21926(int var1, int var2, int var3) {
        if (this.field_22580 && !this.field_22587.field_22858) {
            this.method_22029();
        } else if (this.field_22579 && !this.field_22587.field_22858) {
            String var4 = I18n.translate("mco.configure.world.close.question.line1");
            String var5 = I18n.translate("mco.configure.world.close.question.line2");
            this.field_22534.setScreen(new class_5017(this, class_5018.INFO, var4, var5, 1));
        }

        super.method_21926(var1, var2, var3);
    }

    @Override
    public void method_21925(int var1, int var2, float var3) {
        this.field_22585 = null;
        this.field_22580 = false;
        this.field_22579 = false;
        this.method_21946();
        this.field_22588.method_22099(var1, var2, var3);
        this.method_21881(this.field_22540, I18n.translate("mco.configure.world.title"), this.field_22535 / 2, 17, 16777215);
        String var4 = this.field_22587.method_22322();
        int var5 = this.field_22540.getStringWidth(var4);
        if (this.field_22587.field_22854 == class_5070.OPEN) {
            this.method_21881(this.field_22540, var4, this.field_22535 / 2, 30, 8388479);
        } else if (this.field_22587.field_22854 == class_5070.CLOSED) {
            this.method_21881(this.field_22540, var4, this.field_22535 / 2, 30, 13421772);
        } else {
            this.method_21881(this.field_22540, var4, this.field_22535 / 2, 30, 8388479);
        }

        int var6 = this.field_22535 / 2 - var5 / 2 - 13;
        this.method_22001(var6, 30, var1, var2);
        this.method_21884(this.field_22540, I18n.translate("mco.configure.world.invited"), this.field_22589, this.method_21992(1), 10526880);
        super.method_21925(var1, var2, var3);
        if (this.field_22585 != null) {
            this.method_22000(this.field_22585, var1, var2);
        }
    }

    protected void method_22000(String var1, int var2, int var3) {
        if (var1 != null) {
            int var4 = var2 + 12;
            int var5 = var3 - 12;
            int var6 = this.field_22540.getStringWidth(var1);
            this.method_21879(var4 - 3, var5 - 3, var4 + var6 + 3, var5 + 8 + 3, -1073741824, -1073741824);
            this.field_22540.method_956(var1, var4, var5, -1);
        }
    }

    private void method_22001(int var1, int var2, int var3, int var4) {
        if (this.field_22587.field_22858) {
            this.method_22012(var1, var2, var3, var4);
        } else if (this.field_22587.field_22854 == class_5070.CLOSED) {
            this.method_22018(var1, var2, var3, var4);
        } else if (this.field_22587.field_22854 == class_5070.OPEN) {
            this.method_22015(var1, var2, var3, var4);
        } else if (this.field_22587.field_22854 == class_5070.ADMIN_LOCK) {
            this.method_22020(var1, var2, var3, var4);
        }
    }

    private void method_22005(int var1, int var2, int var3, int var4) {
        this.field_22534.getTextureManager().bindTexture(field_22584);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        GL11.glPushMatrix();
        this.method_21883(var1, var2, 11, 217, 8, 7);
        GL11.glPopMatrix();
        if (var3 >= var1 && var3 <= var1 + 9 && var4 >= var2 && var4 <= var2 + 9) {
            this.field_22585 = I18n.translate("mco.configure.world.invites.remove.tooltip");
        }
    }

    private void method_22007(int var1, int var2, int var3, int var4) {
        this.field_22534.getTextureManager().bindTexture(field_22583);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        GL11.glPushMatrix();
        this.method_21883(var1, var2, 198, 30, 8, 8);
        GL11.glPopMatrix();
        if (var3 >= var1 && var3 <= var1 + 9 && var4 >= var2 && var4 <= var2 + 9) {
            this.field_22585 = I18n.translate("mco.configure.world.invites.ops.tooltip");
        }
    }

    private void method_22009(int var1, int var2, int var3, int var4) {
        this.field_22534.getTextureManager().bindTexture(field_22583);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        GL11.glPushMatrix();
        this.method_21883(var1, var2, 206, 30, 8, 8);
        GL11.glPopMatrix();
        if (var3 >= var1 && var3 <= var1 + 9 && var4 >= var2 && var4 <= var2 + 9) {
            this.field_22585 = I18n.translate("mco.configure.world.invites.normal.tooltip");
        }
    }

    private void method_22012(int var1, int var2, int var3, int var4) {
        this.field_22534.getTextureManager().bindTexture(field_22583);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        GL11.glPushMatrix();
        GL11.glScalef(0.5F, 0.5F, 0.5F);
        this.method_21883(var1 * 2, var2 * 2, 191, 0, 16, 15);
        GL11.glPopMatrix();
        if (var3 >= var1 && var3 <= var1 + 9 && var4 >= var2 && var4 <= var2 + 9) {
            this.field_22585 = I18n.translate("mco.selectServer.expired");
        }
    }

    private void method_22015(int var1, int var2, int var3, int var4) {
        this.field_22534.getTextureManager().bindTexture(field_22583);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        GL11.glPushMatrix();
        GL11.glScalef(0.5F, 0.5F, 0.5F);
        int var5 = var1 - 12;
        this.method_21883(var5 * 2, var2 * 2, 32, 166, 32, 16);
        GL11.glPopMatrix();
        if (var3 >= var5 && var3 <= var5 + 16 && var4 >= var2 && var4 <= var2 + 8) {
            this.field_22585 = I18n.translate("mco.selectServer.closeserver");
            this.field_22579 = true;
        }
    }

    private void method_22018(int var1, int var2, int var3, int var4) {
        this.field_22534.getTextureManager().bindTexture(field_22583);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        GL11.glPushMatrix();
        GL11.glScalef(0.5F, 0.5F, 0.5F);
        int var5 = var1 - 12;
        this.method_21883(var5 * 2, var2 * 2, 0, 166, 32, 16);
        GL11.glPopMatrix();
        if (var3 >= var5 && var3 <= var5 + 16 && var4 >= var2 && var4 <= var2 + 8) {
            this.field_22585 = I18n.translate("mco.selectServer.openserver");
            this.field_22580 = true;
        }
    }

    private void method_22020(int var1, int var2, int var3, int var4) {
        this.field_22534.getTextureManager().bindTexture(field_22583);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        GL11.glPushMatrix();
        GL11.glScalef(0.5F, 0.5F, 0.5F);
        this.method_21883(var1 * 2, var2 * 2, 223, 0, 16, 15);
        GL11.glPopMatrix();
        if (var3 >= var1 && var3 <= var1 + 9 && var4 >= var2 && var4 <= var2 + 9) {
            this.field_22585 = I18n.translate("mco.selectServer.locked");
        }
    }
}


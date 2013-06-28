package net.minecraft.client;

import com.google.common.collect.Lists;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.Serializable;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.network.Packet;
import net.minecraft.network.ServerAddress;
import net.minecraft.util.CommonI18n;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
import net.minecraft.util.SharedConstants;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class class_1498 extends Screen {
    private static final Identifier field_6356 = new Identifier("textures/gui/widgets.png");
    private Screen field_5850;
    private class_1500 field_5851;
    private static int field_5852;
    private static final Object field_5853 = new Object();
    private long field_6357 = -1L;
    private ButtonWidget field_5855;
    private ButtonWidget field_5856;
    private class_1478 field_5857;
    private ButtonWidget field_5858;
    private String field_5859;
    private static class_1491 field_5860 = new class_1491();
    private boolean field_5861;
    private List field_5862 = Lists.newArrayList();
    private volatile int field_5863 = 0;
    private Long field_5864;
    private int field_5865;

    public class_1498(Screen var1) {
        this.field_5850 = var1;
    }

    @Override
    public void init() {
        Keyboard.enableRepeatEvents(true);
        this.buttons.clear();
        field_5860.method_5671(this.client.getSession());
        if (!this.field_5861) {
            this.field_5861 = true;
            this.field_5851 = new class_1500(this);
        } else {
            this.field_5851.method_4987(this.width, this.height, 32, this.height - 64);
        }

        this.method_5051();
    }

    public void method_5051() {
        this.buttons.add(this.field_5858 = new ButtonWidget(1, this.width / 2 - 154, this.height - 52, 100, 20, CommonI18n.translate("mco.selectServer.play")));
        this.buttons
            .add(this.field_5856 = new ButtonWidget(2, this.width / 2 - 48, this.height - 52, 100, 20, CommonI18n.translate("mco.selectServer.create")));
        this.buttons
            .add(this.field_5855 = new ButtonWidget(3, this.width / 2 + 58, this.height - 52, 100, 20, CommonI18n.translate("mco.selectServer.configure")));
        this.buttons
            .add(this.field_5857 = new class_1478(4, this.width / 2 - 154, this.height - 28, 154, 20, CommonI18n.translate("mco.selectServer.moreinfo")));
        this.buttons.add(new ButtonWidget(0, this.width / 2 + 6, this.height - 28, 153, 20, CommonI18n.translate("gui.cancel")));
        class_1513 var1 = this.method_5638(this.field_6357);
        this.field_5858.active = var1 != null && var1.field_5907.equals("OPEN") && !var1.field_5911;
        this.field_5856.active = this.field_5863 > 0;
        if (var1 != null && !var1.field_5908.equals(this.client.getSession().getUsername())) {
            this.field_5855.message = CommonI18n.translate("mco.selectServer.leave");
        }
    }

    @Override
    public void tick() {
        super.tick();
        this.field_5865++;
        if (field_5860.method_5000()) {
            List var1 = field_5860.method_5006();

            for (class_1513 var3 : var1) {
                for (class_1513 var5 : this.field_5862) {
                    if (var3.field_5904 == var5.field_5904) {
                        var3.method_5114(var5);
                        if (this.field_5864 != null && this.field_5864 == var3.field_5904) {
                            this.field_5864 = null;
                            var3.field_5916 = false;
                        }
                        break;
                    }
                }
            }

            this.field_5863 = field_5860.method_5676();
            this.field_5862 = var1;
            field_5860.method_5004();
        }

        this.field_5856.active = this.field_5863 > 0;
    }

    @Override
    public void removed() {
        Keyboard.enableRepeatEvents(false);
    }

    @Override
    protected void buttonClicked(ButtonWidget var1) {
        if (var1.active) {
            if (var1.id == 1) {
                this.method_5644(this.field_6357);
            } else if (var1.id == 3) {
                this.method_5649();
            } else if (var1.id == 0) {
                field_5860.method_5007();
                this.client.setScreen(this.field_5850);
            } else if (var1.id == 2) {
                field_5860.method_5007();
                this.client.setScreen(new class_1482(this));
            } else if (var1.id == 4) {
                this.field_5857.method_4945("http://realms.minecraft.net/");
            } else {
                this.field_5851.method_4991(var1);
            }
        }
    }

    private void method_5649() {
        class_1513 var1 = this.method_5638(this.field_6357);
        if (var1 != null) {
            if (this.client.getSession().getUsername().equals(var1.field_5908)) {
                class_1513 var2 = this.method_5038(var1.field_5904);
                if (var2 != null) {
                    field_5860.method_5007();
                    this.client.setScreen(new class_1480(this, var2));
                }
            } else {
                String var4 = CommonI18n.translate("mco.configure.world.leave.question.line1");
                String var3 = CommonI18n.translate("mco.configure.world.leave.question.line2");
                this.client.setScreen(new class_1487(this, class_1608.INFO, var4, var3, 3));
            }
        }
    }

    private class_1513 method_5638(long var1) {
        for (class_1513 var4 : this.field_5862) {
            if (var4.field_5904 == var1) {
                return var4;
            }
        }

        return null;
    }

    private int method_5641(long var1) {
        for (int var3 = 0; var3 < this.field_5862.size(); var3++) {
            if (((class_1513)this.field_5862.get(var3)).field_5904 == var1) {
                return var3;
            }
        }

        return -1;
    }

    @Override
    public void confirmResult(boolean var1, int var2) {
        if (var2 == 3 && var1) {
            new class_1499(this).start();
        }

        this.client.setScreen(this);
    }

    private void method_5650() {
        int var1 = this.method_5641(this.field_6357);
        if (this.field_5862.size() - 1 == var1) {
            var1--;
        }

        if (this.field_5862.size() == 0) {
            var1 = -1;
        }

        if (var1 >= 0 && var1 < this.field_5862.size()) {
            this.field_6357 = ((class_1513)this.field_5862.get(var1)).field_5904;
        }
    }

    public void method_5028(long var1) {
        this.field_6357 = -1L;
        this.field_5864 = var1;
    }

    private class_1513 method_5038(long var1) {
        class_1506 var3 = new class_1506(this.client.getSession());

        try {
            return var3.method_5080(var1);
        } catch (class_1516 var5) {
            this.client.getLogManager().severe(var5.toString());
        } catch (IOException var6) {
            this.client.getLogManager().warn("Realms: could not parse response");
        }

        return null;
    }

    @Override
    protected void keyPressed(char var1, int var2) {
        if (var2 == 59) {
            this.client.options.hideServerAddress = !this.client.options.hideServerAddress;
            this.client.options.save();
        } else {
            if (var2 == 28) {
                this.buttonClicked((ButtonWidget)this.buttons.get(0));
            } else {
                super.keyPressed(var1, var2);
            }
        }
    }

    @Override
    public void render(int var1, int var2, float var3) {
        this.field_5859 = null;
        this.renderBackground();
        this.field_5851.method_4986(var1, var2, var3);
        this.drawCenteredString(this.textRenderer, CommonI18n.translate("mco.title"), this.width / 2, 20, 16777215);
        super.render(var1, var2, var3);
        if (this.field_5859 != null) {
            this.method_5036(this.field_5859, var1, var2);
        }

        this.method_5637(var1, var2);
    }

    @Override
    protected void mouseClicked(int var1, int var2, int var3) {
        super.mouseClicked(var1, var2, var3);
        if (this.method_5640(var1, var2) && field_5860.method_5675() != 0) {
            class_1612 var4 = new class_1612(this);
            this.client.setScreen(var4);
        }
    }

    private void method_5637(int var1, int var2) {
        int var3 = field_5860.method_5675();
        boolean var4 = this.method_5640(var1, var2);
        this.client.getTextureManager().bindTexture(field_6356);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        GL11.glPushMatrix();
        this.drawTexture(this.width / 2 + 58, 15, var4 ? 166 : 182, 22, 16, 16);
        GL11.glPopMatrix();
        if (var3 != 0) {
            int var5 = 198 + (Math.min(var3, 6) - 1) * 8;
            int var6 = (int)(Math.max(0.0F, Math.max(MathHelper.sin((10 + this.field_5865) * 0.57F), MathHelper.cos(this.field_5865 * 0.35F))) * -6.0F);
            this.client.getTextureManager().bindTexture(field_6356);
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            GL11.glPushMatrix();
            this.drawTexture(this.width / 2 + 58 + 4, 19 + var6, var5, 22, 8, 8);
            GL11.glPopMatrix();
        }

        if (var4 && var3 != 0) {
            int var9 = var1 + 12;
            int var10 = var2 - 12;
            String var7 = CommonI18n.translate("mco.invites.pending");
            int var8 = this.textRenderer.getStringWidth(var7);
            this.fillGradient(var9 - 3, var10 - 3, var9 + var8 + 3, var10 + 8 + 3, -1073741824, -1073741824);
            this.textRenderer.method_956(var7, var9, var10, -1);
        }
    }

    private boolean method_5640(int var1, int var2) {
        int var3 = this.width / 2 + 56;
        int var4 = this.width / 2 + 78;
        byte var5 = 13;
        byte var6 = 27;
        return var3 <= var1 && var1 <= var4 && var5 <= var2 && var2 <= var6;
    }

    private void method_5644(long var1) {
        class_1513 var3 = this.method_5638(var1);
        if (var3 != null) {
            field_5860.method_5007();
            class_1488 var4 = new class_1488(this.client, this, new class_1496(this, var3));
            var4.method_4972();
            this.client.setScreen(var4);
        }
    }

    private void method_5042(int var1, int var2, int var3, int var4) {
        this.client.getTextureManager().bindTexture(field_6356);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        GL11.glPushMatrix();
        GL11.glScalef(0.5F, 0.5F, 0.5F);
        this.drawTexture(var1 * 2, var2 * 2, 191, 0, 16, 15);
        GL11.glPopMatrix();
        if (var3 >= var1 && var3 <= var1 + 9 && var4 >= var2 && var4 <= var2 + 9) {
            this.field_5859 = CommonI18n.translate("mco.selectServer.expired");
        }
    }

    private void method_5037(int var1, int var2, int var3, int var4, int var5) {
        if (this.field_5865 % 20 < 10) {
            this.client.getTextureManager().bindTexture(field_6356);
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            GL11.glPushMatrix();
            GL11.glScalef(0.5F, 0.5F, 0.5F);
            this.drawTexture(var1 * 2, var2 * 2, 207, 0, 16, 15);
            GL11.glPopMatrix();
        }

        if (var3 >= var1 && var3 <= var1 + 9 && var4 >= var2 && var4 <= var2 + 9) {
            if (var5 == 0) {
                this.field_5859 = CommonI18n.translate("mco.selectServer.expires.soon");
            } else if (var5 == 1) {
                this.field_5859 = CommonI18n.translate("mco.selectServer.expires.day");
            } else {
                this.field_5859 = CommonI18n.translate("mco.selectServer.expires.days", var5);
            }
        }
    }

    private void method_5046(int var1, int var2, int var3, int var4) {
        this.client.getTextureManager().bindTexture(field_6356);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        GL11.glPushMatrix();
        GL11.glScalef(0.5F, 0.5F, 0.5F);
        this.drawTexture(var1 * 2, var2 * 2, 207, 0, 16, 15);
        GL11.glPopMatrix();
        if (var3 >= var1 && var3 <= var1 + 9 && var4 >= var2 && var4 <= var2 + 9) {
            this.field_5859 = CommonI18n.translate("mco.selectServer.open");
        }
    }

    private void method_5048(int var1, int var2, int var3, int var4) {
        this.client.getTextureManager().bindTexture(field_6356);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        GL11.glPushMatrix();
        GL11.glScalef(0.5F, 0.5F, 0.5F);
        this.drawTexture(var1 * 2, var2 * 2, 223, 0, 16, 15);
        GL11.glPopMatrix();
        if (var3 >= var1 && var3 <= var1 + 9 && var4 >= var2 && var4 <= var2 + 9) {
            this.field_5859 = CommonI18n.translate("mco.selectServer.closed");
        }
    }

    protected void method_5036(String var1, int var2, int var3) {
        if (var1 != null) {
            int var4 = var2 + 12;
            int var5 = var3 - 12;
            int var6 = this.textRenderer.getStringWidth(var1);
            this.fillGradient(var4 - 3, var5 - 3, var4 + var6 + 3, var5 + 8 + 3, -1073741824, -1073741824);
            this.textRenderer.method_956(var1, var4, var5, -1);
        }
    }

    private void method_5035(class_1513 var1) {
        if (var1.field_5915.equals("")) {
            var1.field_5915 = Formatting.GRAY + "" + 0;
        }

        var1.field_5913 = 73;
        ServerAddress var2 = ServerAddress.parse(var1.field_5910);
        Socket var3 = null;
        DataInputStream var4 = null;
        DataOutputStream var5 = null;

        try {
            var3 = new Socket();
            var3.setSoTimeout(3000);
            var3.setTcpNoDelay(true);
            var3.setTrafficClass(18);
            var3.connect(new InetSocketAddress(var2.getAddress(), var2.getPort()), 3000);
            var4 = new DataInputStream(var3.getInputStream());
            var5 = new DataOutputStream(var3.getOutputStream());
            var5.write(254);
            var5.write(1);
            if (var4.read() != 255) {
                throw new IOException("Bad message");
            }

            String var6 = Packet.readString(var4, 256);
            char[] var7 = var6.toCharArray();

            for (int var8 = 0; var8 < var7.length; var8++) {
                if (var7[var8] != 167 && var7[var8] != 0 && SharedConstants.FONT_CHARS.indexOf(var7[var8]) < 0) {
                    var7[var8] = '?';
                }
            }

            var6 = new String(var7);
            if (var6.startsWith("§") && var6.length() > 1) {
                String[] var30 = var6.substring(1).split("\u0000");
                if (MathHelper.parseInt(var30[0], 0) == 1) {
                    var1.field_5913 = MathHelper.parseInt(var30[1], var1.field_5913);
                    var1.field_23069 = var30[2];
                    int var31 = MathHelper.parseInt(var30[4], 0);
                    int var32 = MathHelper.parseInt(var30[5], 0);
                    if (var31 >= 0 && var32 >= 0) {
                        var1.field_5915 = Formatting.GRAY + "" + var31;
                    } else {
                        var1.field_5915 = "" + Formatting.DARK_GRAY + "???";
                    }
                } else {
                    var1.field_23069 = "???";
                    var1.field_5913 = 74;
                    var1.field_5915 = "" + Formatting.DARK_GRAY + "???";
                }
            } else {
                String[] var29 = var6.split("§");
                Serializable var28 = var29[0];
                int var9 = -1;
                int var10 = -1;

                try {
                    var9 = Integer.parseInt(var29[1]);
                    var10 = Integer.parseInt(var29[2]);
                } catch (Exception var25) {
                }

                var1.field_5906 = Formatting.GRAY + var28;
                if (var9 >= 0 && var10 > 0) {
                    var1.field_5915 = Formatting.GRAY + "" + var9;
                } else {
                    var1.field_5915 = "" + Formatting.DARK_GRAY + "???";
                }

                var1.field_23069 = "1.3";
                var1.field_5913 = 72;
            }
        } finally {
            try {
                if (var4 != null) {
                    var4.close();
                }
            } catch (Throwable var24) {
            }

            try {
                if (var5 != null) {
                    var5.close();
                }
            } catch (Throwable var23) {
            }

            try {
                if (var3 != null) {
                    var3.close();
                }
            } catch (Throwable var22) {
            }
        }
    }
}


package net.minecraft.client;

import com.google.common.collect.Lists;
import com.google.common.util.concurrent.ThreadFactoryBuilder;
import java.io.IOException;
import java.net.URI;
import java.util.List;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.concurrent.ThreadPoolExecutor;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_5043;
import net.minecraft.class_5047;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.client.util.Session;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class class_5029 extends Screen {
    private static final Logger field_22726 = LogManager.getLogger();
    private static final Identifier field_22727 = new Identifier("textures/gui/widgets.png");
    private static final Identifier field_22728 = new Identifier("textures/gui/title/minecraft.png");
    private static class_5039 field_22729 = new class_5039();
    private static class_5045 field_22730 = new class_5045();
    private static final ThreadPoolExecutor field_22731 = new ScheduledThreadPoolExecutor(
        5, new ThreadFactoryBuilder().setNameFormat("Server Pinger #%d").setDaemon(true).build()
    );
    private Screen field_22732;
    private class_5031 field_22733;
    private long field_22734 = -1L;
    private ButtonWidget field_22735;
    private ButtonWidget field_22736;
    private ButtonWidget field_22737;
    private ButtonWidget field_22738;
    private String field_22739;
    private boolean field_22721;
    private List field_22722 = Lists.newArrayList();
    private volatile int field_22723 = 0;
    private int field_22724;
    private boolean field_22725 = false;

    public class_5029(Screen var1) {
        this.field_22732 = var1;
    }

    @Override
    public void method_21947() {
        Keyboard.enableRepeatEvents(true);
        this.field_22537.clear();
        field_22729.method_22204();
        if (!this.field_22721) {
            this.field_22721 = true;
            this.field_22733 = new class_5031(this);
        } else {
            this.field_22733.method_22067(this.field_22535, this.field_22536, 32, this.field_22536 - 64);
        }

        this.method_22147();
    }

    public void method_22147() {
        this.field_22537
            .add(this.field_22737 = new ButtonWidget(1, this.field_22535 / 2 - 154, this.field_22536 - 52, 154, 20, I18n.translate("mco.selectServer.play")));
        this.field_22537
            .add(this.field_22736 = new ButtonWidget(5, this.field_22535 / 2 + 6, this.field_22536 - 52, 154, 20, I18n.translate("mco.selectServer.leave")));
        this.field_22537
            .add(
                this.field_22735 = new ButtonWidget(3, this.field_22535 / 2 - 154, this.field_22536 - 28, 102, 20, I18n.translate("mco.selectServer.configure"))
            );
        this.field_22537
            .add(this.field_22738 = new ButtonWidget(2, this.field_22535 / 2 - 48, this.field_22536 - 28, 102, 20, I18n.translate("mco.selectServer.buy")));
        this.field_22537.add(new ButtonWidget(0, this.field_22535 / 2 + 58, this.field_22536 - 28, 102, 20, I18n.translate("gui.back")));
        class_5067 var1 = this.method_22117(this.field_22734);
        this.field_22737.field_22511 = var1 != null && var1.field_22854 == class_5070.OPEN && !var1.field_22858;
        this.field_22735.field_22511 = var1 != null
            && var1.field_22854 != class_5070.ADMIN_LOCK
            && var1.field_22855.equals(this.field_22534.getSession().getUsername());
        this.field_22736.field_22511 = var1 != null
            && var1.field_22854 != class_5070.ADMIN_LOCK
            && !var1.field_22855.equals(this.field_22534.getSession().getUsername());
    }

    @Override
    public void method_21936() {
        super.method_21936();
        this.field_22724++;
        if (field_22729.method_22208(class_5043.SERVER_LIST)) {
            List var1 = field_22729.method_22215();

            for (class_5067 var3 : var1) {
                for (class_5067 var5 : this.field_22722) {
                    if (var3.field_22850 == var5.field_22850) {
                        var3.method_22318(var5);
                        break;
                    }
                }
            }

            this.field_22722 = var1;
        }

        if (field_22729.method_22208(class_5043.PENDING_INVITE)) {
            this.field_22723 = field_22729.method_22216();
        }

        field_22729.method_22211();
    }

    @Override
    public void method_21933() {
        Keyboard.enableRepeatEvents(false);
    }

    @Override
    protected void method_21930(ButtonWidget var1) {
        if (var1.field_22511) {
            if (var1.id == 1) {
                this.method_22138(this.field_22734);
            } else if (var1.id == 3) {
                this.method_22170();
            } else if (var1.id == 5) {
                this.method_22172();
            } else if (var1.id == 0) {
                this.method_22166();
                this.field_22534.setScreen(this.field_22732);
            } else if (var1.id == 2) {
                this.method_22166();
                this.field_22534.setScreen(new class_5006(this));
            } else if (var1.id == 4) {
                this.method_22168();
            } else {
                this.field_22733.method_22064(var1);
            }
        }
    }

    private void method_22166() {
        field_22729.method_22217();
        field_22730.method_22226();
    }

    private void method_22168() {
        String var1 = I18n.translate("mco.more.info.question.line1");
        String var2 = I18n.translate("mco.more.info.question.line2");
        this.field_22534.setScreen(new class_5017(this, class_5018.INFO, var1, var2, 4));
    }

    private void method_22170() {
        class_5067 var1 = this.method_22117(this.field_22734);
        if (var1 != null && this.field_22534.getSession().getUsername().equals(var1.field_22855)) {
            class_5067 var2 = this.method_22132(var1.field_22850);
            if (var2 != null) {
                this.method_22166();
                this.field_22534.setScreen(new class_5009(this, var2));
            }
        }
    }

    private void method_22172() {
        class_5067 var1 = this.method_22117(this.field_22734);
        if (var1 != null && !this.field_22534.getSession().getUsername().equals(var1.field_22855)) {
            String var2 = I18n.translate("mco.configure.world.leave.question.line1");
            String var3 = I18n.translate("mco.configure.world.leave.question.line2");
            this.field_22534.setScreen(new class_5017(this, class_5018.INFO, var2, var3, 5));
        }
    }

    private class_5067 method_22117(long var1) {
        for (class_5067 var4 : this.field_22722) {
            if (var4.field_22850 == var1) {
                return var4;
            }
        }

        return null;
    }

    private int method_22125(long var1) {
        for (int var3 = 0; var3 < this.field_22722.size(); var3++) {
            if (((class_5067)this.field_22722.get(var3)).field_22850 == var1) {
                return var3;
            }
        }

        return -1;
    }

    @Override
    public void method_22355(boolean var1, int var2) {
        if (var2 == 5 && var1) {
            class_5047.field_22791.submit(new class_5030(this));
        }

        this.field_22534.setScreen(this);
    }

    private void method_22174() {
        int var1 = this.method_22125(this.field_22734);
        if (this.field_22722.size() - 1 == var1) {
            var1--;
        }

        if (this.field_22722.size() == 0) {
            var1 = -1;
        }

        if (var1 >= 0 && var1 < this.field_22722.size()) {
            this.field_22734 = ((class_5067)this.field_22722.get(var1)).field_22850;
        }
    }

    public void method_22149() {
        this.field_22734 = -1L;
    }

    private class_5067 method_22132(long var1) {
        Session var3 = this.field_22534.getSession();
        class_5058 var4 = new class_5058(var3.getSessionId(), var3.getUsername(), "1.7.6-pre1", MinecraftClient.getInstance().getNetworkProxy());

        try {
            return var4.method_22257(var1);
        } catch (class_5084 var6) {
            field_22726.error("Couldn't get own world");
        } catch (IOException var7) {
            field_22726.error("Couldn't parse response getting own world");
        }

        return null;
    }

    @Override
    protected void method_21924(char var1, int var2) {
        if (var2 == 59) {
            this.field_22534.options.hideServerAddress = !this.field_22534.options.hideServerAddress;
            this.field_22534.options.save();
        } else if (var2 == 28 || var2 == 156) {
            this.method_21930((ButtonWidget)this.field_22537.get(0));
        } else if (var2 == 1) {
            this.method_22166();
            this.field_22534.setScreen(this.field_22732);
        } else {
            super.method_21924(var1, var2);
        }
    }

    @Override
    public void method_21925(int var1, int var2, float var3) {
        this.field_22739 = null;
        this.method_21946();
        this.field_22733.method_22059(var1, var2, var3);
        this.method_22130(this.field_22535 / 2 - 50, 7);
        this.method_22123(var1, var2);
        super.method_21925(var1, var2, var3);
        if (this.field_22739 != null) {
            this.method_22129(this.field_22739, var1, var2);
        }

        this.method_22136(var1, var2);
    }

    private void method_22123(int var1, int var2) {
        String var3 = I18n.translate("mco.selectServer.whatisrealms");
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        GL11.glPushMatrix();
        int var4 = 3368635;
        int var5 = 7107012;
        int var6 = this.field_22540.getStringWidth(var3) / 2;
        byte var7 = 10;
        byte var8 = 15;
        int var9 = this.field_22535 - var6 - var7;
        int var10 = var9 + var6 + 1;
        byte var11 = var8;
        int var12 = var11 + this.field_22540.fontHeight;
        GL11.glTranslatef(var9, var11, 0.0F);
        GL11.glScalef(0.5F, 0.5F, 0.5F);
        if (var9 <= var1 && var1 <= var10 && var11 <= var2 && var2 <= var12) {
            this.field_22725 = true;
            this.method_21884(this.field_22540, var3, 0, 0, var5);
        } else {
            this.field_22725 = false;
            this.method_21884(this.field_22540, var3, 0, 0, var4);
        }

        GL11.glPopMatrix();
    }

    private void method_22130(int var1, int var2) {
        this.field_22534.getTextureManager().bindTexture(field_22728);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        GL11.glPushMatrix();
        GL11.glScalef(0.5F, 0.5F, 0.5F);
        this.method_21883(var1 * 2, var2 * 2, 0, 97, 200, 50);
        GL11.glPopMatrix();
    }

    @Override
    protected void method_21926(int var1, int var2, int var3) {
        super.method_21926(var1, var2, var3);
        if (this.method_22142(var1, var2) && this.field_22723 != 0) {
            this.method_22166();
            class_5034 var4 = new class_5034(this.field_22732);
            this.field_22534.setScreen(var4);
        }

        if (this.field_22725) {
            this.method_22122("https://minecraft.net/realms");
        }
    }

    private void method_22122(String var1) {
        try {
            URI var2 = new URI(var1);
            Class var3 = Class.forName("java.awt.Desktop");
            Object var4 = var3.getMethod("getDesktop").invoke(null);
            var3.getMethod("browse", URI.class).invoke(var4, var2);
        } catch (Throwable var5) {
            field_22726.error("Couldn't open link");
        }
    }

    private void method_22136(int var1, int var2) {
        int var3 = this.field_22723;
        boolean var4 = this.method_22142(var1, var2);
        int var5 = this.field_22535 / 2 + 58;
        byte var6 = 12;
        if (var3 != 0) {
            float var7 = 0.25F + (1.0F + MathHelper.sin(this.field_22724 * 0.5F)) * 0.25F;
            int var8 = 0xFF000000 | (int)(var7 * 64.0F) << 16 | (int)(var7 * 64.0F) << 8 | (int)(var7 * 64.0F) << 0;
            this.method_21879(var5 - 2, 10, var5 + 18, 30, var8, var8);
            var8 = 0xFF000000 | (int)(var7 * 255.0F) << 16 | (int)(var7 * 255.0F) << 8 | (int)(var7 * 255.0F) << 0;
            this.method_21879(var5 - 2, 10, var5 + 18, 11, var8, var8);
            this.method_21879(var5 - 2, 10, var5 - 1, 30, var8, var8);
            this.method_21879(var5 + 17, 10, var5 + 18, 30, var8, var8);
            this.method_21879(var5 - 2, 29, var5 + 18, 30, var8, var8);
        }

        this.field_22534.getTextureManager().bindTexture(field_22727);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        GL11.glPushMatrix();
        this.method_21883(var5, 12, var4 ? 166 : 182, 22, 16, 16);
        GL11.glPopMatrix();
        if (var3 != 0) {
            int var12 = 198 + (Math.min(var3, 6) - 1) * 8;
            int var15 = (int)(Math.max(0.0F, Math.max(MathHelper.sin((10 + this.field_22724) * 0.57F), MathHelper.cos(this.field_22724 * 0.35F))) * -6.0F);
            this.field_22534.getTextureManager().bindTexture(field_22727);
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            GL11.glPushMatrix();
            this.method_21883(var5 + 4, 16 + var15, var12, 22, 8, 8);
            GL11.glPopMatrix();
        }

        boolean var13 = var4 || var3 != 0;
        if (var13) {
            int var16 = var1 + 12;
            int var9 = var2 - 12;
            if (!var4) {
                var16 = var5 + 22;
                var9 = 12;
            }

            String var10;
            if (var3 != 0) {
                var10 = I18n.translate("mco.invites.pending");
            } else {
                var10 = I18n.translate("mco.invites.nopending");
            }

            int var11 = this.field_22540.getStringWidth(var10);
            this.method_21879(var16 - 3, var9 - 3, var16 + var11 + 3, var9 + 8 + 3, -1073741824, -1073741824);
            this.field_22540.method_956(var10, var16, var9, -1);
        }
    }

    private boolean method_22142(int var1, int var2) {
        int var3 = this.field_22535 / 2 + 56;
        int var4 = this.field_22535 / 2 + 78;
        byte var5 = 13;
        byte var6 = 27;
        return var3 <= var1 && var1 <= var4 && var5 <= var2 && var2 <= var6;
    }

    private void method_22138(long var1) {
        class_5067 var3 = this.method_22117(var1);
        if (var3 != null) {
            this.method_22166();
            class_5019 var4 = new class_5019(this.field_22534, this, new class_5028(this, var3));
            var4.method_22044();
            this.field_22534.setScreen(var4);
        }
    }

    private void method_22131(int var1, int var2, int var3, int var4) {
        this.field_22534.getTextureManager().bindTexture(field_22727);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        GL11.glPushMatrix();
        GL11.glScalef(0.5F, 0.5F, 0.5F);
        this.method_21883(var1 * 2, var2 * 2, 191, 0, 16, 15);
        GL11.glPopMatrix();
        if (var3 >= var1 && var3 <= var1 + 9 && var4 >= var2 && var4 <= var2 + 9) {
            this.field_22739 = I18n.translate("mco.selectServer.expired");
        }
    }

    private void method_22124(int var1, int var2, int var3, int var4, int var5) {
        if (this.field_22724 % 20 < 10) {
            this.field_22534.getTextureManager().bindTexture(field_22727);
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            GL11.glPushMatrix();
            GL11.glScalef(0.5F, 0.5F, 0.5F);
            this.method_21883(var1 * 2, var2 * 2, 207, 0, 16, 15);
            GL11.glPopMatrix();
        }

        if (var3 >= var1 && var3 <= var1 + 9 && var4 >= var2 && var4 <= var2 + 9) {
            if (var5 == 0) {
                this.field_22739 = I18n.translate("mco.selectServer.expires.soon");
            } else if (var5 == 1) {
                this.field_22739 = I18n.translate("mco.selectServer.expires.day");
            } else {
                this.field_22739 = I18n.translate("mco.selectServer.expires.days", var5);
            }
        }
    }

    private void method_22137(int var1, int var2, int var3, int var4) {
        this.field_22534.getTextureManager().bindTexture(field_22727);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        GL11.glPushMatrix();
        GL11.glScalef(0.5F, 0.5F, 0.5F);
        this.method_21883(var1 * 2, var2 * 2, 207, 0, 16, 15);
        GL11.glPopMatrix();
        if (var3 >= var1 && var3 <= var1 + 9 && var4 >= var2 && var4 <= var2 + 9) {
            this.field_22739 = I18n.translate("mco.selectServer.open");
        }
    }

    private void method_22143(int var1, int var2, int var3, int var4) {
        this.field_22534.getTextureManager().bindTexture(field_22727);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        GL11.glPushMatrix();
        GL11.glScalef(0.5F, 0.5F, 0.5F);
        this.method_21883(var1 * 2, var2 * 2, 223, 0, 16, 15);
        GL11.glPopMatrix();
        if (var3 >= var1 && var3 <= var1 + 9 && var4 >= var2 && var4 <= var2 + 9) {
            this.field_22739 = I18n.translate("mco.selectServer.closed");
        }
    }

    private void method_22145(int var1, int var2, int var3, int var4) {
        this.field_22534.getTextureManager().bindTexture(field_22727);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        GL11.glPushMatrix();
        GL11.glScalef(0.5F, 0.5F, 0.5F);
        this.method_21883(var1 * 2, var2 * 2, 223, 0, 16, 15);
        GL11.glPopMatrix();
        if (var3 >= var1 && var3 <= var1 + 9 && var4 >= var2 && var4 <= var2 + 9) {
            this.field_22739 = I18n.translate("mco.selectServer.locked");
        }
    }

    protected void method_22129(String var1, int var2, int var3) {
        if (var1 != null) {
            int var4 = var2 + 12;
            int var5 = var3 - 12;
            int var6 = this.field_22540.getStringWidth(var1);
            this.method_21879(var4 - 3, var5 - 3, var4 + var6 + 3, var5 + 8 + 3, -1073741824, -1073741824);
            this.field_22540.method_956(var1, var4, var5, -1);
        }
    }
}


package net.minecraft.client.realms.gui.screen;

import java.awt.Toolkit;
import java.awt.datatransfer.Clipboard;
import java.awt.datatransfer.StringSelection;
import java.io.IOException;
import java.net.URI;
import java.text.SimpleDateFormat;
import java.util.GregorianCalendar;
import java.util.TimeZone;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Session;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.realms.RealmsClient;
import net.minecraft.client.realms.RealmsException;
import net.minecraft.client.realms.dto.RealmsServer;
import net.minecraft.client.realms.dto.RealmsSubscriptionValueObject;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.unmapped.C_18203106;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.input.Keyboard;

@Environment(EnvType.CLIENT)
public class RealmsSubscriptionScreen extends Screen {
    private static final Logger LOGGER = LogManager.getLogger();
    private final Screen parent;
    private final RealmsServer server;
    private final int extendSubscriptionButtonId = 0;
    private int daysLeft;
    private String startDate;
    private final String mojangAccountPageAddress = "https://account.mojang.com";
    private final String buyRealmsPath = "/buy/realms";
    private boolean f_13145147;

    public RealmsSubscriptionScreen(Screen var1, RealmsServer var2) {
        this.parent = var1;
        this.server = var2;
    }

    @Override
    public void tick() {
    }

    @Override
    public void init() {
        this.init(this.server.id);
        Keyboard.enableRepeatEvents(true);
        this.buttons.add(new ButtonWidget(0, this.width / 2 - 100, this.height / 4 + 120 + 12, I18n.translate("gui.back")));
    }

    @Override
    public void handleMouse() {
        super.handleMouse();
    }

    private void init(long var1) {
        Session var3 = this.minecraft.getSession();
        RealmsClient var4 = new RealmsClient(var3.getSessionId(), var3.getUsername(), "14w26a", Minecraft.getInstance().getNetworkProxy());

        try {
            RealmsSubscriptionValueObject var5 = var4.executeSubscriptions(var1);
            this.daysLeft = var5.daysLeft;
            this.startDate = this.getDateAsString(var5.startDate);
        } catch (RealmsException var6) {
            LOGGER.error("Couldn't get subscription");
            this.minecraft.openScreen(new C_18203106(var6, this));
        } catch (IOException var7) {
            LOGGER.error("Couldn't parse response subscribing");
        }
    }

    private String getDateAsString(long var1) {
        GregorianCalendar var3 = new GregorianCalendar(TimeZone.getDefault());
        var3.setTimeInMillis(var1);
        return SimpleDateFormat.getDateTimeInstance().format(var3.getTime());
    }

    @Override
    public void removed() {
        Keyboard.enableRepeatEvents(false);
    }

    @Override
    protected void buttonClicked(ButtonWidget var1) {
        if (var1.active) {
            if (var1.id == 0) {
                this.minecraft.openScreen(this.parent);
            }
        }
    }

    private String getPlayerId() {
        String var1 = this.minecraft.getSession().getSessionId();
        String[] var2 = var1.split(":");
        return var2.length == 3 ? var2[2] : "";
    }

    private void openLink(String var1) {
        try {
            URI var2 = new URI(var1);
            Class var3 = Class.forName("java.awt.Desktop");
            Object var4 = var3.getMethod("getDesktop").invoke(null);
            var3.getMethod("browse", URI.class).invoke(var4, var2);
        } catch (Throwable var5) {
            LOGGER.error("Couldn't open link");
        }
    }

    @Override
    protected void keyPressed(char var1, int var2) {
    }

    @Override
    protected void mouseClicked(int var1, int var2, int var3) {
        super.mouseClicked(var1, var2, var3);
        if (this.f_13145147) {
            String var4 = "https://account.mojang.com/buy/realms?wid=" + this.server.id + "&pid=" + this.getPlayerId();
            Clipboard var5 = Toolkit.getDefaultToolkit().getSystemClipboard();
            var5.setContents(new StringSelection(var4), null);
            this.openLink(var4);
        }
    }

    @Override
    public void render(int var1, int var2, float var3) {
        this.renderBackground();
        this.drawCenteredString(this.textRenderer, I18n.translate("mco.configure.world.subscription.title"), this.width / 2, 17, 16777215);
        this.drawString(this.textRenderer, I18n.translate("mco.configure.world.subscription.start"), this.width / 2 - 100, 53, 10526880);
        this.drawString(this.textRenderer, this.startDate, this.width / 2 - 100, 66, 16777215);
        this.drawString(this.textRenderer, I18n.translate("mco.configure.world.subscription.daysleft"), this.width / 2 - 100, 85, 10526880);
        this.drawString(this.textRenderer, this.m_96410679(), this.width / 2 - 100, 98, 16777215);
        this.drawString(this.textRenderer, I18n.translate("mco.configure.world.subscription.extendHere"), this.width / 2 - 100, 117, 10526880);
        String var4 = "https://account.mojang.com/buy/realms";
        int var5 = 3368635;
        int var6 = 7107012;
        short var7 = 130;
        int var8 = this.textRenderer.getWidth(var4);
        int var9 = this.width / 2 - var8 / 2 - 1;
        int var10 = var7 - 1;
        int var11 = var9 + var8 + 1;
        int var12 = var7 + 1 + this.textRenderer.fontHeight;
        if (var9 <= var1 && var1 <= var11 && var10 <= var2 && var2 <= var12) {
            this.f_13145147 = true;
            this.drawString(this.textRenderer, "§n" + var4, this.width / 2 - var8 / 2, var7, var6);
        } else {
            this.f_13145147 = false;
            this.drawString(this.textRenderer, var4, this.width / 2 - var8 / 2, var7, var5);
        }

        super.render(var1, var2, var3);
    }

    private String m_96410679() {
        return this.daysLeft >= 0 ? String.valueOf(this.daysLeft) : "Expired";
    }
}


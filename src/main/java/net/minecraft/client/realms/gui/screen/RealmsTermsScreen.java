package net.minecraft.client.realms.gui.screen;

import java.awt.Toolkit;
import java.awt.datatransfer.Clipboard;
import java.awt.datatransfer.StringSelection;
import java.net.URI;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Session;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.realms.RealmsClient;
import net.minecraft.client.realms.RealmsException;
import net.minecraft.client.realms.dto.RealmsServer;
import net.minecraft.client.realms.task.RealmsServerLoginTask;
import net.minecraft.client.resource.language.I18n;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.input.Keyboard;

@Environment(EnvType.CLIENT)
public class RealmsTermsScreen extends Screen {
    private static final Logger LOGGER = LogManager.getLogger();
    private final Screen parentScreen;
    private final RealmsServer realmsServer;
    private ButtonWidget agreeToTermsButton;
    private boolean hoveringOnLink = false;
    private String realmsTermsUrl = "https://minecraft.net/realms/terms";

    public RealmsTermsScreen(Screen var1, RealmsServer var2) {
        this.parentScreen = var1;
        this.realmsServer = var2;
    }

    @Override
    public void tick() {
    }

    @Override
    public void init() {
        Keyboard.enableRepeatEvents(true);
        this.buttons.clear();
        int var1 = this.width / 4;
        int var2 = this.width / 4 - 2;
        int var3 = this.width / 2 + 4;
        this.buttons.add(this.agreeToTermsButton = new ButtonWidget(1, var1, this.height / 5 + 96 + 22, var2, 20, I18n.translate("mco.terms.buttons.agree")));
        this.buttons.add(new ButtonWidget(2, var3, this.height / 5 + 96 + 22, var2, 20, I18n.translate("mco.terms.buttons.disagree")));
    }

    @Override
    public void removed() {
        Keyboard.enableRepeatEvents(false);
    }

    @Override
    protected void buttonClicked(ButtonWidget var1) {
        if (var1.active) {
            if (var1.id == 2) {
                this.minecraft.openScreen(this.parentScreen);
            } else if (var1.id == 1) {
                this.agreedToTos();
            }
        }
    }

    private void agreedToTos() {
        Session var1 = this.minecraft.getSession();
        RealmsClient var2 = new RealmsClient(var1.getSessionId(), var1.getUsername(), "14w26c", Minecraft.getInstance().getNetworkProxy());

        try {
            var2.executeMcoTosAgreed();
            RealmsLoadingScreen var3 = new RealmsLoadingScreen(
                this.minecraft, this.parentScreen, new RealmsServerLoginTask(this.parentScreen, this.realmsServer)
            );
            var3.start();
            this.minecraft.openScreen(var3);
        } catch (RealmsException var4) {
            LOGGER.error("Couldn't agree to TOS");
        }
    }

    @Override
    protected void mouseClicked(int var1, int var2, int var3) {
        super.mouseClicked(var1, var2, var3);
        if (this.hoveringOnLink) {
            Clipboard var4 = Toolkit.getDefaultToolkit().getSystemClipboard();
            var4.setContents(new StringSelection(this.realmsTermsUrl), null);
            this.openURL(this.realmsTermsUrl);
        }
    }

    private void openURL(String var1) {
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
    public void render(int var1, int var2, float var3) {
        this.renderBackground();
        this.drawCenteredString(this.textRenderer, I18n.translate("mco.terms.title"), this.width / 2, 17, 16777215);
        this.drawString(this.textRenderer, I18n.translate("mco.terms.sentence.1"), this.width / 2 - 120, 87, 16777215);
        int var4 = this.textRenderer.getWidth(I18n.translate("mco.terms.sentence.1"));
        int var5 = 3368635;
        int var6 = 7107012;
        int var7 = this.width / 2 - 121 + var4;
        byte var8 = 86;
        int var9 = var7 + this.textRenderer.getWidth("mco.terms.sentence.2") + 1;
        int var10 = 87 + this.textRenderer.fontHeight;
        if (var7 <= var1 && var1 <= var9 && var8 <= var2 && var2 <= var10) {
            this.hoveringOnLink = true;
            this.drawString(this.textRenderer, " " + I18n.translate("mco.terms.sentence.2"), this.width / 2 - 120 + var4, 87, var6);
        } else {
            this.hoveringOnLink = false;
            this.drawString(this.textRenderer, " " + I18n.translate("mco.terms.sentence.2"), this.width / 2 - 120 + var4, 87, var5);
        }

        super.render(var1, var2, var3);
    }
}


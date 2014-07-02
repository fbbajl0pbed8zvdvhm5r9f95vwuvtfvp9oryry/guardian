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
import net.minecraft.client.resource.language.I18n;
import net.minecraft.unmapped.C_23620635;
import net.minecraft.unmapped.C_64187860;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.input.Keyboard;

@Environment(EnvType.CLIENT)
public class BuyRealmsScreen extends Screen {
    private static final Logger LOGGER = LogManager.getLogger();
    private Screen parent;
    private static int button = 111;
    private volatile C_23620635 f_47557993;
    private boolean f_84341373 = false;

    public BuyRealmsScreen(Screen var1) {
        this.parent = var1;
    }

    @Override
    public void tick() {
        super.tick();
    }

    @Override
    public void init() {
        Keyboard.enableRepeatEvents(true);
        this.buttons.clear();
        short var1 = 212;
        this.buttons.add(new ButtonWidget(button, this.width / 2 - var1 / 2, 180, var1, 20, I18n.translate("gui.back")));
        this.createThread();
    }

    @Override
    public void handleMouse() {
        super.handleMouse();
    }

    private void createThread() {
        Session var1 = this.minecraft.getSession();
        RealmsClient var2 = new RealmsClient(var1.getSessionId(), var1.getUsername(), "14w27a", Minecraft.getInstance().getNetworkProxy());
        C_64187860.f_29340829.submit(new BuyRealmsScreen__21057291(this, var2));
    }

    @Override
    public void removed() {
        Keyboard.enableRepeatEvents(false);
    }

    @Override
    protected void buttonClicked(ButtonWidget var1) {
        if (var1.active) {
            if (var1.id == button) {
                this.minecraft.openScreen(this.parent);
            }
        }
    }

    @Override
    protected void keyPressed(char var1, int var2) {
    }

    @Override
    protected void mouseClicked(int var1, int var2, int var3) {
        super.mouseClicked(var1, var2, var3);
        if (this.f_84341373) {
            Clipboard var4 = Toolkit.getDefaultToolkit().getSystemClipboard();
            var4.setContents(new StringSelection(this.f_47557993.m_69961557()), null);
            this.m_61639570(this.f_47557993.m_69961557());
        }
    }

    private void m_61639570(String var1) {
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
        this.drawCenteredString(this.textRenderer, I18n.translate("mco.buy.realms.title"), this.width / 2, 11, 16777215);
        if (this.f_47557993 != null) {
            String[] var4 = this.f_47557993.m_46411945().split("\n");
            int var5 = 52;

            for (String var9 : var4) {
                this.drawCenteredString(this.textRenderer, var9, this.width / 2, var5, 10526880);
                var5 += 18;
            }

            if (this.f_47557993.m_69961557() != null) {
                String var15 = this.f_47557993.m_69961557();
                int var16 = 3368635;
                int var17 = 7107012;
                var5 += 18;
                int var18 = this.textRenderer.getWidth(var15);
                int var10 = this.width / 2 - var18 / 2 - 1;
                int var11 = var5 - 1;
                int var12 = var10 + var18 + 1;
                int var13 = var5 + 1 + this.textRenderer.fontHeight;
                if (var10 <= var1 && var1 <= var12 && var11 <= var2 && var2 <= var13) {
                    this.f_84341373 = true;
                    this.drawString(this.textRenderer, "§n" + var15, this.width / 2 - var18 / 2, var5, var17);
                } else {
                    this.f_84341373 = false;
                    this.drawString(this.textRenderer, var15, this.width / 2 - var18 / 2, var5, var16);
                }
            }

            super.render(var1, var2, var3);
        }
    }
}


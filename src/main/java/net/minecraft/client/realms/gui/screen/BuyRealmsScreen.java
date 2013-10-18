package net.minecraft.client.realms.gui.screen;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Session;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.realms.RealmsClient;
import net.minecraft.client.resource.language.I18n;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.input.Keyboard;

@Environment(EnvType.CLIENT)
public class BuyRealmsScreen extends Screen {
    private static final Logger LOGGER = LogManager.getLogger();
    private Screen parent;
    private static int button = 111;
    private volatile String split = "";

    public BuyRealmsScreen(Screen var1) {
        this.parent = var1;
    }

    @Override
    public void tick() {
    }

    @Override
    public void init() {
        Keyboard.enableRepeatEvents(true);
        this.buttons.clear();
        short var1 = 212;
        this.buttons.add(new ButtonWidget(button, this.width / 2 - var1 / 2, 180, var1, 20, I18n.translate("gui.back")));
        this.createThread();
    }

    private void createThread() {
        Session var1 = this.minecraft.getSession();
        RealmsClient var2 = new RealmsClient(var1.getSessionId(), var1.getUsername(), "13w42b", Minecraft.getInstance().getNetworkProxy());
        new BuyRealmsScreen__21057291(this, var2).start();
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
    }

    @Override
    public void render(int var1, int var2, float var3) {
        this.renderBackground();
        this.drawCenteredString(this.textRenderer, I18n.translate("mco.buy.realms.title"), this.width / 2, 11, 16777215);
        String[] var4 = this.split.split("\n");
        byte var5 = 52;

        for (String var9 : var4) {
            this.drawCenteredString(this.textRenderer, var9, this.width / 2, var5, 10526880);
            var5 += 18;
        }

        super.render(var1, var2, var3);
    }
}


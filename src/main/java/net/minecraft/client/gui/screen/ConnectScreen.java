package net.minecraft.client.gui.screen;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screen.ConnectScreen$net.minecraft.client.gui.screen.ConnectScreen__1;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.network.ServerAddress;
import net.minecraft.client.network.handler.ClientNetworkHandler;
import net.minecraft.client.options.ServerListEntry;
import net.minecraft.locale.Language;

@Environment(EnvType.CLIENT)
public class ConnectScreen extends Screen {
    private ClientNetworkHandler networkHandler;
    private boolean aborted = false;
    private final Screen parent;

    public ConnectScreen(Screen var1, Minecraft var2, ServerListEntry var3) {
        this.minecraft = var2;
        this.parent = var1;
        ServerAddress var4 = ServerAddress.parse(var3.ip);
        var2.setWorld(null);
        var2.setCurrentServerEntry(var3);
        this.connect(var4.getAddress(), var4.getPort());
    }

    public ConnectScreen(Screen var1, Minecraft var2, String var3, int var4) {
        this.minecraft = var2;
        this.parent = var1;
        var2.setWorld(null);
        this.connect(var3, var4);
    }

    private void connect(String var1, int var2) {
        this.minecraft.getLogger().info("Connecting to " + var1 + ", " + var2);
        new ConnectScreen__1(this, var1, var2).start();
    }

    @Override
    public void tick() {
        if (this.networkHandler != null) {
            this.networkHandler.tick();
        }
    }

    @Override
    protected void keyPressed(char var1, int var2) {
    }

    @Override
    public void init() {
        Language var1 = Language.getInstance();
        this.buttons.clear();
        this.buttons.add(new ButtonWidget(0, this.width / 2 - 100, this.height / 4 + 120 + 12, var1.translate("gui.cancel")));
    }

    @Override
    protected void buttonClicked(ButtonWidget var1) {
        if (var1.id == 0) {
            this.aborted = true;
            if (this.networkHandler != null) {
                this.networkHandler.disconnect();
            }

            this.minecraft.openScreen(this.parent);
        }
    }

    @Override
    public void render(int var1, int var2, float var3) {
        this.renderBackground();
        Language var4 = Language.getInstance();
        if (this.networkHandler == null) {
            this.drawCenteredString(this.textRenderer, var4.translate("connect.connecting"), this.width / 2, this.height / 2 - 50, 16777215);
            this.drawCenteredString(this.textRenderer, "", this.width / 2, this.height / 2 - 10, 16777215);
        } else {
            this.drawCenteredString(this.textRenderer, var4.translate("connect.authorizing"), this.width / 2, this.height / 2 - 50, 16777215);
            this.drawCenteredString(this.textRenderer, this.networkHandler.message, this.width / 2, this.height / 2 - 10, 16777215);
        }

        super.render(var1, var2, var3);
    }
}


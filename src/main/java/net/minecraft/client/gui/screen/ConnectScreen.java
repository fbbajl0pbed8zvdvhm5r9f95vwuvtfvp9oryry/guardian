package net.minecraft.client.gui.screen;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.network.ServerAddress;
import net.minecraft.client.network.handler.ClientNetworkHandler;
import net.minecraft.client.options.ServerListEntry;
import net.minecraft.locale.Language;

@Environment(EnvType.CLIENT)
public class ConnectScreen extends Screen {
    private ClientNetworkHandler networkHandler;
    private boolean aborted = false;

    public ConnectScreen(Minecraft var1, ServerListEntry var2) {
        this.minecraft = var1;
        ServerAddress var3 = ServerAddress.parse(var2.ip);
        var1.setWorld(null);
        var1.setCurrentServerEntry(var2);
        this.connect(var3.getAddress(), var3.getPort());
    }

    public ConnectScreen(Minecraft var1, String var2, int var3) {
        this.minecraft = var1;
        var1.setWorld(null);
        this.connect(var2, var3);
    }

    private void connect(String var1, int var2) {
        System.out.println("Connecting to " + var1 + ", " + var2);
        new ConnectScreen__04471202(this, var1, var2).start();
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

            this.minecraft.openScreen(new TitleScreen());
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


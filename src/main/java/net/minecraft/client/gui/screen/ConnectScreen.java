package net.minecraft.client.gui.screen;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.class_473;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.network.ClientLoopbackPlayNetworkHandler;
import net.minecraft.client.network.ServerInfo;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.network.ServerAddress;

@Environment(EnvType.CLIENT)
public class ConnectScreen extends Screen {
    private ClientLoopbackPlayNetworkHandler field_1631;
    private boolean connectingCancelled;
    private final Screen parent;

    public ConnectScreen(Screen var1, MinecraftClient var2, ServerInfo var3) {
        this.client = var2;
        this.parent = var1;
        ServerAddress var4 = ServerAddress.parse(var3.address);
        var2.connect(null);
        var2.setCurrentServerEntry(var3);
        this.method_1209(var4.getAddress(), var4.getPort());
    }

    public ConnectScreen(Screen var1, MinecraftClient var2, String var3, int var4) {
        this.client = var2;
        this.parent = var1;
        var2.connect(null);
        this.method_1209(var3, var4);
    }

    private void method_1209(String var1, int var2) {
        this.client.getLogManager().info("Connecting to " + var1 + ", " + var2);
        new class_473(this, var1, var2).start();
    }

    @Override
    public void tick() {
        if (this.field_1631 != null) {
            this.field_1631.method_1203();
        }
    }

    @Override
    protected void keyPressed(char var1, int var2) {
    }

    @Override
    public void init() {
        this.buttons.clear();
        this.buttons.add(new ButtonWidget(0, this.width / 2 - 100, this.height / 4 + 120 + 12, I18n.method_5933("gui.cancel")));
    }

    @Override
    protected void buttonClicked(ButtonWidget var1) {
        if (var1.id == 0) {
            this.connectingCancelled = true;
            if (this.field_1631 != null) {
                this.field_1631.method_1204();
            }

            this.client.setScreen(this.parent);
        }
    }

    @Override
    public void render(int var1, int var2, float var3) {
        this.renderBackground();
        if (this.field_1631 == null) {
            this.drawCenteredString(this.textRenderer, I18n.method_5933("connect.connecting"), this.width / 2, this.height / 2 - 50, 16777215);
            this.drawCenteredString(this.textRenderer, "", this.width / 2, this.height / 2 - 10, 16777215);
        } else {
            this.drawCenteredString(this.textRenderer, I18n.method_5933("connect.authorizing"), this.width / 2, this.height / 2 - 50, 16777215);
            this.drawCenteredString(this.textRenderer, this.field_1631.field_1616, this.width / 2, this.height / 2 - 10, 16777215);
        }

        super.render(var1, var2, var3);
    }
}


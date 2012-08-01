package net.minecraft.client.gui.screen;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.class_473;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.network.ClientLoopbackPlayNetworkHandler;
import net.minecraft.client.network.ServerInfo;
import net.minecraft.network.ServerAddress;
import net.minecraft.util.Language;

@Environment(EnvType.CLIENT)
public class ConnectScreen extends Screen {
    private ClientLoopbackPlayNetworkHandler field_1631;
    private boolean connectingCancelled = false;

    public ConnectScreen(Minecraft var1, ServerInfo var2) {
        this.mc = var1;
        ServerAddress var3 = ServerAddress.parse(var2.address);
        var1.connect(null);
        var1.setCurrentServerEntry(var2);
        this.method_1209(var3.getAddress(), var3.getPort());
    }

    public ConnectScreen(Minecraft var1, String var2, int var3) {
        this.mc = var1;
        var1.connect(null);
        this.method_1209(var2, var3);
    }

    private void method_1209(String var1, int var2) {
        System.out.println("Connecting to " + var1 + ", " + var2);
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
        Language var1 = Language.getInstance();
        this.buttons.clear();
        this.buttons.add(new ButtonWidget(0, this.width / 2 - 100, this.height / 4 + 120 + 12, var1.translate("gui.cancel")));
    }

    @Override
    protected void buttonClicked(ButtonWidget var1) {
        if (var1.id == 0) {
            this.connectingCancelled = true;
            if (this.field_1631 != null) {
                this.field_1631.method_1204();
            }

            this.mc.openScreen(new TitleScreen());
        }
    }

    @Override
    public void render(int var1, int var2, float var3) {
        this.renderBackground();
        Language var4 = Language.getInstance();
        if (this.field_1631 == null) {
            this.drawCenteredString(this.textRenderer, var4.translate("connect.connecting"), this.width / 2, this.height / 2 - 50, 16777215);
            this.drawCenteredString(this.textRenderer, "", this.width / 2, this.height / 2 - 10, 16777215);
        } else {
            this.drawCenteredString(this.textRenderer, var4.translate("connect.authorizing"), this.width / 2, this.height / 2 - 50, 16777215);
            this.drawCenteredString(this.textRenderer, this.field_1631.field_1616, this.width / 2, this.height / 2 - 10, 16777215);
        }

        super.render(var1, var2, var3);
    }
}


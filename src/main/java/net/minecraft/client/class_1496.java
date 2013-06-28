package net.minecraft.client;

import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.network.ClientLoopbackPlayNetworkHandler;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.network.ServerAddress;

@Environment(EnvType.CLIENT)
public class class_1496 extends class_1489 {
    private ClientLoopbackPlayNetworkHandler field_5844;
    private final class_1513 field_5845;
    private final Screen field_5846;

    public class_1496(Screen var1, class_1513 var2) {
        this.field_5846 = var1;
        this.field_5845 = var2;
    }

    @Override
    public void run() {
        this.method_4980(I18n.method_5933("mco.connect.connecting"));
        class_1506 var1 = new class_1506(this.method_4979().getSession());
        boolean var2 = false;
        boolean var3 = false;
        int var4 = 5;
        class_1514 var5 = null;

        for (int var6 = 0; var6 < 10 && !this.method_4981(); var6++) {
            try {
                var5 = var1.method_5087(this.field_5845.field_5904);
                var2 = true;
            } catch (class_1517 var8) {
                var4 = var8.field_5925;
            } catch (class_1516 var9) {
                var3 = true;
                this.method_4978(var9.toString());
                MinecraftClient.getInstance().getLogManager().severe(var9.toString());
                break;
            } catch (IOException var10) {
                MinecraftClient.getInstance().getLogManager().warn("Realms: could not parse response");
            } catch (Exception var11) {
                var3 = true;
                this.method_4978(var11.getLocalizedMessage());
            }

            if (var2) {
                break;
            }

            this.method_5634(var4);
        }

        if (!this.method_4981() && !var3) {
            if (var2) {
                ServerAddress var12 = ServerAddress.parse(var5.field_5921);
                this.method_5024(var12.getAddress(), var12.getPort());
            } else {
                this.method_4979().setScreen(this.field_5846);
            }
        }
    }

    private void method_5634(int var1) {
        try {
            Thread.sleep(var1 * 1000);
        } catch (InterruptedException var3) {
            MinecraftClient.getInstance().getLogManager().warn(var3.getLocalizedMessage());
        }
    }

    private void method_5024(String var1, int var2) {
        new class_1497(this, var1, var2).start();
    }

    @Override
    public void method_4975() {
        if (this.field_5844 != null) {
            this.field_5844.method_1203();
        }
    }
}


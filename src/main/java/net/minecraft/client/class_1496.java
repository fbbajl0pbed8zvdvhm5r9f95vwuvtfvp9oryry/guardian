package net.minecraft.client;

import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.network.ClientLoopbackPlayNetworkHandler;
import net.minecraft.network.ServerAddress;
import net.minecraft.util.Language;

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
        this.method_4980(Language.getInstance().translate("mco.connect.connecting"));
        class_1506 var1 = new class_1506(this.method_4979().session);
        boolean var2 = false;
        boolean var3 = false;
        class_1514 var4 = null;

        for (int var5 = 0; var5 < 10 && !this.method_4981(); var5++) {
            try {
                var4 = var1.method_5087(this.field_5845.field_5904);
                var2 = true;
            } catch (class_1517 var7) {
            } catch (class_1516 var8) {
                var3 = true;
                this.method_4978(var8.getLocalizedMessage());
                break;
            } catch (IOException var9) {
            } catch (Exception var10) {
                var3 = true;
                this.method_4978(var10.getLocalizedMessage());
            }

            if (var2) {
                break;
            }

            this.method_5026();
        }

        if (!this.method_4981() && !var3) {
            if (var2) {
                ServerAddress var11 = ServerAddress.parse(var4.field_5921);
                this.method_5024(var11.getAddress(), var11.getPort());
            } else {
                this.method_4979().openScreen(this.field_5846);
            }
        }
    }

    private void method_5026() {
        try {
            Thread.sleep(5000L);
        } catch (InterruptedException var2) {
            System.err.println(var2);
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


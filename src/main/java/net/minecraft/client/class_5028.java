package net.minecraft.client;

import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_5047;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.client.util.Session;
import net.minecraft.network.ClientConnection;
import net.minecraft.network.ServerAddress;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class class_5028 extends class_5020 {
    private static final Logger field_22717 = LogManager.getLogger();
    private ClientConnection field_22718;
    private final class_5067 field_22719;
    private final Screen field_22720;

    public class_5028(Screen var1, class_5067 var2) {
        this.field_22720 = var1;
        this.field_22719 = var2;
    }

    @Override
    public void run() {
        this.method_22053(I18n.translate("mco.connect.connecting"));
        Session var1 = this.method_22052().getSession();
        class_5058 var2 = new class_5058(var1.getSessionId(), var1.getUsername(), "1.7.8", MinecraftClient.getInstance().getNetworkProxy());
        boolean var3 = false;
        boolean var4 = false;
        int var5 = 5;
        class_5071 var6 = null;
        boolean var7 = false;

        for (int var8 = 0; var8 < 10 && !this.method_22054(); var8++) {
            try {
                var6 = var2.method_22268(this.field_22719.field_22850);
                var3 = true;
            } catch (class_5085 var10) {
                var5 = var10.field_22909;
            } catch (class_5084 var11) {
                if (var11.field_22907 == 6002) {
                    var7 = true;
                } else {
                    var4 = true;
                    this.method_22051(var11.toString());
                    field_22717.error("Couldn't connect to world", var11);
                }
                break;
            } catch (IOException var12) {
                field_22717.error("Couldn't parse response connecting to world", var12);
            } catch (Exception var13) {
                var4 = true;
                field_22717.error("Couldn't connect to world", var13);
                this.method_22051(var13.getLocalizedMessage());
            }

            if (var3) {
                break;
            }

            this.method_22109(var5);
        }

        if (var7) {
            this.method_22052().setScreen(new class_5046(this.field_22720, this.field_22719));
        } else if (!this.method_22054() && !var4) {
            if (var3) {
                ServerAddress var14 = ServerAddress.parse(var6.field_22874);
                this.method_22112(var14.getAddress(), var14.getPort());
            } else {
                this.method_22052().setScreen(this.field_22720);
            }
        }
    }

    private void method_22109(int var1) {
        try {
            Thread.sleep(var1 * 1000);
        } catch (InterruptedException var3) {
            field_22717.warn(var3.getLocalizedMessage());
        }
    }

    private void method_22112(String var1, int var2) {
        class_5047.field_22791.submit(new class_1937(this, var1, var2));
    }

    @Override
    public void method_22048() {
        if (this.field_22718 != null) {
            if (this.field_22718.isOpen()) {
                this.field_22718.tick();
            } else if (this.field_22718.getDisconnectReason() != null) {
                this.field_22718.getPacketListener().onDisconnected(this.field_22718.getDisconnectReason());
            }
        }
    }
}


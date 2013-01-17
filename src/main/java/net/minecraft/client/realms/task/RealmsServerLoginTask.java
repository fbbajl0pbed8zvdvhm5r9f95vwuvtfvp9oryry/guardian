package net.minecraft.client.realms.task;

import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.network.ServerAddress;
import net.minecraft.client.network.handler.ClientNetworkHandler;
import net.minecraft.client.realms.RealmsClient;
import net.minecraft.client.realms.RealmsException;
import net.minecraft.client.realms.RetryOperationException;
import net.minecraft.client.realms.dto.RealmsServer;
import net.minecraft.client.realms.dto.ServerAdressValueObject;
import net.minecraft.locale.Language;

@Environment(EnvType.CLIENT)
public class RealmsServerLoginTask extends RealmsTask {
    private ClientNetworkHandler connection;
    private final RealmsServer server;
    private final Screen screen;

    public RealmsServerLoginTask(Screen var1, RealmsServer var2) {
        this.screen = var1;
        this.server = var2;
    }

    @Override
    public void run() {
        this.setTitle(Language.getInstance().translate("mco.connect.connecting"));
        RealmsClient var1 = new RealmsClient(this.getMinecraft().session.id);
        boolean var2 = false;
        ServerAdressValueObject var3 = null;
        int var4 = 0;
        byte var5 = 3;

        for (int var6 = 0; var6 < 10 && !this.isCancelled(); var6++) {
            try {
                var3 = var1.joinWorld(this.server.id);
                var2 = true;
            } catch (RetryOperationException var8) {
            } catch (RealmsException var9) {
                System.err.println(var9);
                if (++var4 == var5) {
                    break;
                }
            } catch (IOException var10) {
            }

            if (var2) {
                break;
            }

            this.waitUntilRetry();
        }

        if (!this.isCancelled()) {
            if (var2) {
                ServerAddress var11 = ServerAddress.parse(var3.serverAddress);
                this.login(var11.getAddress(), var11.getPort());
            } else {
                this.getMinecraft().openScreen(this.screen);
            }
        }
    }

    private void waitUntilRetry() {
        try {
            Thread.sleep(5000L);
        } catch (InterruptedException var2) {
            System.err.println(var2);
        }
    }

    private void login(String var1, int var2) {
        new RealmsServerLoginTask__25589741(this, var1, var2).start();
    }

    @Override
    public void tick() {
        if (this.connection != null) {
            this.connection.tick();
        }
    }
}


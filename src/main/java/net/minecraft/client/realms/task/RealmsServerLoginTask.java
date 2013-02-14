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
import net.minecraft.client.realms.task.RealmsServerLoginTask$net.minecraft.client.realms.task.RealmsServerLoginTask__1;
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
        boolean var3 = false;
        ServerAdressValueObject var4 = null;

        for (int var5 = 0; var5 < 10 && !this.isCancelled(); var5++) {
            try {
                var4 = var1.joinWorld(this.server.id);
                var2 = true;
            } catch (RetryOperationException var7) {
            } catch (RealmsException var8) {
                var3 = true;
                this.setMessage(var8.getLocalizedMessage());
                break;
            } catch (IOException var9) {
            } catch (Exception var10) {
                var3 = true;
                this.setMessage(var10.getLocalizedMessage());
            }

            if (var2) {
                break;
            }

            this.waitUntilRetry();
        }

        if (!this.isCancelled() && !var3) {
            if (var2) {
                ServerAddress var11 = ServerAddress.parse(var4.address);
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
        new RealmsServerLoginTask__1(this, var1, var2).start();
    }

    @Override
    public void tick() {
        if (this.connection != null) {
            this.connection.tick();
        }
    }
}


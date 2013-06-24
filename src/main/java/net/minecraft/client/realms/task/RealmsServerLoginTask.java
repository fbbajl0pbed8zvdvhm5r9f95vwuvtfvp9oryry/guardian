package net.minecraft.client.realms.task;

import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.network.ServerAddress;
import net.minecraft.client.network.handler.ClientNetworkHandler;
import net.minecraft.client.realms.RealmsClient;
import net.minecraft.client.realms.RealmsException;
import net.minecraft.client.realms.RetryOperationException;
import net.minecraft.client.realms.dto.RealmsServer;
import net.minecraft.client.realms.dto.ServerAdressValueObject;
import net.minecraft.client.resource.language.I18n;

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
        this.setTitle(I18n.translate("mco.connect.connecting"));
        RealmsClient var1 = new RealmsClient(this.getMinecraft().getSession());
        boolean var2 = false;
        boolean var3 = false;
        int var4 = 5;
        ServerAdressValueObject var5 = null;

        for (int var6 = 0; var6 < 10 && !this.isCancelled(); var6++) {
            try {
                var5 = var1.joinWorld(this.server.id);
                var2 = true;
            } catch (RetryOperationException var8) {
                var4 = var8.retryAfterAmountInSeconds;
            } catch (RealmsException var9) {
                var3 = true;
                this.setMessage(var9.toString());
                Minecraft.getInstance().getLogger().severe(var9.toString());
                break;
            } catch (IOException var10) {
                Minecraft.getInstance().getLogger().warning("Realms: could not parse response");
            } catch (Exception var11) {
                var3 = true;
                this.setMessage(var11.getLocalizedMessage());
            }

            if (var2) {
                break;
            }

            this.waitUntilRetry(var4);
        }

        if (!this.isCancelled() && !var3) {
            if (var2) {
                ServerAddress var12 = ServerAddress.parse(var5.serverAddress);
                this.login(var12.getAddress(), var12.getPort());
            } else {
                this.getMinecraft().openScreen(this.screen);
            }
        }
    }

    private void waitUntilRetry(int var1) {
        try {
            Thread.sleep(var1 * 1000);
        } catch (InterruptedException var3) {
            Minecraft.getInstance().getLogger().warning(var3.getLocalizedMessage());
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


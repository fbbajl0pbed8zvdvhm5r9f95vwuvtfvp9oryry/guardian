package net.minecraft.client.realms.task;

import java.io.IOException;
import java.util.concurrent.atomic.AtomicInteger;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Session;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.network.ServerAddress;
import net.minecraft.client.network.handler.ClientNetworkHandler;
import net.minecraft.client.realms.RealmsClient;
import net.minecraft.client.realms.RealmsException;
import net.minecraft.client.realms.RetryOperationException;
import net.minecraft.client.realms.dto.RealmsServer;
import net.minecraft.client.realms.dto.ServerAdressValueObject;
import net.minecraft.client.realms.gui.screen.RealmsTermsScreen;
import net.minecraft.client.resource.language.I18n;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class RealmsServerLoginTask extends RealmsTask {
    private static final AtomicInteger connections = new AtomicInteger(0);
    private static final Logger LOGGER = LogManager.getLogger();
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
        Session var1 = this.getMinecraft().getSession();
        RealmsClient var2 = new RealmsClient(var1.getId(), var1.getUsername(), "13w39b", Minecraft.getInstance().getNetworkProxy());
        boolean var3 = false;
        boolean var4 = false;
        int var5 = 5;
        ServerAdressValueObject var6 = null;
        boolean var7 = false;

        for (int var8 = 0; var8 < 10 && !this.isCancelled(); var8++) {
            try {
                var6 = var2.joinWorld(this.server.id);
                var3 = true;
            } catch (RetryOperationException var10) {
                var5 = var10.retryAfterAmountInSeconds;
            } catch (RealmsException var11) {
                if (var11.errorCode == 6002) {
                    var7 = true;
                } else {
                    var4 = true;
                    this.setMessage(var11.toString());
                    LOGGER.error("Couldn't connect to world", var11);
                }
                break;
            } catch (IOException var12) {
                LOGGER.error("Couldn't parse response connecting to world", var12);
            } catch (Exception var13) {
                var4 = true;
                LOGGER.error("Couldn't connect to world", var13);
                this.setMessage(var13.getLocalizedMessage());
            }

            if (var3) {
                break;
            }

            this.waitUntilRetry(var5);
        }

        if (var7) {
            this.getMinecraft().openScreen(new RealmsTermsScreen(this.screen, this.server));
        } else if (!this.isCancelled() && !var4) {
            if (var3) {
                ServerAddress var14 = ServerAddress.parse(var6.serverAddress);
                this.login(var14.getAddress(), var14.getPort());
            } else {
                this.getMinecraft().openScreen(this.screen);
            }
        }
    }

    private void waitUntilRetry(int var1) {
        try {
            Thread.sleep(var1 * 1000);
        } catch (InterruptedException var3) {
            LOGGER.warn(var3.getLocalizedMessage());
        }
    }

    private void login(String var1, int var2) {
        new RealmsServerLoginTask__25589741(this, "MCO Connector #" + connections.incrementAndGet(), var1, var2).start();
    }

    @Override
    public void tick() {
        if (this.connection != null) {
            this.connection.tick();
        }
    }
}


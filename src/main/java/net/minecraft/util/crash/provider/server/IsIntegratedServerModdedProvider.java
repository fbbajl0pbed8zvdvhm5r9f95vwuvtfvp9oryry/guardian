package net.minecraft.util.crash.provider.server;

import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.ClientBrandRetriever;
import net.minecraft.client.MinecraftClient;
import net.minecraft.server.integrated.IntegratedServer;

@Environment(EnvType.CLIENT)
class IsIntegratedServerModdedProvider implements Callable {
    IsIntegratedServerModdedProvider(IntegratedServer var1) {
        this.integratedServer = var1;
    }

    public String call() {
        String var1 = ClientBrandRetriever.getClientModName();
        if (!var1.equals("vanilla")) {
            return "Definitely; Client brand changed to '" + var1 + "'";
        } else {
            var1 = this.integratedServer.getServerModName();
            if (!var1.equals("vanilla")) {
                return "Definitely; Server brand changed to '" + var1 + "'";
            } else {
                return MinecraftClient.class.getSigners() == null
                    ? "Very likely; Jar signature invalidated"
                    : "Probably not. Jar signature remains and both client + server brands are untouched.";
            }
        }
    }
}


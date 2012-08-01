package net.minecraft.util.crash.provider.server;

import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.ClientBrandRetriever;
import net.minecraft.client.Minecraft;
import net.minecraft.server.integrated.IntegratedServer;

@Environment(EnvType.CLIENT)
class IsIntegratedServerModdedProvider implements Callable {
    IsIntegratedServerModdedProvider(IntegratedServer var1) {
        this.integratedServer = var1;
    }

    public String call() {
        String var1 = ClientBrandRetriever.getClientModName();
        if (!var1.equals("vanilla")) {
            return "Definitely; '" + var1 + "'";
        } else {
            var1 = this.integratedServer.getServerModName();
            if (!var1.equals("vanilla")) {
                return "Definitely; '" + var1 + "'";
            } else {
                return Minecraft.class.getClassLoader().getResource("META-INF/MOJANG_C.DSA") == null ? "Very likely" : "Probably not";
            }
        }
    }
}


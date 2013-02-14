package net.minecraft.server.integrated.IntegratedServer$net.minecraft.server.integrated;

import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.ClientBrandRetriever;
import net.minecraft.client.Minecraft;
import net.minecraft.server.integrated.IntegratedServer;

@Environment(EnvType.CLIENT)
class IntegratedServer__2 implements Callable<String> {
    IntegratedServer__2(IntegratedServer var1) {
        this.f_2475039 = var1;
    }

    public String call() {
        String var1 = ClientBrandRetriever.getClientModName();
        if (!var1.equals("vanilla")) {
            return "Definitely; Client brand changed to '" + var1 + "'";
        } else {
            var1 = this.f_2475039.getServerModName();
            if (!var1.equals("vanilla")) {
                return "Definitely; Server brand changed to '" + var1 + "'";
            } else {
                return Minecraft.class.getSigners() == null
                    ? "Very likely; Jar signature invalidated"
                    : "Probably not. Jar signature remains and both client + server brands are untouched.";
            }
        }
    }
}


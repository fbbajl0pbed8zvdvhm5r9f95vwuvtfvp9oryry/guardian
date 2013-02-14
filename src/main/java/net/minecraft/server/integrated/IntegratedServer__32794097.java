package net.minecraft.server.integrated;

import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.ClientBrandRetriever;
import net.minecraft.client.Minecraft;

@Environment(EnvType.CLIENT)
class IntegratedServer__32794097 implements Callable<String> {
    IntegratedServer__32794097(IntegratedServer var1) {
        this.f_59333033 = var1;
    }

    public String call() {
        String var1 = ClientBrandRetriever.getClientModName();
        if (!var1.equals("vanilla")) {
            return "Definitely; Client brand changed to '" + var1 + "'";
        } else {
            var1 = this.f_59333033.getServerModName();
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


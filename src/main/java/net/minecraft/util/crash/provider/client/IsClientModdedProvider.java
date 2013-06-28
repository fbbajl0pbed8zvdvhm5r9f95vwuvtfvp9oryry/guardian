package net.minecraft.util.crash.provider.client;

import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.ClientBrandRetriever;
import net.minecraft.client.MinecraftClient;

@Environment(EnvType.CLIENT)
class IsClientModdedProvider implements Callable {
    IsClientModdedProvider(MinecraftClient var1) {
        this.client = var1;
    }

    public String call() {
        String var1 = ClientBrandRetriever.getClientModName();
        if (!var1.equals("vanilla")) {
            return "Definitely; Client brand changed to '" + var1 + "'";
        } else {
            return MinecraftClient.class.getSigners() == null
                ? "Very likely; Jar signature invalidated"
                : "Probably not. Jar signature remains and client brand is untouched.";
        }
    }
}


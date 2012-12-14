package net.minecraft.util.crash.provider.client;

import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.ClientBrandRetriever;
import net.minecraft.client.Minecraft;

@Environment(EnvType.CLIENT)
public class IsClientModdedProvider implements Callable {
    public IsClientModdedProvider(Minecraft var1) {
        this.field_920 = var1;
    }

    public String call() {
        String var1 = ClientBrandRetriever.getClientModName();
        if (!var1.equals("vanilla")) {
            return "Definitely; Client brand changed to '" + var1 + "'";
        } else {
            return Minecraft.class.getSigners() == null
                ? "Very likely; Jar signature invalidated"
                : "Probably not. Jar signature remains and client brand is untouched.";
        }
    }
}


package net.minecraft.client.Minecraft$net.minecraft.client;

import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.ClientBrandRetriever;
import net.minecraft.client.Minecraft;

@Environment(EnvType.CLIENT)
class Minecraft__2 implements Callable<String> {
    Minecraft__2(Minecraft var1) {
        this.f_7165591 = var1;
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


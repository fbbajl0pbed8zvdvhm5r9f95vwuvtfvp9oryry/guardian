package net.minecraft.client;

import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class Minecraft__40298869 implements Callable {
    public Minecraft__40298869(Minecraft var1) {
        this.f_65510340 = var1;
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


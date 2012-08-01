package net.minecraft.server.integrated;

import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.ClientBrandRetriever;
import net.minecraft.client.Minecraft;

@Environment(EnvType.CLIENT)
class IntegratedServer__8054285 implements Callable {
    IntegratedServer__8054285(IntegratedServer var1) {
        this.f_2475039 = var1;
    }

    public String call() {
        String var1 = ClientBrandRetriever.getClientModName();
        if (!var1.equals("vanilla")) {
            return "Definitely; '" + var1 + "'";
        } else {
            var1 = this.f_2475039.getServerModName();
            if (!var1.equals("vanilla")) {
                return "Definitely; '" + var1 + "'";
            } else {
                return Minecraft.class.getClassLoader().getResource("META-INF/MOJANG_C.DSA") == null ? "Very likely" : "Probably not";
            }
        }
    }
}


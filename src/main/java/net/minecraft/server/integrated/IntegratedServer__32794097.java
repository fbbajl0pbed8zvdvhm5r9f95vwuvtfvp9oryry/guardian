package net.minecraft.server.integrated;

import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.ClientBrandRetriever;
import net.minecraft.client.Minecraft;

@Environment(EnvType.CLIENT)
class IntegratedServer__32794097 implements Callable {
    IntegratedServer__32794097(IntegratedServer var1) {
        this.f_59333033 = var1;
    }

    public String call() {
        String var1 = ClientBrandRetriever.getClientModName();
        if (!var1.equals("vanilla")) {
            return "Definitely; '" + var1 + "'";
        } else {
            var1 = this.f_59333033.getServerModName();
            if (!var1.equals("vanilla")) {
                return "Definitely; '" + var1 + "'";
            } else {
                return Minecraft.class.getClassLoader().getResource("META-INF/MOJANG_C.DSA") == null ? "Very likely" : "Probably not";
            }
        }
    }
}


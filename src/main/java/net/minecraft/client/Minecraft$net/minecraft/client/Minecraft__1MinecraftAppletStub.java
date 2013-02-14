package net.minecraft.client.Minecraft$net.minecraft.client;

import java.applet.Applet;
import java.applet.AppletStub;
import java.net.MalformedURLException;
import java.net.URL;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class Minecraft__1MinecraftAppletStub extends Applet implements AppletStub {
    Minecraft__1MinecraftAppletStub(Map var1) {
        this.f_6047810 = var1;
    }

    @Override
    public void appletResize(int var1, int var2) {
    }

    @Override
    public boolean isActive() {
        return true;
    }

    @Override
    public URL getDocumentBase() {
        try {
            return new URL("http://www.minecraft.net/game/");
        } catch (MalformedURLException var2) {
            var2.printStackTrace();
            return null;
        }
    }

    @Override
    public String getParameter(String var1) {
        if (this.f_6047810.containsKey(var1)) {
            return (String)this.f_6047810.get(var1);
        }

        System.err.println("Client asked for parameter: " + var1);
        return null;
    }
}


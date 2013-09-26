package net.minecraft.client.main;

import java.io.File;
import java.net.Authenticator;
import java.net.InetSocketAddress;
import java.net.Proxy;
import java.net.Proxy.Type;
import java.util.List;
import joptsimple.ArgumentAcceptingOptionSpec;
import joptsimple.NonOptionArgumentSpec;
import joptsimple.OptionParser;
import joptsimple.OptionSet;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Session;

@Environment(EnvType.CLIENT)
public class Main {
    public static void main(String[] var0) {
        System.setProperty("java.net.preferIPv4Stack", "true");
        OptionParser var1 = new OptionParser();
        var1.allowsUnrecognizedOptions();
        var1.accepts("demo");
        var1.accepts("fullscreen");
        ArgumentAcceptingOptionSpec var2 = var1.accepts("server").withRequiredArg();
        ArgumentAcceptingOptionSpec var3 = var1.accepts("port").withRequiredArg().ofType(Integer.class).defaultsTo(25565);
        ArgumentAcceptingOptionSpec var4 = var1.accepts("gameDir").withRequiredArg().ofType(File.class).defaultsTo(new File("."));
        ArgumentAcceptingOptionSpec var5 = var1.accepts("assetsDir").withRequiredArg().ofType(File.class);
        ArgumentAcceptingOptionSpec var6 = var1.accepts("resourcePackDir").withRequiredArg().ofType(File.class);
        ArgumentAcceptingOptionSpec var7 = var1.accepts("proxyHost").withRequiredArg();
        ArgumentAcceptingOptionSpec var8 = var1.accepts("proxyPort").withRequiredArg().defaultsTo("8080").ofType(Integer.class);
        ArgumentAcceptingOptionSpec var9 = var1.accepts("proxyUser").withRequiredArg();
        ArgumentAcceptingOptionSpec var10 = var1.accepts("proxyPass").withRequiredArg();
        ArgumentAcceptingOptionSpec var11 = var1.accepts("username").withRequiredArg().defaultsTo("Player" + Minecraft.getTime() % 1000L);
        ArgumentAcceptingOptionSpec var12 = var1.accepts("session").withRequiredArg();
        ArgumentAcceptingOptionSpec var13 = var1.accepts("uuid").withRequiredArg();
        ArgumentAcceptingOptionSpec var14 = var1.accepts("accessToken").withRequiredArg().required();
        ArgumentAcceptingOptionSpec var15 = var1.accepts("version").withRequiredArg().required();
        ArgumentAcceptingOptionSpec var16 = var1.accepts("width").withRequiredArg().ofType(Integer.class).defaultsTo(854);
        ArgumentAcceptingOptionSpec var17 = var1.accepts("height").withRequiredArg().ofType(Integer.class).defaultsTo(480);
        NonOptionArgumentSpec var18 = var1.nonOptions();
        OptionSet var19 = var1.parse(var0);
        List var20 = var19.valuesOf(var18);
        String var21 = var19.valueOf(var7);
        Proxy var22 = Proxy.NO_PROXY;
        if (var21 != null) {
            try {
                var22 = new Proxy(Type.SOCKS, new InetSocketAddress(var21, var19.valueOf(var8)));
            } catch (Exception var37) {
            }
        }

        String var23 = var19.valueOf(var9);
        String var24 = var19.valueOf(var10);
        if (!var22.equals(Proxy.NO_PROXY) && isNotNullOrEmpty(var23) && isNotNullOrEmpty(var24)) {
            Authenticator.setDefault(new Main__91666580(var23, var24));
        }

        int var25 = var19.valueOf(var16);
        int var26 = var19.valueOf(var17);
        boolean var27 = var19.has("fullscreen");
        boolean var28 = var19.has("demo");
        String var29 = var19.valueOf(var15);
        File var30 = var19.valueOf(var4);
        File var31 = var19.has(var5) ? var19.valueOf(var5) : new File(var30, "assets/");
        File var32 = var19.has(var6) ? var19.valueOf(var6) : new File(var30, "resourcepacks/");
        String var33 = var19.has(var13) ? (String)var13.value(var19) : (String)var11.value(var19);
        Session var34 = new Session((String)var11.value(var19), var33, (String)var12.value(var19), (String)var14.value(var19));
        Minecraft var35 = new Minecraft(var34, var25, var26, var27, var28, var30, var31, var32, var22, var29);
        String var36 = var19.valueOf(var2);
        if (var36 != null) {
            var35.setStartupServer(var36, var19.valueOf(var3));
        }

        Runtime.getRuntime().addShutdownHook(new Main__57888779("Client Shutdown Thread"));
        if (!var20.isEmpty()) {
            System.out.println("Completely ignored arguments: " + var20);
        }

        Thread.currentThread().setName("Client thread");
        var35.run();
    }

    private static boolean isNotNullOrEmpty(String var0) {
        return var0 != null && !var0.isEmpty();
    }
}


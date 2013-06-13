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
        ArgumentAcceptingOptionSpec var6 = var1.accepts("proxyHost").withRequiredArg();
        ArgumentAcceptingOptionSpec var7 = var1.accepts("proxyPort").withRequiredArg().defaultsTo("8080").ofType(Integer.class);
        ArgumentAcceptingOptionSpec var8 = var1.accepts("proxyUser").withRequiredArg();
        ArgumentAcceptingOptionSpec var9 = var1.accepts("proxyPass").withRequiredArg();
        ArgumentAcceptingOptionSpec var10 = var1.accepts("username").withRequiredArg().defaultsTo("Player" + Minecraft.getTime() % 1000L);
        ArgumentAcceptingOptionSpec var11 = var1.accepts("session").withRequiredArg();
        ArgumentAcceptingOptionSpec var12 = var1.accepts("version").withRequiredArg().required();
        NonOptionArgumentSpec var13 = var1.nonOptions();
        OptionSet var14 = var1.parse(var0);
        List var15 = var14.valuesOf(var13);
        String var16 = var14.valueOf(var6);
        Proxy var17 = Proxy.NO_PROXY;
        if (var16 != null) {
            try {
                var17 = new Proxy(Type.SOCKS, new InetSocketAddress(var16, var14.valueOf(var7)));
            } catch (Exception var23) {
            }
        }

        String var18 = var14.valueOf(var8);
        String var19 = var14.valueOf(var9);
        if (!var17.equals(Proxy.NO_PROXY) && isNotNullOrEmpty(var18) && isNotNullOrEmpty(var19)) {
            Authenticator.setDefault(new Main__91666580(var18, var19));
        }

        Session var20 = new Session((String)var10.value(var14), (String)var11.value(var14));
        Minecraft var21 = new Minecraft(
            var20, 854, 480, var14.has("fullscreen"), var14.has("demo"), var14.valueOf(var4), var14.valueOf(var5), var17, var14.valueOf(var12)
        );
        String var22 = var14.valueOf(var2);
        if (var22 != null) {
            var21.setStartupServer(var22, var14.valueOf(var3));
        }

        Runtime.getRuntime().addShutdownHook(new Main__57888779());
        System.out.println("Completely ignored arguments: " + var15);
        Thread.currentThread().setName("Minecraft main thread");
        var21.run();
    }

    private static boolean isNotNullOrEmpty(String var0) {
        return var0 != null && !var0.isEmpty();
    }
}


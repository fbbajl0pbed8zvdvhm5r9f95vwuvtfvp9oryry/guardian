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
        ArgumentAcceptingOptionSpec var13 = var1.accepts("width").withRequiredArg().ofType(Integer.class).defaultsTo(854);
        ArgumentAcceptingOptionSpec var14 = var1.accepts("height").withRequiredArg().ofType(Integer.class).defaultsTo(480);
        NonOptionArgumentSpec var15 = var1.nonOptions();
        OptionSet var16 = var1.parse(var0);
        List var17 = var16.valuesOf(var15);
        String var18 = var16.valueOf(var6);
        Proxy var19 = Proxy.NO_PROXY;
        if (var18 != null) {
            try {
                var19 = new Proxy(Type.SOCKS, new InetSocketAddress(var18, var16.valueOf(var7)));
            } catch (Exception var25) {
            }
        }

        String var20 = var16.valueOf(var8);
        String var21 = var16.valueOf(var9);
        if (!var19.equals(Proxy.NO_PROXY) && isNotNullOrEmpty(var20) && isNotNullOrEmpty(var21)) {
            Authenticator.setDefault(new Main__91666580(var20, var21));
        }

        Session var22 = new Session((String)var10.value(var16), (String)var11.value(var16));
        Minecraft var23 = new Minecraft(
            var22,
            var16.valueOf(var13),
            var16.valueOf(var14),
            var16.has("fullscreen"),
            var16.has("demo"),
            var16.valueOf(var4),
            var16.valueOf(var5),
            var19,
            var16.valueOf(var12)
        );
        String var24 = var16.valueOf(var2);
        if (var24 != null) {
            var23.setStartupServer(var24, var16.valueOf(var3));
        }

        Runtime.getRuntime().addShutdownHook(new Main__57888779());
        if (!var17.isEmpty()) {
            System.out.println("Completely ignored arguments: " + var17);
        }

        Thread.currentThread().setName("Minecraft main thread");
        var23.run();
    }

    private static boolean isNotNullOrEmpty(String var0) {
        return var0 != null && !var0.isEmpty();
    }
}


package net.minecraft.client.main;

import java.io.File;
import java.net.Authenticator;
import java.net.InetSocketAddress;
import java.net.Proxy;
import java.net.Proxy.Type;
import java.util.List;
import joptsimple.ArgumentAcceptingOptionSpec;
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
        var1.accepts("demo");
        var1.accepts("fullscreen");
        ArgumentAcceptingOptionSpec var2 = var1.accepts("server").withRequiredArg();
        ArgumentAcceptingOptionSpec var3 = var1.accepts("port").withRequiredArg().ofType(Integer.class).defaultsTo(25565);
        ArgumentAcceptingOptionSpec var4 = var1.accepts("workDir").withRequiredArg().ofType(File.class).defaultsTo(new File("."));
        ArgumentAcceptingOptionSpec var5 = var1.accepts("proxyHost").withRequiredArg();
        ArgumentAcceptingOptionSpec var6 = var1.accepts("proxyPort").withRequiredArg().defaultsTo("8080").ofType(Integer.class);
        ArgumentAcceptingOptionSpec var7 = var1.accepts("proxyUser").withRequiredArg();
        ArgumentAcceptingOptionSpec var8 = var1.accepts("proxyPass").withRequiredArg();
        ArgumentAcceptingOptionSpec var9 = var1.accepts("username").withRequiredArg().defaultsTo("Player" + Minecraft.getTime() % 1000L);
        ArgumentAcceptingOptionSpec var10 = var1.accepts("session").withRequiredArg();
        OptionSet var11 = var1.parse(var0);
        List var12 = var11.nonOptionArguments();
        String var13 = var11.valueOf(var5);
        Proxy var14 = Proxy.NO_PROXY;
        if (var13 != null) {
            try {
                var14 = new Proxy(Type.SOCKS, new InetSocketAddress(var13, var11.valueOf(var6)));
            } catch (Exception var20) {
            }
        }

        String var15 = var11.valueOf(var7);
        String var16 = var11.valueOf(var8);
        if (!var14.equals(Proxy.NO_PROXY) && isNotNullOrEmpty(var15) && isNotNullOrEmpty(var16)) {
            Authenticator.setDefault(new Main__91666580(var15, var16));
        }

        Session var17 = new Session((String)var9.value(var11), (String)var10.value(var11));
        Minecraft var18 = new Minecraft(var17, 854, 480, var11.has("fullscreen"), var11.has("demo"), var11.valueOf(var4), var14);
        String var19 = var11.valueOf(var2);
        if (var19 != null) {
            var18.setStartupServer(var19, var11.valueOf(var3));
        }

        Runtime.getRuntime().addShutdownHook(new Main__57888779());
        Thread.currentThread().setName("Minecraft main thread");
        var18.run();
    }

    private static boolean isNotNullOrEmpty(String var0) {
        return var0 != null && !var0.isEmpty();
    }
}


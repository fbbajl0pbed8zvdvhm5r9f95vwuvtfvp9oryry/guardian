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
        ArgumentAcceptingOptionSpec var11 = var1.accepts("version").withRequiredArg().required();
        OptionSet var12 = var1.parse(var0);
        List var13 = var12.nonOptionArguments();
        String var14 = var12.valueOf(var5);
        Proxy var15 = Proxy.NO_PROXY;
        if (var14 != null) {
            try {
                var15 = new Proxy(Type.SOCKS, new InetSocketAddress(var14, var12.valueOf(var6)));
            } catch (Exception var21) {
            }
        }

        String var16 = var12.valueOf(var7);
        String var17 = var12.valueOf(var8);
        if (!var15.equals(Proxy.NO_PROXY) && isNotNullOrEmpty(var16) && isNotNullOrEmpty(var17)) {
            Authenticator.setDefault(new Main__91666580(var16, var17));
        }

        Session var18 = new Session((String)var9.value(var12), (String)var10.value(var12));
        Minecraft var19 = new Minecraft(var18, 854, 480, var12.has("fullscreen"), var12.has("demo"), var12.valueOf(var4), var15, var12.valueOf(var11));
        String var20 = var12.valueOf(var2);
        if (var20 != null) {
            var19.setStartupServer(var20, var12.valueOf(var3));
        }

        Runtime.getRuntime().addShutdownHook(new Main__57888779());
        Thread.currentThread().setName("Minecraft main thread");
        var19.run();
    }

    private static boolean isNotNullOrEmpty(String var0) {
        return var0 != null && !var0.isEmpty();
    }
}


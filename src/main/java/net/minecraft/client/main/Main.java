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
        ArgumentAcceptingOptionSpec var4 = var1.accepts("workDir").withRequiredArg().ofType(File.class).defaultsTo(new File("."));
        ArgumentAcceptingOptionSpec var5 = var1.accepts("proxyHost").withRequiredArg();
        ArgumentAcceptingOptionSpec var6 = var1.accepts("proxyPort").withRequiredArg().defaultsTo("8080").ofType(Integer.class);
        ArgumentAcceptingOptionSpec var7 = var1.accepts("proxyUser").withRequiredArg();
        ArgumentAcceptingOptionSpec var8 = var1.accepts("proxyPass").withRequiredArg();
        ArgumentAcceptingOptionSpec var9 = var1.accepts("username").withRequiredArg().defaultsTo("Player" + Minecraft.getTime() % 1000L);
        ArgumentAcceptingOptionSpec var10 = var1.accepts("session").withRequiredArg();
        ArgumentAcceptingOptionSpec var11 = var1.accepts("version").withRequiredArg().required();
        NonOptionArgumentSpec var12 = var1.nonOptions();
        OptionSet var13 = var1.parse(var0);
        List var14 = var13.valuesOf(var12);
        String var15 = var13.valueOf(var5);
        Proxy var16 = Proxy.NO_PROXY;
        if (var15 != null) {
            try {
                var16 = new Proxy(Type.SOCKS, new InetSocketAddress(var15, var13.valueOf(var6)));
            } catch (Exception var22) {
            }
        }

        String var17 = var13.valueOf(var7);
        String var18 = var13.valueOf(var8);
        if (!var16.equals(Proxy.NO_PROXY) && isNotNullOrEmpty(var17) && isNotNullOrEmpty(var18)) {
            Authenticator.setDefault(new Main__6394874(var17, var18));
        }

        Session var19 = new Session((String)var9.value(var13), (String)var10.value(var13));
        Minecraft var20 = new Minecraft(var19, 854, 480, var13.has("fullscreen"), var13.has("demo"), var13.valueOf(var4), var16, var13.valueOf(var11));
        String var21 = var13.valueOf(var2);
        if (var21 != null) {
            var20.setStartupServer(var21, var13.valueOf(var3));
        }

        Runtime.getRuntime().addShutdownHook(new Main__7711981());
        Thread.currentThread().setName("Minecraft main thread");
        var20.run();
    }

    private static boolean isNotNullOrEmpty(String var0) {
        return var0 != null && !var0.isEmpty();
    }
}


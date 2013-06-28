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
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.MinecraftShutdownHook;
import net.minecraft.client.class_1620;
import net.minecraft.client.util.Session;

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
        ArgumentAcceptingOptionSpec var11 = var1.accepts("username").withRequiredArg().defaultsTo("Player" + MinecraftClient.getTime() % 1000L);
        ArgumentAcceptingOptionSpec var12 = var1.accepts("session").withRequiredArg();
        ArgumentAcceptingOptionSpec var13 = var1.accepts("version").withRequiredArg().required();
        ArgumentAcceptingOptionSpec var14 = var1.accepts("width").withRequiredArg().ofType(Integer.class).defaultsTo(854);
        ArgumentAcceptingOptionSpec var15 = var1.accepts("height").withRequiredArg().ofType(Integer.class).defaultsTo(480);
        NonOptionArgumentSpec var16 = var1.nonOptions();
        OptionSet var17 = var1.parse(var0);
        List var18 = var17.valuesOf(var16);
        String var19 = var17.valueOf(var7);
        Proxy var20 = Proxy.NO_PROXY;
        if (var19 != null) {
            try {
                var20 = new Proxy(Type.SOCKS, new InetSocketAddress(var19, var17.valueOf(var8)));
            } catch (Exception var34) {
            }
        }

        String var21 = var17.valueOf(var9);
        String var22 = var17.valueOf(var10);
        if (!var20.equals(Proxy.NO_PROXY) && isNotNullOrEmpty(var21) && isNotNullOrEmpty(var22)) {
            Authenticator.setDefault(new class_1620(var21, var22));
        }

        int var23 = var17.valueOf(var14);
        int var24 = var17.valueOf(var15);
        boolean var25 = var17.has("fullscreen");
        boolean var26 = var17.has("demo");
        String var27 = var17.valueOf(var13);
        File var28 = var17.valueOf(var4);
        File var29 = var17.has(var5) ? var17.valueOf(var5) : new File(var28, "assets/");
        File var30 = var17.has(var6) ? var17.valueOf(var6) : new File(var28, "resourcepacks/");
        Session var31 = new Session((String)var11.value(var17), (String)var12.value(var17));
        MinecraftClient var32 = new MinecraftClient(var31, var23, var24, var25, var26, var28, var29, var30, var20, var27);
        String var33 = var17.valueOf(var2);
        if (var33 != null) {
            var32.method_2933(var33, var17.valueOf(var3));
        }

        Runtime.getRuntime().addShutdownHook(new MinecraftShutdownHook());
        if (!var18.isEmpty()) {
            System.out.println("Completely ignored arguments: " + var18);
        }

        Thread.currentThread().setName("Minecraft main thread");
        var32.run();
    }

    private static boolean isNotNullOrEmpty(String var0) {
        return var0 != null && !var0.isEmpty();
    }
}


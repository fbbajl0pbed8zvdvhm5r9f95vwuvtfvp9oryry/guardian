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
        ArgumentAcceptingOptionSpec var12 = var1.accepts("uuid").withRequiredArg();
        ArgumentAcceptingOptionSpec var13 = var1.accepts("accessToken").withRequiredArg().required();
        ArgumentAcceptingOptionSpec var14 = var1.accepts("version").withRequiredArg().required();
        ArgumentAcceptingOptionSpec var15 = var1.accepts("width").withRequiredArg().ofType(Integer.class).defaultsTo(854);
        ArgumentAcceptingOptionSpec var16 = var1.accepts("height").withRequiredArg().ofType(Integer.class).defaultsTo(480);
        NonOptionArgumentSpec var17 = var1.nonOptions();
        OptionSet var18 = var1.parse(var0);
        List var19 = var18.valuesOf(var17);
        String var20 = var18.valueOf(var7);
        Proxy var21 = Proxy.NO_PROXY;
        if (var20 != null) {
            try {
                var21 = new Proxy(Type.SOCKS, new InetSocketAddress(var20, var18.valueOf(var8)));
            } catch (Exception var36) {
            }
        }

        String var22 = var18.valueOf(var9);
        String var23 = var18.valueOf(var10);
        if (!var21.equals(Proxy.NO_PROXY) && isNotNullOrEmpty(var22) && isNotNullOrEmpty(var23)) {
            Authenticator.setDefault(new class_1620(var22, var23));
        }

        int var24 = var18.valueOf(var15);
        int var25 = var18.valueOf(var16);
        boolean var26 = var18.has("fullscreen");
        boolean var27 = var18.has("demo");
        String var28 = var18.valueOf(var14);
        File var29 = var18.valueOf(var4);
        File var30 = var18.has(var5) ? var18.valueOf(var5) : new File(var29, "assets/");
        File var31 = var18.has(var6) ? var18.valueOf(var6) : new File(var29, "resourcepacks/");
        String var32 = var18.has(var12) ? (String)var12.value(var18) : (String)var11.value(var18);
        Session var33 = new Session((String)var11.value(var18), var32, (String)var13.value(var18));
        MinecraftClient var34 = new MinecraftClient(var33, var24, var25, var26, var27, var29, var30, var31, var21, var28);
        String var35 = var18.valueOf(var2);
        if (var35 != null) {
            var34.method_2933(var35, var18.valueOf(var3));
        }

        Runtime.getRuntime().addShutdownHook(new MinecraftShutdownHook("Client Shutdown Thread"));
        if (!var19.isEmpty()) {
            System.out.println("Completely ignored arguments: " + var19);
        }

        Thread.currentThread().setName("Client thread");
        var34.run();
    }

    private static boolean isNotNullOrEmpty(String var0) {
        return var0 != null && !var0.isEmpty();
    }
}


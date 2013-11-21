package net.minecraft.client.main;

import com.google.common.collect.HashMultimap;
import com.google.gson.Gson;
import java.io.File;
import java.lang.reflect.Type;
import java.net.Authenticator;
import java.net.InetSocketAddress;
import java.net.Proxy;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import joptsimple.ArgumentAcceptingOptionSpec;
import joptsimple.NonOptionArgumentSpec;
import joptsimple.OptionParser;
import joptsimple.OptionSet;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.MinecraftShutdownHook;
import net.minecraft.client.class_1620;
import net.minecraft.client.class_1841;
import net.minecraft.client.util.Session;

@Environment(EnvType.CLIENT)
public class Main {
    private static final Type field_8910 = new class_1841();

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
        ArgumentAcceptingOptionSpec var17 = var1.accepts("userProperties").withRequiredArg().required();
        NonOptionArgumentSpec var18 = var1.nonOptions();
        OptionSet var19 = var1.parse(var0);
        List var20 = var19.valuesOf(var18);
        String var21 = var19.valueOf(var7);
        Proxy var22 = Proxy.NO_PROXY;
        if (var21 != null) {
            try {
                var22 = new Proxy(java.net.Proxy.Type.SOCKS, new InetSocketAddress(var21, var19.valueOf(var8)));
            } catch (Exception var38) {
            }
        }

        String var23 = var19.valueOf(var9);
        String var24 = var19.valueOf(var10);
        if (!var22.equals(Proxy.NO_PROXY) && isNotNullOrEmpty(var23) && isNotNullOrEmpty(var24)) {
            Authenticator.setDefault(new class_1620(var23, var24));
        }

        int var25 = var19.valueOf(var15);
        int var26 = var19.valueOf(var16);
        boolean var27 = var19.has("fullscreen");
        boolean var28 = var19.has("demo");
        String var29 = var19.valueOf(var14);
        HashMultimap var30 = HashMultimap.create();

        for (Entry var32 : new Gson().<Map>fromJson(var19.valueOf(var17), field_8910).entrySet()) {
            var30.putAll(var32.getKey(), (Iterable)var32.getValue());
        }

        File var39 = var19.valueOf(var4);
        File var40 = var19.has(var5) ? var19.valueOf(var5) : new File(var39, "assets/");
        File var33 = var19.has(var6) ? var19.valueOf(var6) : new File(var39, "resourcepacks/");
        String var34 = var19.has(var12) ? (String)var12.value(var19) : (String)var11.value(var19);
        Session var35 = new Session((String)var11.value(var19), var34, (String)var13.value(var19));
        MinecraftClient var36 = new MinecraftClient(var35, var25, var26, var27, var28, var39, var40, var33, var22, var29, var30);
        String var37 = var19.valueOf(var2);
        if (var37 != null) {
            var36.method_2933(var37, var19.valueOf(var3));
        }

        Runtime.getRuntime().addShutdownHook(new MinecraftShutdownHook("Client Shutdown Thread"));
        if (!var20.isEmpty()) {
            System.out.println("Completely ignored arguments: " + var20);
        }

        Thread.currentThread().setName("Client thread");
        var36.run();
    }

    private static boolean isNotNullOrEmpty(String var0) {
        return var0 != null && !var0.isEmpty();
    }
}


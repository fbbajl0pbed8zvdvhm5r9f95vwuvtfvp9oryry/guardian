package net.minecraft.client.main;

import com.google.gson.GsonBuilder;
import com.mojang.authlib.properties.PropertyMap;
import com.mojang.authlib.properties.PropertyMap.Serializer;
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
import net.minecraft.class_2333;
import net.minecraft.class_2334;
import net.minecraft.class_2335;
import net.minecraft.class_2336;
import net.minecraft.class_2337;
import net.minecraft.class_4752;
import net.minecraft.class_4753;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.RunArgs;
import net.minecraft.client.util.Session;

@Environment(EnvType.CLIENT)
public class Main {
    public static void main(String[] var0) {
        System.setProperty("java.net.preferIPv4Stack", "true");
        OptionParser var1 = new OptionParser();
        var1.allowsUnrecognizedOptions();
        var1.accepts("demo");
        var1.accepts("fullscreen");
        var1.accepts("checkGlErrors");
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
        ArgumentAcceptingOptionSpec var18 = var1.accepts("assetIndex").withRequiredArg();
        ArgumentAcceptingOptionSpec var19 = var1.accepts("userType").withRequiredArg().defaultsTo("legacy");
        NonOptionArgumentSpec var20 = var1.nonOptions();
        OptionSet var21 = var1.parse(var0);
        List var22 = var21.valuesOf(var20);
        if (!var22.isEmpty()) {
            System.out.println("Completely ignored arguments: " + var22);
        }

        String var23 = var21.valueOf(var7);
        Proxy var24 = Proxy.NO_PROXY;
        if (var23 != null) {
            try {
                var24 = new Proxy(Type.SOCKS, new InetSocketAddress(var23, var21.valueOf(var8)));
            } catch (Exception var43) {
            }
        }

        String var25 = var21.valueOf(var9);
        String var26 = var21.valueOf(var10);
        if (!var24.equals(Proxy.NO_PROXY) && isNotNullOrEmpty(var25) && isNotNullOrEmpty(var26)) {
            Authenticator.setDefault(new class_4752(var25, var26));
        }

        int var27 = var21.valueOf(var15);
        int var28 = var21.valueOf(var16);
        boolean var29 = var21.has("fullscreen");
        boolean var30 = var21.has("checkGlErrors");
        boolean var31 = var21.has("demo");
        String var32 = var21.valueOf(var14);
        PropertyMap var33 = new GsonBuilder()
            .registerTypeAdapter(PropertyMap.class, new Serializer())
            .create()
            .fromJson(var21.valueOf(var17), PropertyMap.class);
        File var34 = var21.valueOf(var4);
        File var35 = var21.has(var5) ? var21.valueOf(var5) : new File(var34, "assets/");
        File var36 = var21.has(var6) ? var21.valueOf(var6) : new File(var34, "resourcepacks/");
        String var37 = var21.has(var12) ? (String)var12.value(var21) : (String)var11.value(var21);
        String var38 = var21.has(var18) ? (String)var18.value(var21) : null;
        String var39 = var21.valueOf(var2);
        Integer var40 = var21.valueOf(var3);
        Session var41 = new Session((String)var11.value(var21), var37, (String)var13.value(var21), (String)var19.value(var21));
        RunArgs var42 = new RunArgs(
            new class_2337(var41, var33, var24),
            new class_2333(var27, var28, var29, var30),
            new class_2334(var34, var36, var35, var38),
            new class_2335(var31, var32),
            new class_2336(var39, var40)
        );
        Runtime.getRuntime().addShutdownHook(new class_4753("Client Shutdown Thread"));
        Thread.currentThread().setName("Client thread");
        new MinecraftClient(var42).run();
    }

    private static boolean isNotNullOrEmpty(String var0) {
        return var0 != null && !var0.isEmpty();
    }
}


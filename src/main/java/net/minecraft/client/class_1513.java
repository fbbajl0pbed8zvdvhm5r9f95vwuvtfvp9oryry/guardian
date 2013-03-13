package net.minecraft.client;

import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class class_1513 extends class_1519 implements Comparable {
    public long field_5904;
    public String field_5905;
    public String field_5906;
    public String field_5907;
    public String field_5908;
    public List field_5909;
    public String field_5910;
    public boolean field_5911;
    public int field_5913;
    public int field_22501;
    public String field_5914 = "";
    public String field_5915 = "";
    public boolean field_5916;
    public long field_5918;
    private String field_5919 = null;
    private String field_5920 = null;

    public String method_5112() {
        if (this.field_5919 == null) {
            try {
                this.field_5919 = URLDecoder.decode(this.field_5906, "UTF-8");
            } catch (UnsupportedEncodingException var2) {
                this.field_5919 = this.field_5906;
            }
        }

        return this.field_5919;
    }

    public String method_5117() {
        if (this.field_5920 == null) {
            try {
                this.field_5920 = URLDecoder.decode(this.field_5905, "UTF-8");
            } catch (UnsupportedEncodingException var2) {
                this.field_5920 = this.field_5905;
            }
        }

        return this.field_5920;
    }

    public void method_5115(String var1) {
        this.field_5905 = var1;
        this.field_5920 = null;
    }

    public void method_5118(String var1) {
        this.field_5906 = var1;
        this.field_5919 = null;
    }

    public void method_5114(class_1513 var1) {
        this.field_5915 = var1.field_5915;
        this.field_5914 = var1.field_5914;
        this.field_22501 = var1.field_22501;
        this.field_5918 = var1.field_5918;
        this.field_5916 = var1.field_5916;
        this.field_5913 = var1.field_5913;
    }

    public static class_1513 method_5113(class_287 var0) {
        class_1513 var1 = new class_1513();

        try {
            var1.field_5904 = Long.parseLong(var0.method_4921("id"));
            var1.field_5905 = var0.method_704("name");
            var1.field_5906 = var0.method_704("motd");
            var1.field_5907 = var0.method_704("state");
            var1.field_5908 = var0.method_704("owner");
            if (var0.method_4922("invited")) {
                var1.field_5909 = method_5116(var0.method_706("invited"));
            } else {
                var1.field_5909 = new ArrayList();
            }

            var1.field_5910 = var0.method_704("ip");
            var1.field_5911 = var0.method_4920("expired");
        } catch (IllegalArgumentException var3) {
        }

        return var1;
    }

    private static List method_5116(List var0) {
        ArrayList var1 = new ArrayList();

        for (class_287 var3 : var0) {
            var1.add(var3.method_704());
        }

        return var1;
    }

    public static class_1513 method_5119(String var0) {
        class_1513 var1 = new class_1513();

        try {
            var1 = method_5113(new class_276().method_688(var0));
        } catch (class_315 var3) {
        }

        return var1;
    }

    public int compareTo(class_1513 var1) {
        if (this.field_5908.equals(var1.field_5908)) {
            if (this.field_5904 < var1.field_5904) {
                return 1;
            } else {
                return this.field_5904 > var1.field_5904 ? -1 : 0;
            }
        } else {
            if (this.field_5907.equals("CLOSED") || var1.field_5907.equals("CLOSED")) {
                if (this.field_5907.equals("CLOSED")) {
                    return 1;
                }

                if (var1.field_5907.equals("CLOSED")) {
                    return 0;
                }
            }

            if (this.field_5904 < var1.field_5904) {
                return 1;
            } else {
                return this.field_5904 > var1.field_5904 ? -1 : 0;
            }
        }
    }
}


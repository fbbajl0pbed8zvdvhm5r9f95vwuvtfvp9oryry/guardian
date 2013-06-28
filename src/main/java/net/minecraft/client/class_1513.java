package net.minecraft.client;

import argo.jdom.JdomParser;
import argo.jdom.JsonNode;
import argo.saj.InvalidSyntaxException;
import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;

@Environment(EnvType.CLIENT)
public class class_1513 {
    public long field_5904;
    public String field_5905;
    public String field_5906;
    public String field_5907;
    public String field_5908;
    public List field_5909;
    public String field_5910;
    public boolean field_5911;
    public int field_6383;
    public int field_6384;
    public int field_5912;
    public int field_5913;
    public String field_23069 = "";
    public String field_5915 = "";
    public boolean field_5916;
    public boolean field_5917;
    public long field_5918;
    private String field_5919;
    private String field_5920;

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
        this.field_23069 = var1.field_23069;
        this.field_5918 = var1.field_5918;
        this.field_5916 = var1.field_5916;
        this.field_5913 = var1.field_5913;
        this.field_5917 = true;
    }

    public static class_1513 method_5700(JsonNode var0) {
        class_1513 var1 = new class_1513();

        try {
            var1.field_5904 = Long.parseLong(var0.getNumberValue("id"));
            var1.field_5905 = var0.getStringValue("name");
            var1.field_5906 = var0.getStringValue("motd");
            var1.field_5907 = var0.getStringValue("state");
            var1.field_5908 = var0.getStringValue("owner");
            if (var0.isArrayNode("invited")) {
                var1.field_5909 = method_5116(var0.getArrayNode("invited"));
            } else {
                var1.field_5909 = new ArrayList();
            }

            var1.field_5912 = Integer.parseInt(var0.getNumberValue("daysLeft"));
            var1.field_5910 = var0.getStringValue("ip");
            var1.field_5911 = var0.getBooleanValue("expired");
            var1.field_6383 = Integer.parseInt(var0.getNumberValue("difficulty"));
            var1.field_6384 = Integer.parseInt(var0.getNumberValue("gameMode"));
        } catch (IllegalArgumentException var3) {
        }

        return var1;
    }

    private static List method_5116(List var0) {
        ArrayList var1 = new ArrayList();

        for (JsonNode var3 : var0) {
            var1.add(var3.getStringValue());
        }

        return var1;
    }

    public static class_1513 method_5119(String var0) {
        class_1513 var1 = new class_1513();

        try {
            var1 = method_5700(new JdomParser().parse(var0));
        } catch (InvalidSyntaxException var3) {
        }

        return var1;
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
            .append(this.field_5904)
            .append(this.field_5905)
            .append(this.field_5906)
            .append(this.field_5907)
            .append(this.field_5908)
            .append(this.field_5911)
            .toHashCode();
    }

    @Override
    public boolean equals(Object var1) {
        if (var1 == null) {
            return false;
        }

        if (var1 == this) {
            return true;
        }

        if (var1.getClass() != this.getClass()) {
            return false;
        }

        class_1513 var2 = (class_1513)var1;
        return new EqualsBuilder()
            .append(this.field_5904, var2.field_5904)
            .append(this.field_5905, var2.field_5905)
            .append(this.field_5906, var2.field_5906)
            .append(this.field_5907, var2.field_5907)
            .append(this.field_5908, var2.field_5908)
            .append(this.field_5911, var2.field_5911)
            .isEquals();
    }
}


package net.minecraft.client;

import java.util.LinkedList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class class_293 extends class_294 {
    final class_275 field_855;
    final List field_856;

    static class_294 method_717(class_275 var0) {
        return new class_293(var0, new LinkedList());
    }

    static class_294 method_718(class_293 var0, class_298 var1) {
        LinkedList var2 = new LinkedList(var0.field_856);
        var2.add(var1);
        return new class_293(var0.field_855, var2);
    }

    static class_294 method_720(class_293 var0, class_298 var1) {
        LinkedList var2 = new LinkedList();
        var2.add(var1);
        return new class_293(var0.field_855, var2);
    }

    private class_293(class_275 var1, List var2) {
        super("Failed to match any JSON node at [" + method_719(var2) + "]");
        this.field_855 = var1;
        this.field_856 = var2;
    }

    static String method_719(List var0) {
        StringBuilder var1 = new StringBuilder();

        for (int var2 = var0.size() - 1; var2 >= 0; var2--) {
            var1.append(((class_298)var0.get(var2)).method_732());
            if (var2 != 0) {
                var1.append(".");
            }
        }

        return var1.toString();
    }

    @Override
    public String toString() {
        return "JsonNodeDoesNotMatchJsonNodeSelectorException{failedNode=" + this.field_855 + ", failPath=" + this.field_856 + '}';
    }
}


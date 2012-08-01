package net.minecraft.advancement;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.HashMap;
import java.util.Map;

public class class_825 {
    public static class_825 INSTANCE = new class_825();
    private Map field_3052 = new HashMap();

    private class_825() {
        try {
            BufferedReader var1 = new BufferedReader(new InputStreamReader(class_825.class.getResourceAsStream("/achievement/map.txt")));

            String var2;
            while ((var2 = var1.readLine()) != null) {
                String[] var3 = var2.split(",");
                int var4 = Integer.parseInt(var3[0]);
                this.field_3052.put(var4, var3[1]);
            }

            var1.close();
        } catch (Exception var5) {
            var5.printStackTrace();
        }
    }

    public static String method_2279(int var0) {
        return (String)INSTANCE.field_3052.get(var0);
    }
}


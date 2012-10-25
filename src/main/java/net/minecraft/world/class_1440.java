package net.minecraft.world;

class class_1440 {
    private String field_5462;
    private boolean field_5463;
    private int field_5464;
    private double field_5465;

    public class_1440(String var1) {
        this.method_4676(var1);
    }

    public void method_4676(String var1) {
        this.field_5462 = var1;
        this.field_5463 = Boolean.parseBoolean(var1);

        try {
            this.field_5464 = Integer.parseInt(var1);
        } catch (NumberFormatException var4) {
        }

        try {
            this.field_5465 = Double.parseDouble(var1);
        } catch (NumberFormatException var3) {
        }
    }

    public String method_4675() {
        return this.field_5462;
    }

    public boolean method_4677() {
        return this.field_5463;
    }
}


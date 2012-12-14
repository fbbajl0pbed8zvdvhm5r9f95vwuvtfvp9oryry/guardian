package net.minecraft.util.crash;

class class_1403 {
    private final String field_5366;
    private final String field_5367;

    public class_1403(String var1, Object var2) {
        this.field_5366 = var1;
        if (var2 == null) {
            this.field_5367 = "~~NULL~~";
        } else if (var2 instanceof Throwable) {
            Throwable var3 = (Throwable)var2;
            this.field_5367 = "~~ERROR~~ " + var3.getClass().getSimpleName() + ": " + var3.getMessage();
        } else {
            this.field_5367 = var2.toString();
        }
    }

    public String method_4518() {
        return this.field_5366;
    }

    public String method_4519() {
        return this.field_5367;
    }
}


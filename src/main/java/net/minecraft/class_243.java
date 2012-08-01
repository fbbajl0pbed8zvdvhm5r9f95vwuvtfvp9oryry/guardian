package net.minecraft;

public class class_243 extends class_242 {
    String field_615;
    private static class_241[][] field_616 = new class_241[255][];

    public class_243(String var1) {
        if (!method_628(var1)) {
            throw new IllegalArgumentException("string " + var1 + " not an OID");
        }

        this.field_615 = var1;
    }

    public String method_629() {
        return this.field_615;
    }

    @Override
    public int hashCode() {
        return this.field_615.hashCode();
    }

    @Override
    boolean method_627(class_242 var1) {
        return !(var1 instanceof class_243) ? false : this.field_615.equals(((class_243)var1).field_615);
    }

    @Override
    public String toString() {
        return this.method_629();
    }

    private static boolean method_628(String var0) {
        if (var0.length() >= 3 && var0.charAt(1) == '.') {
            char var1 = var0.charAt(0);
            if (var1 >= '0' && var1 <= '2') {
                boolean var2 = false;

                for (int var3 = var0.length() - 1; var3 >= 2; var3--) {
                    char var4 = var0.charAt(var3);
                    if ('0' <= var4 && var4 <= '9') {
                        var2 = true;
                    } else {
                        if (var4 != '.') {
                            return false;
                        }

                        if (!var2) {
                            return false;
                        }

                        var2 = false;
                    }
                }

                return var2;
            } else {
                return false;
            }
        } else {
            return false;
        }
    }
}


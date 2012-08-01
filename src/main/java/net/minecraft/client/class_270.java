package net.minecraft.client;

import java.io.IOException;
import java.io.StringWriter;
import java.io.Writer;
import java.util.TreeSet;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class class_270 implements class_273 {
    @Override
    public String method_683(class_311 var1) {
        StringWriter var2 = new StringWriter();

        try {
            this.method_682(var1, var2);
        } catch (IOException var4) {
            throw new RuntimeException("Coding failure in Argo:  StringWriter gave an IOException", var4);
        }

        return var2.toString();
    }

    public void method_682(class_311 var1, Writer var2) {
        this.method_681(var1, var2);
    }

    private void method_681(class_287 var1, Writer var2) {
        boolean var3 = true;
        switch (var1.method_702()) {
            case ARRAY:
                var2.append('[');

                for (class_287 var7 : var1.method_705()) {
                    if (!var3) {
                        var2.append(',');
                    }

                    var3 = false;
                    this.method_681(var7, var2);
                }

                var2.append(']');
                break;
            case OBJECT:
                var2.append('{');

                for (class_312 var5 : new TreeSet(var1.method_708().keySet())) {
                    if (!var3) {
                        var2.append(',');
                    }

                    var3 = false;
                    this.method_681(var5, var2);
                    var2.append(':');
                    this.method_681((class_287)var1.method_708().get(var5), var2);
                }

                var2.append('}');
                break;
            case STRING:
                var2.append('"').append(new class_272(var1.method_707()).toString()).append('"');
                break;
            case NUMBER:
                var2.append(var1.method_707());
                break;
            case FALSE:
                var2.append("false");
                break;
            case TRUE:
                var2.append("true");
                break;
            case NULL:
                var2.append("null");
                break;
            default:
                throw new RuntimeException("Coding failure in Argo:  Attempt to format a JsonNode of unknown type [" + var1.method_702() + "];");
        }
    }
}


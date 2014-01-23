import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonPrimitive;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSerializer;
import java.lang.reflect.Type;
import java.util.Map.Entry;

public class fw implements JsonDeserializer, JsonSerializer {
    private static final Gson a;

    public fv a(JsonElement var1, Type var2, JsonDeserializationContext var3) {
        if (var1.isJsonPrimitive()) {
            return new gc(var1.getAsString());
        }

        if (!var1.isJsonObject()) {
            if (var1.isJsonArray()) {
                JsonArray var11 = var1.getAsJsonArray();
                fv var12 = null;

                for (JsonElement var16 : var11) {
                    fv var17 = this.a(var16, var16.getClass(), var3);
                    if (var12 == null) {
                        var12 = var17;
                    } else {
                        var12.a(var17);
                    }
                }

                return var12;
            } else {
                throw new JsonParseException("Don't know how to turn " + var1.toString() + " into a Component");
            }
        } else {
            JsonObject var4 = var1.getAsJsonObject();
            fq var5;
            if (var4.has("text")) {
                var5 = new gc(var4.get("text").getAsString());
            } else {
                if (!var4.has("translate")) {
                    throw new JsonParseException("Don't know how to turn " + var1.toString() + " into a Component");
                }

                String var6 = var4.get("translate").getAsString();
                if (var4.has("with")) {
                    JsonArray var7 = var4.getAsJsonArray("with");
                    Object[] var8 = new Object[var7.size()];

                    for (int var9 = 0; var9 < var8.length; var9++) {
                        var8[var9] = this.a(var7.get(var9), var2, var3);
                        if (var8[var9] instanceof gc) {
                            gc var10 = (gc)var8[var9];
                            if (var10.b().g() && var10.a().isEmpty()) {
                                var8[var9] = var10.g();
                            }
                        }
                    }

                    var5 = new gd(var6, var8);
                } else {
                    var5 = new gd(var6);
                }
            }

            if (var4.has("extra")) {
                JsonArray var13 = var4.getAsJsonArray("extra");
                if (var13.size() <= 0) {
                    throw new JsonParseException("Unexpected empty array of components");
                }

                for (int var15 = 0; var15 < var13.size(); var15++) {
                    var5.a(this.a(var13.get(var15), var2, var3));
                }
            }

            var5.a(var3.deserialize(var1, fz.class));
            return var5;
        }
    }

    private void a(fz var1, JsonObject var2, JsonSerializationContext var3) {
        JsonElement var4 = var3.serialize(var1);
        if (var4.isJsonObject()) {
            JsonObject var5 = (JsonObject)var4;

            for (Entry var7 : var5.entrySet()) {
                var2.add((String)var7.getKey(), (JsonElement)var7.getValue());
            }
        }
    }

    public JsonElement a(fv var1, Type var2, JsonSerializationContext var3) {
        if (var1 instanceof gc && var1.b().g() && var1.a().isEmpty()) {
            return new JsonPrimitive(((gc)var1).g());
        }

        JsonObject var4 = new JsonObject();
        if (!var1.b().g()) {
            this.a(var1.b(), var4, var3);
        }

        if (!var1.a().isEmpty()) {
            JsonArray var5 = new JsonArray();

            for (fv var7 : var1.a()) {
                var5.add(this.a(var7, var7.getClass(), var3));
            }

            var4.add("extra", var5);
        }

        if (var1 instanceof gc) {
            var4.addProperty("text", ((gc)var1).g());
        } else {
            if (!(var1 instanceof gd)) {
                throw new IllegalArgumentException("Don't know how to serialize " + var1 + " as a Component");
            }

            gd var11 = (gd)var1;
            var4.addProperty("translate", var11.i());
            if (var11.j() != null && var11.j().length > 0) {
                JsonArray var12 = new JsonArray();

                for (Object var10 : var11.j()) {
                    if (var10 instanceof fv) {
                        var12.add(this.a((fv)var10, var10.getClass(), var3));
                    } else {
                        var12.add(new JsonPrimitive(String.valueOf(var10)));
                    }
                }

                var4.add("with", var12);
            }
        }

        return var4;
    }

    public static String a(fv var0) {
        return a.toJson(var0);
    }

    public static fv a(String var0) {
        return a.fromJson(var0, fv.class);
    }

    static {
        GsonBuilder var0 = new GsonBuilder();
        var0.registerTypeHierarchyAdapter(fv.class, new fw());
        var0.registerTypeHierarchyAdapter(fz.class, new gb());
        var0.registerTypeAdapterFactory(new pw());
        a = var0.create();
    }
}


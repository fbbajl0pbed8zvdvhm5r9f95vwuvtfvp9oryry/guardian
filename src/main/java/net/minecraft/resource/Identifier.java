package net.minecraft.resource;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import com.google.gson.JsonPrimitive;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSerializer;
import com.mojang.brigadier.StringReader;
import java.lang.reflect.Type;
import java.util.Locale;
import net.minecraft.util.JsonUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.Validate;

public class Identifier implements Comparable<Identifier> {
    protected final String namespace;
    protected final String path;

    protected Identifier(int i, String... strings) {
        this.namespace = StringUtils.isEmpty(strings[0]) ? "minecraft" : strings[0].toLowerCase(Locale.ROOT);
        this.path = strings[1].toLowerCase(Locale.ROOT);
        Validate.notNull(this.path);
    }

    public Identifier(String string) {
        this(0, splitIdentifier(string));
    }

    public Identifier(String string, String string2) {
        this(0, string, string2);
    }

    protected static String[] splitIdentifier(String string) {
        String[] strings = new String[]{"minecraft", string};
        int i = string.indexOf(58);
        if (i >= 0) {
            strings[1] = string.substring(i + 1, string.length());
            if (i > 1) {
                strings[0] = string.substring(0, i);
            }
        }

        return strings;
    }

    public String getPath() {
        return this.path;
    }

    public String getNamespace() {
        return this.namespace;
    }

    @Override
    public String toString() {
        return this.namespace + ':' + this.path;
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }

        if (!(object instanceof Identifier)) {
            return false;
        }

        Identifier identifier = (Identifier)object;
        return this.namespace.equals(identifier.namespace) && this.path.equals(identifier.path);
    }

    @Override
    public int hashCode() {
        return 31 * this.namespace.hashCode() + this.path.hashCode();
    }

    public int compareTo(Identifier identifier) {
        int i = this.path.compareTo(identifier.path);
        if (i == 0) {
            i = this.namespace.compareTo(identifier.namespace);
        }

        return i;
    }

    public static Identifier parse(StringReader stringReader) {
        int i = stringReader.getCursor();

        while (stringReader.canRead() && isCharAllowed(stringReader.peek())) {
            stringReader.skip();
        }

        String string = stringReader.getString().substring(i, stringReader.getCursor());
        return new Identifier(string);
    }

    public static boolean isCharAllowed(char c) {
        return c >= '0' && c <= '9' || c >= 'a' && c <= 'z' || c == '_' || c == ':' || c == '/' || c == '.' || c == '-';
    }

    public static class Serializer implements JsonDeserializer<Identifier>, JsonSerializer<Identifier> {
        public Identifier deserialize(JsonElement jsonElement, Type type, JsonDeserializationContext jsonDeserializationContext) throws JsonParseException {
            return new Identifier(JsonUtils.asString(jsonElement, "location"));
        }

        public JsonElement serialize(Identifier identifier, Type type, JsonSerializationContext jsonSerializationContext) {
            return new JsonPrimitive(identifier.toString());
        }
    }
}


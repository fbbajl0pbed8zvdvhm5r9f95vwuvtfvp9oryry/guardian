package net.minecraft.resource;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import com.google.gson.JsonPrimitive;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSerializer;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import java.lang.reflect.Type;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.JsonUtils;
import org.apache.commons.lang3.StringUtils;

public class Identifier implements Comparable<Identifier> {
    private static final SimpleCommandExceptionType INVALID_IDENTIFIER_EXCEPTION = new SimpleCommandExceptionType(new TranslatableText("argument.id.invalid"));
    protected final String namespace;
    protected final String path;

    protected Identifier(String[] strings) {
        this.namespace = StringUtils.isEmpty(strings[0]) ? "minecraft" : strings[0];
        this.path = strings[1];
        if (!m_00310898(this.namespace)) {
            throw new IdentifierException("Non [a-z0-9_.-] character in namespace of location: " + this.namespace + ':' + this.path);
        }

        if (!m_32044625(this.path)) {
            throw new IdentifierException("Non [a-z0-9/._-] character in path of location: " + this.namespace + ':' + this.path);
        }
    }

    public Identifier(String string) {
        this(splitIdentifier(string, ':'));
    }

    public Identifier(String string, String string2) {
        this(new String[]{string, string2});
    }

    public static Identifier split(String string, char c) {
        return new Identifier(splitIdentifier(string, c));
    }

    @Nullable
    public static Identifier parse(String string) {
        try {
            return new Identifier(string);
        } catch (IdentifierException identifierException) {
            return null;
        }
    }

    protected static String[] splitIdentifier(String string, char c) {
        String[] strings = new String[]{"minecraft", string};
        int i = string.indexOf(c);
        if (i >= 0) {
            strings[1] = string.substring(i + 1, string.length());
            if (i >= 1) {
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

    public static Identifier parse(StringReader stringReader) throws CommandSyntaxException {
        int i = stringReader.getCursor();

        while (stringReader.canRead() && isCharAllowed(stringReader.peek())) {
            stringReader.skip();
        }

        String string = stringReader.getString().substring(i, stringReader.getCursor());

        try {
            return new Identifier(string);
        } catch (IdentifierException identifierException) {
            stringReader.setCursor(i);
            throw INVALID_IDENTIFIER_EXCEPTION.createWithContext(stringReader);
        }
    }

    public static boolean isCharAllowed(char c) {
        return c >= '0' && c <= '9' || c >= 'a' && c <= 'z' || c == '_' || c == ':' || c == '/' || c == '.' || c == '-';
    }

    private static boolean m_32044625(String string) {
        return string.chars().allMatch(i -> i == 95 || i == 45 || i >= 97 && i <= 122 || i >= 48 && i <= 57 || i == 47 || i == 46);
    }

    private static boolean m_00310898(String string) {
        return string.chars().allMatch(i -> i == 95 || i == 45 || i >= 97 && i <= 122 || i >= 48 && i <= 57 || i == 46);
    }

    @Environment(EnvType.CLIENT)
    public static boolean m_14705766(String string) {
        String[] strings = splitIdentifier(string, ':');
        return m_00310898(StringUtils.isEmpty(strings[0]) ? "minecraft" : strings[0]) && m_32044625(strings[1]);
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


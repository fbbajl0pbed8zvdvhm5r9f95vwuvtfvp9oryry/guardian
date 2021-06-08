package net.minecraft.resources;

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
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import java.lang.reflect.Type;
import javax.annotation.Nullable;
import net.minecraft.ResourceLocationException;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.util.GsonHelper;
import org.apache.commons.lang3.StringUtils;

public class ResourceLocation implements Comparable<ResourceLocation> {
    public static final Codec<ResourceLocation> CODEC = Codec.STRING
        .<ResourceLocation>comapFlatMap(ResourceLocation::read, ResourceLocation::toString)
        .stable();
    private static final SimpleCommandExceptionType ERROR_INVALID = new SimpleCommandExceptionType(new TranslatableComponent("argument.id.invalid"));
    public static final char NAMESPACE_SEPARATOR = ':';
    public static final String DEFAULT_NAMESPACE = "minecraft";
    public static final String REALMS_NAMESPACE = "realms";
    protected final String namespace;
    protected final String path;

    protected ResourceLocation(String[] strings) {
        this.namespace = StringUtils.isEmpty(strings[0]) ? "minecraft" : strings[0];
        this.path = strings[1];
        if (!isValidNamespace(this.namespace)) {
            throw new ResourceLocationException("Non [a-z0-9_.-] character in namespace of location: " + this.namespace + ":" + this.path);
        }

        if (!isValidPath(this.path)) {
            throw new ResourceLocationException("Non [a-z0-9/._-] character in path of location: " + this.namespace + ":" + this.path);
        }
    }

    public ResourceLocation(String string) {
        this(decompose(string, ':'));
    }

    public ResourceLocation(String string, String string2) {
        this(new String[]{string, string2});
    }

    /**
     * Constructs a ResourceLocation by splitting a String representation of a valid location on a specified character.
     */
    public static ResourceLocation of(String resourceName, char splitOn) {
        return new ResourceLocation(decompose(resourceName, splitOn));
    }

    @Nullable
    public static ResourceLocation tryParse(String string) {
        try {
            return new ResourceLocation(string);
        } catch (ResourceLocationException resourceLocationException) {
            return null;
        }
    }

    protected static String[] decompose(String resourceName, char splitOn) {
        String[] strings = new String[]{"minecraft", resourceName};
        int i = resourceName.indexOf(splitOn);
        if (i >= 0) {
            strings[1] = resourceName.substring(i + 1, resourceName.length());
            if (i >= 1) {
                strings[0] = resourceName.substring(0, i);
            }
        }

        return strings;
    }

    private static DataResult<ResourceLocation> read(String encoded) {
        try {
            return DataResult.success(new ResourceLocation(encoded));
        } catch (ResourceLocationException resourceLocationException) {
            return DataResult.error("Not a valid resource location: " + encoded + " " + resourceLocationException.getMessage());
        }
    }

    public String getPath() {
        return this.path;
    }

    public String getNamespace() {
        return this.namespace;
    }

    @Override
    public String toString() {
        return this.namespace + ":" + this.path;
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        } else {
            return !(object instanceof ResourceLocation resourceLocation)
                ? false
                : this.namespace.equals(resourceLocation.namespace) && this.path.equals(resourceLocation.path);
        }
    }

    @Override
    public int hashCode() {
        return 31 * this.namespace.hashCode() + this.path.hashCode();
    }

    public int compareTo(ResourceLocation resourceLocation) {
        int i = this.path.compareTo(resourceLocation.path);
        if (i == 0) {
            i = this.namespace.compareTo(resourceLocation.namespace);
        }

        return i;
    }

    public String toDebugFileName() {
        return this.toString().replace('/', '_').replace(':', '_');
    }

    public static ResourceLocation read(StringReader reader) throws CommandSyntaxException {
        int i = reader.getCursor();

        while (reader.canRead() && isAllowedInResourceLocation(reader.peek())) {
            reader.skip();
        }

        String string = reader.getString().substring(i, reader.getCursor());

        try {
            return new ResourceLocation(string);
        } catch (ResourceLocationException resourceLocationException) {
            reader.setCursor(i);
            throw ERROR_INVALID.createWithContext(reader);
        }
    }

    public static boolean isAllowedInResourceLocation(char charValue) {
        return charValue >= '0' && charValue <= '9'
            || charValue >= 'a' && charValue <= 'z'
            || charValue == '_'
            || charValue == ':'
            || charValue == '/'
            || charValue == '.'
            || charValue == '-';
    }

    /**
     * Checks if the path contains invalid characters.
     */
    private static boolean isValidPath(String path) {
        for (int i = 0; i < path.length(); i++) {
            if (!validPathChar(path.charAt(i))) {
                return false;
            }
        }

        return true;
    }

    /**
     * Returns true if given namespace only consists of allowed characters.
     */
    private static boolean isValidNamespace(String namespace) {
        for (int i = 0; i < namespace.length(); i++) {
            if (!validNamespaceChar(namespace.charAt(i))) {
                return false;
            }
        }

        return true;
    }

    public static boolean validPathChar(char charValue) {
        return charValue == '_'
            || charValue == '-'
            || charValue >= 'a' && charValue <= 'z'
            || charValue >= '0' && charValue <= '9'
            || charValue == '/'
            || charValue == '.';
    }

    private static boolean validNamespaceChar(char charValue) {
        return charValue == '_' || charValue == '-' || charValue >= 'a' && charValue <= 'z' || charValue >= '0' && charValue <= '9' || charValue == '.';
    }

    /**
     * Checks if the specified resource name (namespace and path) contains invalid characters.
     */
    public static boolean isValidResourceLocation(String resourceName) {
        String[] strings = decompose(resourceName, ':');
        return isValidNamespace(StringUtils.isEmpty(strings[0]) ? "minecraft" : strings[0]) && isValidPath(strings[1]);
    }

    public static class Serializer implements JsonDeserializer<ResourceLocation>, JsonSerializer<ResourceLocation> {
        public ResourceLocation deserialize(JsonElement jsonElement, Type type, JsonDeserializationContext jsonDeserializationContext) throws JsonParseException {
            return new ResourceLocation(GsonHelper.convertToString(jsonElement, "location"));
        }

        public JsonElement serialize(ResourceLocation resourceLocation, Type type, JsonSerializationContext jsonSerializationContext) {
            return new JsonPrimitive(resourceLocation.toString());
        }
    }
}


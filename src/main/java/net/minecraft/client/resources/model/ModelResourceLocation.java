package net.minecraft.client.resources.model;

import com.google.common.annotations.VisibleForTesting;
import java.util.Locale;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.resources.ResourceLocation;

@Environment(EnvType.CLIENT)
public class ModelResourceLocation extends ResourceLocation {
    @VisibleForTesting
    static final char VARIANT_SEPARATOR = '#';
    private final String variant;

    protected ModelResourceLocation(String[] strings) {
        super(strings);
        this.variant = strings[2].toLowerCase(Locale.ROOT);
    }

    public ModelResourceLocation(String string, String string2, String string3) {
        this(new String[]{string, string2, string3});
    }

    public ModelResourceLocation(String string) {
        this(decompose(string));
    }

    public ModelResourceLocation(ResourceLocation resourceLocation, String string) {
        this(resourceLocation.toString(), string);
    }

    public ModelResourceLocation(String string, String string2) {
        this(decompose(string + "#" + string2));
    }

    protected static String[] decompose(String path) {
        String[] strings = new String[]{null, path, ""};
        int i = path.indexOf(35);
        String string = path;
        if (i >= 0) {
            strings[2] = path.substring(i + 1, path.length());
            if (i > 1) {
                string = path.substring(0, i);
            }
        }

        System.arraycopy(ResourceLocation.decompose(string, ':'), 0, strings, 0, 2);
        return strings;
    }

    public String getVariant() {
        return this.variant;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        } else if (other instanceof ModelResourceLocation && super.equals(other)) {
            ModelResourceLocation modelResourceLocation = (ModelResourceLocation)other;
            return this.variant.equals(modelResourceLocation.variant);
        } else {
            return false;
        }
    }

    @Override
    public int hashCode() {
        return 31 * super.hashCode() + this.variant.hashCode();
    }

    @Override
    public String toString() {
        return super.toString() + "#" + this.variant;
    }
}


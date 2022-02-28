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

    protected ModelResourceLocation(String[] decomposedLocation) {
        super(decomposedLocation);
        this.variant = decomposedLocation[2].toLowerCase(Locale.ROOT);
    }

    public ModelResourceLocation(String namespace, String location, String path) {
        this(new String[]{namespace, location, path});
    }

    public ModelResourceLocation(String location) {
        this(decompose(location));
    }

    public ModelResourceLocation(ResourceLocation namespace, String path) {
        this(namespace.toString(), path);
    }

    public ModelResourceLocation(String namespace, String path) {
        this(decompose(namespace + "#" + path));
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


package net.minecraft.client.resources.model;

import com.google.common.annotations.VisibleForTesting;
import java.util.Locale;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.resources.ResourceLocation;

@Environment(EnvType.CLIENT)
public class ModelResourceLocation extends ResourceLocation {
    @VisibleForTesting
    static final char VARIANT_SEPARATOR = '#';
    private final String variant;

    private ModelResourceLocation(String namespace, String path, String variant, @Nullable ResourceLocation.Dummy dummy) {
        super(namespace, path, dummy);
        this.variant = variant;
    }

    public ModelResourceLocation(String namespace, String location, String path) {
        super(namespace, location);
        this.variant = lowercaseVariant(path);
    }

    public ModelResourceLocation(ResourceLocation namespace, String path) {
        this(namespace.getNamespace(), namespace.getPath(), lowercaseVariant(path), null);
    }

    public static ModelResourceLocation vanilla(String path, String variant) {
        return new ModelResourceLocation("minecraft", path, variant);
    }

    private static String lowercaseVariant(String variant) {
        return variant.toLowerCase(Locale.ROOT);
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


package net.minecraft.resource;

import java.io.Closeable;
import java.io.InputStream;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_4457;
import net.minecraft.util.Identifier;

public interface Resource extends Closeable {
    @Environment(EnvType.CLIENT)
    Identifier getId();

    InputStream getInputStream();

    String getResourcePackName();

    @Environment(EnvType.CLIENT)
    boolean hasMetadata();

    @Nullable
    @Environment(EnvType.CLIENT)
    <T> T method_21371(class_4457<T> var1);
}


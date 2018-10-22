package net.minecraft;

import java.io.Closeable;
import java.io.IOException;
import java.io.InputStream;
import java.util.Collection;
import java.util.Set;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Identifier;

public interface class_4454 extends Closeable {
    @Environment(EnvType.CLIENT)
    InputStream method_21330(String string) throws IOException;

    InputStream method_5897(class_4455 enum_, Identifier identifier) throws IOException;

    Collection<Identifier> method_21328(class_4455 enum_, String string, int i, Predicate<String> predicate);

    boolean method_5900(class_4455 enum_, Identifier identifier);

    Set<String> method_21327(class_4455 enum_);

    @Nullable
    <T> T method_21329(class_4457<T> var1) throws IOException;

    String method_5899();
}


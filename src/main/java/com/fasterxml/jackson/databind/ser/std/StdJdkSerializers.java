package com.fasterxml.jackson.databind.ser.std;

import com.fasterxml.jackson.databind.util.Provider;
import java.io.File;
import java.net.URI;
import java.net.URL;
import java.util.Collection;
import java.util.Currency;
import java.util.HashMap;
import java.util.Locale;
import java.util.UUID;
import java.util.Map.Entry;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;
import java.util.regex.Pattern;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class StdJdkSerializers implements Provider<Entry<Class<?>, Object>> {
    @Override
    public Collection<Entry<Class<?>, Object>> provide() {
        HashMap var1 = new HashMap();
        ToStringSerializer var2 = ToStringSerializer.instance;
        var1.put(URL.class, var2);
        var1.put(URI.class, var2);
        var1.put(Currency.class, var2);
        var1.put(UUID.class, var2);
        var1.put(Pattern.class, var2);
        var1.put(Locale.class, var2);
        var1.put(Locale.class, var2);
        var1.put(AtomicReference.class, StdJdkSerializers$AtomicReferenceSerializer.class);
        var1.put(AtomicBoolean.class, StdJdkSerializers$AtomicBooleanSerializer.class);
        var1.put(AtomicInteger.class, StdJdkSerializers$AtomicIntegerSerializer.class);
        var1.put(AtomicLong.class, StdJdkSerializers$AtomicLongSerializer.class);
        var1.put(File.class, StdJdkSerializers$FileSerializer.class);
        var1.put(Class.class, StdJdkSerializers$ClassSerializer.class);
        var1.put(void.class, NullSerializer.class);
        return var1.entrySet();
    }
}


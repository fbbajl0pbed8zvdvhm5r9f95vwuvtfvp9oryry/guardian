package com.fasterxml.jackson.databind.deser.std;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class JdkDeserializers {
    public static StdDeserializer<?>[] all() {
        return new StdDeserializer[]{
            new JdkDeserializers$StringDeserializer(),
            new JdkDeserializers$UUIDDeserializer(),
            new JdkDeserializers$URLDeserializer(),
            new JdkDeserializers$URIDeserializer(),
            new JdkDeserializers$CurrencyDeserializer(),
            new JdkDeserializers$PatternDeserializer(),
            new JdkDeserializers$LocaleDeserializer(),
            new JdkDeserializers$InetAddressDeserializer(),
            new JdkDeserializers$CharsetDeserializer(),
            new JdkDeserializers$AtomicBooleanDeserializer(),
            new ClassDeserializer(),
            new JdkDeserializers$StackTraceElementDeserializer()
        };
    }
}


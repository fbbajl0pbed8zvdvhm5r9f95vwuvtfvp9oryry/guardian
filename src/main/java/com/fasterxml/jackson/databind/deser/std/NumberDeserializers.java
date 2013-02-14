package com.fasterxml.jackson.databind.deser.std;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class NumberDeserializers {
    public static StdDeserializer<?>[] all() {
        return new StdDeserializer[]{
            new NumberDeserializers$BooleanDeserializer(Boolean.class, null),
            new NumberDeserializers$ByteDeserializer(Byte.class, null),
            new NumberDeserializers$ShortDeserializer(Short.class, null),
            new NumberDeserializers$CharacterDeserializer(Character.class, null),
            new NumberDeserializers$IntegerDeserializer(Integer.class, null),
            new NumberDeserializers$LongDeserializer(Long.class, null),
            new NumberDeserializers$FloatDeserializer(Float.class, null),
            new NumberDeserializers$DoubleDeserializer(Double.class, null),
            new NumberDeserializers$BooleanDeserializer(boolean.class, Boolean.FALSE),
            new NumberDeserializers$ByteDeserializer(byte.class, (byte)0),
            new NumberDeserializers$ShortDeserializer(short.class, (short)0),
            new NumberDeserializers$CharacterDeserializer(char.class, '\u0000'),
            new NumberDeserializers$IntegerDeserializer(int.class, 0),
            new NumberDeserializers$LongDeserializer(long.class, 0L),
            new NumberDeserializers$FloatDeserializer(float.class, 0.0F),
            new NumberDeserializers$DoubleDeserializer(double.class, 0.0),
            new NumberDeserializers$NumberDeserializer(),
            new NumberDeserializers$BigDecimalDeserializer(),
            new NumberDeserializers$BigIntegerDeserializer()
        };
    }
}


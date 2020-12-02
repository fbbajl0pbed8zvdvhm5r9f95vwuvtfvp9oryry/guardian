package net.minecraft.util;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.codecs.PrimitiveCodec;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.DoubleStream;

public class ExtraCodecs {
    public static final Codec<DoubleStream> DOUBLE_STREAM = new PrimitiveCodec<DoubleStream>() {
        public <T> DataResult<DoubleStream> read(DynamicOps<T> dynamicOps, T object) {
            return ExtraCodecs.asDoubleStream(dynamicOps, object);
        }

        public <T> T write(DynamicOps<T> dynamicOps, DoubleStream doubleStream) {
            return ExtraCodecs.createDoubleList(dynamicOps, doubleStream);
        }

        public String toString() {
            return "DoubleStream";
        }
    };

    public static <T> DataResult<DoubleStream> asDoubleStream(DynamicOps<T> dynamicOps, T object) {
        return dynamicOps.getStream(object).flatMap((stream) -> {
            List<T> list = (List)stream.collect(Collectors.toList());
            return list.stream().allMatch((objectx) -> {
                return dynamicOps.getNumberValue(objectx).result().isPresent();
            }) ? DataResult.success(list.stream().mapToDouble((objectx) -> {
                return ((Number)dynamicOps.getNumberValue(objectx).result().get()).doubleValue();
            })) : DataResult.error("Some elements are not doubles: " + object);
        });
    }

    public static <T> T createDoubleList(DynamicOps<T> dynamicOps, DoubleStream doubleStream) {
        dynamicOps.getClass();
        return dynamicOps.createList(doubleStream.mapToObj(dynamicOps::createDouble));
    }
}


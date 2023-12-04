package net.minecraft.util;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableMap.Builder;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.MapLike;
import com.mojang.serialization.RecordBuilder;
import com.mojang.serialization.RecordBuilder.AbstractUniversalBuilder;
import it.unimi.dsi.fastutil.bytes.ByteArrayList;
import it.unimi.dsi.fastutil.bytes.ByteList;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntList;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import it.unimi.dsi.fastutil.longs.LongList;
import java.nio.ByteBuffer;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.stream.IntStream;
import java.util.stream.LongStream;
import java.util.stream.Stream;
import javax.annotation.Nullable;

public class JavaOps implements DynamicOps<Object> {
    public static final JavaOps INSTANCE = new JavaOps();

    private JavaOps() {
    }

    @Override
    public Object empty() {
        return null;
    }

    @Override
    public Object emptyMap() {
        return Map.of();
    }

    @Override
    public Object emptyList() {
        return List.of();
    }

    @Override
    public <U> U convertTo(DynamicOps<U> outOps, Object input) {
        if (input == null) {
            return outOps.empty();
        } else if (input instanceof Map) {
            return this.convertMap(outOps, input);
        } else if (input instanceof ByteList byteList) {
            return outOps.createByteList(ByteBuffer.wrap(byteList.toByteArray()));
        } else if (input instanceof IntList intList) {
            return outOps.createIntList(intList.intStream());
        } else if (input instanceof LongList longList) {
            return outOps.createLongList(longList.longStream());
        } else if (input instanceof List) {
            return this.convertList(outOps, input);
        } else if (input instanceof String string) {
            return outOps.createString(string);
        } else if (input instanceof Boolean boolean_) {
            return outOps.createBoolean(boolean_);
        } else if (input instanceof Byte byte_) {
            return outOps.createByte(byte_);
        } else if (input instanceof Short short_) {
            return outOps.createShort(short_);
        } else if (input instanceof Integer integer) {
            return outOps.createInt(integer);
        } else if (input instanceof Long long_) {
            return outOps.createLong(long_);
        } else if (input instanceof Float float_) {
            return outOps.createFloat(float_);
        } else if (input instanceof Double double_) {
            return outOps.createDouble(double_);
        } else if (input instanceof Number number) {
            return outOps.createNumeric(number);
        } else {
            throw new IllegalStateException("Don't know how to convert " + input);
        }
    }

    @Override
    public DataResult<Number> getNumberValue(Object input) {
        return input instanceof Number number ? DataResult.success(number) : DataResult.error(() -> "Not a number: " + input);
    }

    @Override
    public Object createNumeric(Number value) {
        return value;
    }

    @Override
    public Object createByte(byte value) {
        return value;
    }

    @Override
    public Object createShort(short value) {
        return value;
    }

    @Override
    public Object createInt(int value) {
        return value;
    }

    @Override
    public Object createLong(long value) {
        return value;
    }

    @Override
    public Object createFloat(float value) {
        return value;
    }

    @Override
    public Object createDouble(double value) {
        return value;
    }

    @Override
    public DataResult<Boolean> getBooleanValue(Object input) {
        return input instanceof Boolean boolean_ ? DataResult.success(boolean_) : DataResult.error(() -> "Not a boolean: " + input);
    }

    @Override
    public Object createBoolean(boolean value) {
        return value;
    }

    @Override
    public DataResult<String> getStringValue(Object input) {
        return input instanceof String string ? DataResult.success(string) : DataResult.error(() -> "Not a string: " + input);
    }

    @Override
    public Object createString(String value) {
        return value;
    }

    @Override
    public DataResult<Object> mergeToList(Object list, Object value) {
        if (list == this.empty()) {
            return DataResult.success(List.of(value));
        } else if (list instanceof List<?> list2) {
            return list2.isEmpty()
                ? DataResult.success(List.of(value))
                : DataResult.success(ImmutableList.<Object>builder().addAll((Iterable<? extends Object>)list2).add(value).build());
        } else {
            return DataResult.error(() -> "Not a list: " + list);
        }
    }

    @Override
    public DataResult<Object> mergeToList(Object list, List<Object> values) {
        if (list == this.empty()) {
            return DataResult.success(values);
        } else if (list instanceof List<?> list2) {
            return list2.isEmpty()
                ? DataResult.success(values)
                : DataResult.success(ImmutableList.<Object>builder().addAll((Iterable<? extends Object>)list2).addAll(values).build());
        } else {
            return DataResult.error(() -> "Not a list: " + list);
        }
    }

    @Override
    public DataResult<Object> mergeToMap(Object map, Object key, Object value) {
        if (map == this.empty()) {
            return DataResult.success(Map.of(key, value));
        }

        if (map instanceof Map<?, ?> map2) {
            if (map2.isEmpty()) {
                return DataResult.success(Map.of(key, value));
            }

            Builder<Object, Object> builder = ImmutableMap.builderWithExpectedSize(map2.size() + 1);
            builder.putAll((Map<? extends Object, ? extends Object>)map2);
            builder.put(key, value);
            return DataResult.success(builder.buildKeepingLast());
        } else {
            return DataResult.error(() -> "Not a map: " + map);
        }
    }

    @Override
    public DataResult<Object> mergeToMap(Object map, Map<Object, Object> values) {
        if (map == this.empty()) {
            return DataResult.success(values);
        }

        if (map instanceof Map<?, ?> map2) {
            if (map2.isEmpty()) {
                return DataResult.success(values);
            }

            Builder<Object, Object> builder = ImmutableMap.builderWithExpectedSize(map2.size() + values.size());
            builder.putAll((Map<? extends Object, ? extends Object>)map2);
            builder.putAll(values);
            return DataResult.success(builder.buildKeepingLast());
        } else {
            return DataResult.error(() -> "Not a map: " + map);
        }
    }

    private static Map<Object, Object> mapLikeToMap(MapLike<Object> mapLike) {
        return mapLike.entries().collect(ImmutableMap.toImmutableMap(Pair::getFirst, Pair::getSecond));
    }

    @Override
    public DataResult<Object> mergeToMap(Object map, MapLike<Object> values) {
        if (map == this.empty()) {
            return DataResult.success(mapLikeToMap(values));
        }

        if (map instanceof Map<?, ?> map2) {
            if (map2.isEmpty()) {
                return DataResult.success(mapLikeToMap(values));
            }

            Builder<Object, Object> builder = ImmutableMap.builderWithExpectedSize(map2.size());
            builder.putAll((Map<? extends Object, ? extends Object>)map2);
            values.entries().forEach(pair -> builder.put(pair.getFirst(), pair.getSecond()));
            return DataResult.success(builder.buildKeepingLast());
        } else {
            return DataResult.error(() -> "Not a map: " + map);
        }
    }

    static Stream<Pair<Object, Object>> getMapEntries(Map<?, ?> input) {
        return input.entrySet().stream().map(entry -> Pair.of(entry.getKey(), entry.getValue()));
    }

    @Override
    public DataResult<Stream<Pair<Object, Object>>> getMapValues(Object input) {
        return input instanceof Map<?, ?> map ? DataResult.success(getMapEntries(map)) : DataResult.error(() -> "Not a map: " + input);
    }

    @Override
    public DataResult<Consumer<BiConsumer<Object, Object>>> getMapEntries(Object input) {
        return input instanceof Map<?, ?> map ? DataResult.success(map::forEach) : DataResult.error(() -> "Not a map: " + input);
    }

    @Override
    public Object createMap(Stream<Pair<Object, Object>> map) {
        return map.collect(ImmutableMap.toImmutableMap(Pair::getFirst, Pair::getSecond));
    }

    @Override
    public DataResult<MapLike<Object>> getMap(Object input) {
        return input instanceof Map<?, ?> map ? DataResult.success(new MapLike<Object>() {
            @Nullable
            @Override
            public Object get(Object object) {
                return map.get(object);
            }

            @Nullable
            @Override
            public Object get(String string) {
                return map.get(string);
            }

            @Override
            public Stream<Pair<Object, Object>> entries() {
                return JavaOps.getMapEntries(map);
            }

            @Override
            public String toString() {
                return "MapLike[" + map + "]";
            }
        }) : DataResult.error(() -> "Not a map: " + input);
    }

    @Override
    public Object createMap(Map<Object, Object> input) {
        return input;
    }

    @Override
    public DataResult<Stream<Object>> getStream(Object input) {
        return input instanceof List<?> list ? DataResult.success(list.stream().map(object -> object)) : DataResult.error(() -> "Not an list: " + input);
    }

    @Override
    public DataResult<Consumer<Consumer<Object>>> getList(Object input) {
        return input instanceof List<?> list ? DataResult.success(list::forEach) : DataResult.error(() -> "Not an list: " + input);
    }

    @Override
    public Object createList(Stream<Object> input) {
        return input.toList();
    }

    @Override
    public DataResult<ByteBuffer> getByteBuffer(Object input) {
        return input instanceof ByteList byteList
            ? DataResult.success(ByteBuffer.wrap(byteList.toByteArray()))
            : DataResult.error(() -> "Not a byte list: " + input);
    }

    @Override
    public Object createByteList(ByteBuffer value) {
        ByteBuffer byteBuffer = value.duplicate().clear();
        ByteArrayList byteArrayList = new ByteArrayList();
        byteArrayList.size(byteBuffer.capacity());
        byteBuffer.get(0, byteArrayList.elements(), 0, byteArrayList.size());
        return byteArrayList;
    }

    @Override
    public DataResult<IntStream> getIntStream(Object input) {
        return input instanceof IntList intList ? DataResult.success(intList.intStream()) : DataResult.error(() -> "Not an int list: " + input);
    }

    @Override
    public Object createIntList(IntStream value) {
        return IntArrayList.toList(value);
    }

    @Override
    public DataResult<LongStream> getLongStream(Object input) {
        return input instanceof LongList longList ? DataResult.success(longList.longStream()) : DataResult.error(() -> "Not a long list: " + input);
    }

    @Override
    public Object createLongList(LongStream value) {
        return LongArrayList.toList(value);
    }

    @Override
    public Object remove(Object input, String key) {
        if (input instanceof Map<?, ?> map) {
            Map<Object, Object> map2 = new LinkedHashMap<>((Map<? extends Object, ? extends Object>)map);
            map2.remove(key);
            return DataResult.success(Map.copyOf(map2));
        } else {
            return DataResult.error(() -> "Not a map: " + input);
        }
    }

    @Override
    public RecordBuilder<Object> mapBuilder() {
        return new JavaOps.FixedMapBuilder<>(this);
    }

    @Override
    public String toString() {
        return "Java";
    }

    static final class FixedMapBuilder<T> extends AbstractUniversalBuilder<T, Builder<T, T>> {
        public FixedMapBuilder(DynamicOps<T> ops) {
            super(ops);
        }

        protected Builder<T, T> initBuilder() {
            return ImmutableMap.builder();
        }

        protected Builder<T, T> append(T key, T value, Builder<T, T> builder) {
            return builder.put(key, value);
        }

        protected DataResult<T> build(Builder<T, T> builder, T prefix) {
            ImmutableMap<T, T> immutableMap;
            try {
                immutableMap = builder.buildOrThrow();
            } catch (IllegalArgumentException illegalArgumentException) {
                return DataResult.error(() -> "Can't build map: " + illegalArgumentException.getMessage());
            }

            return this.ops().mergeToMap(prefix, immutableMap);
        }
    }
}


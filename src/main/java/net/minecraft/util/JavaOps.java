package net.minecraft.util;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.MapLike;
import com.mojang.serialization.RecordBuilder;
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
import java.util.Objects;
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

    public Object empty() {
        return null;
    }

    public Object emptyMap() {
        return Map.of();
    }

    public Object emptyList() {
        return List.of();
    }

    public <U> U convertTo(DynamicOps<U> dynamicOps, Object object) {
        if (object == null) {
            return dynamicOps.empty();
        } else if (object instanceof Map) {
            return this.convertMap(dynamicOps, object);
        } else if (object instanceof ByteList) {
            ByteList byteList = (ByteList)object;
            return dynamicOps.createByteList(ByteBuffer.wrap(byteList.toByteArray()));
        } else if (object instanceof IntList) {
            IntList intList = (IntList)object;
            return dynamicOps.createIntList(intList.intStream());
        } else if (object instanceof LongList) {
            LongList longList = (LongList)object;
            return dynamicOps.createLongList(longList.longStream());
        } else if (object instanceof List) {
            return this.convertList(dynamicOps, object);
        } else if (object instanceof String) {
            String string = (String)object;
            return dynamicOps.createString(string);
        } else if (object instanceof Boolean) {
            Boolean boolean_ = (Boolean)object;
            return dynamicOps.createBoolean(boolean_);
        } else if (object instanceof Byte) {
            Byte byte_ = (Byte)object;
            return dynamicOps.createByte(byte_);
        } else if (object instanceof Short) {
            Short short_ = (Short)object;
            return dynamicOps.createShort(short_);
        } else if (object instanceof Integer) {
            Integer integer = (Integer)object;
            return dynamicOps.createInt(integer);
        } else if (object instanceof Long) {
            Long long_ = (Long)object;
            return dynamicOps.createLong(long_);
        } else if (object instanceof Float) {
            Float float_ = (Float)object;
            return dynamicOps.createFloat(float_);
        } else if (object instanceof Double) {
            Double double_ = (Double)object;
            return dynamicOps.createDouble(double_);
        } else if (object instanceof Number) {
            Number number = (Number)object;
            return dynamicOps.createNumeric(number);
        } else {
            throw new IllegalStateException("Don't know how to convert " + object);
        }
    }

    public DataResult<Number> getNumberValue(Object object) {
        if (object instanceof Number number) {
            return DataResult.success(number);
        } else {
            return DataResult.error(() -> {
                return "Not a number: " + object;
            });
        }
    }

    public Object createNumeric(Number number) {
        return number;
    }

    public Object createByte(byte b) {
        return b;
    }

    public Object createShort(short s) {
        return s;
    }

    public Object createInt(int i) {
        return i;
    }

    public Object createLong(long l) {
        return l;
    }

    public Object createFloat(float f) {
        return f;
    }

    public Object createDouble(double d) {
        return d;
    }

    public DataResult<Boolean> getBooleanValue(Object object) {
        if (object instanceof Boolean boolean_) {
            return DataResult.success(boolean_);
        } else {
            return DataResult.error(() -> {
                return "Not a boolean: " + object;
            });
        }
    }

    public Object createBoolean(boolean bl) {
        return bl;
    }

    public DataResult<String> getStringValue(Object object) {
        if (object instanceof String string) {
            return DataResult.success(string);
        } else {
            return DataResult.error(() -> {
                return "Not a string: " + object;
            });
        }
    }

    public Object createString(String string) {
        return string;
    }

    public DataResult<Object> mergeToList(Object object, Object object2) {
        if (object == this.empty()) {
            return DataResult.success(List.of(object2));
        } else if (object instanceof List) {
            List<?> list = (List)object;
            return list.isEmpty() ? DataResult.success(List.of(object2)) : DataResult.success(ImmutableList.builder().addAll((Iterable)list).add(object2).build());
        } else {
            return DataResult.error(() -> {
                return "Not a list: " + object;
            });
        }
    }

    public DataResult<Object> mergeToList(Object object, List<Object> list) {
        if (object == this.empty()) {
            return DataResult.success(list);
        } else if (object instanceof List) {
            List<?> list2 = (List)object;
            return list2.isEmpty() ? DataResult.success(list) : DataResult.success(ImmutableList.builder().addAll((Iterable)list2).addAll((Iterable)list).build());
        } else {
            return DataResult.error(() -> {
                return "Not a list: " + object;
            });
        }
    }

    public DataResult<Object> mergeToMap(Object object, Object object2, Object object3) {
        if (object == this.empty()) {
            return DataResult.success(Map.of(object2, object3));
        } else if (object instanceof Map) {
            Map<?, ?> map = (Map)object;
            if (map.isEmpty()) {
                return DataResult.success(Map.of(object2, object3));
            } else {
                ImmutableMap.Builder<Object, Object> builder = ImmutableMap.builderWithExpectedSize(map.size() + 1);
                builder.putAll(map);
                builder.put(object2, object3);
                return DataResult.success(builder.buildKeepingLast());
            }
        } else {
            return DataResult.error(() -> {
                return "Not a map: " + object;
            });
        }
    }

    public DataResult<Object> mergeToMap(Object object, Map<Object, Object> map) {
        if (object == this.empty()) {
            return DataResult.success(map);
        } else if (object instanceof Map) {
            Map<?, ?> map2 = (Map)object;
            if (map2.isEmpty()) {
                return DataResult.success(map);
            } else {
                ImmutableMap.Builder<Object, Object> builder = ImmutableMap.builderWithExpectedSize(map2.size() + map.size());
                builder.putAll(map2);
                builder.putAll(map);
                return DataResult.success(builder.buildKeepingLast());
            }
        } else {
            return DataResult.error(() -> {
                return "Not a map: " + object;
            });
        }
    }

    private static Map<Object, Object> mapLikeToMap(MapLike<Object> mapLike) {
        return (Map)mapLike.entries().collect(ImmutableMap.toImmutableMap(Pair::getFirst, Pair::getSecond));
    }

    public DataResult<Object> mergeToMap(Object object, MapLike<Object> mapLike) {
        if (object == this.empty()) {
            return DataResult.success(mapLikeToMap(mapLike));
        } else if (object instanceof Map) {
            Map<?, ?> map = (Map)object;
            if (map.isEmpty()) {
                return DataResult.success(mapLikeToMap(mapLike));
            } else {
                ImmutableMap.Builder<Object, Object> builder = ImmutableMap.builderWithExpectedSize(map.size());
                builder.putAll(map);
                mapLike.entries().forEach((pair) -> {
                    builder.put(pair.getFirst(), pair.getSecond());
                });
                return DataResult.success(builder.buildKeepingLast());
            }
        } else {
            return DataResult.error(() -> {
                return "Not a map: " + object;
            });
        }
    }

    static Stream<Pair<Object, Object>> getMapEntries(Map<?, ?> map) {
        return map.entrySet().stream().map((entry) -> {
            return Pair.of(entry.getKey(), entry.getValue());
        });
    }

    public DataResult<Stream<Pair<Object, Object>>> getMapValues(Object object) {
        if (object instanceof Map<?, ?> map) {
            return DataResult.success(getMapEntries(map));
        } else {
            return DataResult.error(() -> {
                return "Not a map: " + object;
            });
        }
    }

    public DataResult<Consumer<BiConsumer<Object, Object>>> getMapEntries(Object object) {
        if (object instanceof Map<?, ?> map) {
            Objects.requireNonNull(map);
            return DataResult.success(map::forEach);
        } else {
            return DataResult.error(() -> {
                return "Not a map: " + object;
            });
        }
    }

    public Object createMap(Stream<Pair<Object, Object>> stream) {
        return stream.collect(ImmutableMap.toImmutableMap(Pair::getFirst, Pair::getSecond));
    }

    public DataResult<MapLike<Object>> getMap(Object object) {
        if (object instanceof final Map<?, ?> map) {
            return DataResult.success(new MapLike<Object>() {
                @Nullable
                public Object get(Object object) {
                    return map.get(object);
                }

                @Nullable
                public Object get(String string) {
                    return map.get(string);
                }

                public Stream<Pair<Object, Object>> entries() {
                    return JavaOps.getMapEntries(map);
                }

                public String toString() {
                    return "MapLike[" + map + "]";
                }
            });
        } else {
            return DataResult.error(() -> {
                return "Not a map: " + object;
            });
        }
    }

    public Object createMap(Map<Object, Object> map) {
        return map;
    }

    public DataResult<Stream<Object>> getStream(Object object) {
        if (object instanceof List<?> list) {
            return DataResult.success(list.stream().map((objectx) -> {
                return objectx;
            }));
        } else {
            return DataResult.error(() -> {
                return "Not an list: " + object;
            });
        }
    }

    public DataResult<Consumer<Consumer<Object>>> getList(Object object) {
        if (object instanceof List<?> list) {
            Objects.requireNonNull(list);
            return DataResult.success(list::forEach);
        } else {
            return DataResult.error(() -> {
                return "Not an list: " + object;
            });
        }
    }

    public Object createList(Stream<Object> stream) {
        return stream.toList();
    }

    public DataResult<ByteBuffer> getByteBuffer(Object object) {
        if (object instanceof ByteList byteList) {
            return DataResult.success(ByteBuffer.wrap(byteList.toByteArray()));
        } else {
            return DataResult.error(() -> {
                return "Not a byte list: " + object;
            });
        }
    }

    public Object createByteList(ByteBuffer byteBuffer) {
        ByteBuffer byteBuffer2 = byteBuffer.duplicate().clear();
        ByteArrayList byteArrayList = new ByteArrayList();
        byteArrayList.size(byteBuffer2.capacity());
        byteBuffer2.get(0, byteArrayList.elements(), 0, byteArrayList.size());
        return byteArrayList;
    }

    public DataResult<IntStream> getIntStream(Object object) {
        if (object instanceof IntList intList) {
            return DataResult.success(intList.intStream());
        } else {
            return DataResult.error(() -> {
                return "Not an int list: " + object;
            });
        }
    }

    public Object createIntList(IntStream intStream) {
        return IntArrayList.toList(intStream);
    }

    public DataResult<LongStream> getLongStream(Object object) {
        if (object instanceof LongList longList) {
            return DataResult.success(longList.longStream());
        } else {
            return DataResult.error(() -> {
                return "Not a long list: " + object;
            });
        }
    }

    public Object createLongList(LongStream longStream) {
        return LongArrayList.toList(longStream);
    }

    public Object remove(Object object, String string) {
        if (object instanceof Map<?, ?> map) {
            Map<Object, Object> map2 = new LinkedHashMap(map);
            map2.remove(string);
            return DataResult.success(Map.copyOf(map2));
        } else {
            return DataResult.error(() -> {
                return "Not a map: " + object;
            });
        }
    }

    public RecordBuilder<Object> mapBuilder() {
        return new FixedMapBuilder(this);
    }

    public String toString() {
        return "Java";
    }

    private static final class FixedMapBuilder<T> extends RecordBuilder.AbstractUniversalBuilder<T, ImmutableMap.Builder<T, T>> {
        public FixedMapBuilder(DynamicOps<T> dynamicOps) {
            super(dynamicOps);
        }

        protected ImmutableMap.Builder<T, T> initBuilder() {
            return ImmutableMap.builder();
        }

        protected ImmutableMap.Builder<T, T> append(T object, T object2, ImmutableMap.Builder<T, T> builder) {
            return builder.put(object, object2);
        }

        protected DataResult<T> build(ImmutableMap.Builder<T, T> builder, T object) {
            ImmutableMap immutableMap2;
            try {
                immutableMap2 = builder.buildOrThrow();
            } catch (IllegalArgumentException var5) {
                return DataResult.error(() -> {
                    return "Can't build map: " + var5.getMessage();
                });
            }

            return this.ops().mergeToMap(object, (Map)immutableMap2);
        }
    }
}


package net.minecraft;

import com.google.common.hash.HashCode;
import com.google.common.hash.HashFunction;
import com.google.common.hash.Hasher;
import com.google.common.hash.Hashing;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.ListBuilder;
import com.mojang.serialization.MapLike;
import com.mojang.serialization.RecordBuilder;
import com.mojang.serialization.RecordBuilder.AbstractUniversalBuilder;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.stream.IntStream;
import java.util.stream.LongStream;
import java.util.stream.Stream;

public class class_10923 implements DynamicOps<HashCode> {
    private static final byte field_58094 = 1;
    private static final byte field_58095 = 2;
    private static final byte field_58096 = 3;
    private static final byte field_58097 = 4;
    private static final byte field_58098 = 5;
    private static final byte field_58099 = 6;
    private static final byte field_58100 = 7;
    private static final byte field_58101 = 8;
    private static final byte field_58102 = 9;
    private static final byte field_58103 = 10;
    private static final byte field_58104 = 11;
    private static final byte field_58105 = 12;
    private static final byte field_58106 = 13;
    private static final byte field_58107 = 14;
    private static final byte field_58108 = 15;
    private static final byte field_58109 = 16;
    private static final byte field_58110 = 17;
    private static final byte field_58111 = 18;
    private static final byte field_58112 = 19;
    private static final byte[] field_58113 = new byte[]{1};
    private static final byte[] field_58114 = new byte[]{13, 0};
    private static final byte[] field_58115 = new byte[]{13, 1};
    public static final byte[] field_58091 = new byte[]{2, 3};
    public static final byte[] field_58092 = new byte[]{4, 5};
    private static final DataResult<Object> field_58116 = DataResult.error(() -> "Unsupported operation");
    private static final Comparator<HashCode> field_58082 = Comparator.comparingLong(HashCode::padToLong);
    private static final Comparator<Entry<HashCode, HashCode>> field_58083 = Entry.<HashCode, HashCode>comparingByKey(field_58082)
        .thenComparing(Entry.comparingByValue(field_58082));
    private static final Comparator<Pair<HashCode, HashCode>> field_58084 = Comparator.comparing(Pair::getFirst, field_58082)
        .thenComparing(Pair::getSecond, field_58082);
    public static final class_10923 field_58093 = new class_10923(Hashing.crc32c());
    final HashFunction field_58085;
    final HashCode field_58086;
    private final HashCode field_58087;
    private final HashCode field_58088;
    private final HashCode field_58089;
    private final HashCode field_58090;

    public class_10923(HashFunction hashFunction) {
        this.field_58085 = hashFunction;
        this.field_58086 = hashFunction.hashBytes(field_58113);
        this.field_58087 = hashFunction.hashBytes(field_58091);
        this.field_58088 = hashFunction.hashBytes(field_58092);
        this.field_58090 = hashFunction.hashBytes(field_58114);
        this.field_58089 = hashFunction.hashBytes(field_58115);
    }

    public HashCode empty() {
        return this.field_58086;
    }

    public HashCode emptyMap() {
        return this.field_58087;
    }

    public HashCode emptyList() {
        return this.field_58088;
    }

    public HashCode createNumeric(Number number) {
        return switch (number) {
            case Byte byte_ -> this.createByte(byte_);
            case Short short_ -> this.createShort(short_);
            case Integer integer -> this.createInt(integer);
            case Long long_ -> this.createLong(long_);
            case Double double_ -> this.createDouble(double_);
            case Float float_ -> this.createFloat(float_);
            default -> this.createDouble(number.doubleValue());
        };
    }

    public HashCode createByte(byte b) {
        return this.field_58085.newHasher(2).putByte((byte)6).putByte(b).hash();
    }

    public HashCode createShort(short s) {
        return this.field_58085.newHasher(3).putByte((byte)7).putShort(s).hash();
    }

    public HashCode createInt(int i) {
        return this.field_58085.newHasher(5).putByte((byte)8).putInt(i).hash();
    }

    public HashCode createLong(long l) {
        return this.field_58085.newHasher(9).putByte((byte)9).putLong(l).hash();
    }

    public HashCode createFloat(float f) {
        return this.field_58085.newHasher(5).putByte((byte)10).putFloat(f).hash();
    }

    public HashCode createDouble(double d) {
        return this.field_58085.newHasher(9).putByte((byte)11).putDouble(d).hash();
    }

    public HashCode createString(String string) {
        return this.field_58085.newHasher().putByte((byte)12).putInt(string.length()).putUnencodedChars(string).hash();
    }

    public HashCode createBoolean(boolean bl) {
        return bl ? this.field_58089 : this.field_58090;
    }

    private static Hasher method_68766(Hasher hasher, Map<HashCode, HashCode> map) {
        hasher.putByte((byte)2);
        map.entrySet().stream().sorted(field_58083).forEach(entry -> hasher.putBytes(entry.getKey().asBytes()).putBytes(entry.getValue().asBytes()));
        hasher.putByte((byte)3);
        return hasher;
    }

    static Hasher method_68767(Hasher hasher, Stream<Pair<HashCode, HashCode>> stream) {
        hasher.putByte((byte)2);
        stream.sorted(field_58084).forEach(pair -> hasher.putBytes(pair.getFirst().asBytes()).putBytes(pair.getSecond().asBytes()));
        hasher.putByte((byte)3);
        return hasher;
    }

    public HashCode createMap(Stream<Pair<HashCode, HashCode>> stream) {
        return method_68767(this.field_58085.newHasher(), stream).hash();
    }

    public HashCode createMap(Map<HashCode, HashCode> map) {
        return method_68766(this.field_58085.newHasher(), map).hash();
    }

    public HashCode createList(Stream<HashCode> stream) {
        Hasher hasher = this.field_58085.newHasher();
        hasher.putByte((byte)4);
        stream.forEach(hashCode -> hasher.putBytes(hashCode.asBytes()));
        hasher.putByte((byte)5);
        return hasher.hash();
    }

    public HashCode createByteList(ByteBuffer byteBuffer) {
        Hasher hasher = this.field_58085.newHasher();
        hasher.putByte((byte)14);
        hasher.putBytes(byteBuffer);
        hasher.putByte((byte)15);
        return hasher.hash();
    }

    public HashCode createIntList(IntStream intStream) {
        Hasher hasher = this.field_58085.newHasher();
        hasher.putByte((byte)16);
        intStream.forEach(hasher::putInt);
        hasher.putByte((byte)17);
        return hasher.hash();
    }

    public HashCode createLongList(LongStream longStream) {
        Hasher hasher = this.field_58085.newHasher();
        hasher.putByte((byte)18);
        longStream.forEach(hasher::putLong);
        hasher.putByte((byte)19);
        return hasher.hash();
    }

    public HashCode remove(HashCode hashCode, String string) {
        return hashCode;
    }

    @Override
    public RecordBuilder<HashCode> mapBuilder() {
        return new class_10923.class_10925();
    }

    @Override
    public ListBuilder<HashCode> listBuilder() {
        return new class_10923.class_10924();
    }

    @Override
    public String toString() {
        return "Hash " + this.field_58085;
    }

    public <U> U convertTo(DynamicOps<U> dynamicOps, HashCode hashCode) {
        throw new UnsupportedOperationException("Can't convert from this type");
    }

    public Number getNumberValue(HashCode hashCode, Number number) {
        return number;
    }

    public HashCode set(HashCode hashCode, String string, HashCode hashCode2) {
        return hashCode;
    }

    public HashCode update(HashCode hashCode, String string, Function<HashCode, HashCode> function) {
        return hashCode;
    }

    public HashCode updateGeneric(HashCode hashCode, HashCode hashCode2, Function<HashCode, HashCode> function) {
        return hashCode;
    }

    private static <T> DataResult<T> method_68785() {
        return (DataResult<T>)field_58116;
    }

    public DataResult<HashCode> get(HashCode hashCode, String string) {
        return method_68785();
    }

    public DataResult<HashCode> getGeneric(HashCode hashCode, HashCode hashCode2) {
        return method_68785();
    }

    public DataResult<Number> getNumberValue(HashCode hashCode) {
        return method_68785();
    }

    public DataResult<Boolean> getBooleanValue(HashCode hashCode) {
        return method_68785();
    }

    public DataResult<String> getStringValue(HashCode hashCode) {
        return method_68785();
    }

    public DataResult<HashCode> mergeToList(HashCode hashCode, HashCode hashCode2) {
        return method_68785();
    }

    public DataResult<HashCode> mergeToList(HashCode hashCode, List<HashCode> list) {
        return method_68785();
    }

    public DataResult<HashCode> mergeToMap(HashCode hashCode, HashCode hashCode2, HashCode hashCode3) {
        return method_68785();
    }

    public DataResult<HashCode> mergeToMap(HashCode hashCode, Map<HashCode, HashCode> map) {
        return method_68785();
    }

    public DataResult<HashCode> mergeToMap(HashCode hashCode, MapLike<HashCode> mapLike) {
        return method_68785();
    }

    public DataResult<Stream<Pair<HashCode, HashCode>>> getMapValues(HashCode hashCode) {
        return method_68785();
    }

    public DataResult<Consumer<BiConsumer<HashCode, HashCode>>> getMapEntries(HashCode hashCode) {
        return method_68785();
    }

    public DataResult<Stream<HashCode>> getStream(HashCode hashCode) {
        return method_68785();
    }

    public DataResult<Consumer<Consumer<HashCode>>> getList(HashCode hashCode) {
        return method_68785();
    }

    public DataResult<MapLike<HashCode>> getMap(HashCode hashCode) {
        return method_68785();
    }

    public DataResult<ByteBuffer> getByteBuffer(HashCode hashCode) {
        return method_68785();
    }

    public DataResult<IntStream> getIntStream(HashCode hashCode) {
        return method_68785();
    }

    public DataResult<LongStream> getLongStream(HashCode hashCode) {
        return method_68785();
    }

    class class_10924 extends class_10922<HashCode, Hasher> {
        public class_10924() {
            super(class_10923.this);
        }

        protected Hasher method_68739() {
            return class_10923.this.field_58085.newHasher().putByte((byte)4);
        }

        protected Hasher method_68741(Hasher hasher, HashCode hashCode) {
            return hasher.putBytes(hashCode.asBytes());
        }

        protected DataResult<HashCode> method_68742(Hasher hasher, HashCode hashCode) {
            assert hashCode.equals(class_10923.this.field_58086);
            hasher.putByte((byte)5);
            return DataResult.success(hasher.hash());
        }
    }

    final class class_10925 extends AbstractUniversalBuilder<HashCode, List<Pair<HashCode, HashCode>>> {
        public class_10925() {
            super(class_10923.this);
        }

        protected List<Pair<HashCode, HashCode>> initBuilder() {
            return new ArrayList<>();
        }

        protected List<Pair<HashCode, HashCode>> append(HashCode hashCode, HashCode hashCode2, List<Pair<HashCode, HashCode>> list) {
            list.add(Pair.of(hashCode, hashCode2));
            return list;
        }

        protected DataResult<HashCode> build(List<Pair<HashCode, HashCode>> list, HashCode hashCode) {
            assert hashCode.equals(class_10923.this.empty());
            return DataResult.success(class_10923.method_68767(class_10923.this.field_58085.newHasher(), list.stream()).hash());
        }
    }
}


package net.minecraft.nbt;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.MapLike;
import com.mojang.serialization.RecordBuilder;
import it.unimi.dsi.fastutil.bytes.ByteArrayList;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import java.nio.ByteBuffer;
import java.util.Arrays;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.stream.IntStream;
import java.util.stream.LongStream;
import java.util.stream.Stream;
import javax.annotation.Nullable;

public class NbtOps implements DynamicOps<Tag> {
    public static final NbtOps INSTANCE = new NbtOps();
    private static final String WRAPPER_MARKER = "";

    protected NbtOps() {
    }

    public Tag empty() {
        return EndTag.INSTANCE;
    }

    public <U> U convertTo(DynamicOps<U> dynamicOps, Tag tag) {
        switch (tag.getId()) {
            case 0:
                return dynamicOps.empty();
            case 1:
                return dynamicOps.createByte(((NumericTag)tag).getAsByte());
            case 2:
                return dynamicOps.createShort(((NumericTag)tag).getAsShort());
            case 3:
                return dynamicOps.createInt(((NumericTag)tag).getAsInt());
            case 4:
                return dynamicOps.createLong(((NumericTag)tag).getAsLong());
            case 5:
                return dynamicOps.createFloat(((NumericTag)tag).getAsFloat());
            case 6:
                return dynamicOps.createDouble(((NumericTag)tag).getAsDouble());
            case 7:
                return dynamicOps.createByteList(ByteBuffer.wrap(((ByteArrayTag)tag).getAsByteArray()));
            case 8:
                return dynamicOps.createString(tag.getAsString());
            case 9:
                return this.convertList(dynamicOps, tag);
            case 10:
                return this.convertMap(dynamicOps, tag);
            case 11:
                return dynamicOps.createIntList(Arrays.stream(((IntArrayTag)tag).getAsIntArray()));
            case 12:
                return dynamicOps.createLongList(Arrays.stream(((LongArrayTag)tag).getAsLongArray()));
            default:
                throw new IllegalStateException("Unknown tag type: " + tag);
        }
    }

    public DataResult<Number> getNumberValue(Tag tag) {
        if (tag instanceof NumericTag numericTag) {
            return DataResult.success(numericTag.getAsNumber());
        } else {
            return DataResult.error(() -> {
                return "Not a number";
            });
        }
    }

    public Tag createNumeric(Number number) {
        return DoubleTag.valueOf(number.doubleValue());
    }

    public Tag createByte(byte b) {
        return ByteTag.valueOf(b);
    }

    public Tag createShort(short s) {
        return ShortTag.valueOf(s);
    }

    public Tag createInt(int i) {
        return IntTag.valueOf(i);
    }

    public Tag createLong(long l) {
        return LongTag.valueOf(l);
    }

    public Tag createFloat(float f) {
        return FloatTag.valueOf(f);
    }

    public Tag createDouble(double d) {
        return DoubleTag.valueOf(d);
    }

    public Tag createBoolean(boolean bl) {
        return ByteTag.valueOf(bl);
    }

    public DataResult<String> getStringValue(Tag tag) {
        if (tag instanceof StringTag stringTag) {
            return DataResult.success(stringTag.getAsString());
        } else {
            return DataResult.error(() -> {
                return "Not a string";
            });
        }
    }

    public Tag createString(String string) {
        return StringTag.valueOf(string);
    }

    public DataResult<Tag> mergeToList(Tag tag, Tag tag2) {
        return (DataResult)createCollector(tag).map((listCollector) -> {
            return DataResult.success(listCollector.accept(tag2).result());
        }).orElseGet(() -> {
            return DataResult.error(() -> {
                return "mergeToList called with not a list: " + tag;
            }, (Object)tag);
        });
    }

    public DataResult<Tag> mergeToList(Tag tag, List<Tag> list) {
        return (DataResult)createCollector(tag).map((listCollector) -> {
            return DataResult.success(listCollector.acceptAll((Iterable)list).result());
        }).orElseGet(() -> {
            return DataResult.error(() -> {
                return "mergeToList called with not a list: " + tag;
            }, (Object)tag);
        });
    }

    public DataResult<Tag> mergeToMap(Tag tag, Tag tag2, Tag tag3) {
        if (!(tag instanceof CompoundTag) && !(tag instanceof EndTag)) {
            return DataResult.error(() -> {
                return "mergeToMap called with not a map: " + tag;
            }, (Object)tag);
        } else if (!(tag2 instanceof StringTag)) {
            return DataResult.error(() -> {
                return "key is not a string: " + tag2;
            }, (Object)tag);
        } else {
            CompoundTag compoundTag = new CompoundTag();
            if (tag instanceof CompoundTag) {
                CompoundTag compoundTag2 = (CompoundTag)tag;
                compoundTag2.getAllKeys().forEach((string) -> {
                    compoundTag.put(string, compoundTag2.get(string));
                });
            }

            compoundTag.put(tag2.getAsString(), tag3);
            return DataResult.success(compoundTag);
        }
    }

    public DataResult<Tag> mergeToMap(Tag tag, MapLike<Tag> mapLike) {
        if (!(tag instanceof CompoundTag) && !(tag instanceof EndTag)) {
            return DataResult.error(() -> {
                return "mergeToMap called with not a map: " + tag;
            }, (Object)tag);
        } else {
            CompoundTag compoundTag = new CompoundTag();
            if (tag instanceof CompoundTag) {
                CompoundTag compoundTag2 = (CompoundTag)tag;
                compoundTag2.getAllKeys().forEach((string) -> {
                    compoundTag.put(string, compoundTag2.get(string));
                });
            }

            List<Tag> list = Lists.newArrayList();
            mapLike.entries().forEach((pair) -> {
                Tag tag = (Tag)pair.getFirst();
                if (!(tag instanceof StringTag)) {
                    list.add(tag);
                } else {
                    compoundTag.put(tag.getAsString(), (Tag)pair.getSecond());
                }
            });
            return !list.isEmpty() ? DataResult.error(() -> {
                return "some keys are not strings: " + list;
            }, (Object)compoundTag) : DataResult.success(compoundTag);
        }
    }

    public DataResult<Stream<Pair<Tag, Tag>>> getMapValues(Tag tag) {
        if (tag instanceof CompoundTag compoundTag) {
            return DataResult.success(compoundTag.getAllKeys().stream().map((string) -> {
                return Pair.of(this.createString(string), compoundTag.get(string));
            }));
        } else {
            return DataResult.error(() -> {
                return "Not a map: " + tag;
            });
        }
    }

    public DataResult<Consumer<BiConsumer<Tag, Tag>>> getMapEntries(Tag tag) {
        if (tag instanceof CompoundTag compoundTag) {
            return DataResult.success((biConsumer) -> {
                compoundTag.getAllKeys().forEach((string) -> {
                    biConsumer.accept(this.createString(string), compoundTag.get(string));
                });
            });
        } else {
            return DataResult.error(() -> {
                return "Not a map: " + tag;
            });
        }
    }

    public DataResult<MapLike<Tag>> getMap(Tag tag) {
        if (tag instanceof final CompoundTag compoundTag) {
            return DataResult.success(new MapLike<Tag>() {
                @Nullable
                public Tag get(Tag tag) {
                    return compoundTag.get(tag.getAsString());
                }

                @Nullable
                public Tag get(String string) {
                    return compoundTag.get(string);
                }

                public Stream<Pair<Tag, Tag>> entries() {
                    return compoundTag.getAllKeys().stream().map((string) -> {
                        return Pair.of(NbtOps.this.createString(string), compoundTag.get(string));
                    });
                }

                public String toString() {
                    return "MapLike[" + compoundTag + "]";
                }
            });
        } else {
            return DataResult.error(() -> {
                return "Not a map: " + tag;
            });
        }
    }

    public Tag createMap(Stream<Pair<Tag, Tag>> stream) {
        CompoundTag compoundTag = new CompoundTag();
        stream.forEach((pair) -> {
            compoundTag.put(((Tag)pair.getFirst()).getAsString(), (Tag)pair.getSecond());
        });
        return compoundTag;
    }

    private static Tag tryUnwrap(CompoundTag compoundTag) {
        if (compoundTag.size() == 1) {
            Tag tag = compoundTag.get("");
            if (tag != null) {
                return tag;
            }
        }

        return compoundTag;
    }

    public DataResult<Stream<Tag>> getStream(Tag tag) {
        if (tag instanceof ListTag listTag) {
            return listTag.getElementType() == 10 ? DataResult.success(listTag.stream().map((tagx) -> {
                return tryUnwrap((CompoundTag)tagx);
            })) : DataResult.success(listTag.stream());
        } else if (tag instanceof CollectionTag<?> collectionTag) {
            return DataResult.success(collectionTag.stream().map((tagx) -> {
                return tagx;
            }));
        } else {
            return DataResult.error(() -> {
                return "Not a list";
            });
        }
    }

    public DataResult<Consumer<Consumer<Tag>>> getList(Tag tag) {
        if (tag instanceof ListTag listTag) {
            if (listTag.getElementType() == 10) {
                return DataResult.success((consumer) -> {
                    listTag.forEach((tag) -> {
                        consumer.accept(tryUnwrap((CompoundTag)tag));
                    });
                });
            } else {
                Objects.requireNonNull(listTag);
                return DataResult.success(listTag::forEach);
            }
        } else if (tag instanceof CollectionTag<?> collectionTag) {
            Objects.requireNonNull(collectionTag);
            return DataResult.success(collectionTag::forEach);
        } else {
            return DataResult.error(() -> {
                return "Not a list: " + tag;
            });
        }
    }

    public DataResult<ByteBuffer> getByteBuffer(Tag tag) {
        if (tag instanceof ByteArrayTag byteArrayTag) {
            return DataResult.success(ByteBuffer.wrap(byteArrayTag.getAsByteArray()));
        } else {
            return DynamicOps.super.getByteBuffer(tag);
        }
    }

    public Tag createByteList(ByteBuffer byteBuffer) {
        ByteBuffer byteBuffer2 = byteBuffer.duplicate().clear();
        byte[] bs = new byte[byteBuffer.capacity()];
        byteBuffer2.get(0, bs, 0, bs.length);
        return new ByteArrayTag(bs);
    }

    public DataResult<IntStream> getIntStream(Tag tag) {
        if (tag instanceof IntArrayTag intArrayTag) {
            return DataResult.success(Arrays.stream(intArrayTag.getAsIntArray()));
        } else {
            return DynamicOps.super.getIntStream(tag);
        }
    }

    public Tag createIntList(IntStream intStream) {
        return new IntArrayTag(intStream.toArray());
    }

    public DataResult<LongStream> getLongStream(Tag tag) {
        if (tag instanceof LongArrayTag longArrayTag) {
            return DataResult.success(Arrays.stream(longArrayTag.getAsLongArray()));
        } else {
            return DynamicOps.super.getLongStream(tag);
        }
    }

    public Tag createLongList(LongStream longStream) {
        return new LongArrayTag(longStream.toArray());
    }

    public Tag createList(Stream<Tag> stream) {
        return NbtOps.InitialListCollector.INSTANCE.acceptAll(stream).result();
    }

    public Tag remove(Tag tag, String string) {
        if (tag instanceof CompoundTag compoundTag) {
            CompoundTag compoundTag2 = new CompoundTag();
            compoundTag.getAllKeys().stream().filter((string2) -> {
                return !Objects.equals(string2, string);
            }).forEach((stringx) -> {
                compoundTag2.put(stringx, compoundTag.get(stringx));
            });
            return compoundTag2;
        } else {
            return tag;
        }
    }

    public String toString() {
        return "NBT";
    }

    public RecordBuilder<Tag> mapBuilder() {
        return new NbtRecordBuilder();
    }

    private static Optional<ListCollector> createCollector(Tag tag) {
        if (tag instanceof EndTag) {
            return Optional.of(NbtOps.InitialListCollector.INSTANCE);
        } else {
            if (tag instanceof CollectionTag) {
                CollectionTag<?> collectionTag = (CollectionTag)tag;
                if (collectionTag.isEmpty()) {
                    return Optional.of(NbtOps.InitialListCollector.INSTANCE);
                }

                if (collectionTag instanceof ListTag) {
                    ListTag listTag = (ListTag)collectionTag;
                    Optional var10000;
                    switch (listTag.getElementType()) {
                        case 0:
                            var10000 = Optional.of(NbtOps.InitialListCollector.INSTANCE);
                            break;
                        case 10:
                            var10000 = Optional.of(new HeterogenousListCollector(listTag));
                            break;
                        default:
                            var10000 = Optional.of(new HomogenousListCollector(listTag));
                    }

                    return var10000;
                }

                if (collectionTag instanceof ByteArrayTag) {
                    ByteArrayTag byteArrayTag = (ByteArrayTag)collectionTag;
                    return Optional.of(new ByteListCollector(byteArrayTag.getAsByteArray()));
                }

                if (collectionTag instanceof IntArrayTag) {
                    IntArrayTag intArrayTag = (IntArrayTag)collectionTag;
                    return Optional.of(new IntListCollector(intArrayTag.getAsIntArray()));
                }

                if (collectionTag instanceof LongArrayTag) {
                    LongArrayTag longArrayTag = (LongArrayTag)collectionTag;
                    return Optional.of(new LongListCollector(longArrayTag.getAsLongArray()));
                }
            }

            return Optional.empty();
        }
    }

    private static class InitialListCollector implements ListCollector {
        public static final InitialListCollector INSTANCE = new InitialListCollector();

        public ListCollector accept(Tag tag) {
            if (tag instanceof CompoundTag compoundTag) {
                return (new HeterogenousListCollector()).accept(compoundTag);
            } else if (tag instanceof ByteTag byteTag) {
                return new ByteListCollector(byteTag.getAsByte());
            } else if (tag instanceof IntTag intTag) {
                return new IntListCollector(intTag.getAsInt());
            } else if (tag instanceof LongTag longTag) {
                return new LongListCollector(longTag.getAsLong());
            } else {
                return new HomogenousListCollector(tag);
            }
        }

        public Tag result() {
            return new ListTag();
        }
    }

    private interface ListCollector {
        ListCollector accept(Tag var1);

        default ListCollector acceptAll(Iterable<Tag> iterable) {
            ListCollector listCollector = this;

            Tag tag;
            for(Iterator var3 = iterable.iterator(); var3.hasNext(); listCollector = listCollector.accept(tag)) {
                tag = (Tag)var3.next();
            }

            return listCollector;
        }

        default ListCollector acceptAll(Stream<Tag> stream) {
            Objects.requireNonNull(stream);
            return this.acceptAll(stream::iterator);
        }

        Tag result();
    }

    class NbtRecordBuilder extends RecordBuilder.AbstractStringBuilder<Tag, CompoundTag> {
        protected NbtRecordBuilder() {
            super(NbtOps.this);
        }

        protected CompoundTag initBuilder() {
            return new CompoundTag();
        }

        protected CompoundTag append(String string, Tag tag, CompoundTag compoundTag) {
            compoundTag.put(string, tag);
            return compoundTag;
        }

        protected DataResult<Tag> build(CompoundTag compoundTag, Tag tag) {
            if (tag != null && tag != EndTag.INSTANCE) {
                if (!(tag instanceof CompoundTag)) {
                    return DataResult.error(() -> {
                        return "mergeToMap called with not a map: " + tag;
                    }, (Object)tag);
                } else {
                    CompoundTag compoundTag2 = (CompoundTag)tag;
                    CompoundTag compoundTag3 = new CompoundTag(Maps.newHashMap(compoundTag2.entries()));
                    Iterator var5 = compoundTag.entries().entrySet().iterator();

                    while(var5.hasNext()) {
                        Map.Entry<String, Tag> entry = (Map.Entry)var5.next();
                        compoundTag3.put((String)entry.getKey(), (Tag)entry.getValue());
                    }

                    return DataResult.success(compoundTag3);
                }
            } else {
                return DataResult.success(compoundTag);
            }
        }
    }

    private static class HeterogenousListCollector implements ListCollector {
        private final ListTag result = new ListTag();

        public HeterogenousListCollector() {
        }

        public HeterogenousListCollector(Collection<Tag> collection) {
            this.result.addAll(collection);
        }

        public HeterogenousListCollector(IntArrayList intArrayList) {
            intArrayList.forEach((i) -> {
                this.result.add(wrapElement(IntTag.valueOf(i)));
            });
        }

        public HeterogenousListCollector(ByteArrayList byteArrayList) {
            byteArrayList.forEach((b) -> {
                this.result.add(wrapElement(ByteTag.valueOf(b)));
            });
        }

        public HeterogenousListCollector(LongArrayList longArrayList) {
            longArrayList.forEach((l) -> {
                this.result.add(wrapElement(LongTag.valueOf(l)));
            });
        }

        private static boolean isWrapper(CompoundTag compoundTag) {
            return compoundTag.size() == 1 && compoundTag.contains("");
        }

        private static Tag wrapIfNeeded(Tag tag) {
            if (tag instanceof CompoundTag compoundTag) {
                if (!isWrapper(compoundTag)) {
                    return compoundTag;
                }
            }

            return wrapElement(tag);
        }

        private static CompoundTag wrapElement(Tag tag) {
            CompoundTag compoundTag = new CompoundTag();
            compoundTag.put("", tag);
            return compoundTag;
        }

        public ListCollector accept(Tag tag) {
            this.result.add(wrapIfNeeded(tag));
            return this;
        }

        public Tag result() {
            return this.result;
        }
    }

    private static class HomogenousListCollector implements ListCollector {
        private final ListTag result = new ListTag();

        HomogenousListCollector(Tag tag) {
            this.result.add(tag);
        }

        HomogenousListCollector(ListTag listTag) {
            this.result.addAll(listTag);
        }

        public ListCollector accept(Tag tag) {
            if (tag.getId() != this.result.getElementType()) {
                return (new HeterogenousListCollector()).acceptAll(this.result).accept(tag);
            } else {
                this.result.add(tag);
                return this;
            }
        }

        public Tag result() {
            return this.result;
        }
    }

    private static class ByteListCollector implements ListCollector {
        private final ByteArrayList values = new ByteArrayList();

        public ByteListCollector(byte b) {
            this.values.add(b);
        }

        public ByteListCollector(byte[] bs) {
            this.values.addElements(0, bs);
        }

        public ListCollector accept(Tag tag) {
            if (tag instanceof ByteTag byteTag) {
                this.values.add(byteTag.getAsByte());
                return this;
            } else {
                return (new HeterogenousListCollector(this.values)).accept(tag);
            }
        }

        public Tag result() {
            return new ByteArrayTag(this.values.toByteArray());
        }
    }

    private static class IntListCollector implements ListCollector {
        private final IntArrayList values = new IntArrayList();

        public IntListCollector(int i) {
            this.values.add(i);
        }

        public IntListCollector(int[] is) {
            this.values.addElements(0, is);
        }

        public ListCollector accept(Tag tag) {
            if (tag instanceof IntTag intTag) {
                this.values.add(intTag.getAsInt());
                return this;
            } else {
                return (new HeterogenousListCollector(this.values)).accept(tag);
            }
        }

        public Tag result() {
            return new IntArrayTag(this.values.toIntArray());
        }
    }

    static class LongListCollector implements ListCollector {
        private final LongArrayList values = new LongArrayList();

        public LongListCollector(long l) {
            this.values.add(l);
        }

        public LongListCollector(long[] ls) {
            this.values.addElements(0, ls);
        }

        public ListCollector accept(Tag tag) {
            if (tag instanceof LongTag longTag) {
                this.values.add(longTag.getAsLong());
                return this;
            } else {
                return (new HeterogenousListCollector(this.values)).accept(tag);
            }
        }

        public Tag result() {
            return new LongArrayTag(this.values.toLongArray());
        }
    }
}


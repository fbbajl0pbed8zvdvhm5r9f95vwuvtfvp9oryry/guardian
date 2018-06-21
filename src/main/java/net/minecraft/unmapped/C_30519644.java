package net.minecraft.unmapped;

import com.google.common.collect.Iterators;
import com.google.common.collect.Lists;
import com.google.common.collect.PeekingIterator;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Map.Entry;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.LongStream;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;
import net.minecraft.nbt.NbtByte;
import net.minecraft.nbt.NbtByteArray;
import net.minecraft.nbt.NbtCollection;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtDouble;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtEnd;
import net.minecraft.nbt.NbtFloat;
import net.minecraft.nbt.NbtInt;
import net.minecraft.nbt.NbtIntArray;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtLong;
import net.minecraft.nbt.NbtLongArray;
import net.minecraft.nbt.NbtNumber;
import net.minecraft.nbt.NbtShort;
import net.minecraft.nbt.NbtString;

public interface C_30519644<T> {
    T m_91957396();

    Optional<Number> m_98194468(T object);

    T m_03587338(Number number);

    default T m_52134451(byte b) {
        return this.m_03587338(b);
    }

    default T m_55357514(short s) {
        return this.m_03587338(s);
    }

    default T m_38870953(int i) {
        return this.m_03587338(i);
    }

    default T m_60875119(long l) {
        return this.m_03587338(l);
    }

    default T m_05134359(float f) {
        return this.m_03587338(f);
    }

    default T m_31911824(double d) {
        return this.m_03587338(d);
    }

    default T m_36707132(boolean bl) {
        return this.m_52134451((byte)(bl ? 1 : 0));
    }

    Optional<String> m_61796767(T object);

    T m_67888972(String string);

    T m_34905734(T object, T object2);

    T m_17616074(T object, T object2, T object3);

    Optional<Map<T, T>> m_39398547(T object);

    T m_82865882(Map<T, T> map);

    Optional<Stream<T>> m_19236117(T object);

    T m_64706740(Stream<T> stream);

    default Optional<ByteBuffer> m_51825670(T object) {
        return this.m_19236117(object).flatMap(stream -> {
            List<T> list = stream.collect(Collectors.toList());
            if (!list.stream().allMatch(objectx -> this.m_98194468((T)objectx).isPresent())) {
                return Optional.empty();
            }

            ByteBuffer byteBuffer = ByteBuffer.wrap(new byte[list.size()]);

            for (int i = 0; i < list.size(); i++) {
                byteBuffer.put(i, this.m_98194468(list.get(i)).get().byteValue());
            }

            return Optional.of(byteBuffer);
        });
    }

    default T m_83785225(IntStream intStream) {
        return this.m_64706740(intStream.mapToObj(this::m_38870953));
    }

    default Optional<LongStream> m_89545485(T object) {
        return this.m_19236117(object)
            .flatMap(
                stream -> {
                    List<T> list = stream.collect(Collectors.toList());
                    return list.stream().allMatch(objectx -> this.m_98194468((T)objectx).isPresent())
                        ? Optional.of(list.stream().mapToLong(objectx -> this.m_98194468((T)objectx).get().longValue()))
                        : Optional.empty();
                }
            );
    }

    default T m_64227725(LongStream longStream) {
        return this.m_64706740(longStream.mapToObj(this::m_60875119));
    }

    T m_11623119(T object, String string);

    default Optional<T> m_23447957(T object, String string) {
        return this.m_90744003(object, this.m_67888972(string));
    }

    default Optional<T> m_90744003(T object, T object2) {
        return this.m_39398547(object).flatMap(map -> map.containsKey(object2) ? Optional.of(map.get(object2)) : Optional.empty());
    }

    default T m_25611443(T object, String string, T object2) {
        return this.m_17616074(object, this.m_67888972(string), object2);
    }

    default T m_72499880(T object, String string, Function<T, T> function) {
        return this.m_23447957(object, string).map(object2 -> this.m_25611443(object, string, function.apply((T)object2))).orElse(object);
    }

    enum C_65810824 implements C_30519644<NbtElement> {
        INSTANCE;

        public NbtElement m_55920751() {
            return new NbtEnd();
        }

        public Optional<Number> m_52852009(NbtElement nbtElement) {
            return nbtElement instanceof NbtNumber ? Optional.of(((NbtNumber)nbtElement).getNumber()) : Optional.empty();
        }

        public NbtElement m_85523110(Number number) {
            return new NbtDouble(number.doubleValue());
        }

        public NbtElement m_36079939(byte b) {
            return new NbtByte(b);
        }

        public NbtElement m_16069269(short s) {
            return new NbtShort(s);
        }

        public NbtElement m_50427790(int i) {
            return new NbtInt(i);
        }

        public NbtElement m_95658813(long l) {
            return new NbtLong(l);
        }

        public NbtElement m_04262274(float f) {
            return new NbtFloat(f);
        }

        public NbtElement m_67212184(double d) {
            return new NbtDouble(d);
        }

        public Optional<String> m_35490152(NbtElement nbtElement) {
            return nbtElement instanceof NbtString ? Optional.of(nbtElement.asString()) : Optional.empty();
        }

        public NbtElement m_60304610(String string) {
            return new NbtString(string);
        }

        public NbtElement m_83867298(NbtElement nbtElement, NbtElement nbtElement2) {
            if (!(nbtElement instanceof NbtCompound)) {
                NbtCollection<NbtElement> nbtCollection;
                if (nbtElement instanceof NbtEnd) {
                    nbtCollection = new NbtList();
                } else {
                    if (!(nbtElement instanceof NbtCollection)) {
                        return nbtElement;
                    }

                    nbtCollection = (NbtCollection<NbtElement>)nbtElement.copy();
                }

                nbtCollection.add(nbtElement2);
                return nbtCollection;
            } else {
                if (!(nbtElement2 instanceof NbtCompound)) {
                    return nbtElement;
                }

                NbtCompound nbtCompound = new NbtCompound();
                NbtCompound nbtCompound2 = (NbtCompound)nbtElement;

                for (String string : nbtCompound2.getKeys()) {
                    nbtCompound.put(string, nbtCompound2.get(string));
                }

                NbtCompound nbtCompound3 = (NbtCompound)nbtElement2;

                for (String string2 : nbtCompound3.getKeys()) {
                    nbtCompound.put(string2, nbtCompound3.get(string2));
                }

                return nbtCompound;
            }
        }

        public NbtElement m_26941469(NbtElement nbtElement, NbtElement nbtElement2, NbtElement nbtElement3) {
            NbtCompound nbtCompound;
            if (nbtElement instanceof NbtEnd) {
                nbtCompound = new NbtCompound();
            } else {
                if (!(nbtElement instanceof NbtCompound)) {
                    return nbtElement;
                }

                nbtCompound = (NbtCompound)nbtElement.copy();
            }

            nbtCompound.put(nbtElement2.asString(), nbtElement3);
            return nbtCompound;
        }

        public Optional<Map<NbtElement, NbtElement>> m_17002006(NbtElement nbtElement) {
            if (nbtElement instanceof NbtCompound) {
                NbtCompound nbtCompound = (NbtCompound)nbtElement;
                return Optional.of(
                    nbtCompound.getKeys()
                        .stream()
                        .map(string -> C_16692459.m_80240729(this.m_60304610(string), nbtCompound.get(string)))
                        .collect(Collectors.toMap(C_16692459::m_91473050, C_16692459::m_43755248))
                );
            } else {
                return Optional.empty();
            }
        }

        public NbtElement m_85479154(Map<NbtElement, NbtElement> map) {
            NbtCompound nbtCompound = new NbtCompound();

            for (Entry<NbtElement, NbtElement> entry : map.entrySet()) {
                nbtCompound.put(entry.getKey().asString(), entry.getValue());
            }

            return nbtCompound;
        }

        public Optional<Stream<NbtElement>> m_29328934(NbtElement nbtElement) {
            return nbtElement instanceof NbtCollection ? Optional.of(((NbtCollection)nbtElement).stream().map(nbtElementx -> nbtElementx)) : Optional.empty();
        }

        public Optional<ByteBuffer> m_65329889(NbtElement nbtElement) {
            return nbtElement instanceof NbtByteArray
                ? Optional.of(ByteBuffer.wrap(((NbtByteArray)nbtElement).getByteArray()))
                : C_30519644.super.m_51825670(nbtElement);
        }

        public NbtElement m_30601094(IntStream intStream) {
            return new NbtIntArray(intStream.toArray());
        }

        public Optional<LongStream> m_48393985(NbtElement nbtElement) {
            return nbtElement instanceof NbtLongArray
                ? Optional.of(Arrays.stream(((NbtLongArray)nbtElement).getLongArray()))
                : C_30519644.super.m_89545485(nbtElement);
        }

        public NbtElement m_05789709(LongStream longStream) {
            return new NbtLongArray(longStream.toArray());
        }

        public NbtElement m_92866079(Stream<NbtElement> stream) {
            PeekingIterator<NbtElement> peekingIterator = Iterators.peekingIterator(stream.iterator());
            if (!peekingIterator.hasNext()) {
                return new NbtList();
            }

            NbtElement nbtElement = peekingIterator.peek();
            if (nbtElement instanceof NbtByte) {
                ArrayList<Byte> arrayList = Lists.newArrayList(Iterators.transform(peekingIterator, nbtElementx -> ((NbtByte)nbtElementx).getByte()));
                return new NbtByteArray(arrayList);
            }

            if (nbtElement instanceof NbtInt) {
                ArrayList<Integer> arrayList2 = Lists.newArrayList(Iterators.transform(peekingIterator, nbtElementx -> ((NbtInt)nbtElementx).getInt()));
                return new NbtIntArray(arrayList2);
            }

            if (nbtElement instanceof NbtLong) {
                ArrayList<Long> arrayList3 = Lists.newArrayList(Iterators.transform(peekingIterator, nbtElementx -> ((NbtLong)nbtElementx).getLong()));
                return new NbtLongArray(arrayList3);
            }

            NbtList nbtList = new NbtList();

            while (peekingIterator.hasNext()) {
                NbtElement nbtElement2 = peekingIterator.next();
                if (!(nbtElement2 instanceof NbtEnd)) {
                    nbtList.add(nbtElement2);
                }
            }

            return nbtList;
        }

        public NbtElement m_58984460(NbtElement nbtElement, String string) {
            if (nbtElement instanceof NbtCompound) {
                NbtCompound nbtCompound = (NbtCompound)nbtElement.copy();
                nbtCompound.remove(string);
                return nbtCompound;
            } else {
                return nbtElement;
            }
        }

        @Override
        public String toString() {
            return "NBT";
        }
    }

    enum C_87021430 implements C_30519644<JsonElement> {
        INSTANCE;

        public JsonElement m_57985045() {
            return JsonNull.INSTANCE;
        }

        public Optional<Number> m_70505900(JsonElement jsonElement) {
            return jsonElement.isJsonPrimitive() && jsonElement.getAsJsonPrimitive().isNumber() ? Optional.of(jsonElement.getAsNumber()) : Optional.empty();
        }

        public JsonElement m_45089180(Number number) {
            return new JsonPrimitive(number);
        }

        public JsonElement m_06496087(boolean bl) {
            return new JsonPrimitive(bl);
        }

        public Optional<String> m_25675062(JsonElement jsonElement) {
            return jsonElement.isJsonPrimitive() && jsonElement.getAsJsonPrimitive().isString() ? Optional.of(jsonElement.getAsString()) : Optional.empty();
        }

        public JsonElement m_46780037(String string) {
            return new JsonPrimitive(string);
        }

        public JsonElement m_53298231(JsonElement jsonElement, JsonElement jsonElement2) {
            if (!jsonElement.isJsonObject()) {
                JsonArray jsonArray;
                if (jsonElement.isJsonNull()) {
                    jsonArray = new JsonArray();
                } else {
                    if (!jsonElement.isJsonArray()) {
                        return jsonElement;
                    }

                    jsonArray = new JsonArray();
                    StreamSupport.stream(jsonElement.getAsJsonArray().spliterator(), false).forEach(jsonArray::add);
                }

                jsonArray.add(jsonElement2);
                return jsonArray;
            } else {
                if (!jsonElement2.isJsonObject()) {
                    return jsonElement;
                }

                JsonObject jsonObject = new JsonObject();
                JsonObject jsonObject2 = jsonElement.getAsJsonObject();

                for (Entry<String, JsonElement> entry : jsonObject2.entrySet()) {
                    jsonObject.add(entry.getKey(), entry.getValue());
                }

                JsonObject jsonObject3 = jsonElement2.getAsJsonObject();

                for (Entry<String, JsonElement> entry2 : jsonObject3.entrySet()) {
                    jsonObject.add(entry2.getKey(), entry2.getValue());
                }

                return jsonObject;
            }
        }

        public JsonElement m_93331318(JsonElement jsonElement, JsonElement jsonElement2, JsonElement jsonElement3) {
            JsonObject jsonObject;
            if (jsonElement.isJsonNull()) {
                jsonObject = new JsonObject();
            } else {
                if (!jsonElement.isJsonObject()) {
                    return jsonElement;
                }

                jsonObject = new JsonObject();
                jsonElement.getAsJsonObject().entrySet().forEach(entry -> jsonObject.add(entry.getKey(), entry.getValue()));
            }

            jsonObject.add(jsonElement2.getAsString(), jsonElement3);
            return jsonObject;
        }

        public Optional<Map<JsonElement, JsonElement>> m_84027192(JsonElement jsonElement) {
            return jsonElement.isJsonObject()
                ? Optional.of(
                    jsonElement.getAsJsonObject()
                        .entrySet()
                        .stream()
                        .map(entry -> C_16692459.m_80240729(new JsonPrimitive(entry.getKey()), entry.getValue()))
                        .collect(Collectors.toMap(C_16692459::m_91473050, C_16692459::m_43755248))
                )
                : Optional.empty();
        }

        public JsonElement m_29614004(Map<JsonElement, JsonElement> map) {
            JsonObject jsonObject = new JsonObject();

            for (Entry<JsonElement, JsonElement> entry : map.entrySet()) {
                jsonObject.add(entry.getKey().getAsString(), entry.getValue());
            }

            return jsonObject;
        }

        public Optional<Stream<JsonElement>> m_17689817(JsonElement jsonElement) {
            return jsonElement.isJsonArray() ? Optional.of(StreamSupport.stream(jsonElement.getAsJsonArray().spliterator(), false)) : Optional.empty();
        }

        public JsonElement m_08068091(Stream<JsonElement> stream) {
            JsonArray jsonArray = new JsonArray();
            stream.forEach(jsonArray::add);
            return jsonArray;
        }

        public JsonElement m_21354016(JsonElement jsonElement, String string) {
            if (jsonElement.isJsonObject()) {
                JsonObject jsonObject = new JsonObject();
                jsonElement.getAsJsonObject()
                    .entrySet()
                    .stream()
                    .filter(entry -> !Objects.equals(entry.getKey(), string))
                    .forEach(entry -> jsonObject.add(entry.getKey(), entry.getValue()));
                return jsonObject;
            } else {
                return jsonElement;
            }
        }

        @Override
        public String toString() {
            return "JSON";
        }
    }
}


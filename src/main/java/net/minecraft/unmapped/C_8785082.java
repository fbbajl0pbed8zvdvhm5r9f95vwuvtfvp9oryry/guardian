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

public interface C_8785082<T> {
    T m_9182428();

    Optional<Number> m_9120380(T object);

    T m_6091569(Number number);

    default T m_6792765(byte b) {
        return this.m_6091569(b);
    }

    default T m_9845701(short s) {
        return this.m_6091569(s);
    }

    default T m_7281767(int i) {
        return this.m_6091569(i);
    }

    default T m_7867403(long l) {
        return this.m_6091569(l);
    }

    default T m_4932294(float f) {
        return this.m_6091569(f);
    }

    default T m_3842688(double d) {
        return this.m_6091569(d);
    }

    default T m_2334340(boolean bl) {
        return this.m_6792765((byte)(bl ? 1 : 0));
    }

    Optional<String> m_2081494(T object);

    T m_2177288(String string);

    T m_9153651(T object, T object2);

    T m_1134959(T object, T object2, T object3);

    Optional<Map<T, T>> m_6858287(T object);

    T m_5749116(Map<T, T> map);

    Optional<Stream<T>> m_9106712(T object);

    T m_4799619(Stream<T> stream);

    default Optional<ByteBuffer> m_5498350(T object) {
        return this.m_9106712(object).flatMap(stream -> {
            List<T> list = stream.collect(Collectors.toList());
            if (!list.stream().allMatch(objectx -> this.m_9120380((T)objectx).isPresent())) {
                return Optional.empty();
            }

            ByteBuffer byteBuffer = ByteBuffer.wrap(new byte[list.size()]);

            for (int i = 0; i < list.size(); i++) {
                byteBuffer.put(i, this.m_9120380(list.get(i)).get().byteValue());
            }

            return Optional.of(byteBuffer);
        });
    }

    default T m_0734694(IntStream intStream) {
        return this.m_4799619(intStream.mapToObj(this::m_7281767));
    }

    default Optional<LongStream> m_3429504(T object) {
        return this.m_9106712(object)
            .flatMap(
                stream -> {
                    List<T> list = stream.collect(Collectors.toList());
                    return list.stream().allMatch(objectx -> this.m_9120380((T)objectx).isPresent())
                        ? Optional.of(list.stream().mapToLong(objectx -> this.m_9120380((T)objectx).get().longValue()))
                        : Optional.empty();
                }
            );
    }

    default T m_4448562(LongStream longStream) {
        return this.m_4799619(longStream.mapToObj(this::m_7867403));
    }

    T m_5850938(T object, String string);

    default Optional<T> m_6628306(T object, String string) {
        return this.m_1453939(object, this.m_2177288(string));
    }

    default Optional<T> m_1453939(T object, T object2) {
        return this.m_6858287(object).flatMap(map -> map.containsKey(object2) ? Optional.of(map.get(object2)) : Optional.empty());
    }

    default T m_2339814(T object, String string, T object2) {
        return this.m_1134959(object, this.m_2177288(string), object2);
    }

    default T m_8383898(T object, String string, Function<T, T> function) {
        return this.m_6628306(object, string).map(object2 -> this.m_2339814(object, string, function.apply((T)object2))).orElse(object);
    }

    enum C_6083632 implements C_8785082<NbtElement> {
        f_5425232;

        public NbtElement m_9182428() {
            return new NbtEnd();
        }

        public Optional<Number> m_9120380(NbtElement nbtElement) {
            return nbtElement instanceof NbtNumber ? Optional.of(((NbtNumber)nbtElement).getNumber()) : Optional.empty();
        }

        public NbtElement m_6091569(Number number) {
            return new NbtDouble(number.doubleValue());
        }

        public NbtElement m_6792765(byte b) {
            return new NbtByte(b);
        }

        public NbtElement m_9845701(short s) {
            return new NbtShort(s);
        }

        public NbtElement m_7281767(int i) {
            return new NbtInt(i);
        }

        public NbtElement m_7867403(long l) {
            return new NbtLong(l);
        }

        public NbtElement m_4932294(float f) {
            return new NbtFloat(f);
        }

        public NbtElement m_3842688(double d) {
            return new NbtDouble(d);
        }

        public Optional<String> m_2081494(NbtElement nbtElement) {
            return nbtElement instanceof NbtString ? Optional.of(nbtElement.asString()) : Optional.empty();
        }

        public NbtElement m_2177288(String string) {
            return new NbtString(string);
        }

        public NbtElement m_9153651(NbtElement nbtElement, NbtElement nbtElement2) {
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

        public NbtElement m_1134959(NbtElement nbtElement, NbtElement nbtElement2, NbtElement nbtElement3) {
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

        public Optional<Map<NbtElement, NbtElement>> m_6858287(NbtElement nbtElement) {
            if (nbtElement instanceof NbtCompound) {
                NbtCompound nbtCompound = (NbtCompound)nbtElement;
                return Optional.of(
                    nbtCompound.getKeys()
                        .stream()
                        .map(string -> C_3327223.m_4516495(this.m_2177288(string), nbtCompound.get(string)))
                        .collect(Collectors.toMap(C_3327223::m_1278000, C_3327223::m_2074969))
                );
            } else {
                return Optional.empty();
            }
        }

        public NbtElement m_5749116(Map<NbtElement, NbtElement> map) {
            NbtCompound nbtCompound = new NbtCompound();

            for (Entry<NbtElement, NbtElement> entry : map.entrySet()) {
                nbtCompound.put(entry.getKey().asString(), entry.getValue());
            }

            return nbtCompound;
        }

        public Optional<Stream<NbtElement>> m_9106712(NbtElement nbtElement) {
            return nbtElement instanceof NbtCollection ? Optional.of(((NbtCollection)nbtElement).stream().map(nbtElementx -> nbtElementx)) : Optional.empty();
        }

        public Optional<ByteBuffer> m_5498350(NbtElement nbtElement) {
            return nbtElement instanceof NbtByteArray
                ? Optional.of(ByteBuffer.wrap(((NbtByteArray)nbtElement).getByteArray()))
                : C_8785082.super.m_5498350(nbtElement);
        }

        public NbtElement m_0734694(IntStream intStream) {
            return new NbtIntArray(intStream.toArray());
        }

        public Optional<LongStream> m_3429504(NbtElement nbtElement) {
            return nbtElement instanceof NbtLongArray
                ? Optional.of(Arrays.stream(((NbtLongArray)nbtElement).getLongArray()))
                : C_8785082.super.m_3429504(nbtElement);
        }

        public NbtElement m_4448562(LongStream longStream) {
            return new NbtLongArray(longStream.toArray());
        }

        public NbtElement m_4799619(Stream<NbtElement> stream) {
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

        public NbtElement m_5850938(NbtElement nbtElement, String string) {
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

    enum C_9398919 implements C_8785082<JsonElement> {
        f_8326969;

        public JsonElement m_9182428() {
            return JsonNull.INSTANCE;
        }

        public Optional<Number> m_9120380(JsonElement jsonElement) {
            return jsonElement.isJsonPrimitive() && jsonElement.getAsJsonPrimitive().isNumber() ? Optional.of(jsonElement.getAsNumber()) : Optional.empty();
        }

        public JsonElement m_6091569(Number number) {
            return new JsonPrimitive(number);
        }

        public JsonElement m_2334340(boolean bl) {
            return new JsonPrimitive(bl);
        }

        public Optional<String> m_2081494(JsonElement jsonElement) {
            return jsonElement.isJsonPrimitive() && jsonElement.getAsJsonPrimitive().isString() ? Optional.of(jsonElement.getAsString()) : Optional.empty();
        }

        public JsonElement m_2177288(String string) {
            return new JsonPrimitive(string);
        }

        public JsonElement m_9153651(JsonElement jsonElement, JsonElement jsonElement2) {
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

        public JsonElement m_1134959(JsonElement jsonElement, JsonElement jsonElement2, JsonElement jsonElement3) {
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

        public Optional<Map<JsonElement, JsonElement>> m_6858287(JsonElement jsonElement) {
            return jsonElement.isJsonObject()
                ? Optional.of(
                    jsonElement.getAsJsonObject()
                        .entrySet()
                        .stream()
                        .map(entry -> C_3327223.m_4516495(new JsonPrimitive(entry.getKey()), entry.getValue()))
                        .collect(Collectors.toMap(C_3327223::m_1278000, C_3327223::m_2074969))
                )
                : Optional.empty();
        }

        public JsonElement m_5749116(Map<JsonElement, JsonElement> map) {
            JsonObject jsonObject = new JsonObject();

            for (Entry<JsonElement, JsonElement> entry : map.entrySet()) {
                jsonObject.add(entry.getKey().getAsString(), entry.getValue());
            }

            return jsonObject;
        }

        public Optional<Stream<JsonElement>> m_9106712(JsonElement jsonElement) {
            return jsonElement.isJsonArray() ? Optional.of(StreamSupport.stream(jsonElement.getAsJsonArray().spliterator(), false)) : Optional.empty();
        }

        public JsonElement m_4799619(Stream<JsonElement> stream) {
            JsonArray jsonArray = new JsonArray();
            stream.forEach(jsonArray::add);
            return jsonArray;
        }

        public JsonElement m_5850938(JsonElement jsonElement, String string) {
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


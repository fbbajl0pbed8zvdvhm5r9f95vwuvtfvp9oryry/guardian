package net.minecraft.util.dynamic;

import com.google.common.base.Suppliers;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.google.common.primitives.UnsignedBytes;
import com.google.gson.JsonElement;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.Property;
import com.mojang.authlib.properties.PropertyMap;
import com.mojang.datafixers.util.Pair;
import com.mojang.datafixers.util.Unit;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.Decoder;
import com.mojang.serialization.Dynamic;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.Lifecycle;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.MapLike;
import com.mojang.serialization.RecordBuilder;
import com.mojang.serialization.Codec.ResultFunction;
import com.mojang.serialization.DataResult.PartialResult;
import com.mojang.serialization.MapCodec.MapCodecCodec;
import com.mojang.serialization.codecs.BaseMapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.floats.FloatArrayList;
import it.unimi.dsi.fastutil.floats.FloatList;
import it.unimi.dsi.fastutil.objects.Object2BooleanMap;
import it.unimi.dsi.fastutil.objects.Object2BooleanOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectArrayMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import java.time.Instant;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAccessor;
import java.util.Arrays;
import java.util.Base64;
import java.util.BitSet;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.OptionalLong;
import java.util.Map.Entry;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.IntFunction;
import java.util.function.Supplier;
import java.util.function.ToIntFunction;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;
import java.util.stream.Stream;
import java.util.stream.Stream.Builder;
import net.minecraft.registry.entry.RegistryEntryList;
import net.minecraft.util.Identifier;
import net.minecraft.util.StringHelper;
import net.minecraft.util.Util;
import net.minecraft.util.Uuids;
import org.apache.commons.lang3.StringEscapeUtils;
import org.apache.commons.lang3.mutable.MutableObject;
import org.joml.AxisAngle4f;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/**
 * A few extensions for {@link Codec} or {@link DynamicOps}.
 * 
 * <p>It has a few methods to create checkers for {@code Codec.flatXmap} to add
 * extra value validation to encoding and decoding. See the implementation of
 * {@link #nonEmptyList(Codec)}.
 */
public class Codecs {
    public static final Codec<JsonElement> JSON_ELEMENT = fromOps(JsonOps.INSTANCE);
    /**
     * A passthrough codec for a basic object. See {@link RuntimeOps} for
     * types of objects this can "serialize".
     * 
     * @see RuntimeOps
     */
    public static final Codec<Object> BASIC_OBJECT = fromOps(RuntimeOps.INSTANCE);
    public static final Codec<Vector3f> VECTOR_3F = Codec.FLOAT
        .listOf()
        .comapFlatMap(
            list -> Util.decodeFixedLengthList((List<Float>)list, 3).map(listx -> new Vector3f(listx.get(0), listx.get(1), listx.get(2))),
            vec3f -> List.of(vec3f.x(), vec3f.y(), vec3f.z())
        );
    public static final Codec<Quaternionf> QUATERNIONF = Codec.FLOAT
        .listOf()
        .comapFlatMap(
            list -> Util.decodeFixedLengthList((List<Float>)list, 4).map(listx -> new Quaternionf(listx.get(0), listx.get(1), listx.get(2), listx.get(3))),
            quaternion -> List.of(quaternion.x, quaternion.y, quaternion.z, quaternion.w)
        );
    public static final Codec<AxisAngle4f> AXIS_ANGLE4F = RecordCodecBuilder.create(
        instance -> instance.group(
                Codec.FLOAT.fieldOf("angle").forGetter(axisAngle -> axisAngle.angle),
                VECTOR_3F.fieldOf("axis").forGetter(axisAngle -> new Vector3f(axisAngle.x, axisAngle.y, axisAngle.z))
            )
            .apply(instance, AxisAngle4f::new)
    );
    public static final Codec<Quaternionf> ROTATION = alternatively(QUATERNIONF, AXIS_ANGLE4F.xmap(Quaternionf::new, AxisAngle4f::new));
    public static Codec<Matrix4f> MATRIX4F = Codec.FLOAT.listOf().comapFlatMap(list -> Util.decodeFixedLengthList((List<Float>)list, 16).map(listx -> {
        Matrix4f matrix4f = new Matrix4f();

        for (int i = 0; i < listx.size(); i++) {
            matrix4f.setRowColumn(i >> 2, i & 3, listx.get(i));
        }

        return matrix4f.determineProperties();
    }), matrix4f -> {
        FloatList floatList = new FloatArrayList(16);

        for (int i = 0; i < 16; i++) {
            floatList.add(matrix4f.getRowColumn(i >> 2, i & 3));
        }

        return floatList;
    });
    public static final Codec<Integer> UNSIGNED_BYTE = Codec.BYTE
        .flatComapMap(
            UnsignedBytes::toInt,
            value -> value > 255 ? DataResult.error(() -> "Unsigned byte was too large: " + value + " > 255") : DataResult.success(value.byteValue())
        );
    public static final Codec<Integer> NONNEGATIVE_INT = rangedInt(0, Integer.MAX_VALUE, v -> "Value must be non-negative: " + v);
    public static final Codec<Integer> POSITIVE_INT = rangedInt(1, Integer.MAX_VALUE, v -> "Value must be positive: " + v);
    public static final Codec<Float> POSITIVE_FLOAT = rangedFloat(0.0F, Float.MAX_VALUE, v -> "Value must be positive: " + v);
    public static final Codec<Pattern> REGULAR_EXPRESSION = Codec.STRING.comapFlatMap(pattern -> {
        try {
            return DataResult.success(Pattern.compile(pattern));
        } catch (PatternSyntaxException patternSyntaxException) {
            return DataResult.error(() -> "Invalid regex pattern '" + pattern + "': " + patternSyntaxException.getMessage());
        }
    }, Pattern::pattern);
    public static final Codec<Instant> INSTANT = formattedTime(DateTimeFormatter.ISO_INSTANT).xmap(Instant::from, Function.identity());
    public static final Codec<byte[]> BASE_64 = Codec.STRING.comapFlatMap(encoded -> {
        try {
            return DataResult.success(Base64.getDecoder().decode(encoded));
        } catch (IllegalArgumentException illegalArgumentException) {
            return DataResult.error(() -> "Malformed base64 string");
        }
    }, data -> Base64.getEncoder().encodeToString(data));
    public static final Codec<String> ESCAPED_STRING = Codec.STRING
        .comapFlatMap(string -> DataResult.success(StringEscapeUtils.unescapeJava(string)), StringEscapeUtils::escapeJava);
    public static final Codec<Codecs.TagEntryId> TAG_ENTRY_ID = Codec.STRING
        .comapFlatMap(
            tagEntry -> tagEntry.startsWith("#")
                ? Identifier.validate(tagEntry.substring(1)).map(id -> new Codecs.TagEntryId(id, true))
                : Identifier.validate(tagEntry).map(id -> new Codecs.TagEntryId(id, false)),
            Codecs.TagEntryId::asString
        );
    public static final Function<Optional<Long>, OptionalLong> OPTIONAL_OF_LONG_TO_OPTIONAL_LONG = optional -> optional.map(OptionalLong::of)
        .orElseGet(OptionalLong::empty);
    public static final Function<OptionalLong, Optional<Long>> OPTIONAL_LONG_TO_OPTIONAL_OF_LONG = optionalLong -> optionalLong.isPresent()
        ? Optional.of(optionalLong.getAsLong())
        : Optional.empty();
    public static final Codec<BitSet> BIT_SET = Codec.LONG_STREAM.xmap(stream -> BitSet.valueOf(stream.toArray()), set -> Arrays.stream(set.toLongArray()));
    private static final Codec<Property> GAME_PROFILE_PROPERTY = RecordCodecBuilder.create(
        instance -> instance.group(
                Codec.STRING.fieldOf("name").forGetter(Property::name),
                Codec.STRING.fieldOf("value").forGetter(Property::value),
                Codec.STRING.optionalFieldOf("signature").forGetter(property -> Optional.ofNullable(property.signature()))
            )
            .apply(instance, (key, value, signature) -> new Property(key, value, signature.orElse(null)))
    );
    public static final Codec<PropertyMap> GAME_PROFILE_PROPERTY_MAP = Codec.either(
            Codec.unboundedMap(Codec.STRING, Codec.STRING.listOf()), GAME_PROFILE_PROPERTY.listOf()
        )
        .xmap(either -> {
            PropertyMap propertyMap = new PropertyMap();
            either.ifLeft(map -> map.forEach((key, values) -> {
                for (String string : values) {
                    propertyMap.put(key, new Property(key, string));
                }
            })).ifRight(properties -> {
                for (Property property : properties) {
                    propertyMap.put(property.name(), property);
                }
            });
            return propertyMap;
        }, properties -> com.mojang.datafixers.util.Either.right(properties.values().stream().toList()));
    public static final Codec<String> PLAYER_NAME = validate(
        string(0, 16),
        name -> StringHelper.isValidPlayerName(name)
            ? DataResult.success(name)
            : DataResult.error(() -> "Player name contained disallowed characters: '" + name + "'")
    );
    private static final MapCodec<GameProfile> GAME_PROFILE = RecordCodecBuilder.mapCodec(
        instance -> instance.group(Uuids.CODEC.fieldOf("id").forGetter(GameProfile::getId), PLAYER_NAME.fieldOf("name").forGetter(GameProfile::getName))
            .apply(instance, GameProfile::new)
    );
    public static final Codec<GameProfile> GAME_PROFILE_WITH_PROPERTIES = RecordCodecBuilder.create(
        instance -> instance.group(
                GAME_PROFILE.forGetter(Function.identity()),
                GAME_PROFILE_PROPERTY_MAP.optionalFieldOf("properties", new PropertyMap()).forGetter(GameProfile::getProperties)
            )
            .apply(instance, (profile, properties) -> {
                properties.forEach((key, property) -> profile.getProperties().put(key, property));
                return profile;
            })
    );
    public static final Codec<String> NON_EMPTY_STRING = validate(
        Codec.STRING, string -> string.isEmpty() ? DataResult.error(() -> "Expected non-empty string") : DataResult.success(string)
    );
    public static final Codec<Integer> CODEPOINT = Codec.STRING.comapFlatMap(string -> {
        int[] is = string.codePoints().toArray();
        return is.length != 1 ? DataResult.error(() -> "Expected one codepoint, got: " + string) : DataResult.success(is[0]);
    }, Character::toString);
    public static Codec<String> IDENTIFIER_PATH = validate(
        Codec.STRING,
        path -> !Identifier.isPathValid(path) ? DataResult.error(() -> "Invalid string to use as a resource path element: " + path) : DataResult.success(path)
    );

    public static <T> Codec<T> fromOps(DynamicOps<T> ops) {
        return Codec.PASSTHROUGH.xmap(dynamic -> dynamic.convert(ops).getValue(), object -> new Dynamic<>(ops, (T)object));
    }

    /**
     * Returns an exclusive-or codec for {@link Either} instances.
     * 
     * <p>This returned codec fails if both the {@code first} and {@code second} codecs can
     * decode the input, while DFU's {@link com.mojang.serialization.codecs.EitherCodec}
     * will always take the first decoded result when it is available.
     * 
     * <p>Otherwise, this behaves the same as the either codec.
     * 
     * @param <F> the first type
     * @param <S> the second type
     * @return the xor codec for the two codecs
     * @see Codec#either(Codec, Codec)
     * @see com.mojang.serialization.codecs.EitherCodec
     * 
     * @param first the first codec
     * @param second the second codec
     */
    public static <F, S> Codec<com.mojang.datafixers.util.Either<F, S>> xor(Codec<F> first, Codec<S> second) {
        return new Codecs.Xor<>(first, second);
    }

    public static <P, I> Codec<I> createCodecForPairObject(
        Codec<P> codec,
        String leftFieldName,
        String rightFieldName,
        BiFunction<P, P, DataResult<I>> combineFunction,
        Function<I, P> leftFunction,
        Function<I, P> rightFunction
    ) {
        Codec<I> codec2 = Codec.list(codec).comapFlatMap(list -> Util.decodeFixedLengthList((List<P>)list, 2).flatMap(listx -> {
            P object = listx.get(0);
            P object2 = listx.get(1);
            return combineFunction.apply(object, object2);
        }), pair -> ImmutableList.of(leftFunction.apply((I)pair), rightFunction.apply((I)pair)));
        Codec<I> codec3 = RecordCodecBuilder.<Pair>create(
                instance -> instance.group(codec.fieldOf(leftFieldName).forGetter(Pair::getFirst), codec.fieldOf(rightFieldName).forGetter(Pair::getSecond))
                    .apply(instance, Pair::of)
            )
            .comapFlatMap(
                pair -> combineFunction.apply((P)pair.getFirst(), (P)pair.getSecond()),
                pair -> Pair.of(leftFunction.apply((I)pair), rightFunction.apply((I)pair))
            );
        Codec<I> codec4 = alternatively(codec2, codec3);
        return Codec.either(codec, codec4)
            .comapFlatMap(either -> either.map(object -> combineFunction.apply((P)object, (P)object), DataResult::success), pair -> {
                P object = leftFunction.apply((I)pair);
                P object2 = rightFunction.apply((I)pair);
                return Objects.equals(object, object2) ? com.mojang.datafixers.util.Either.left(object) : com.mojang.datafixers.util.Either.right((I)pair);
            });
    }

    public static <A> ResultFunction<A> orElsePartial(final A object) {
        return new ResultFunction<A>() {
            @Override
            public <T> DataResult<Pair<A, T>> apply(DynamicOps<T> ops, T input, DataResult<Pair<A, T>> result) {
                MutableObject<String> mutableObject = new MutableObject<>();
                Optional<Pair<A, T>> optional = result.resultOrPartial(mutableObject::setValue);
                return optional.isPresent() ? result : DataResult.error(() -> "(" + mutableObject.getValue() + " -> using default)", Pair.of(object, input));
            }

            @Override
            public <T> DataResult<T> coApply(DynamicOps<T> ops, A input, DataResult<T> result) {
                return result;
            }

            @Override
            public String toString() {
                return "OrElsePartial[" + object + "]";
            }
        };
    }

    public static <E> Codec<E> rawIdChecked(ToIntFunction<E> elementToRawId, IntFunction<E> rawIdToElement, int errorRawId) {
        return Codec.INT
            .flatXmap(
                rawId -> Optional.ofNullable(rawIdToElement.apply(rawId))
                    .map(DataResult::success)
                    .orElseGet(() -> DataResult.error(() -> "Unknown element id: " + rawId)),
                element -> {
                    int j = elementToRawId.applyAsInt((E)element);
                    return j == errorRawId ? DataResult.error(() -> "Element with unknown id: " + element) : DataResult.success(j);
                }
            );
    }

    public static <E> Codec<E> idChecked(Function<E, String> elementToId, Function<String, E> idToElement) {
        return Codec.STRING
            .flatXmap(
                id -> Optional.ofNullable(idToElement.apply(id)).map(DataResult::success).orElseGet(() -> DataResult.error(() -> "Unknown element name:" + id)),
                element -> Optional.ofNullable(elementToId.apply((E)element))
                    .map(DataResult::success)
                    .orElseGet(() -> DataResult.error(() -> "Element with unknown name: " + element))
            );
    }

    public static <E> Codec<E> orCompressed(final Codec<E> uncompressedCodec, final Codec<E> compressedCodec) {
        return new Codec<E>() {
            @Override
            public <T> DataResult<T> encode(E input, DynamicOps<T> ops, T prefix) {
                return ops.compressMaps() ? compressedCodec.encode(input, ops, prefix) : uncompressedCodec.encode(input, ops, prefix);
            }

            @Override
            public <T> DataResult<Pair<E, T>> decode(DynamicOps<T> ops, T input) {
                return ops.compressMaps() ? compressedCodec.decode(ops, input) : uncompressedCodec.decode(ops, input);
            }

            @Override
            public String toString() {
                return uncompressedCodec + " orCompressed " + compressedCodec;
            }
        };
    }

    public static <E> MapCodec<E> orCompressed(final MapCodec<E> uncompressedCodec, final MapCodec<E> compressedCodec) {
        return new MapCodec<E>() {
            @Override
            public <T> RecordBuilder<T> encode(E input, DynamicOps<T> ops, RecordBuilder<T> prefix) {
                return ops.compressMaps() ? compressedCodec.encode(input, ops, prefix) : uncompressedCodec.encode(input, ops, prefix);
            }

            @Override
            public <T> DataResult<E> decode(DynamicOps<T> ops, MapLike<T> input) {
                return ops.compressMaps() ? compressedCodec.decode(ops, input) : uncompressedCodec.decode(ops, input);
            }

            @Override
            public <T> Stream<T> keys(DynamicOps<T> ops) {
                return compressedCodec.keys(ops);
            }

            @Override
            public String toString() {
                return uncompressedCodec + " orCompressed " + compressedCodec;
            }
        };
    }

    public static <E> Codec<E> withLifecycle(
        Codec<E> originalCodec, final Function<E, Lifecycle> entryLifecycleGetter, final Function<E, Lifecycle> lifecycleGetter
    ) {
        return originalCodec.mapResult(new ResultFunction<E>() {
            @Override
            public <T> DataResult<Pair<E, T>> apply(DynamicOps<T> ops, T input, DataResult<Pair<E, T>> result) {
                return result.result().map(pair -> result.setLifecycle(entryLifecycleGetter.apply(pair.getFirst()))).orElse(result);
            }

            @Override
            public <T> DataResult<T> coApply(DynamicOps<T> ops, E input, DataResult<T> result) {
                return result.setLifecycle(lifecycleGetter.apply(input));
            }

            @Override
            public String toString() {
                return "WithLifecycle[" + entryLifecycleGetter + " " + lifecycleGetter + "]";
            }
        });
    }

    public static <E> Codec<E> withLifecycle(Codec<E> originalCodec, Function<E, Lifecycle> lifecycleGetter) {
        return withLifecycle(originalCodec, lifecycleGetter, lifecycleGetter);
    }

    public static <F, S> Codecs.Either<F, S> either(Codec<F> first, Codec<S> second) {
        return new Codecs.Either<>(first, second);
    }

    public static <K, V> Codecs.StrictUnboundedMapCodec<K, V> strictUnboundedMap(Codec<K> keyCodec, Codec<V> elementCodec) {
        return new Codecs.StrictUnboundedMapCodec<>(keyCodec, elementCodec);
    }

    public static <T> Codec<T> validate(Codec<T> codec, Function<T, DataResult<T>> validator) {
        return codec instanceof MapCodecCodec<T> mapCodecCodec ? validate(mapCodecCodec.codec(), validator).codec() : codec.flatXmap(validator, validator);
    }

    public static <T> MapCodec<T> validate(MapCodec<T> codec, Function<T, DataResult<T>> validator) {
        return codec.flatXmap(validator, validator);
    }

    private static Codec<Integer> rangedInt(int min, int max, Function<Integer, String> messageFactory) {
        return validate(
            Codec.INT,
            value -> value.compareTo(min) >= 0 && value.compareTo(max) <= 0 ? DataResult.success(value) : DataResult.error(() -> messageFactory.apply(value))
        );
    }

    public static Codec<Integer> rangedInt(int min, int max) {
        return rangedInt(min, max, value -> "Value must be within range [" + min + ";" + max + "]: " + value);
    }

    private static Codec<Float> rangedFloat(float min, float max, Function<Float, String> messageFactory) {
        return validate(
            Codec.FLOAT,
            value -> value.compareTo(min) > 0 && value.compareTo(max) <= 0 ? DataResult.success(value) : DataResult.error(() -> messageFactory.apply(value))
        );
    }

    public static <T> Codec<List<T>> nonEmptyList(Codec<List<T>> originalCodec) {
        return validate(originalCodec, list -> list.isEmpty() ? DataResult.error(() -> "List must have contents") : DataResult.success(list));
    }

    public static <T> Codec<RegistryEntryList<T>> nonEmptyEntryList(Codec<RegistryEntryList<T>> originalCodec) {
        return validate(
            originalCodec,
            entryList -> entryList.getStorage().right().filter(List::isEmpty).isPresent()
                ? DataResult.error(() -> "List must have contents")
                : DataResult.success(entryList)
        );
    }

    public static <T> Codec<T> createRecursive(String name, Function<Codec<T>, Codec<T>> codecFunction) {
        return new Codecs.Recursive<>(name, codecFunction);
    }

    public static <T> MapCodec<T> createRecursiveMap(String name, Function<Codec<T>, MapCodec<T>> mapCodecFunction) {
        return new Codecs.RecursiveMap<>(name, mapCodecFunction);
    }

    public static <A> Codec<A> createLazy(Supplier<Codec<A>> supplier) {
        return new Codecs.Recursive<>(supplier.toString(), codec -> supplier.get());
    }

    public static <A> MapCodec<Optional<A>> createStrictOptionalFieldCodec(Codec<A> codec, String field) {
        return new Codecs.StrictOptionalField<>(field, codec);
    }

    public static <A> MapCodec<A> createStrictOptionalFieldCodec(Codec<A> codec, String field, A fallback) {
        return createStrictOptionalFieldCodec(codec, field)
            .xmap(value -> value.orElse(fallback), value -> Objects.equals(value, fallback) ? Optional.empty() : Optional.of((A)value));
    }

    public static <E> MapCodec<E> createContextRetrievalCodec(final Function<DynamicOps<?>, DataResult<E>> retriever) {
        class ContextRetrievalCodec extends MapCodec<E> {
            @Override
            public <T> RecordBuilder<T> encode(E input, DynamicOps<T> ops, RecordBuilder<T> prefix) {
                return prefix;
            }

            @Override
            public <T> DataResult<E> decode(DynamicOps<T> ops, MapLike<T> input) {
                return retriever.apply(ops);
            }

            @Override
            public String toString() {
                return "ContextRetrievalCodec[" + retriever + "]";
            }

            @Override
            public <T> Stream<T> keys(DynamicOps<T> ops) {
                return Stream.empty();
            }
        }

        return new ContextRetrievalCodec();
    }

    public static <E, L extends Collection<E>, T> Function<L, DataResult<L>> createEqualTypeChecker(Function<E, T> typeGetter) {
        return collection -> {
            Iterator<E> iterator = collection.iterator();
            if (iterator.hasNext()) {
                T object = typeGetter.apply(iterator.next());

                while (iterator.hasNext()) {
                    E object2 = iterator.next();
                    T object3 = typeGetter.apply(object2);
                    if (object3 != object) {
                        return DataResult.error(() -> "Mixed type list: element " + object2 + " had type " + object3 + ", but list is of type " + object);
                    }
                }
            }

            return DataResult.success(collection, Lifecycle.stable());
        };
    }

    public static <A> Codec<A> exceptionCatching(final Codec<A> codec) {
        return Codec.of(codec, new Decoder<A>() {
            @Override
            public <T> DataResult<Pair<A, T>> decode(DynamicOps<T> ops, T input) {
                try {
                    return codec.decode(ops, input);
                } catch (Exception exception) {
                    return DataResult.error(() -> "Caught exception decoding " + input + ": " + exception.getMessage());
                }
            }
        });
    }

    public static Codec<TemporalAccessor> formattedTime(DateTimeFormatter formatter) {
        return Codec.STRING.comapFlatMap(string -> {
            try {
                return DataResult.success(formatter.parse(string));
            } catch (Exception exception) {
                return DataResult.error(exception::getMessage);
            }
        }, formatter::format);
    }

    public static MapCodec<OptionalLong> optionalLong(MapCodec<Optional<Long>> codec) {
        return codec.xmap(OPTIONAL_OF_LONG_TO_OPTIONAL_LONG, OPTIONAL_LONG_TO_OPTIONAL_OF_LONG);
    }

    public static Codec<String> string(int minLength, int maxLength) {
        return validate(
            Codec.STRING,
            string -> {
                int k = string.length();
                if (k < minLength) {
                    return DataResult.error(() -> "String \"" + string + "\" is too short: " + k + ", expected range [" + minLength + "-" + maxLength + "]");
                } else {
                    return k > maxLength
                        ? DataResult.error(() -> "String \"" + string + "\" is too long: " + k + ", expected range [" + minLength + "-" + maxLength + "]")
                        : DataResult.success(string);
                }
            }
        );
    }

    public static <T> Codec<List<T>> list(Codec<List<T>> codec, int maxLength) {
        return validate(
            codec,
            list -> list.size() > maxLength
                ? DataResult.<List<T>>error(() -> "List is too long: " + list.size() + ", expected range [0-" + maxLength + "]")
                    .setPartial(() -> List.copyOf(list.subList(0, maxLength)))
                : DataResult.success(list)
        );
    }

    public static <K, V> Codec<Map<K, V>> map(Codec<Map<K, V>> codec, int maxLength) {
        return validate(
            codec,
            map -> map.size() > maxLength
                ? DataResult.error(() -> "Map is too long: " + map.size() + ", expected range [0-" + maxLength + "]")
                : DataResult.success(map)
        );
    }

    public static <T> Codec<T> alternatively(Codec<T> a, Codec<? extends T> b) {
        return Codec.either(a, b).xmap(either -> either.map(o -> (T)o, o -> (T)o), com.mojang.datafixers.util.Either::left);
    }

    public static <T, U> Codec<T> either(Codec<T> serialized, Codec<U> alternative, Function<U, T> alternativeMapper) {
        return Codec.either(serialized, alternative).xmap(either -> either.map(o -> (T)o, alternativeMapper), com.mojang.datafixers.util.Either::left);
    }

    public static <T> Codec<Object2BooleanMap<T>> object2BooleanMap(Codec<T> keyCodec) {
        return Codec.unboundedMap(keyCodec, Codec.BOOL).xmap(Object2BooleanOpenHashMap::new, Object2ObjectOpenHashMap::new);
    }

    @Deprecated
    public static <K, V> MapCodec<V> parameters(
        final String typeKey,
        final String parametersKey,
        final Codec<K> typeCodec,
        final Function<? super V, ? extends K> typeGetter,
        final Function<? super K, ? extends Codec<? extends V>> parametersCodecGetter
    ) {
        return new MapCodec<V>() {
            @Override
            public <T> Stream<T> keys(DynamicOps<T> ops) {
                return Stream.of(ops.createString(typeKey), ops.createString(parametersKey));
            }

            @Override
            public <T> DataResult<V> decode(DynamicOps<T> ops, MapLike<T> input) {
                T object = input.get(typeKey);
                return object == null ? DataResult.error(() -> "Missing \"" + typeKey + "\" in: " + input) : typeCodec.decode(ops, object).flatMap(pair -> {
                    T objectx = Objects.requireNonNullElseGet(input.get(parametersKey), ops::emptyMap);
                    return parametersCodecGetter.apply(pair.getFirst()).decode(ops, objectx).map(Pair::getFirst);
                });
            }

            @Override
            public <T> RecordBuilder<T> encode(V input, DynamicOps<T> ops, RecordBuilder<T> prefix) {
                K object = (K)typeGetter.apply(input);
                prefix.add(typeKey, typeCodec.encodeStart(ops, object));
                DataResult<T> dataResult = this.encode(parametersCodecGetter.apply(object), input, ops);
                if (dataResult.result().isEmpty() || !Objects.equals(dataResult.result().get(), ops.emptyMap())) {
                    prefix.add(parametersKey, dataResult);
                }

                return prefix;
            }

            private <T, V2 extends V> DataResult<T> encode(Codec<V2> codec, V value, DynamicOps<T> ops) {
                return codec.encodeStart(ops, (V2)value);
            }
        };
    }

    /**
     * {@return a codec for a map, given the codec for the key {@code Codec<K>} and a
     * function from the key to the codec for the value, {@code Codec<V>}}
     * 
     * @param <K> the type of the map keys
     * @param <V> the type of the map values
     */
    public static <K, V> Codec<Map<K, V>> keyDispatching(final Codec<K> keyCodec, final Function<K, Codec<? extends V>> keyToValueCodec) {
        return new Codec<Map<K, V>>() {
            public <T> DataResult<T> encode(Map<K, V> map, DynamicOps<T> dynamicOps, T object) {
                RecordBuilder<T> recordBuilder = dynamicOps.mapBuilder();

                for (Entry<K, V> entry : map.entrySet()) {
                    recordBuilder.add(
                        keyCodec.encodeStart(dynamicOps, entry.getKey()), this.encode(keyToValueCodec.apply(entry.getKey()), entry.getValue(), dynamicOps)
                    );
                }

                return recordBuilder.build(object);
            }

            private <T, V2 extends V> DataResult<T> encode(Codec<V2> codec, V value, DynamicOps<T> ops) {
                return codec.encodeStart(ops, (V2)value);
            }

            @Override
            public <T> DataResult<Pair<Map<K, V>, T>> decode(DynamicOps<T> ops, T input) {
                return ops.getMap(input)
                    .flatMap(
                        map -> {
                            Map<K, V> map2 = new Object2ObjectArrayMap<>();
                            Builder<Pair<T, T>> builder = Stream.builder();
                            DataResult<Unit> dataResult = map.entries()
                                .reduce(
                                    DataResult.success(Unit.INSTANCE, Lifecycle.stable()),
                                    (result, entry) -> {
                                        DataResult<K> dataResultx = keyCodec.parse(ops, entry.getFirst());
                                        DataResult<V> dataResult2 = dataResultx.map(keyToValueCodec)
                                            .flatMap(codec -> codec.parse(ops, (T)entry.getSecond()).map(Function.identity()));
                                        DataResult<Pair<K, V>> dataResult3 = dataResultx.apply2stable(Pair::of, dataResult2);
                                        Optional<Pair<K, V>> optional = dataResult3.resultOrPartial(string -> {});
                                        if (optional.isPresent()) {
                                            V object = map2.putIfAbsent(optional.get().getFirst(), optional.get().getSecond());
                                            if (object != null) {
                                                builder.add((Pair<T, T>)entry);
                                                return result.apply2stable(
                                                    (unit, objectx) -> unit,
                                                    DataResult.error(() -> "Duplicate entry for key: '" + optional.get().getFirst() + "'")
                                                );
                                            }
                                        } else {
                                            builder.add((Pair<T, T>)entry);
                                        }

                                        return result.apply2stable((unit, pair) -> unit, dataResult3);
                                    },
                                    (a, b) -> a.apply2stable((unit, unit2) -> unit, b)
                                );
                            Map<K, V> map3 = Map.copyOf(map2);
                            T object2 = ops.createMap(builder.build());
                            return dataResult.<Pair<Map<K, V>, T>>map(unit -> Pair.of(map3, input))
                                .setPartial(Pair.of(map3, input))
                                .mapError(error -> error + " missed input: " + object2);
                        }
                    );
            }
        };
    }

    public static <A> Codec<Optional<A>> optional(final Codec<A> codec) {
        return new Codec<Optional<A>>() {
            @Override
            public <T> DataResult<Pair<Optional<A>, T>> decode(DynamicOps<T> ops, T input) {
                return isEmpty(ops, input)
                    ? DataResult.success(Pair.of(Optional.empty(), input))
                    : codec.decode(ops, input).map(pair -> pair.mapFirst(Optional::of));
            }

            private static <T> boolean isEmpty(DynamicOps<T> ops, T input) {
                Optional<MapLike<T>> optional = ops.getMap(input).result();
                return optional.isPresent() && optional.get().entries().findAny().isEmpty();
            }

            public <T> DataResult<T> encode(Optional<A> optional, DynamicOps<T> dynamicOps, T object) {
                return optional.isEmpty() ? DataResult.success(dynamicOps.emptyMap()) : codec.encode(optional.get(), dynamicOps, object);
            }
        };
    }

    public static final class Either<F, S> implements Codec<com.mojang.datafixers.util.Either<F, S>> {
        private final Codec<F> first;
        private final Codec<S> second;

        public Either(Codec<F> first, Codec<S> second) {
            this.first = first;
            this.second = second;
        }

        @Override
        public <T> DataResult<Pair<com.mojang.datafixers.util.Either<F, S>, T>> decode(DynamicOps<T> ops, T input) {
            DataResult<Pair<com.mojang.datafixers.util.Either<F, S>, T>> dataResult = this.first
                .decode(ops, input)
                .map(pair -> pair.mapFirst(com.mojang.datafixers.util.Either::left));
            if (dataResult.error().isEmpty()) {
                return dataResult;
            }

            DataResult<Pair<com.mojang.datafixers.util.Either<F, S>, T>> dataResult2 = this.second
                .decode(ops, input)
                .map(pair -> pair.mapFirst(com.mojang.datafixers.util.Either::right));
            return dataResult2.error().isEmpty() ? dataResult2 : dataResult.apply2((pair, pair2) -> pair2, dataResult2);
        }

        public <T> DataResult<T> encode(com.mojang.datafixers.util.Either<F, S> either, DynamicOps<T> dynamicOps, T object) {
            return either.map(left -> this.first.encode((F)left, dynamicOps, object), right -> this.second.encode((S)right, dynamicOps, object));
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) {
                return true;
            } else if (o != null && this.getClass() == o.getClass()) {
                Codecs.Either<?, ?> either = (Codecs.Either<?, ?>)o;
                return Objects.equals(this.first, either.first) && Objects.equals(this.second, either.second);
            } else {
                return false;
            }
        }

        @Override
        public int hashCode() {
            return Objects.hash(this.first, this.second);
        }

        @Override
        public String toString() {
            return "EitherCodec[" + this.first + ", " + this.second + "]";
        }
    }

    static class Recursive<T> implements Codec<T> {
        private final String name;
        private final Supplier<Codec<T>> supplier;

        Recursive(String name, Function<Codec<T>, Codec<T>> codecFunction) {
            this.name = name;
            this.supplier = Suppliers.memoize(() -> codecFunction.apply(this));
        }

        @Override
        public <S> DataResult<Pair<T, S>> decode(DynamicOps<S> ops, S input) {
            return this.supplier.get().decode(ops, input);
        }

        @Override
        public <S> DataResult<S> encode(T input, DynamicOps<S> ops, S prefix) {
            return this.supplier.get().encode(input, ops, prefix);
        }

        @Override
        public String toString() {
            return "RecursiveCodec[" + this.name + "]";
        }
    }

    static class RecursiveMap<T> extends MapCodec<T> {
        private final String name;
        private final Supplier<MapCodec<T>> supplier;

        RecursiveMap(String name, Function<Codec<T>, MapCodec<T>> codecFunction) {
            this.name = name;
            this.supplier = Suppliers.memoize(() -> codecFunction.apply(this.codec()));
        }

        @Override
        public <S> RecordBuilder<S> encode(T input, DynamicOps<S> ops, RecordBuilder<S> builder) {
            return this.supplier.get().encode(input, ops, builder);
        }

        @Override
        public <S> DataResult<T> decode(DynamicOps<S> ops, MapLike<S> input) {
            return this.supplier.get().decode(ops, input);
        }

        @Override
        public <S> Stream<S> keys(DynamicOps<S> ops) {
            return this.supplier.get().keys(ops);
        }

        @Override
        public String toString() {
            return "RecursiveMapCodec[" + this.name + "]";
        }
    }

    static final class StrictOptionalField<A> extends MapCodec<Optional<A>> {
        private final String field;
        private final Codec<A> codec;

        public StrictOptionalField(String field, Codec<A> codec) {
            this.field = field;
            this.codec = codec;
        }

        @Override
        public <T> DataResult<Optional<A>> decode(DynamicOps<T> ops, MapLike<T> input) {
            T object = input.get(this.field);
            return object == null ? DataResult.success(Optional.empty()) : this.codec.parse(ops, object).map(Optional::of);
        }

        public <T> RecordBuilder<T> encode(Optional<A> optional, DynamicOps<T> dynamicOps, RecordBuilder<T> recordBuilder) {
            return optional.isPresent() ? recordBuilder.add(this.field, this.codec.encodeStart(dynamicOps, optional.get())) : recordBuilder;
        }

        @Override
        public <T> Stream<T> keys(DynamicOps<T> ops) {
            return Stream.of(ops.createString(this.field));
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) {
                return true;
            } else {
                return !(o instanceof Codecs.StrictOptionalField<?> strictOptionalField)
                    ? false
                    : Objects.equals(this.field, strictOptionalField.field) && Objects.equals(this.codec, strictOptionalField.codec);
            }
        }

        @Override
        public int hashCode() {
            return Objects.hash(this.field, this.codec);
        }

        @Override
        public String toString() {
            return "StrictOptionalFieldCodec[" + this.field + ": " + this.codec + "]";
        }
    }

    public record StrictUnboundedMapCodec<K, V>(Codec<K> keyCodec, Codec<V> elementCodec) implements Codec<Map<K, V>>, BaseMapCodec<K, V> {
        @Override
        public <T> DataResult<Map<K, V>> decode(DynamicOps<T> ops, MapLike<T> input) {
            com.google.common.collect.ImmutableMap.Builder<K, V> builder = ImmutableMap.builder();

            for (Pair<T, T> pair : input.entries().toList()) {
                DataResult<K> dataResult = this.keyCodec().parse(ops, pair.getFirst());
                DataResult<V> dataResult2 = this.elementCodec().parse(ops, pair.getSecond());
                DataResult<Pair<K, V>> dataResult3 = dataResult.apply2stable(Pair::of, dataResult2);
                if (dataResult3.error().isPresent()) {
                    return DataResult.error(() -> {
                        PartialResult<Pair<K, V>> partialResult = dataResult3.error().get();
                        String string;
                        if (dataResult.result().isPresent()) {
                            string = "Map entry '" + dataResult.result().get() + "' : " + partialResult.message();
                        } else {
                            string = partialResult.message();
                        }

                        return string;
                    });
                }

                if (!dataResult3.result().isPresent()) {
                    return DataResult.error(() -> "Empty or invalid map contents are not allowed");
                }

                Pair<K, V> pair2 = dataResult3.result().get();
                builder.put(pair2.getFirst(), pair2.getSecond());
            }

            Map<K, V> map = builder.build();
            return DataResult.success(map);
        }

        @Override
        public <T> DataResult<Pair<Map<K, V>, T>> decode(DynamicOps<T> ops, T input) {
            return ops.getMap(input)
                .setLifecycle(Lifecycle.stable())
                .flatMap(map -> this.decode(ops, (MapLike<T>)map))
                .map(map -> Pair.of((Map<K, V>)map, input));
        }

        public <T> DataResult<T> encode(Map<K, V> map, DynamicOps<T> dynamicOps, T object) {
            return this.encode(map, dynamicOps, dynamicOps.mapBuilder()).build(object);
        }

        @Override
        public String toString() {
            return "StrictUnboundedMapCodec[" + this.keyCodec + " -> " + this.elementCodec + "]";
        }
    }

    public record TagEntryId(Identifier id, boolean tag) {
        @Override
        public String toString() {
            return this.asString();
        }

        private String asString() {
            return this.tag ? "#" + this.id : this.id.toString();
        }
    }

    /**
     * An xor codec that only permits exactly one of the two data choices to be
     * present.
     * 
     * @see Codecs#xor(Codec, Codec)
     * @see com.mojang.serialization.codecs.EitherCodec
     */
    record Xor<F, S>(Codec<F> first, Codec<S> second) implements Codec<com.mojang.datafixers.util.Either<F, S>> {
        @Override
        public <T> DataResult<Pair<com.mojang.datafixers.util.Either<F, S>, T>> decode(DynamicOps<T> ops, T input) {
            DataResult<Pair<com.mojang.datafixers.util.Either<F, S>, T>> dataResult = this.first
                .decode(ops, input)
                .map(pair -> pair.mapFirst(com.mojang.datafixers.util.Either::left));
            DataResult<Pair<com.mojang.datafixers.util.Either<F, S>, T>> dataResult2 = this.second
                .decode(ops, input)
                .map(pair -> pair.mapFirst(com.mojang.datafixers.util.Either::right));
            Optional<Pair<com.mojang.datafixers.util.Either<F, S>, T>> optional = dataResult.result();
            Optional<Pair<com.mojang.datafixers.util.Either<F, S>, T>> optional2 = dataResult2.result();
            if (optional.isPresent() && optional2.isPresent()) {
                return DataResult.error(
                    () -> "Both alternatives read successfully, can not pick the correct one; first: " + optional.get() + " second: " + optional2.get(),
                    optional.get()
                );
            } else if (optional.isPresent()) {
                return dataResult;
            } else {
                return optional2.isPresent() ? dataResult2 : dataResult.apply2((a, b) -> b, dataResult2);
            }
        }

        public <T> DataResult<T> encode(com.mojang.datafixers.util.Either<F, S> either, DynamicOps<T> dynamicOps, T object) {
            return either.map(left -> this.first.encode((F)left, dynamicOps, object), right -> this.second.encode((S)right, dynamicOps, object));
        }

        @Override
        public String toString() {
            return "XorCodec[" + this.first + ", " + this.second + "]";
        }
    }
}


package net.minecraft.util;

import com.google.common.annotations.VisibleForTesting;
import com.google.common.base.Suppliers;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.Property;
import com.mojang.authlib.properties.PropertyMap;
import com.mojang.datafixers.util.Either;
import com.mojang.datafixers.util.Function3;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.Decoder;
import com.mojang.serialization.Dynamic;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.Encoder;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.Lifecycle;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.MapLike;
import com.mojang.serialization.RecordBuilder;
import com.mojang.serialization.codecs.BaseMapCodec;
import com.mojang.serialization.codecs.PrimitiveCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.floats.FloatArrayList;
import it.unimi.dsi.fastutil.floats.FloatList;
import it.unimi.dsi.fastutil.objects.Object2BooleanMap;
import it.unimi.dsi.fastutil.objects.Object2BooleanOpenHashMap;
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
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.IntFunction;
import java.util.function.Supplier;
import java.util.function.ToIntFunction;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;
import java.util.stream.Stream;
import net.minecraft.Util;
import net.minecraft.core.HolderSet;
import net.minecraft.core.UUIDUtil;
import net.minecraft.resources.ResourceLocation;
import org.apache.commons.lang3.StringEscapeUtils;
import org.apache.commons.lang3.mutable.MutableObject;
import org.joml.AxisAngle4f;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public class ExtraCodecs {
    public static final Codec<JsonElement> JSON;
    public static final Codec<Object> JAVA;
    public static final Codec<JsonElement> FLAT_JSON;
    public static final Codec<Vector3f> VECTOR3F;
    public static final Codec<Quaternionf> QUATERNIONF_COMPONENTS;
    public static final Codec<AxisAngle4f> AXISANGLE4F;
    public static final Codec<Quaternionf> QUATERNIONF;
    public static Codec<Matrix4f> MATRIX4F;
    public static final Codec<Integer> NON_NEGATIVE_INT;
    public static final Codec<Integer> POSITIVE_INT;
    public static final Codec<Float> POSITIVE_FLOAT;
    public static final Codec<Pattern> PATTERN;
    public static final Codec<Instant> INSTANT_ISO8601;
    public static final Codec<byte[]> BASE64_STRING;
    public static final Codec<String> ESCAPED_STRING;
    public static final Codec<TagOrElementLocation> TAG_OR_ELEMENT_ID;
    public static final Function<Optional<Long>, OptionalLong> toOptionalLong;
    public static final Function<OptionalLong, Optional<Long>> fromOptionalLong;
    public static final Codec<BitSet> BIT_SET;
    private static final Codec<Property> PROPERTY;
    @VisibleForTesting
    public static final Codec<PropertyMap> PROPERTY_MAP;
    private static final MapCodec<GameProfile> GAME_PROFILE_WITHOUT_PROPERTIES;
    public static final Codec<GameProfile> GAME_PROFILE;
    public static final Codec<String> NON_EMPTY_STRING;
    public static final Codec<Integer> CODEPOINT;
    public static Codec<String> RESOURCE_PATH_CODEC;

    public static <T> Codec<T> converter(DynamicOps<T> dynamicOps) {
        return Codec.PASSTHROUGH.xmap((dynamic) -> {
            return dynamic.convert(dynamicOps).getValue();
        }, (object) -> {
            return new Dynamic(dynamicOps, object);
        });
    }

    public static <F, S> Codec<Either<F, S>> xor(Codec<F> codec, Codec<S> codec2) {
        return new XorCodec(codec, codec2);
    }

    public static <P, I> Codec<I> intervalCodec(Codec<P> codec, String string, String string2, BiFunction<P, P, DataResult<I>> biFunction, Function<I, P> function, Function<I, P> function2) {
        Codec<I> codec2 = Codec.list(codec).comapFlatMap((list) -> {
            return Util.fixedSize((List)list, 2).flatMap((listx) -> {
                P object = listx.get(0);
                P object2 = listx.get(1);
                return (DataResult)biFunction.apply(object, object2);
            });
        }, (object) -> {
            return ImmutableList.of(function.apply(object), function2.apply(object));
        });
        Codec<I> codec3 = RecordCodecBuilder.create((instance) -> {
            return instance.group(codec.fieldOf(string).forGetter(Pair::getFirst), codec.fieldOf(string2).forGetter(Pair::getSecond)).apply(instance, (BiFunction)(Pair::of));
        }).comapFlatMap((pair) -> {
            return (DataResult)biFunction.apply(pair.getFirst(), pair.getSecond());
        }, (object) -> {
            return Pair.of(function.apply(object), function2.apply(object));
        });
        Codec<I> codec4 = withAlternative(codec2, codec3);
        return Codec.either(codec, codec4).comapFlatMap((either) -> {
            return (DataResult)either.map((object) -> {
                return (DataResult)biFunction.apply(object, object);
            }, DataResult::success);
        }, (object) -> {
            P object2 = function.apply(object);
            P object3 = function2.apply(object);
            return Objects.equals(object2, object3) ? Either.left(object2) : Either.right(object);
        });
    }

    public static <A> Codec.ResultFunction<A> orElsePartial(final A object) {
        return new Codec.ResultFunction<A>() {
            public <T> DataResult<Pair<A, T>> apply(DynamicOps<T> dynamicOps, T objectx, DataResult<Pair<A, T>> dataResult) {
                MutableObject<String> mutableObject = new MutableObject();
                Objects.requireNonNull(mutableObject);
                Optional<Pair<A, T>> optional = dataResult.resultOrPartial(mutableObject::setValue);
                return optional.isPresent() ? dataResult : DataResult.error(() -> {
                    return "(" + (String)mutableObject.getValue() + " -> using default)";
                }, (Object)Pair.of(object, objectx));
            }

            public <T> DataResult<T> coApply(DynamicOps<T> dynamicOps, A objectx, DataResult<T> dataResult) {
                return dataResult;
            }

            public String toString() {
                return "OrElsePartial[" + object + "]";
            }
        };
    }

    public static <E> Codec<E> idResolverCodec(ToIntFunction<E> toIntFunction, IntFunction<E> intFunction, int i) {
        return Codec.INT.flatXmap((integer) -> {
            return (DataResult)Optional.ofNullable(intFunction.apply(integer)).map(DataResult::success).orElseGet(() -> {
                return DataResult.error(() -> {
                    return "Unknown element id: " + integer;
                });
            });
        }, (object) -> {
            int j = toIntFunction.applyAsInt(object);
            return j == i ? DataResult.error(() -> {
                return "Element with unknown id: " + object;
            }) : DataResult.success(j);
        });
    }

    public static <E> Codec<E> stringResolverCodec(Function<E, String> function, Function<String, E> function2) {
        return Codec.STRING.flatXmap((string) -> {
            return (DataResult)Optional.ofNullable(function2.apply(string)).map(DataResult::success).orElseGet(() -> {
                return DataResult.error(() -> {
                    return "Unknown element name:" + string;
                });
            });
        }, (object) -> {
            return (DataResult)Optional.ofNullable((String)function.apply(object)).map(DataResult::success).orElseGet(() -> {
                return DataResult.error(() -> {
                    return "Element with unknown name: " + object;
                });
            });
        });
    }

    public static <E> Codec<E> orCompressed(final Codec<E> codec, final Codec<E> codec2) {
        return new Codec<E>() {
            public <T> DataResult<T> encode(E object, DynamicOps<T> dynamicOps, T object2) {
                return dynamicOps.compressMaps() ? codec2.encode(object, dynamicOps, object2) : codec.encode(object, dynamicOps, object2);
            }

            public <T> DataResult<Pair<E, T>> decode(DynamicOps<T> dynamicOps, T object) {
                return dynamicOps.compressMaps() ? codec2.decode(dynamicOps, object) : codec.decode(dynamicOps, object);
            }

            public String toString() {
                return codec + " orCompressed " + codec2;
            }
        };
    }

    public static <E> MapCodec<E> orCompressed(final MapCodec<E> mapCodec, final MapCodec<E> mapCodec2) {
        return new MapCodec<E>() {
            public <T> RecordBuilder<T> encode(E object, DynamicOps<T> dynamicOps, RecordBuilder<T> recordBuilder) {
                return dynamicOps.compressMaps() ? mapCodec2.encode(object, dynamicOps, recordBuilder) : mapCodec.encode(object, dynamicOps, recordBuilder);
            }

            public <T> DataResult<E> decode(DynamicOps<T> dynamicOps, MapLike<T> mapLike) {
                return dynamicOps.compressMaps() ? mapCodec2.decode(dynamicOps, mapLike) : mapCodec.decode(dynamicOps, mapLike);
            }

            public <T> Stream<T> keys(DynamicOps<T> dynamicOps) {
                return mapCodec2.keys(dynamicOps);
            }

            public String toString() {
                return mapCodec + " orCompressed " + mapCodec2;
            }
        };
    }

    public static <E> Codec<E> overrideLifecycle(Codec<E> codec, final Function<E, Lifecycle> function, final Function<E, Lifecycle> function2) {
        return codec.mapResult(new Codec.ResultFunction<E>() {
            public <T> DataResult<Pair<E, T>> apply(DynamicOps<T> dynamicOps, T object, DataResult<Pair<E, T>> dataResult) {
                return (DataResult)dataResult.result().map((pair) -> {
                    return dataResult.setLifecycle((Lifecycle)function.apply(pair.getFirst()));
                }).orElse(dataResult);
            }

            public <T> DataResult<T> coApply(DynamicOps<T> dynamicOps, E object, DataResult<T> dataResult) {
                return dataResult.setLifecycle((Lifecycle)function2.apply(object));
            }

            public String toString() {
                return "WithLifecycle[" + function + " " + function2 + "]";
            }
        });
    }

    public static <F, S> EitherCodec<F, S> either(Codec<F> codec, Codec<S> codec2) {
        return new EitherCodec(codec, codec2);
    }

    public static <K, V> StrictUnboundedMapCodec<K, V> strictUnboundedMap(Codec<K> codec, Codec<V> codec2) {
        return new StrictUnboundedMapCodec(codec, codec2);
    }

    public static <T> Codec<T> validate(Codec<T> codec, Function<T, DataResult<T>> function) {
        if (codec instanceof MapCodec.MapCodecCodec<T> mapCodecCodec) {
            return validate(mapCodecCodec.codec(), function).codec();
        } else {
            return codec.flatXmap(function, function);
        }
    }

    public static <T> MapCodec<T> validate(MapCodec<T> mapCodec, Function<T, DataResult<T>> function) {
        return mapCodec.flatXmap(function, function);
    }

    private static Codec<Integer> intRangeWithMessage(int i, int j, Function<Integer, String> function) {
        return validate((Codec)Codec.INT, (integer) -> {
            return integer.compareTo(i) >= 0 && integer.compareTo(j) <= 0 ? DataResult.success(integer) : DataResult.error(() -> {
                return (String)function.apply(integer);
            });
        });
    }

    public static Codec<Integer> intRange(int i, int j) {
        return intRangeWithMessage(i, j, (integer) -> {
            return "Value must be within range [" + i + ";" + j + "]: " + integer;
        });
    }

    private static Codec<Float> floatRangeMinExclusiveWithMessage(float f, float g, Function<Float, String> function) {
        return validate((Codec)Codec.FLOAT, (float_) -> {
            return float_.compareTo(f) > 0 && float_.compareTo(g) <= 0 ? DataResult.success(float_) : DataResult.error(() -> {
                return (String)function.apply(float_);
            });
        });
    }

    public static <T> Codec<List<T>> nonEmptyList(Codec<List<T>> codec) {
        return validate(codec, (list) -> {
            return list.isEmpty() ? DataResult.error(() -> {
                return "List must have contents";
            }) : DataResult.success(list);
        });
    }

    public static <T> Codec<HolderSet<T>> nonEmptyHolderSet(Codec<HolderSet<T>> codec) {
        return validate(codec, (holderSet) -> {
            return holderSet.unwrap().right().filter(List::isEmpty).isPresent() ? DataResult.error(() -> {
                return "List must have contents";
            }) : DataResult.success(holderSet);
        });
    }

    public static <T> Codec<T> recursive(Function<Codec<T>, Codec<T>> function) {
        return new RecursiveCodec(function);
    }

    public static <A> Codec<A> lazyInitializedCodec(Supplier<Codec<A>> supplier) {
        return new RecursiveCodec((codec) -> {
            return (Codec)supplier.get();
        });
    }

    public static <A> MapCodec<Optional<A>> strictOptionalField(Codec<A> codec, String string) {
        return new StrictOptionalFieldCodec(string, codec);
    }

    public static <A> MapCodec<A> strictOptionalField(Codec<A> codec, String string, A object) {
        return strictOptionalField(codec, string).xmap((optional) -> {
            return optional.orElse(object);
        }, (object2) -> {
            return Objects.equals(object2, object) ? Optional.empty() : Optional.of(object2);
        });
    }

    public static <E> MapCodec<E> retrieveContext(final Function<DynamicOps<?>, DataResult<E>> function) {
        class ContextRetrievalCodec extends MapCodec<E> {
            public <T> RecordBuilder<T> encode(E object, DynamicOps<T> dynamicOps, RecordBuilder<T> recordBuilder) {
                return recordBuilder;
            }

            public <T> DataResult<E> decode(DynamicOps<T> dynamicOps, MapLike<T> mapLike) {
                return (DataResult)function.apply(dynamicOps);
            }

            public String toString() {
                return "ContextRetrievalCodec[" + function + "]";
            }

            public <T> Stream<T> keys(DynamicOps<T> dynamicOps) {
                return Stream.empty();
            }
        }

        return new ContextRetrievalCodec();
    }

    public static <E, L extends Collection<E>, T> Function<L, DataResult<L>> ensureHomogenous(Function<E, T> function) {
        return (collection) -> {
            Iterator<E> iterator = collection.iterator();
            if (iterator.hasNext()) {
                T object = function.apply(iterator.next());

                while(iterator.hasNext()) {
                    E object2 = iterator.next();
                    T object3 = function.apply(object2);
                    if (object3 != object) {
                        return DataResult.error(() -> {
                            return "Mixed type list: element " + object2 + " had type " + object3 + ", but list is of type " + object;
                        });
                    }
                }
            }

            return DataResult.success(collection, Lifecycle.stable());
        };
    }

    public static <A> Codec<A> catchDecoderException(final Codec<A> codec) {
        return Codec.of((Encoder)codec, (Decoder)(new Decoder<A>() {
            public <T> DataResult<Pair<A, T>> decode(DynamicOps<T> dynamicOps, T object) {
                try {
                    return codec.decode(dynamicOps, object);
                } catch (Exception var4) {
                    return DataResult.error(() -> {
                        return "Caught exception decoding " + object + ": " + var4.getMessage();
                    });
                }
            }
        }));
    }

    public static Codec<TemporalAccessor> temporalCodec(DateTimeFormatter dateTimeFormatter) {
        PrimitiveCodec var10000 = Codec.STRING;
        Function var10001 = (string) -> {
            try {
                return DataResult.success(dateTimeFormatter.parse(string));
            } catch (Exception var3) {
                Objects.requireNonNull(var3);
                return DataResult.error(var3::getMessage);
            }
        };
        Objects.requireNonNull(dateTimeFormatter);
        return var10000.comapFlatMap(var10001, dateTimeFormatter::format);
    }

    public static MapCodec<OptionalLong> asOptionalLong(MapCodec<Optional<Long>> mapCodec) {
        return mapCodec.xmap(toOptionalLong, fromOptionalLong);
    }

    public static Codec<String> sizeLimitedString(int i, int j) {
        return validate((Codec)Codec.STRING, (string) -> {
            int k = string.length();
            if (k < i) {
                return DataResult.error(() -> {
                    return "String \"" + string + "\" is too short: " + k + ", expected range [" + i + "-" + j + "]";
                });
            } else {
                return k > j ? DataResult.error(() -> {
                    return "String \"" + string + "\" is too long: " + k + ", expected range [" + i + "-" + j + "]";
                }) : DataResult.success(string);
            }
        });
    }

    public static <T> Codec<T> withAlternative(Codec<T> codec, Codec<? extends T> codec2) {
        return Codec.either(codec, codec2).xmap((either) -> {
            return either.map((object) -> {
                return object;
            }, (object) -> {
                return object;
            });
        }, Either::left);
    }

    public static <T, U> Codec<T> withAlternative(Codec<T> codec, Codec<U> codec2, Function<U, T> function) {
        return Codec.either(codec, codec2).xmap((either) -> {
            return either.map((object) -> {
                return object;
            }, function);
        }, Either::left);
    }

    public static <T> Codec<Object2BooleanMap<T>> object2BooleanMap(Codec<T> codec) {
        return Codec.unboundedMap(codec, Codec.BOOL).xmap(Object2BooleanOpenHashMap::new, Object2ObjectOpenHashMap::new);
    }

    static {
        JSON = converter(JsonOps.INSTANCE);
        JAVA = converter(JavaOps.INSTANCE);
        FLAT_JSON = Codec.STRING.flatXmap((string) -> {
            try {
                return DataResult.success(JsonParser.parseString(string));
            } catch (JsonParseException var2) {
                Objects.requireNonNull(var2);
                return DataResult.error(var2::getMessage);
            }
        }, (jsonElement) -> {
            try {
                return DataResult.success(GsonHelper.toStableString(jsonElement));
            } catch (IllegalArgumentException var2) {
                Objects.requireNonNull(var2);
                return DataResult.error(var2::getMessage);
            }
        });
        VECTOR3F = Codec.FLOAT.listOf().comapFlatMap((list) -> {
            return Util.fixedSize((List)list, 3).map((listx) -> {
                return new Vector3f((Float)listx.get(0), (Float)listx.get(1), (Float)listx.get(2));
            });
        }, (vector3f) -> {
            return List.of(vector3f.x(), vector3f.y(), vector3f.z());
        });
        QUATERNIONF_COMPONENTS = Codec.FLOAT.listOf().comapFlatMap((list) -> {
            return Util.fixedSize((List)list, 4).map((listx) -> {
                return new Quaternionf((Float)listx.get(0), (Float)listx.get(1), (Float)listx.get(2), (Float)listx.get(3));
            });
        }, (quaternionf) -> {
            return List.of(quaternionf.x, quaternionf.y, quaternionf.z, quaternionf.w);
        });
        AXISANGLE4F = RecordCodecBuilder.create((instance) -> {
            return instance.group(Codec.FLOAT.fieldOf("angle").forGetter((axisAngle4f) -> {
                return axisAngle4f.angle;
            }), VECTOR3F.fieldOf("axis").forGetter((axisAngle4f) -> {
                return new Vector3f(axisAngle4f.x, axisAngle4f.y, axisAngle4f.z);
            })).apply(instance, (BiFunction)(AxisAngle4f::new));
        });
        QUATERNIONF = withAlternative(QUATERNIONF_COMPONENTS, AXISANGLE4F.xmap(Quaternionf::new, AxisAngle4f::new));
        MATRIX4F = Codec.FLOAT.listOf().comapFlatMap((list) -> {
            return Util.fixedSize((List)list, 16).map((listx) -> {
                Matrix4f matrix4f = new Matrix4f();

                for(int i = 0; i < listx.size(); ++i) {
                    matrix4f.setRowColumn(i >> 2, i & 3, (Float)listx.get(i));
                }

                return matrix4f.determineProperties();
            });
        }, (matrix4f) -> {
            FloatList floatList = new FloatArrayList(16);

            for(int i = 0; i < 16; ++i) {
                floatList.add(matrix4f.getRowColumn(i >> 2, i & 3));
            }

            return floatList;
        });
        NON_NEGATIVE_INT = intRangeWithMessage(0, Integer.MAX_VALUE, (integer) -> {
            return "Value must be non-negative: " + integer;
        });
        POSITIVE_INT = intRangeWithMessage(1, Integer.MAX_VALUE, (integer) -> {
            return "Value must be positive: " + integer;
        });
        POSITIVE_FLOAT = floatRangeMinExclusiveWithMessage(0.0F, Float.MAX_VALUE, (float_) -> {
            return "Value must be positive: " + float_;
        });
        PATTERN = Codec.STRING.comapFlatMap((string) -> {
            try {
                return DataResult.success(Pattern.compile(string));
            } catch (PatternSyntaxException var2) {
                return DataResult.error(() -> {
                    return "Invalid regex pattern '" + string + "': " + var2.getMessage();
                });
            }
        }, Pattern::pattern);
        INSTANT_ISO8601 = temporalCodec(DateTimeFormatter.ISO_INSTANT).xmap(Instant::from, Function.identity());
        BASE64_STRING = Codec.STRING.comapFlatMap((string) -> {
            try {
                return DataResult.success(Base64.getDecoder().decode(string));
            } catch (IllegalArgumentException var2) {
                return DataResult.error(() -> {
                    return "Malformed base64 string";
                });
            }
        }, (bs) -> {
            return Base64.getEncoder().encodeToString(bs);
        });
        ESCAPED_STRING = Codec.STRING.comapFlatMap((string) -> {
            return DataResult.success(StringEscapeUtils.unescapeJava(string));
        }, StringEscapeUtils::escapeJava);
        TAG_OR_ELEMENT_ID = Codec.STRING.comapFlatMap((string) -> {
            return string.startsWith("#") ? ResourceLocation.read(string.substring(1)).map((resourceLocation) -> {
                return new TagOrElementLocation(resourceLocation, true);
            }) : ResourceLocation.read(string).map((resourceLocation) -> {
                return new TagOrElementLocation(resourceLocation, false);
            });
        }, TagOrElementLocation::decoratedId);
        toOptionalLong = (optional) -> {
            return (OptionalLong)optional.map(OptionalLong::of).orElseGet(OptionalLong::empty);
        };
        fromOptionalLong = (optionalLong) -> {
            return optionalLong.isPresent() ? Optional.of(optionalLong.getAsLong()) : Optional.empty();
        };
        BIT_SET = Codec.LONG_STREAM.xmap((longStream) -> {
            return BitSet.valueOf(longStream.toArray());
        }, (bitSet) -> {
            return Arrays.stream(bitSet.toLongArray());
        });
        PROPERTY = RecordCodecBuilder.create((instance) -> {
            return instance.group(Codec.STRING.fieldOf("name").forGetter(Property::name), Codec.STRING.fieldOf("value").forGetter(Property::value), Codec.STRING.optionalFieldOf("signature").forGetter((property) -> {
                return Optional.ofNullable(property.signature());
            })).apply(instance, (Function3)((string, string2, optional) -> {
                return new Property(string, string2, (String)optional.orElse((Object)null));
            }));
        });
        PROPERTY_MAP = Codec.either(Codec.unboundedMap(Codec.STRING, Codec.STRING.listOf()), PROPERTY.listOf()).xmap((either) -> {
            PropertyMap propertyMap = new PropertyMap();
            either.ifLeft((map) -> {
                map.forEach((string, list) -> {
                    Iterator var3 = list.iterator();

                    while(var3.hasNext()) {
                        String string2 = (String)var3.next();
                        propertyMap.put(string, new Property(string, string2));
                    }

                });
            }).ifRight((list) -> {
                Iterator var2 = list.iterator();

                while(var2.hasNext()) {
                    Property property = (Property)var2.next();
                    propertyMap.put(property.name(), property);
                }

            });
            return propertyMap;
        }, (propertyMap) -> {
            return Either.right(propertyMap.values().stream().toList());
        });
        GAME_PROFILE_WITHOUT_PROPERTIES = RecordCodecBuilder.mapCodec((instance) -> {
            return instance.group(UUIDUtil.AUTHLIB_CODEC.fieldOf("id").forGetter(GameProfile::getId), Codec.STRING.fieldOf("name").forGetter(GameProfile::getName)).apply(instance, (BiFunction)(GameProfile::new));
        });
        GAME_PROFILE = RecordCodecBuilder.create((instance) -> {
            return instance.group(GAME_PROFILE_WITHOUT_PROPERTIES.forGetter(Function.identity()), PROPERTY_MAP.optionalFieldOf("properties", new PropertyMap()).forGetter(GameProfile::getProperties)).apply(instance, (BiFunction)((gameProfile, propertyMap) -> {
                propertyMap.forEach((string, property) -> {
                    gameProfile.getProperties().put(string, property);
                });
                return gameProfile;
            }));
        });
        NON_EMPTY_STRING = validate((Codec)Codec.STRING, (string) -> {
            return string.isEmpty() ? DataResult.error(() -> {
                return "Expected non-empty string";
            }) : DataResult.success(string);
        });
        CODEPOINT = Codec.STRING.comapFlatMap((string) -> {
            int[] is = string.codePoints().toArray();
            return is.length != 1 ? DataResult.error(() -> {
                return "Expected one codepoint, got: " + string;
            }) : DataResult.success(is[0]);
        }, Character::toString);
        RESOURCE_PATH_CODEC = validate((Codec)Codec.STRING, (string) -> {
            return !ResourceLocation.isValidPath(string) ? DataResult.error(() -> {
                return "Invalid string to use as a resource path element: " + string;
            }) : DataResult.success(string);
        });
    }

    private static record XorCodec<F, S>(Codec<F> first, Codec<S> second) implements Codec<Either<F, S>> {
        XorCodec(Codec<F> codec, Codec<S> codec2) {
            this.first = codec;
            this.second = codec2;
        }

        public <T> DataResult<Pair<Either<F, S>, T>> decode(DynamicOps<T> dynamicOps, T object) {
            DataResult<Pair<Either<F, S>, T>> dataResult = this.first.decode(dynamicOps, object).map((pair) -> {
                return pair.mapFirst(Either::left);
            });
            DataResult<Pair<Either<F, S>, T>> dataResult2 = this.second.decode(dynamicOps, object).map((pair) -> {
                return pair.mapFirst(Either::right);
            });
            Optional<Pair<Either<F, S>, T>> optional = dataResult.result();
            Optional<Pair<Either<F, S>, T>> optional2 = dataResult2.result();
            if (optional.isPresent() && optional2.isPresent()) {
                return DataResult.error(() -> {
                    Object var10000 = optional.get();
                    return "Both alternatives read successfully, can not pick the correct one; first: " + var10000 + " second: " + optional2.get();
                }, (Object)((Pair)optional.get()));
            } else if (optional.isPresent()) {
                return dataResult;
            } else {
                return optional2.isPresent() ? dataResult2 : dataResult.apply2((pair, pair2) -> {
                    return pair2;
                }, dataResult2);
            }
        }

        public <T> DataResult<T> encode(Either<F, S> either, DynamicOps<T> dynamicOps, T object) {
            return (DataResult)either.map((object2) -> {
                return this.first.encode(object2, dynamicOps, object);
            }, (object2) -> {
                return this.second.encode(object2, dynamicOps, object);
            });
        }

        public String toString() {
            return "XorCodec[" + this.first + ", " + this.second + "]";
        }

        public Codec<F> first() {
            return this.first;
        }

        public Codec<S> second() {
            return this.second;
        }
    }

    public static final class EitherCodec<F, S> implements Codec<Either<F, S>> {
        private final Codec<F> first;
        private final Codec<S> second;

        public EitherCodec(Codec<F> codec, Codec<S> codec2) {
            this.first = codec;
            this.second = codec2;
        }

        public <T> DataResult<Pair<Either<F, S>, T>> decode(DynamicOps<T> dynamicOps, T object) {
            DataResult<Pair<Either<F, S>, T>> dataResult = this.first.decode(dynamicOps, object).map((pair) -> {
                return pair.mapFirst(Either::left);
            });
            if (dataResult.error().isEmpty()) {
                return dataResult;
            } else {
                DataResult<Pair<Either<F, S>, T>> dataResult2 = this.second.decode(dynamicOps, object).map((pair) -> {
                    return pair.mapFirst(Either::right);
                });
                return dataResult2.error().isEmpty() ? dataResult2 : dataResult.apply2((pair, pair2) -> {
                    return pair2;
                }, dataResult2);
            }
        }

        public <T> DataResult<T> encode(Either<F, S> either, DynamicOps<T> dynamicOps, T object) {
            return (DataResult)either.map((object2) -> {
                return this.first.encode(object2, dynamicOps, object);
            }, (object2) -> {
                return this.second.encode(object2, dynamicOps, object);
            });
        }

        public boolean equals(Object object) {
            if (this == object) {
                return true;
            } else if (object != null && this.getClass() == object.getClass()) {
                EitherCodec<?, ?> eitherCodec = (EitherCodec)object;
                return Objects.equals(this.first, eitherCodec.first) && Objects.equals(this.second, eitherCodec.second);
            } else {
                return false;
            }
        }

        public int hashCode() {
            return Objects.hash(new Object[]{this.first, this.second});
        }

        public String toString() {
            return "EitherCodec[" + this.first + ", " + this.second + "]";
        }
    }

    public static record StrictUnboundedMapCodec<K, V>(Codec<K> keyCodec, Codec<V> elementCodec) implements Codec<Map<K, V>>, BaseMapCodec<K, V> {
        public StrictUnboundedMapCodec(Codec<K> codec, Codec<V> codec2) {
            this.keyCodec = codec;
            this.elementCodec = codec2;
        }

        public <T> DataResult<Map<K, V>> decode(DynamicOps<T> dynamicOps, MapLike<T> mapLike) {
            ImmutableMap.Builder<K, V> builder = ImmutableMap.builder();
            Iterator var4 = mapLike.entries().toList().iterator();

            while(var4.hasNext()) {
                Pair<T, T> pair = (Pair)var4.next();
                DataResult<K> dataResult = this.keyCodec().parse(dynamicOps, pair.getFirst());
                DataResult<V> dataResult2 = this.elementCodec().parse(dynamicOps, pair.getSecond());
                DataResult<Pair<K, V>> dataResult3 = dataResult.apply2stable(Pair::of, dataResult2);
                if (dataResult3.error().isPresent()) {
                    return DataResult.error(() -> {
                        DataResult.PartialResult<Pair<K, V>> partialResult = (DataResult.PartialResult)dataResult3.error().get();
                        String string2;
                        if (dataResult.result().isPresent()) {
                            Object var10000 = dataResult.result().get();
                            string2 = "Map entry '" + var10000 + "' : " + partialResult.message();
                        } else {
                            string2 = partialResult.message();
                        }

                        return string2;
                    });
                }

                if (!dataResult3.result().isPresent()) {
                    return DataResult.error(() -> {
                        return "Empty or invalid map contents are not allowed";
                    });
                }

                Pair<K, V> pair2 = (Pair)dataResult3.result().get();
                builder.put(pair2.getFirst(), pair2.getSecond());
            }

            Map<K, V> map = builder.build();
            return DataResult.success(map);
        }

        public <T> DataResult<Pair<Map<K, V>, T>> decode(DynamicOps<T> dynamicOps, T object) {
            return dynamicOps.getMap(object).setLifecycle(Lifecycle.stable()).flatMap((mapLike) -> {
                return this.decode(dynamicOps, mapLike);
            }).map((map) -> {
                return Pair.of(map, object);
            });
        }

        public <T> DataResult<T> encode(Map<K, V> map, DynamicOps<T> dynamicOps, T object) {
            return this.encode((Map)map, dynamicOps, (RecordBuilder)dynamicOps.mapBuilder()).build(object);
        }

        public String toString() {
            return "StrictUnboundedMapCodec[" + this.keyCodec + " -> " + this.elementCodec + "]";
        }

        public Codec<K> keyCodec() {
            return this.keyCodec;
        }

        public Codec<V> elementCodec() {
            return this.elementCodec;
        }
    }

    private static class RecursiveCodec<T> implements Codec<T> {
        private final Supplier<Codec<T>> wrapped;

        RecursiveCodec(Function<Codec<T>, Codec<T>> function) {
            this.wrapped = Suppliers.memoize(() -> {
                return (Codec)function.apply(this);
            });
        }

        public <S> DataResult<Pair<T, S>> decode(DynamicOps<S> dynamicOps, S object) {
            return ((Codec)this.wrapped.get()).decode(dynamicOps, object);
        }

        public <S> DataResult<S> encode(T object, DynamicOps<S> dynamicOps, S object2) {
            return ((Codec)this.wrapped.get()).encode(object, dynamicOps, object2);
        }

        public String toString() {
            return "RecursiveCodec[" + this.wrapped + "]";
        }
    }

    private static final class StrictOptionalFieldCodec<A> extends MapCodec<Optional<A>> {
        private final String name;
        private final Codec<A> elementCodec;

        public StrictOptionalFieldCodec(String string, Codec<A> codec) {
            this.name = string;
            this.elementCodec = codec;
        }

        public <T> DataResult<Optional<A>> decode(DynamicOps<T> dynamicOps, MapLike<T> mapLike) {
            T object = mapLike.get(this.name);
            return object == null ? DataResult.success(Optional.empty()) : this.elementCodec.parse(dynamicOps, object).map(Optional::of);
        }

        public <T> RecordBuilder<T> encode(Optional<A> optional, DynamicOps<T> dynamicOps, RecordBuilder<T> recordBuilder) {
            return optional.isPresent() ? recordBuilder.add(this.name, this.elementCodec.encodeStart(dynamicOps, optional.get())) : recordBuilder;
        }

        public <T> Stream<T> keys(DynamicOps<T> dynamicOps) {
            return Stream.of(dynamicOps.createString(this.name));
        }

        public boolean equals(Object object) {
            if (this == object) {
                return true;
            } else if (!(object instanceof StrictOptionalFieldCodec)) {
                return false;
            } else {
                StrictOptionalFieldCodec<?> strictOptionalFieldCodec = (StrictOptionalFieldCodec)object;
                return Objects.equals(this.name, strictOptionalFieldCodec.name) && Objects.equals(this.elementCodec, strictOptionalFieldCodec.elementCodec);
            }
        }

        public int hashCode() {
            return Objects.hash(new Object[]{this.name, this.elementCodec});
        }

        public String toString() {
            return "StrictOptionalFieldCodec[" + this.name + ": " + this.elementCodec + "]";
        }
    }

    public static record TagOrElementLocation(ResourceLocation id, boolean tag) {
        public TagOrElementLocation(ResourceLocation resourceLocation, boolean bl) {
            this.id = resourceLocation;
            this.tag = bl;
        }

        public String toString() {
            return this.decoratedId();
        }

        private String decoratedId() {
            return this.tag ? "#" + this.id : this.id.toString();
        }

        public ResourceLocation id() {
            return this.id;
        }

        public boolean tag() {
            return this.tag;
        }
    }
}


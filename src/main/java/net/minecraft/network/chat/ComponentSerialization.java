package net.minecraft.network.chat;

import com.mojang.datafixers.util.Either;
import com.mojang.datafixers.util.Function3;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.MapDecoder;
import com.mojang.serialization.MapEncoder;
import com.mojang.serialization.MapLike;
import com.mojang.serialization.RecordBuilder;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Iterator;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Stream;
import net.minecraft.network.chat.contents.KeybindContents;
import net.minecraft.network.chat.contents.NbtContents;
import net.minecraft.network.chat.contents.PlainTextContents;
import net.minecraft.network.chat.contents.ScoreContents;
import net.minecraft.network.chat.contents.SelectorContents;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.StringRepresentable;

public class ComponentSerialization {
    public static final Codec<Component> CODEC = ExtraCodecs.recursive(ComponentSerialization::createCodec);
    public static final Codec<Component> FLAT_CODEC;

    private static MutableComponent createFromList(List<Component> list) {
        MutableComponent mutableComponent = ((Component)list.get(0)).copy();

        for(int i = 1; i < list.size(); ++i) {
            mutableComponent.append((Component)list.get(i));
        }

        return mutableComponent;
    }

    public static <T extends StringRepresentable, E> MapCodec<E> createLegacyComponentMatcher(T[] stringRepresentables, Function<T, MapCodec<? extends E>> function, Function<E, T> function2) {
        MapCodec<E> mapCodec = new FuzzyCodec(Stream.of(stringRepresentables).map(function).toList(), (object) -> {
            return (MapEncoder)function.apply((StringRepresentable)function2.apply(object));
        });
        Codec<T> codec = StringRepresentable.fromValues(() -> {
            return stringRepresentables;
        });
        MapCodec<E> mapCodec2 = codec.dispatchMap(function2, (stringRepresentable) -> {
            return ((MapCodec)function.apply(stringRepresentable)).codec();
        });
        MapCodec<E> mapCodec3 = Codec.mapEither(mapCodec2, mapCodec).xmap((either) -> {
            return either.map((object) -> {
                return object;
            }, (object) -> {
                return object;
            });
        }, Either::right);
        return ExtraCodecs.orCompressed(mapCodec3, mapCodec2);
    }

    private static Codec<Component> createCodec(Codec<Component> codec) {
        ComponentContents.Type<?>[] types = new ComponentContents.Type[]{PlainTextContents.TYPE, TranslatableContents.TYPE, KeybindContents.TYPE, ScoreContents.TYPE, SelectorContents.TYPE, NbtContents.TYPE};
        MapCodec<ComponentContents> mapCodec = createLegacyComponentMatcher(types, ComponentContents.Type::codec, ComponentContents::type);
        Codec<Component> codec2 = RecordCodecBuilder.create((instance) -> {
            return instance.group(mapCodec.forGetter(Component::getContents), ExtraCodecs.strictOptionalField(ExtraCodecs.nonEmptyList(codec.listOf()), "extra", List.of()).forGetter(Component::getSiblings), Style.Serializer.MAP_CODEC.forGetter(Component::getStyle)).apply(instance, (Function3)(MutableComponent::new));
        });
        return Codec.either(Codec.either(Codec.STRING, ExtraCodecs.nonEmptyList(codec.listOf())), codec2).xmap((either) -> {
            return (Component)either.map((eitherx) -> {
                return (Component)eitherx.map(Component::literal, ComponentSerialization::createFromList);
            }, (component) -> {
                return component;
            });
        }, (component) -> {
            String string = component.tryCollapseToString();
            return string != null ? Either.left(Either.left(string)) : Either.right(component);
        });
    }

    static {
        FLAT_CODEC = ExtraCodecs.FLAT_JSON.flatXmap((jsonElement) -> {
            return CODEC.parse(JsonOps.INSTANCE, jsonElement);
        }, (component) -> {
            return CODEC.encodeStart(JsonOps.INSTANCE, component);
        });
    }

    private static class FuzzyCodec<T> extends MapCodec<T> {
        private final List<MapCodec<? extends T>> codecs;
        private final Function<T, MapEncoder<? extends T>> encoderGetter;

        public FuzzyCodec(List<MapCodec<? extends T>> list, Function<T, MapEncoder<? extends T>> function) {
            this.codecs = list;
            this.encoderGetter = function;
        }

        public <S> DataResult<T> decode(DynamicOps<S> dynamicOps, MapLike<S> mapLike) {
            Iterator var3 = this.codecs.iterator();

            DataResult dataResult;
            do {
                if (!var3.hasNext()) {
                    return DataResult.error(() -> {
                        return "No matching codec found";
                    });
                }

                MapDecoder<? extends T> mapDecoder = (MapDecoder)var3.next();
                dataResult = mapDecoder.decode(dynamicOps, mapLike);
            } while(!dataResult.result().isPresent());

            return dataResult;
        }

        public <S> RecordBuilder<S> encode(T object, DynamicOps<S> dynamicOps, RecordBuilder<S> recordBuilder) {
            MapEncoder<T> mapEncoder = (MapEncoder)this.encoderGetter.apply(object);
            return mapEncoder.encode(object, dynamicOps, recordBuilder);
        }

        public <S> Stream<S> keys(DynamicOps<S> dynamicOps) {
            return this.codecs.stream().flatMap((mapCodec) -> {
                return mapCodec.keys(dynamicOps);
            }).distinct();
        }

        public String toString() {
            return "FuzzyCodec[" + this.codecs + "]";
        }
    }
}


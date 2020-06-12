package net.minecraft.world.level.block.state;

import com.google.common.base.MoreObjects;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableSortedMap;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.UnmodifiableIterator;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.Decoder;
import com.mojang.serialization.Encoder;
import com.mojang.serialization.MapCodec;
import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraft.util.Codecs;
import net.minecraft.world.level.block.state.properties.Property;

public class StateDefinition<O, S extends StateHolder<O, S>> {
    private static final Pattern NAME_PATTERN = Pattern.compile("^[a-z0-9_]+$");
    private final O owner;
    private final ImmutableSortedMap<String, Property<?>> propertiesByName;
    private final ImmutableList<S> states;

    protected StateDefinition(Function<O, S> function, O object, Factory<O, S> factory, Map<String, Property<?>> map) {
        this.owner = object;
        this.propertiesByName = ImmutableSortedMap.copyOf(map);
        Supplier<S> supplier = () -> {
            return (StateHolder)function.apply(object);
        };
        MapCodec<S> mapCodec = MapCodec.of(Encoder.empty(), Decoder.unit(supplier));

        Map.Entry entry;
        for(UnmodifiableIterator var7 = this.propertiesByName.entrySet().iterator(); var7.hasNext(); mapCodec = appendPropertyCodec(mapCodec, supplier, (String)entry.getKey(), (Property)entry.getValue())) {
            entry = (Map.Entry)var7.next();
        }

        Map<Map<Property<?>, Comparable<?>>, S> map2 = Maps.newLinkedHashMap();
        List<S> list = Lists.newArrayList();
        Stream<List<Pair<Property<?>, Comparable<?>>>> stream = Stream.of(Collections.emptyList());

        Property property;
        for(UnmodifiableIterator var11 = this.propertiesByName.values().iterator(); var11.hasNext(); stream = stream.flatMap((listx) -> {
            return property.getPossibleValues().stream().map((comparable) -> {
                List<Pair<Property<?>, Comparable<?>>> list2 = Lists.newArrayList((Iterable)listx);
                list2.add(Pair.of(property, comparable));
                return list2;
            });
        })) {
            property = (Property)var11.next();
        }

        stream.forEach((list2) -> {
            ImmutableMap<Property<?>, Comparable<?>> immutableMap = (ImmutableMap)list2.stream().collect(ImmutableMap.toImmutableMap(Pair::getFirst, Pair::getSecond));
            S stateHolder = (StateHolder)factory.create(object, immutableMap, mapCodec);
            map2.put(immutableMap, stateHolder);
            list.add(stateHolder);
        });
        Iterator var13 = list.iterator();

        while(var13.hasNext()) {
            S stateHolder = (StateHolder)var13.next();
            stateHolder.populateNeighbours(map2);
        }

        this.states = ImmutableList.copyOf((Collection)list);
    }

    private static <S extends StateHolder<?, S>, T extends Comparable<T>> MapCodec<S> appendPropertyCodec(MapCodec<S> mapCodec, Supplier<S> supplier, String string, Property<T> property) {
        return Codec.mapPair(mapCodec, Codecs.setPartial(property.valueCodec().fieldOf(string), () -> {
            return property.value((StateHolder)supplier.get());
        })).xmap((pair) -> {
            return (StateHolder)((StateHolder)pair.getFirst()).setValue(property, ((Property.Value)pair.getSecond()).value());
        }, (stateHolder) -> {
            return Pair.of(stateHolder, property.value(stateHolder));
        });
    }

    public ImmutableList<S> getPossibleStates() {
        return this.states;
    }

    public S any() {
        return (StateHolder)this.states.get(0);
    }

    public O getOwner() {
        return this.owner;
    }

    public Collection<Property<?>> getProperties() {
        return this.propertiesByName.values();
    }

    public String toString() {
        return MoreObjects.toStringHelper((Object)this).add("block", this.owner).add("properties", this.propertiesByName.values().stream().map(Property::getName).collect(Collectors.toList())).toString();
    }

    @Nullable
    public Property<?> getProperty(String string) {
        return (Property)this.propertiesByName.get(string);
    }

    public static class Builder<O, S extends StateHolder<O, S>> {
        private final O owner;
        private final Map<String, Property<?>> properties = Maps.newHashMap();

        public Builder(O object) {
            this.owner = object;
        }

        public Builder<O, S> add(Property<?>... propertys) {
            Property[] var2 = propertys;
            int var3 = propertys.length;

            for(int var4 = 0; var4 < var3; ++var4) {
                Property<?> property = var2[var4];
                this.validateProperty(property);
                this.properties.put(property.getName(), property);
            }

            return this;
        }

        private <T extends Comparable<T>> void validateProperty(Property<T> property) {
            String string = property.getName();
            if (!StateDefinition.NAME_PATTERN.matcher(string).matches()) {
                throw new IllegalArgumentException(this.owner + " has invalidly named property: " + string);
            } else {
                Collection<T> collection = property.getPossibleValues();
                if (collection.size() <= 1) {
                    throw new IllegalArgumentException(this.owner + " attempted use property " + string + " with <= 1 possible values");
                } else {
                    Iterator var4 = collection.iterator();

                    String string2;
                    do {
                        if (!var4.hasNext()) {
                            if (this.properties.containsKey(string)) {
                                throw new IllegalArgumentException(this.owner + " has duplicate property: " + string);
                            }

                            return;
                        }

                        T comparable = (Comparable)var4.next();
                        string2 = property.getName(comparable);
                    } while(StateDefinition.NAME_PATTERN.matcher(string2).matches());

                    throw new IllegalArgumentException(this.owner + " has property: " + string + " with invalidly named value: " + string2);
                }
            }
        }

        public StateDefinition<O, S> create(Function<O, S> function, Factory<O, S> factory) {
            return new StateDefinition(function, this.owner, factory, this.properties);
        }
    }

    public interface Factory<O, S> {
        S create(O var1, ImmutableMap<Property<?>, Comparable<?>> var2, MapCodec<S> var3);
    }
}


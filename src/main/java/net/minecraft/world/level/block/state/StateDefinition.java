package net.minecraft.world.level.block.state;

import com.google.common.base.MoreObjects;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableSortedMap;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.UnmodifiableIterator;
import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraft.core.MapFiller;
import net.minecraft.world.level.block.state.properties.Property;

public class StateDefinition<O, S extends StateHolder<S>> {
    private static final Pattern NAME_PATTERN = Pattern.compile("^[a-z0-9_]+$");
    private final O owner;
    private final ImmutableSortedMap<String, Property<?>> propertiesByName;
    private final ImmutableList<S> states;

    protected <A extends AbstractStateHolder<O, S>> StateDefinition(O object, Factory<O, S, A> factory, Map<String, Property<?>> map) {
        this.owner = object;
        this.propertiesByName = ImmutableSortedMap.copyOf(map);
        Map<Map<Property<?>, Comparable<?>>, A> map2 = Maps.newLinkedHashMap();
        List<A> list = Lists.newArrayList();
        Stream<List<Comparable<?>>> stream = Stream.of(Collections.emptyList());

        Property property;
        for(UnmodifiableIterator var7 = this.propertiesByName.values().iterator(); var7.hasNext(); stream = stream.flatMap((listx) -> {
            return property.getPossibleValues().stream().map((comparable) -> {
                List<Comparable<?>> list2 = Lists.newArrayList((Iterable)listx);
                list2.add(comparable);
                return list2;
            });
        })) {
            property = (Property)var7.next();
        }

        stream.forEach((list2) -> {
            Map<Property<?>, Comparable<?>> map2x = MapFiller.linkedHashMapFrom(this.propertiesByName.values(), list2);
            A abstractStateHolder = factory.create(object, ImmutableMap.copyOf(map2x));
            map2.put(map2x, abstractStateHolder);
            list.add(abstractStateHolder);
        });
        Iterator var9 = list.iterator();

        while(var9.hasNext()) {
            A abstractStateHolder = (AbstractStateHolder)var9.next();
            abstractStateHolder.populateNeighbours(map2);
        }

        this.states = ImmutableList.copyOf((Iterable)list);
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

    public static class Builder<O, S extends StateHolder<S>> {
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

        public <A extends AbstractStateHolder<O, S>> StateDefinition<O, S> create(Factory<O, S, A> factory) {
            return new StateDefinition(this.owner, factory, this.properties);
        }
    }

    public interface Factory<O, S extends StateHolder<S>, A extends AbstractStateHolder<O, S>> {
        A create(O var1, ImmutableMap<Property<?>, Comparable<?>> var2);
    }
}


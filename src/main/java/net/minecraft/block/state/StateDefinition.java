package net.minecraft.block.state;

import com.google.common.base.Function;
import com.google.common.base.MoreObjects;
import com.google.common.collect.HashBasedTable;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableSortedMap;
import com.google.common.collect.ImmutableTable;
import com.google.common.collect.Iterables;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Table;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.regex.Pattern;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.state.property.Property;
import net.minecraft.util.IterableBuilder;
import net.minecraft.util.MapBuilder;

public class StateDefinition {
    private static final Pattern NAME_PATTERN = Pattern.compile("^[a-z0-9_]+$");
    private static final Function<Property<?>, String> PROPERTY_TO_STRING = new Function<Property<?>, String>() {
        @Nullable
        public String apply(@Nullable Property<?> property) {
            return property == null ? "<NULL>" : property.getName();
        }
    };
    private final Block block;
    private final ImmutableSortedMap<String, Property<?>> properties;
    private final ImmutableList<BlockState> states;

    public StateDefinition(Block block, Property<?>... propertys) {
        this.block = block;
        Map<String, Property<?>> map = Maps.newHashMap();

        for (Property<?> property : propertys) {
            validateProperty(block, property);
            map.put(property.getName(), property);
        }

        this.properties = ImmutableSortedMap.copyOf(map);
        Map<Map<Property<?>, Comparable<?>>, StateDefinition.BlockStateImpl> map2 = Maps.newLinkedHashMap();
        List<StateDefinition.BlockStateImpl> list = Lists.newArrayList();

        for (List<Comparable<?>> list2 : IterableBuilder.iterableIterableToListIterable(this.collectValues())) {
            Map<Property<?>, Comparable<?>> map3 = MapBuilder.linkedHashMap(this.properties.values(), list2);
            StateDefinition.BlockStateImpl blockStateImpl = new StateDefinition.BlockStateImpl(block, ImmutableMap.copyOf(map3));
            map2.put(map3, blockStateImpl);
            list.add(blockStateImpl);
        }

        for (StateDefinition.BlockStateImpl blockStateImpl2 : list) {
            blockStateImpl2.findNeighbors(map2);
        }

        this.states = ImmutableList.copyOf(list);
    }

    public static <T extends Comparable<T>> String validateProperty(Block block, Property<T> property) {
        String string = property.getName();
        if (!NAME_PATTERN.matcher(string).matches()) {
            throw new IllegalArgumentException("Block: " + block.getClass() + " has invalidly named property: " + string);
        }

        Collection<T> collection = property.values();
        if (collection.size() <= 1) {
            throw new IllegalArgumentException("Block: " + block.getClass() + " attempted use property " + string + " with <= 1 possible values");
        }

        for (T comparable : collection) {
            String string2 = property.getName(comparable);
            if (!NAME_PATTERN.matcher(string2).matches()) {
                throw new IllegalArgumentException("Block: " + block.getClass() + " has property: " + string + " with invalidly named value: " + string2);
            }
        }

        return string;
    }

    public ImmutableList<BlockState> all() {
        return this.states;
    }

    private List<Iterable<Comparable<?>>> collectValues() {
        List<Iterable<Comparable<?>>> list = Lists.newArrayList();

        for (Property<?> property : this.properties.values()) {
            list.add((Iterable<Comparable<?>>)property.values());
        }

        return list;
    }

    public BlockState any() {
        return this.states.get(0);
    }

    public Block getBlock() {
        return this.block;
    }

    public Collection<Property<?>> properties() {
        return this.properties.values();
    }

    @Override
    public String toString() {
        return MoreObjects.toStringHelper(this)
            .add("block", Block.REGISTRY.getKey(this.block))
            .add("properties", Iterables.transform(this.properties.values(), PROPERTY_TO_STRING))
            .toString();
    }

    @Nullable
    public Property<?> getProperty(String string) {
        return this.properties.get(string);
    }

    static final class BlockStateImpl extends AbstractBlockState {
        private final Block block;
        private final ImmutableMap<Property<?>, Comparable<?>> values;
        private ImmutableTable<Property<?>, Comparable<?>, BlockState> neighbors;

        private BlockStateImpl(Block block, ImmutableMap<Property<?>, Comparable<?>> immutableMap) {
            this.block = block;
            this.values = immutableMap;
        }

        @Override
        public Collection<Property<?>> properties() {
            return Collections.unmodifiableCollection(this.values.keySet());
        }

        @Environment(EnvType.CLIENT)
        @Override
        public <T extends Comparable<T>> boolean has(Property<T> property) {
            return this.values.containsKey(property);
        }

        @Override
        public <T extends Comparable<T>> T get(Property<T> property) {
            Comparable<?> comparable = this.values.get(property);
            if (comparable == null) {
                throw new IllegalArgumentException("Cannot get property " + property + " as it does not exist in " + this.block.stateDefinition());
            } else {
                return property.getType().cast(comparable);
            }
        }

        @Override
        public <T extends Comparable<T>, V extends T> BlockState set(Property<T> property, V comparable) {
            Comparable<?> comparable2 = this.values.get(property);
            if (comparable2 == null) {
                throw new IllegalArgumentException("Cannot set property " + property + " as it does not exist in " + this.block.stateDefinition());
            } else if (comparable2 == comparable) {
                return this;
            } else {
                BlockState blockState = (BlockState)this.neighbors.get(property, comparable);
                if (blockState == null) {
                    throw new IllegalArgumentException(
                        "Cannot set property "
                            + property
                            + " to "
                            + comparable
                            + " on block "
                            + Block.REGISTRY.getKey(this.block)
                            + ", it is not an allowed value"
                    );
                } else {
                    return blockState;
                }
            }
        }

        @Override
        public ImmutableMap<Property<?>, Comparable<?>> values() {
            return this.values;
        }

        @Override
        public Block getBlock() {
            return this.block;
        }

        @Override
        public boolean equals(Object object) {
            return this == object;
        }

        @Override
        public int hashCode() {
            return this.values.hashCode();
        }

        public void findNeighbors(Map<Map<Property<?>, Comparable<?>>, StateDefinition.BlockStateImpl> map) {
            if (this.neighbors != null) {
                throw new IllegalStateException();
            }

            Table<Property<?>, Comparable<?>, BlockState> table = HashBasedTable.create();

            for (Entry<Property<?>, Comparable<?>> entry : this.values.entrySet()) {
                Property<?> property = entry.getKey();

                for (Comparable<?> comparable : property.values()) {
                    if (comparable != entry.getValue()) {
                        table.put(property, comparable, map.get(this.getNeighborValues(property, comparable)));
                    }
                }
            }

            this.neighbors = ImmutableTable.copyOf(table);
        }

        private Map<Property<?>, Comparable<?>> getNeighborValues(Property<?> property, Comparable<?> comparable) {
            Map<Property<?>, Comparable<?>> map = Maps.newHashMap(this.values);
            map.put(property, comparable);
            return map;
        }
    }
}


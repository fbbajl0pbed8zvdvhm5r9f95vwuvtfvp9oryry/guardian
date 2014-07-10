package net.minecraft.block.state;

import com.google.common.base.Function;
import com.google.common.base.Joiner;
import com.google.common.base.Objects;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Iterables;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.block.Block;
import net.minecraft.block.state.property.Property;
import net.minecraft.util.IterableBuilder;
import net.minecraft.util.MapBuilder;

public class StateDefinition {
    private static final Joiner PROPERTY_JOINER = Joiner.on(", ");
    private static final Function PROPERTY_TO_STRING = new StateDefinition__36072184();
    private final Block block;
    private final ImmutableList properties;
    private final ImmutableList states;

    public StateDefinition(Block var1, Property... var2) {
        this.block = var1;
        Arrays.sort(var2, new StateDefinition__43238793(this));
        this.properties = ImmutableList.copyOf(var2);
        LinkedHashMap var3 = Maps.newLinkedHashMap();
        ArrayList var4 = Lists.newArrayList();

        for (List var7 : IterableBuilder.iterableIterableToListIterable(this.collectValues())) {
            Map var8 = MapBuilder.linkedHashMap(this.properties, var7);
            StateDefinition__BlockStateImpl var9 = new StateDefinition__BlockStateImpl(var1, ImmutableMap.copyOf(var8), null);
            var3.put(var8, var9);
            var4.add(var9);
        }

        for (StateDefinition__BlockStateImpl var11 : var4) {
            var11.findNeighbors(var3);
        }

        this.states = ImmutableList.copyOf(var4);
    }

    public ImmutableList all() {
        return this.states;
    }

    private List collectValues() {
        ArrayList var1 = Lists.newArrayList();

        for (int var2 = 0; var2 < this.properties.size(); var2++) {
            var1.add(((Property)this.properties.get(var2)).values());
        }

        return var1;
    }

    public BlockState any() {
        return (BlockState)this.states.get(0);
    }

    public Block getBlock() {
        return this.block;
    }

    public Collection properties() {
        return this.properties;
    }

    @Override
    public String toString() {
        return Objects.toStringHelper(this)
            .add("block", Block.REGISTRY.getKey(this.block))
            .add("properties", Iterables.transform(this.properties, PROPERTY_TO_STRING))
            .toString();
    }
}


package net.minecraft.state;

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
import net.minecraft.class_2234;
import net.minecraft.class_4679;
import net.minecraft.class_4680;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.state.property.Property;
import net.minecraft.util.CollectionBuilders;
import net.minecraft.util.collection.MapUtil;

public class StateManager {
    private static final Joiner JOINER = Joiner.on(", ");
    private static final Function PROPERTY_STRING_FUNCTION = new class_4679();
    private final Block parentBlock;
    private final ImmutableList properties;
    private final ImmutableList states;

    public StateManager(Block var1, Property... var2) {
        this.parentBlock = var1;
        Arrays.sort(var2, new class_4680(this));
        this.properties = ImmutableList.copyOf(var2);
        LinkedHashMap var3 = Maps.newLinkedHashMap();
        ArrayList var4 = Lists.newArrayList();

        for (List var7 : CollectionBuilders.method_10516(this.method_9033())) {
            Map var8 = MapUtil.createMap(this.properties, var7);
            class_2234 var9 = new class_2234(var1, ImmutableMap.copyOf(var8), null);
            var3.put(var8, var9);
            var4.add(var9);
        }

        for (class_2234 var11 : var4) {
            var11.method_9036(var3);
        }

        this.states = ImmutableList.copyOf(var4);
    }

    public ImmutableList getBlockStates() {
        return this.states;
    }

    private List method_9033() {
        ArrayList var1 = Lists.newArrayList();

        for (int var2 = 0; var2 < this.properties.size(); var2++) {
            var1.add(((Property)this.properties.get(var2)).getValues());
        }

        return var1;
    }

    public BlockState getDefaultState() {
        return (BlockState)this.states.get(0);
    }

    public Block getBlock() {
        return this.parentBlock;
    }

    public Collection getProperties() {
        return this.properties;
    }

    @Override
    public String toString() {
        return Objects.toStringHelper(this)
            .add("block", Block.REGISTRY.getIdentifier(this.parentBlock))
            .add("properties", Iterables.transform(this.properties, PROPERTY_STRING_FUNCTION))
            .toString();
    }
}


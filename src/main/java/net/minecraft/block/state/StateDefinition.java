package net.minecraft.block.state;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.block.Block;
import net.minecraft.block.state.property.Property;

public class StateDefinition {
    private final Block block;
    private final List properties;
    private final Map states = Maps.newLinkedHashMap();

    public StateDefinition(Block var1, Property... var2) {
        this.block = var1;
        this.properties = Lists.newArrayList(var2);
        Collections.sort(this.properties, new StateDefinition__43238793(this));
        this.build();
    }

    public Map all() {
        return this.states;
    }

    protected void build() {
        int[] var1 = new int[this.properties.size()];
        Comparable[][] var2 = new Comparable[this.properties.size()][];

        for (int var3 = 0; var3 < this.properties.size(); var3++) {
            Collection var4 = ((Property)this.properties.get(var3)).values();
            var2[var3] = var4.toArray(new Comparable[var4.size()]);
        }

        if (var1.length > 0) {
            do {
                StateDefinition__BlockStateImpl var10 = this.buildState(var1, var2);
                this.states.put(StateDefinition__BlockStateImpl.m_61803836(var10), var10);
            } while (this.cycleState(0, var1, var2));
        } else {
            StateDefinition__BlockStateImpl var11 = new StateDefinition__BlockStateImpl(this.block, Collections.emptyMap(), null);
            this.states.put(StateDefinition__BlockStateImpl.m_61803836(var11), var11);
        }

        for (BlockState var14 : this.states.values()) {
            for (Property var6 : this.properties) {
                for (Object var8 : var6.values()) {
                    if (var8 != var14.get(var6)) {
                        HashMap var9 = Maps.newHashMap(var14.values());
                        var9.put(var6, (Comparable)var8);
                        StateDefinition__BlockStateImpl.m_34553002(
                            (StateDefinition__BlockStateImpl)var14, var6, (Comparable)var8, (BlockState)this.states.get(var9)
                        );
                    }
                }
            }
        }

        for (BlockState var15 : this.states.values()) {
            StateDefinition__BlockStateImpl.m_96102574((StateDefinition__BlockStateImpl)var15);
        }
    }

    protected StateDefinition__BlockStateImpl buildState(int[] var1, Comparable[][] var2) {
        LinkedHashMap var3 = Maps.newLinkedHashMap();

        for (int var4 = 0; var4 < this.properties.size(); var4++) {
            var3.put(this.properties.get(var4), var2[var4][var1[var4]]);
        }

        return new StateDefinition__BlockStateImpl(this.block, var3, null);
    }

    protected boolean cycleState(int var1, int[] var2, Object[][] var3) {
        var2[var1]++;
        if (var2[var1] < var3[var1].length) {
            return true;
        }

        var2[var1] = 0;
        return var1 + 1 < var2.length && this.cycleState(var1 + 1, var2, var3);
    }

    public BlockState any() {
        return (BlockState)this.states.values().iterator().next();
    }

    public Block getBlock() {
        return this.block;
    }

    public Collection properties() {
        return Collections.unmodifiableCollection(this.properties);
    }
}


package net.minecraft.block.state;

import com.google.common.collect.Maps;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.state.property.Property;

public class StateDefinition {
    private final Block block;
    private final Property[] properties;
    private final Map states = Maps.newLinkedHashMap();

    public StateDefinition(Block var1, Property... var2) {
        this.block = var1;
        this.properties = var2;
        Arrays.sort(this.properties, new StateDefinition__43238793(this));
        this.build();
    }

    protected void build() {
        int[] var1 = new int[this.properties.length];
        Object[][] var2 = new Object[this.properties.length][];

        for (int var3 = 0; var3 < this.properties.length; var3++) {
            Collection var4 = this.properties[var3].values();
            var2[var3] = var4.toArray(new Object[var4.size()]);
        }

        if (var1.length > 0) {
            do {
                StateDefinition__BlockStateImpl var12 = this.buildState(var1, var2);
                this.states.put(StateDefinition__BlockStateImpl.m_61803836(var12), var12);
            } while (this.cycleState(0, var1, var2));
        } else {
            StateDefinition__BlockStateImpl var13 = new StateDefinition__BlockStateImpl(this.block, Collections.emptyMap(), null);
            this.states.put(StateDefinition__BlockStateImpl.m_61803836(var13), var13);
        }

        for (BlockState var15 : this.states.values()) {
            for (Property var8 : this.properties) {
                for (Object var10 : var8.values()) {
                    if (var10 != var15.get(var8)) {
                        HashMap var11 = Maps.newHashMap(var15.values());
                        var11.put(var8, var10);
                        StateDefinition__BlockStateImpl.m_34553002((StateDefinition__BlockStateImpl)var15, var8, var10, (BlockState)this.states.get(var11));
                    }
                }
            }
        }
    }

    protected StateDefinition__BlockStateImpl buildState(int[] var1, Object[][] var2) {
        LinkedHashMap var3 = Maps.newLinkedHashMap();

        for (int var4 = 0; var4 < this.properties.length; var4++) {
            var3.put(this.properties[var4], var2[var4][var1[var4]]);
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

    @Environment(EnvType.CLIENT)
    public BlockState get(Map var1) {
        return (BlockState)this.states.get(var1);
    }
}


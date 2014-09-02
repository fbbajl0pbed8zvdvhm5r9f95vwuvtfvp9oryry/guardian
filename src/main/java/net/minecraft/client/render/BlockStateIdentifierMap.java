package net.minecraft.client.render;

import com.google.common.collect.Maps;
import java.util.Map;
import java.util.Map.Entry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.client.util.ModelIdentifier;
import net.minecraft.state.property.Property;

@Environment(EnvType.CLIENT)
public abstract class BlockStateIdentifierMap implements BlockStateIdentifierMapAccess {
    protected Map map = Maps.newLinkedHashMap();

    public String getPropertyStateString(Map var1) {
        StringBuilder var2 = new StringBuilder();

        for (Entry var4 : var1.entrySet()) {
            if (var2.length() != 0) {
                var2.append(",");
            }

            Property var5 = (Property)var4.getKey();
            Comparable var6 = (Comparable)var4.getValue();
            var2.append(var5.getName());
            var2.append("=");
            var2.append(var5.name(var6));
        }

        if (var2.length() == 0) {
            var2.append("normal");
        }

        return var2.toString();
    }

    @Override
    public Map addBlock(Block var1) {
        for (BlockState var3 : var1.getStateManager().getBlockStates()) {
            this.map.put(var3, this.getBlockStateIdentifier(var3));
        }

        return this.map;
    }

    protected abstract ModelIdentifier getBlockStateIdentifier(BlockState state);
}


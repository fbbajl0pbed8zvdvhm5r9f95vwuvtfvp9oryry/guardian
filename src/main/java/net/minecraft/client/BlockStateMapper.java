package net.minecraft.client;

import com.google.common.base.Objects;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.client.render.BlockStateIdentifierMapAccess;

@Environment(EnvType.CLIENT)
public class BlockStateMapper {
    private Map blockMap = Maps.newIdentityHashMap();
    private Set blocks = Sets.newIdentityHashSet();

    public void putBlock(Block var1, BlockStateIdentifierMapAccess var2) {
        this.blockMap.put(var1, var2);
    }

    public void putBlocks(Block... var1) {
        Collections.addAll(this.blocks, var1);
    }

    public Map getBlockStateMap() {
        IdentityHashMap var1 = Maps.newIdentityHashMap();

        for (Block var3 : Block.REGISTRY) {
            if (!this.blocks.contains(var3)) {
                var1.putAll(((BlockStateIdentifierMapAccess)Objects.firstNonNull(this.blockMap.get(var3), new DefaultBlockStateMap())).addBlock(var3));
            }
        }

        return var1;
    }
}


package net.minecraft.client.resource.model;

import com.google.common.base.Objects;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import java.util.Collections;
import java.util.Map;
import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.resource.ModelIdentifier;

@Environment(EnvType.CLIENT)
public class BlockModels {
    private Map<Block, BlockModelProvider> providers = Maps.newIdentityHashMap();
    private Set<Block> custom = Sets.newIdentityHashSet();

    public void register(Block block, BlockModelProvider blockModelProvider) {
        this.providers.put(block, blockModelProvider);
    }

    public void register(Block... blocks) {
        Collections.addAll(this.custom, blocks);
    }

    public Map<BlockState, ModelIdentifier> provide() {
        Map<BlockState, ModelIdentifier> map = Maps.newIdentityHashMap();

        for (Block block : Block.REGISTRY) {
            if (!this.custom.contains(block)) {
                map.putAll(((BlockModelProvider)Objects.firstNonNull(this.providers.get(block), new SimpleBlockModelProvider())).provide(block));
            }
        }

        return map;
    }
}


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
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public class BlockModels {
    private final Map<Block, BlockModelProvider> providers = Maps.newIdentityHashMap();
    private final Set<Block> custom = Sets.newIdentityHashSet();

    public void register(Block block, BlockModelProvider blockModelProvider) {
        this.providers.put(block, blockModelProvider);
    }

    public void register(Block... blocks) {
        Collections.addAll(this.custom, blocks);
    }

    public Map<BlockState, ModelIdentifier> provide() {
        Map<BlockState, ModelIdentifier> map = Maps.newIdentityHashMap();

        for (Block block : Block.REGISTRY) {
            map.putAll(this.provide(block));
        }

        return map;
    }

    public Set<Identifier> getLocations(Block block) {
        if (this.custom.contains(block)) {
            return Collections.emptySet();
        }

        BlockModelProvider blockModelProvider = this.providers.get(block);
        if (blockModelProvider == null) {
            return Collections.singleton(Block.REGISTRY.getKey(block));
        }

        Set<Identifier> set = Sets.newHashSet();

        for (ModelIdentifier modelIdentifier : blockModelProvider.provide(block).values()) {
            set.add(new Identifier(modelIdentifier.getNamespace(), modelIdentifier.getPath()));
        }

        return set;
    }

    public Map<BlockState, ModelIdentifier> provide(Block block) {
        return this.custom.contains(block)
            ? Collections.emptyMap()
            : ((BlockModelProvider)Objects.firstNonNull(this.providers.get(block), new SimpleBlockModelProvider())).provide(block);
    }
}


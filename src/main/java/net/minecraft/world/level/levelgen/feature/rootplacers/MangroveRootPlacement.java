package net.minecraft.world.level.levelgen.feature.rootplacers;

import com.mojang.datafixers.util.Function6;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryCodecs;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;

public record MangroveRootPlacement(HolderSet<Block> canGrowThrough, HolderSet<Block> muddyRootsIn, BlockStateProvider muddyRootsProvider, int maxRootWidth, int maxRootLength, float randomSkewChance) {
    public static final Codec<MangroveRootPlacement> CODEC = RecordCodecBuilder.create((instance) -> {
        return instance.group(RegistryCodecs.homogeneousList(Registry.BLOCK_REGISTRY).fieldOf("can_grow_through").forGetter((mangroveRootPlacement) -> {
            return mangroveRootPlacement.canGrowThrough;
        }), RegistryCodecs.homogeneousList(Registry.BLOCK_REGISTRY).fieldOf("muddy_roots_in").forGetter((mangroveRootPlacement) -> {
            return mangroveRootPlacement.muddyRootsIn;
        }), BlockStateProvider.CODEC.fieldOf("muddy_roots_provider").forGetter((mangroveRootPlacement) -> {
            return mangroveRootPlacement.muddyRootsProvider;
        }), Codec.intRange(1, 12).fieldOf("max_root_width").forGetter((mangroveRootPlacement) -> {
            return mangroveRootPlacement.maxRootWidth;
        }), Codec.intRange(1, 64).fieldOf("max_root_length").forGetter((mangroveRootPlacement) -> {
            return mangroveRootPlacement.maxRootLength;
        }), Codec.floatRange(0.0F, 1.0F).fieldOf("random_skew_chance").forGetter((mangroveRootPlacement) -> {
            return mangroveRootPlacement.randomSkewChance;
        })).apply(instance, (Function6)(MangroveRootPlacement::new));
    });

    public MangroveRootPlacement(HolderSet<Block> holderSet, HolderSet<Block> holderSet2, BlockStateProvider blockStateProvider, int i, int j, float f) {
        this.canGrowThrough = holderSet;
        this.muddyRootsIn = holderSet2;
        this.muddyRootsProvider = blockStateProvider;
        this.maxRootWidth = i;
        this.maxRootLength = j;
        this.randomSkewChance = f;
    }

    public HolderSet<Block> canGrowThrough() {
        return this.canGrowThrough;
    }

    public HolderSet<Block> muddyRootsIn() {
        return this.muddyRootsIn;
    }

    public BlockStateProvider muddyRootsProvider() {
        return this.muddyRootsProvider;
    }

    public int maxRootWidth() {
        return this.maxRootWidth;
    }

    public int maxRootLength() {
        return this.maxRootLength;
    }

    public float randomSkewChance() {
        return this.randomSkewChance;
    }
}


package net.minecraft;

import com.mojang.serialization.Codec;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.registry.DynamicRegistryManager;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.BiomeKeys;
import net.minecraft.world.chunk.PaletteProvider;
import net.minecraft.world.chunk.PalettedContainer;
import net.minecraft.world.chunk.ReadableContainer;

public record class_11897(
    PaletteProvider<BlockState> blockStatesStrategy,
    BlockState defaultBlockState,
    Codec<PalettedContainer<BlockState>> blockStatesContainerCodec,
    PaletteProvider<RegistryEntry<Biome>> biomeStrategy,
    RegistryEntry<Biome> defaultBiome,
    Codec<ReadableContainer<RegistryEntry<Biome>>> biomeContainerCodec
) {
    public static class_11897 method_74159(DynamicRegistryManager dynamicRegistryManager) {
        PaletteProvider<BlockState> paletteProvider = PaletteProvider.method_74162(Block.STATE_IDS);
        BlockState blockState = Blocks.AIR.getDefaultState();
        Registry<Biome> registry = dynamicRegistryManager.getOrThrow(RegistryKeys.BIOME);
        PaletteProvider<RegistryEntry<Biome>> paletteProvider2 = PaletteProvider.method_74165(registry.getIndexedEntries());
        RegistryEntry.Reference<Biome> reference = registry.getOrThrow(BiomeKeys.PLAINS);
        return new class_11897(
            paletteProvider,
            blockState,
            PalettedContainer.createPalettedContainerCodec(BlockState.CODEC, paletteProvider, blockState),
            paletteProvider2,
            reference,
            PalettedContainer.createReadableContainerCodec(registry.getEntryCodec(), paletteProvider2, reference)
        );
    }

    public PalettedContainer<BlockState> method_74158() {
        return new PalettedContainer<>(this.defaultBlockState, this.blockStatesStrategy);
    }

    public PalettedContainer<RegistryEntry<Biome>> method_74160() {
        return new PalettedContainer<>(this.defaultBiome, this.biomeStrategy);
    }
}


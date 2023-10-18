package net.minecraft.data;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Collection;
import java.util.concurrent.CompletableFuture;
import java.util.function.BiFunction;
import java.util.stream.Collectors;
import joptsimple.OptionParser;
import joptsimple.OptionSet;
import joptsimple.OptionSpec;
import net.minecraft.SharedConstants;
import net.minecraft.Util;
import net.minecraft.WorldVersion;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.advancements.packs.VanillaAdvancementProvider;
import net.minecraft.data.info.BiomeParametersDumpReport;
import net.minecraft.data.info.BlockListReport;
import net.minecraft.data.info.CommandsReport;
import net.minecraft.data.info.RegistryDumpReport;
import net.minecraft.data.loot.packs.TradeRebalanceLootTableProvider;
import net.minecraft.data.loot.packs.UpdateOneTwentyOneLootTableProvider;
import net.minecraft.data.loot.packs.VanillaLootTableProvider;
import net.minecraft.data.metadata.PackMetadataGenerator;
import net.minecraft.data.models.ModelProvider;
import net.minecraft.data.recipes.packs.BundleRecipeProvider;
import net.minecraft.data.recipes.packs.UpdateOneTwentyOneRecipeProvider;
import net.minecraft.data.recipes.packs.VanillaRecipeProvider;
import net.minecraft.data.registries.RegistriesDatapackGenerator;
import net.minecraft.data.registries.UpdateOneTwentyOneRegistries;
import net.minecraft.data.registries.VanillaRegistries;
import net.minecraft.data.structures.NbtToSnbt;
import net.minecraft.data.structures.SnbtToNbt;
import net.minecraft.data.structures.StructureUpdater;
import net.minecraft.data.tags.BannerPatternTagsProvider;
import net.minecraft.data.tags.BiomeTagsProvider;
import net.minecraft.data.tags.CatVariantTagsProvider;
import net.minecraft.data.tags.DamageTypeTagsProvider;
import net.minecraft.data.tags.EntityTypeTagsProvider;
import net.minecraft.data.tags.FlatLevelGeneratorPresetTagsProvider;
import net.minecraft.data.tags.FluidTagsProvider;
import net.minecraft.data.tags.GameEventTagsProvider;
import net.minecraft.data.tags.InstrumentTagsProvider;
import net.minecraft.data.tags.PaintingVariantTagsProvider;
import net.minecraft.data.tags.PoiTypeTagsProvider;
import net.minecraft.data.tags.StructureTagsProvider;
import net.minecraft.data.tags.TagsProvider;
import net.minecraft.data.tags.TradeRebalanceStructureTagsProvider;
import net.minecraft.data.tags.UpdateOneTwentyOneBlockTagsProvider;
import net.minecraft.data.tags.UpdateOneTwentyOneItemTagsProvider;
import net.minecraft.data.tags.VanillaBlockTagsProvider;
import net.minecraft.data.tags.VanillaItemTagsProvider;
import net.minecraft.data.tags.WorldPresetTagsProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.obfuscate.DontObfuscate;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

public class Main {
    @DontObfuscate
    public static void main(String[] strings) throws IOException {
        SharedConstants.tryDetectVersion();
        OptionParser optionParser = new OptionParser();
        OptionSpec<Void> optionSpec = optionParser.accepts("help", "Show the help menu").forHelp();
        OptionSpec<Void> optionSpec2 = optionParser.accepts("server", "Include server generators");
        OptionSpec<Void> optionSpec3 = optionParser.accepts("client", "Include client generators");
        OptionSpec<Void> optionSpec4 = optionParser.accepts("dev", "Include development tools");
        OptionSpec<Void> optionSpec5 = optionParser.accepts("reports", "Include data reports");
        OptionSpec<Void> optionSpec6 = optionParser.accepts("validate", "Validate inputs");
        OptionSpec<Void> optionSpec7 = optionParser.accepts("all", "Include all generators");
        OptionSpec<String> optionSpec8 = optionParser.accepts("output", "Output folder").withRequiredArg().defaultsTo("generated");
        OptionSpec<String> optionSpec9 = optionParser.accepts("input", "Input folder").withRequiredArg();
        OptionSet optionSet = optionParser.parse(strings);
        if (!optionSet.has((OptionSpec)optionSpec) && optionSet.hasOptions()) {
            Path path = Paths.get((String)optionSpec8.value(optionSet));
            boolean bl = optionSet.has((OptionSpec)optionSpec7);
            boolean bl2 = bl || optionSet.has((OptionSpec)optionSpec3);
            boolean bl3 = bl || optionSet.has((OptionSpec)optionSpec2);
            boolean bl4 = bl || optionSet.has((OptionSpec)optionSpec4);
            boolean bl5 = bl || optionSet.has((OptionSpec)optionSpec5);
            boolean bl6 = bl || optionSet.has((OptionSpec)optionSpec6);
            DataGenerator dataGenerator = createStandardGenerator(path, (Collection)optionSet.valuesOf((OptionSpec)optionSpec9).stream().map((string) -> {
                return Paths.get(string);
            }).collect(Collectors.toList()), bl2, bl3, bl4, bl5, bl6, SharedConstants.getCurrentVersion(), true);
            dataGenerator.run();
        } else {
            optionParser.printHelpOn((OutputStream)System.out);
        }
    }

    private static <T extends DataProvider> DataProvider.Factory<T> bindRegistries(BiFunction<PackOutput, CompletableFuture<HolderLookup.Provider>, T> biFunction, CompletableFuture<HolderLookup.Provider> completableFuture) {
        return (packOutput) -> {
            return (DataProvider)biFunction.apply(packOutput, completableFuture);
        };
    }

    public static DataGenerator createStandardGenerator(Path path, Collection<Path> collection, boolean bl, boolean bl2, boolean bl3, boolean bl4, boolean bl5, WorldVersion worldVersion, boolean bl6) {
        DataGenerator dataGenerator = new DataGenerator(path, worldVersion, bl6);
        DataGenerator.PackGenerator packGenerator = dataGenerator.getVanillaPack(bl || bl2);
        packGenerator.addProvider((packOutput) -> {
            return (new SnbtToNbt(packOutput, collection)).addFilter(new StructureUpdater());
        });
        CompletableFuture<HolderLookup.Provider> completableFuture = CompletableFuture.supplyAsync(VanillaRegistries::createLookup, Util.backgroundExecutor());
        DataGenerator.PackGenerator packGenerator2 = dataGenerator.getVanillaPack(bl);
        packGenerator2.addProvider(ModelProvider::new);
        DataGenerator.PackGenerator packGenerator7 = dataGenerator.getVanillaPack(bl2);
        packGenerator7.addProvider(bindRegistries(RegistriesDatapackGenerator::new, completableFuture));
        packGenerator7.addProvider(bindRegistries(VanillaAdvancementProvider::create, completableFuture));
        packGenerator7.addProvider(VanillaLootTableProvider::create);
        packGenerator7.addProvider(VanillaRecipeProvider::new);
        TagsProvider<Block> tagsProvider = (TagsProvider)packGenerator7.addProvider(bindRegistries(VanillaBlockTagsProvider::new, completableFuture));
        TagsProvider<Item> tagsProvider2 = (TagsProvider)packGenerator7.addProvider((packOutput) -> {
            return new VanillaItemTagsProvider(packOutput, completableFuture, tagsProvider.contentsGetter());
        });
        packGenerator7.addProvider(bindRegistries(BannerPatternTagsProvider::new, completableFuture));
        packGenerator7.addProvider(bindRegistries(BiomeTagsProvider::new, completableFuture));
        packGenerator7.addProvider(bindRegistries(CatVariantTagsProvider::new, completableFuture));
        packGenerator7.addProvider(bindRegistries(DamageTypeTagsProvider::new, completableFuture));
        packGenerator7.addProvider(bindRegistries(EntityTypeTagsProvider::new, completableFuture));
        packGenerator7.addProvider(bindRegistries(FlatLevelGeneratorPresetTagsProvider::new, completableFuture));
        packGenerator7.addProvider(bindRegistries(FluidTagsProvider::new, completableFuture));
        packGenerator7.addProvider(bindRegistries(GameEventTagsProvider::new, completableFuture));
        packGenerator7.addProvider(bindRegistries(InstrumentTagsProvider::new, completableFuture));
        packGenerator7.addProvider(bindRegistries(PaintingVariantTagsProvider::new, completableFuture));
        packGenerator7.addProvider(bindRegistries(PoiTypeTagsProvider::new, completableFuture));
        packGenerator7.addProvider(bindRegistries(StructureTagsProvider::new, completableFuture));
        packGenerator7.addProvider(bindRegistries(WorldPresetTagsProvider::new, completableFuture));
        packGenerator7 = dataGenerator.getVanillaPack(bl3);
        packGenerator7.addProvider((packOutput) -> {
            return new NbtToSnbt(packOutput, collection);
        });
        packGenerator7 = dataGenerator.getVanillaPack(bl4);
        packGenerator7.addProvider(bindRegistries(BiomeParametersDumpReport::new, completableFuture));
        packGenerator7.addProvider(BlockListReport::new);
        packGenerator7.addProvider(bindRegistries(CommandsReport::new, completableFuture));
        packGenerator7.addProvider(RegistryDumpReport::new);
        packGenerator7 = dataGenerator.getBuiltinDatapack(bl2, "bundle");
        packGenerator7.addProvider(BundleRecipeProvider::new);
        packGenerator7.addProvider((packOutput) -> {
            return PackMetadataGenerator.forFeaturePack(packOutput, Component.translatable("dataPack.bundle.description"), FeatureFlagSet.of(FeatureFlags.BUNDLE));
        });
        packGenerator7 = dataGenerator.getBuiltinDatapack(bl2, "trade_rebalance");
        packGenerator7.addProvider((packOutput) -> {
            return PackMetadataGenerator.forFeaturePack(packOutput, Component.translatable("dataPack.trade_rebalance.description"), FeatureFlagSet.of(FeatureFlags.TRADE_REBALANCE));
        });
        packGenerator7.addProvider(TradeRebalanceLootTableProvider::create);
        packGenerator7.addProvider(bindRegistries(TradeRebalanceStructureTagsProvider::new, completableFuture));
        CompletableFuture<HolderLookup.Provider> completableFuture2 = UpdateOneTwentyOneRegistries.createLookup(completableFuture);
        DataGenerator.PackGenerator packGenerator8 = dataGenerator.getBuiltinDatapack(bl2, "update_1_21");
        packGenerator8.addProvider(UpdateOneTwentyOneRecipeProvider::new);
        TagsProvider<Block> tagsProvider3 = (TagsProvider)packGenerator8.addProvider((packOutput) -> {
            return new UpdateOneTwentyOneBlockTagsProvider(packOutput, completableFuture2, tagsProvider.contentsGetter());
        });
        packGenerator8.addProvider((packOutput) -> {
            return new UpdateOneTwentyOneItemTagsProvider(packOutput, completableFuture2, tagsProvider2.contentsGetter(), tagsProvider3.contentsGetter());
        });
        packGenerator8.addProvider(UpdateOneTwentyOneLootTableProvider::create);
        packGenerator8.addProvider(bindRegistries(RegistriesDatapackGenerator::new, completableFuture2));
        packGenerator8.addProvider((packOutput) -> {
            return PackMetadataGenerator.forFeaturePack(packOutput, Component.translatable("dataPack.update_1_21.description"), FeatureFlagSet.of(FeatureFlags.UPDATE_1_21));
        });
        return dataGenerator;
    }
}


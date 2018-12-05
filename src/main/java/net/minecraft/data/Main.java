package net.minecraft.data;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Collection;
import java.util.stream.Collectors;
import joptsimple.OptionParser;
import joptsimple.OptionSet;
import joptsimple.OptionSpec;
import net.minecraft.data.advancement.AdvancementsProvider;
import net.minecraft.data.recipe.RecipesProvider;
import net.minecraft.data.report.BlockListReport;
import net.minecraft.data.report.CommandSyntaxReport;
import net.minecraft.data.report.ItemListReport;
import net.minecraft.data.structure.NbtToSnbt;
import net.minecraft.data.structure.SnbtToNbt;
import net.minecraft.data.tag.BlockTagsProvider;
import net.minecraft.data.tag.FluidTagsProvider;
import net.minecraft.data.tag.ItemTagsProvider;
import net.minecraft.unmapped.C_01952875;
import net.minecraft.unmapped.C_25581073;
import net.minecraft.unmapped.C_60308303;

public class Main {
    public static void main(String[] strings) throws IOException {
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
        if (!optionSet.has(optionSpec) && optionSet.hasOptions()) {
            Path path = Paths.get(optionSpec8.value(optionSet));
            boolean bl = optionSet.has(optionSpec7);
            boolean bl2 = bl || optionSet.has(optionSpec3);
            boolean bl3 = bl || optionSet.has(optionSpec2);
            boolean bl4 = bl || optionSet.has(optionSpec4);
            boolean bl5 = bl || optionSet.has(optionSpec5);
            boolean bl6 = bl || optionSet.has(optionSpec6);
            DataGenerator dataGenerator = buildDataGenerator(
                path, optionSet.valuesOf(optionSpec9).stream().map(string -> Paths.get(string)).collect(Collectors.toList()), bl2, bl3, bl4, bl5, bl6
            );
            dataGenerator.run();
        } else {
            optionParser.printHelpOn(System.out);
        }
    }

    public static DataGenerator buildDataGenerator(Path path, Collection<Path> collection, boolean bl, boolean bl2, boolean bl3, boolean bl4, boolean bl5) {
        DataGenerator dataGenerator = new DataGenerator(path, collection);
        if (bl || bl2) {
            dataGenerator.addProvider(new SnbtToNbt(dataGenerator));
        }

        if (bl2) {
            dataGenerator.addProvider(new FluidTagsProvider(dataGenerator));
            dataGenerator.addProvider(new BlockTagsProvider(dataGenerator));
            dataGenerator.addProvider(new ItemTagsProvider(dataGenerator));
            dataGenerator.addProvider(new C_01952875(dataGenerator));
            dataGenerator.addProvider(new RecipesProvider(dataGenerator));
            dataGenerator.addProvider(new AdvancementsProvider(dataGenerator));
            dataGenerator.addProvider(new C_60308303(dataGenerator));
        }

        if (bl3) {
            dataGenerator.addProvider(new NbtToSnbt(dataGenerator));
        }

        if (bl4) {
            dataGenerator.addProvider(new BlockListReport(dataGenerator));
            dataGenerator.addProvider(new ItemListReport(dataGenerator));
            dataGenerator.addProvider(new CommandSyntaxReport(dataGenerator));
        }

        if (bl5) {
            dataGenerator.addProvider(new C_25581073(dataGenerator));
        }

        return dataGenerator;
    }
}


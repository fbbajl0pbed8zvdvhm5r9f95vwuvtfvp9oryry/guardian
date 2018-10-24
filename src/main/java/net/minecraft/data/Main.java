package net.minecraft.data;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Collection;
import java.util.stream.Collectors;
import joptsimple.AbstractOptionSpec;
import joptsimple.ArgumentAcceptingOptionSpec;
import joptsimple.OptionParser;
import joptsimple.OptionSet;
import joptsimple.OptionSpecBuilder;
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
import net.minecraft.unmapped.C_60308303;

public class Main {
    public static void main(String[] strings) throws IOException {
        OptionParser optionParser = new OptionParser();
        AbstractOptionSpec<Void> abstractOptionSpec = optionParser.accepts("help", "Show the help menu").forHelp();
        OptionSpecBuilder optionSpecBuilder = optionParser.accepts("server", "Include server generators");
        OptionSpecBuilder optionSpecBuilder2 = optionParser.accepts("client", "Include client generators");
        OptionSpecBuilder optionSpecBuilder3 = optionParser.accepts("dev", "Include development tools");
        OptionSpecBuilder optionSpecBuilder4 = optionParser.accepts("reports", "Include data reports");
        OptionSpecBuilder optionSpecBuilder5 = optionParser.accepts("all", "Include all generators");
        ArgumentAcceptingOptionSpec<String> argumentAcceptingOptionSpec = optionParser.accepts("output", "Output folder")
            .withRequiredArg()
            .defaultsTo("generated");
        ArgumentAcceptingOptionSpec<String> argumentAcceptingOptionSpec2 = optionParser.accepts("input", "Input folder").withRequiredArg();
        OptionSet optionSet = optionParser.parse(strings);
        if (!optionSet.has(abstractOptionSpec) && optionSet.hasOptions()) {
            Path path = Paths.get(argumentAcceptingOptionSpec.value(optionSet));
            boolean bl = optionSet.has(optionSpecBuilder2) || optionSet.has(optionSpecBuilder5);
            boolean bl2 = optionSet.has(optionSpecBuilder) || optionSet.has(optionSpecBuilder5);
            boolean bl3 = optionSet.has(optionSpecBuilder3) || optionSet.has(optionSpecBuilder5);
            boolean bl4 = optionSet.has(optionSpecBuilder4) || optionSet.has(optionSpecBuilder5);
            DataGenerator dataGenerator = buildDataGenerator(
                path,
                optionSet.valuesOf(argumentAcceptingOptionSpec2).stream().map(string -> Paths.get(string)).collect(Collectors.toList()),
                bl,
                bl2,
                bl3,
                bl4
            );
            dataGenerator.run();
        } else {
            optionParser.printHelpOn(System.out);
        }
    }

    public static DataGenerator buildDataGenerator(Path path, Collection<Path> collection, boolean bl, boolean bl2, boolean bl3, boolean bl4) {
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

        return dataGenerator;
    }
}


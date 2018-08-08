package net.minecraft.data.tag;

import java.nio.file.Path;
import net.minecraft.data.DataGenerator;
import net.minecraft.fluid.Fluid;
import net.minecraft.fluid.Fluids;
import net.minecraft.resource.Identifier;
import net.minecraft.tag.FluidTags;
import net.minecraft.tag.TagCollection;
import net.minecraft.util.registry.Registry;

public class FluidTagsProvider extends TagsProvider<Fluid> {
    public FluidTagsProvider(DataGenerator dataGenerator) {
        super(dataGenerator, Registry.FLUID);
    }

    @Override
    protected void addTags() {
        this.getBuilder(FluidTags.WATER).add(Fluids.WATER, Fluids.FLOWING_WATER);
        this.getBuilder(FluidTags.LAVA).add(Fluids.LAVA, Fluids.FLOWING_LAVA);
    }

    @Override
    protected Path getPath(Identifier identifier) {
        return this.generator.getOutput().resolve("data/" + identifier.getNamespace() + "/tags/fluids/" + identifier.getPath() + ".json");
    }

    @Override
    public String getName() {
        return "Fluid Tags";
    }

    @Override
    protected void useTags(TagCollection<Fluid> tagCollection) {
        FluidTags.reset(tagCollection);
    }
}


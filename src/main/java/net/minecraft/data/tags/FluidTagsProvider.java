package net.minecraft.data.tags;

import java.nio.file.Path;
import net.minecraft.core.Registry;
import net.minecraft.data.DataGenerator;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;

public class FluidTagsProvider extends TagsProvider<Fluid> {
    public FluidTagsProvider(DataGenerator dataGenerator) {
        super(dataGenerator, Registry.FLUID);
    }

    protected void addTags() {
        this.tag(FluidTags.WATER).add((Object[])(Fluids.WATER, Fluids.FLOWING_WATER));
        this.tag(FluidTags.LAVA).add((Object[])(Fluids.LAVA, Fluids.FLOWING_LAVA));
    }

    protected Path getPath(ResourceLocation resourceLocation) {
        Path var10000 = this.generator.getOutputFolder();
        String var10001 = resourceLocation.getNamespace();
        return var10000.resolve("data/" + var10001 + "/tags/fluids/" + resourceLocation.getPath() + ".json");
    }

    public String getName() {
        return "Fluid Tags";
    }
}


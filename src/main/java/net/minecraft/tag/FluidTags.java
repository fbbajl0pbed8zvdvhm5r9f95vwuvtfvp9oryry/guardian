package net.minecraft.tag;

import java.util.Collection;
import java.util.Optional;
import net.minecraft.fluid.Fluid;
import net.minecraft.resource.Identifier;

public class FluidTags {
    private static TagCollection<Fluid> all = new TagCollection<>(identifier -> Optional.empty(), "", false, "");
    private static int resetCount;
    public static final Tag<Fluid> WATER = register("water");
    public static final Tag<Fluid> LAVA = register("lava");

    public static void reset(TagCollection<Fluid> tagCollection) {
        all = tagCollection;
        resetCount++;
    }

    private static Tag<Fluid> register(String string) {
        return new FluidTags.FluidTag(new Identifier(string));
    }

    public static class FluidTag extends Tag<Fluid> {
        private int lastResetCount = -1;
        private Tag<Fluid> delegate;

        public FluidTag(Identifier identifier) {
            super(identifier);
        }

        public boolean contains(Fluid fluid) {
            if (this.lastResetCount != FluidTags.resetCount) {
                this.delegate = FluidTags.all.getOrEmpty(this.getId());
                this.lastResetCount = FluidTags.resetCount;
            }

            return this.delegate.contains(fluid);
        }

        @Override
        public Collection<Fluid> values() {
            if (this.lastResetCount != FluidTags.resetCount) {
                this.delegate = FluidTags.all.getOrEmpty(this.getId());
                this.lastResetCount = FluidTags.resetCount;
            }

            return this.delegate.values();
        }

        @Override
        public Collection<Tag.Entry<Fluid>> entries() {
            if (this.lastResetCount != FluidTags.resetCount) {
                this.delegate = FluidTags.all.getOrEmpty(this.getId());
                this.lastResetCount = FluidTags.resetCount;
            }

            return this.delegate.entries();
        }
    }
}


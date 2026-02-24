package net.minecraft.client.renderer;

import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.client.renderer.special.SpecialModelRenderers;
import net.minecraft.world.level.block.Block;
import org.jspecify.annotations.Nullable;

@Environment(EnvType.CLIENT)
public class SpecialBlockModelRenderer {
    public static final SpecialBlockModelRenderer EMPTY = new SpecialBlockModelRenderer(Map.of());
    private final Map<Block, SpecialModelRenderer<?>> renderers;

    public SpecialBlockModelRenderer(final Map<Block, SpecialModelRenderer<?>> renderers) {
        this.renderers = renderers;
    }

    public static SpecialBlockModelRenderer vanilla(final SpecialModelRenderer.BakingContext context) {
        return new SpecialBlockModelRenderer(SpecialModelRenderers.createBlockRenderers(context));
    }

    public @Nullable SpecialModelRenderer<?> getSpecialRenderer(final Block block) {
        return this.renderers.get(block);
    }
}


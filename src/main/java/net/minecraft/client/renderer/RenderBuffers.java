package net.minecraft.client.renderer;

import com.mojang.blaze3d.vertex.BufferBuilder;
import it.unimi.dsi.fastutil.objects.Object2ObjectLinkedOpenHashMap;
import java.util.SortedMap;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.Util;
import net.minecraft.client.resources.model.ModelBakery;

@Environment(EnvType.CLIENT)
public class RenderBuffers {
    private final SectionBufferBuilderPack fixedBufferPack = new SectionBufferBuilderPack();
    private final SortedMap<RenderType, BufferBuilder> fixedBuffers = Util.make(new Object2ObjectLinkedOpenHashMap<>(), fixedBuffersMap -> {
        fixedBuffersMap.put(Sheets.solidBlockSheet(), this.fixedBufferPack.builder(RenderType.solid()));
        fixedBuffersMap.put(Sheets.cutoutBlockSheet(), this.fixedBufferPack.builder(RenderType.cutout()));
        fixedBuffersMap.put(Sheets.bannerSheet(), this.fixedBufferPack.builder(RenderType.cutoutMipped()));
        fixedBuffersMap.put(Sheets.translucentCullBlockSheet(), this.fixedBufferPack.builder(RenderType.translucent()));
        put((Object2ObjectLinkedOpenHashMap<RenderType, BufferBuilder>)fixedBuffersMap, Sheets.shieldSheet());
        put((Object2ObjectLinkedOpenHashMap<RenderType, BufferBuilder>)fixedBuffersMap, Sheets.bedSheet());
        put((Object2ObjectLinkedOpenHashMap<RenderType, BufferBuilder>)fixedBuffersMap, Sheets.shulkerBoxSheet());
        put((Object2ObjectLinkedOpenHashMap<RenderType, BufferBuilder>)fixedBuffersMap, Sheets.signSheet());
        put((Object2ObjectLinkedOpenHashMap<RenderType, BufferBuilder>)fixedBuffersMap, Sheets.hangingSignSheet());
        put((Object2ObjectLinkedOpenHashMap<RenderType, BufferBuilder>)fixedBuffersMap, Sheets.chestSheet());
        put((Object2ObjectLinkedOpenHashMap<RenderType, BufferBuilder>)fixedBuffersMap, RenderType.translucentNoCrumbling());
        put((Object2ObjectLinkedOpenHashMap<RenderType, BufferBuilder>)fixedBuffersMap, RenderType.armorGlint());
        put((Object2ObjectLinkedOpenHashMap<RenderType, BufferBuilder>)fixedBuffersMap, RenderType.armorEntityGlint());
        put((Object2ObjectLinkedOpenHashMap<RenderType, BufferBuilder>)fixedBuffersMap, RenderType.glint());
        put((Object2ObjectLinkedOpenHashMap<RenderType, BufferBuilder>)fixedBuffersMap, RenderType.glintDirect());
        put((Object2ObjectLinkedOpenHashMap<RenderType, BufferBuilder>)fixedBuffersMap, RenderType.glintTranslucent());
        put((Object2ObjectLinkedOpenHashMap<RenderType, BufferBuilder>)fixedBuffersMap, RenderType.entityGlint());
        put((Object2ObjectLinkedOpenHashMap<RenderType, BufferBuilder>)fixedBuffersMap, RenderType.entityGlintDirect());
        put((Object2ObjectLinkedOpenHashMap<RenderType, BufferBuilder>)fixedBuffersMap, RenderType.waterMask());
        ModelBakery.DESTROY_TYPES.forEach(renderType -> put(fixedBuffersMap, renderType));
    });
    private final MultiBufferSource.BufferSource bufferSource = MultiBufferSource.immediateWithBuffers(this.fixedBuffers, new BufferBuilder(256));
    private final MultiBufferSource.BufferSource crumblingBufferSource = MultiBufferSource.immediate(new BufferBuilder(256));
    private final OutlineBufferSource outlineBufferSource = new OutlineBufferSource(this.bufferSource);

    private static void put(Object2ObjectLinkedOpenHashMap<RenderType, BufferBuilder> mapBuilders, RenderType renderType) {
        mapBuilders.put(renderType, new BufferBuilder(renderType.bufferSize()));
    }

    public SectionBufferBuilderPack fixedBufferPack() {
        return this.fixedBufferPack;
    }

    public MultiBufferSource.BufferSource bufferSource() {
        return this.bufferSource;
    }

    public MultiBufferSource.BufferSource crumblingBufferSource() {
        return this.crumblingBufferSource;
    }

    public OutlineBufferSource outlineBufferSource() {
        return this.outlineBufferSource;
    }
}


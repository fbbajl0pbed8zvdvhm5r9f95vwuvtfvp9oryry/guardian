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
    private final SectionBufferBuilderPool sectionBufferPool;
    private final MultiBufferSource.BufferSource bufferSource;
    private final MultiBufferSource.BufferSource crumblingBufferSource;
    private final OutlineBufferSource outlineBufferSource;

    public RenderBuffers(int bufferCount) {
        this.sectionBufferPool = SectionBufferBuilderPool.allocate(bufferCount);
        SortedMap<RenderType, BufferBuilder> sortedMap = Util.make(new Object2ObjectLinkedOpenHashMap<>(), fixedBuffersMap -> {
            fixedBuffersMap.put(Sheets.solidBlockSheet(), this.fixedBufferPack.builder(RenderType.solid()));
            fixedBuffersMap.put(Sheets.cutoutBlockSheet(), this.fixedBufferPack.builder(RenderType.cutout()));
            fixedBuffersMap.put(Sheets.bannerSheet(), this.fixedBufferPack.builder(RenderType.cutoutMipped()));
            fixedBuffersMap.put(Sheets.translucentCullBlockSheet(), this.fixedBufferPack.builder(RenderType.translucent()));
            put((Object2ObjectLinkedOpenHashMap<RenderType, BufferBuilder>)fixedBuffersMap, Sheets.shieldSheet());
            put((Object2ObjectLinkedOpenHashMap<RenderType, BufferBuilder>)fixedBuffersMap, Sheets.bedSheet());
            put((Object2ObjectLinkedOpenHashMap<RenderType, BufferBuilder>)fixedBuffersMap, Sheets.shulkerBoxSheet());
            put((Object2ObjectLinkedOpenHashMap<RenderType, BufferBuilder>)fixedBuffersMap, Sheets.signSheet());
            put((Object2ObjectLinkedOpenHashMap<RenderType, BufferBuilder>)fixedBuffersMap, Sheets.hangingSignSheet());
            fixedBuffersMap.put(Sheets.chestSheet(), new BufferBuilder(786432));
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
        this.crumblingBufferSource = MultiBufferSource.immediate(new BufferBuilder(1536));
        this.bufferSource = MultiBufferSource.immediateWithBuffers(sortedMap, new BufferBuilder(786432));
        this.outlineBufferSource = new OutlineBufferSource(this.bufferSource);
    }

    private static void put(Object2ObjectLinkedOpenHashMap<RenderType, BufferBuilder> mapBuilders, RenderType renderType) {
        mapBuilders.put(renderType, new BufferBuilder(renderType.bufferSize()));
    }

    public SectionBufferBuilderPack fixedBufferPack() {
        return this.fixedBufferPack;
    }

    public SectionBufferBuilderPool sectionBufferPool() {
        return this.sectionBufferPool;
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


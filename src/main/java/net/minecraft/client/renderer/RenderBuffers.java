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
    private final ChunkBufferBuilderPack fixedBufferPack = new ChunkBufferBuilderPack();
    private final SortedMap<RenderType, BufferBuilder> fixedBuffers = Util.make(new Object2ObjectLinkedOpenHashMap<>(), fixedBuffersMap -> {
        fixedBuffersMap.put(Sheets.solidBlockSheet(), this.fixedBufferPack.builder(RenderType.solid()));
        fixedBuffersMap.put(Sheets.cutoutBlockSheet(), this.fixedBufferPack.builder(RenderType.cutout()));
        fixedBuffersMap.put(Sheets.bannerSheet(), this.fixedBufferPack.builder(RenderType.cutoutMipped()));
        fixedBuffersMap.put(Sheets.translucentCullBlockSheet(), this.fixedBufferPack.builder(RenderType.translucent()));
        put(fixedBuffersMap, Sheets.shieldSheet());
        put(fixedBuffersMap, Sheets.bedSheet());
        put(fixedBuffersMap, Sheets.shulkerBoxSheet());
        put(fixedBuffersMap, Sheets.signSheet());
        put(fixedBuffersMap, Sheets.hangingSignSheet());
        put(fixedBuffersMap, Sheets.chestSheet());
        put(fixedBuffersMap, RenderType.translucentNoCrumbling());
        put(fixedBuffersMap, RenderType.armorGlint());
        put(fixedBuffersMap, RenderType.armorEntityGlint());
        put(fixedBuffersMap, RenderType.glint());
        put(fixedBuffersMap, RenderType.glintDirect());
        put(fixedBuffersMap, RenderType.glintTranslucent());
        put(fixedBuffersMap, RenderType.entityGlint());
        put(fixedBuffersMap, RenderType.entityGlintDirect());
        put(fixedBuffersMap, RenderType.waterMask());
        ModelBakery.DESTROY_TYPES.forEach(renderType -> put(fixedBuffersMap, renderType));
    });
    private final MultiBufferSource.BufferSource bufferSource = MultiBufferSource.immediateWithBuffers(this.fixedBuffers, new BufferBuilder(256));
    private final MultiBufferSource.BufferSource crumblingBufferSource = MultiBufferSource.immediate(new BufferBuilder(256));
    private final OutlineBufferSource outlineBufferSource = new OutlineBufferSource(this.bufferSource);

    private static void put(Object2ObjectLinkedOpenHashMap<RenderType, BufferBuilder> mapBuilders, RenderType renderType) {
        mapBuilders.put(renderType, new BufferBuilder(renderType.bufferSize()));
    }

    public ChunkBufferBuilderPack fixedBufferPack() {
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


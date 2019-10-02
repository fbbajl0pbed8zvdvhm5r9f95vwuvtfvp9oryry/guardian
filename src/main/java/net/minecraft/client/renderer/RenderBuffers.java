package net.minecraft.client.renderer;

import com.mojang.blaze3d.vertex.BufferBuilder;
import it.unimi.dsi.fastutil.objects.Object2ObjectLinkedOpenHashMap;
import java.util.Iterator;
import java.util.SortedMap;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.Util;

@Environment(EnvType.CLIENT)
public class RenderBuffers {
    private final ChunkBufferBuilderPack fixedBufferPack = new ChunkBufferBuilderPack();
    private final SortedMap<RenderType, BufferBuilder> fixedBuffers = (SortedMap)Util.make(new Object2ObjectLinkedOpenHashMap(), (object2ObjectLinkedOpenHashMap) -> {
        Iterator var2 = RenderType.chunkBufferLayers().iterator();

        while(var2.hasNext()) {
            RenderType renderType = (RenderType)var2.next();
            object2ObjectLinkedOpenHashMap.put(renderType, this.fixedBufferPack.builder(renderType));
        }

        object2ObjectLinkedOpenHashMap.put(RenderType.TRANSLUCENT_NO_CRUMBLING, new BufferBuilder(RenderType.TRANSLUCENT_NO_CRUMBLING.bufferSize()));
        object2ObjectLinkedOpenHashMap.put(RenderType.GLINT, new BufferBuilder(RenderType.GLINT.bufferSize()));
        object2ObjectLinkedOpenHashMap.put(RenderType.ENTITY_GLINT, new BufferBuilder(RenderType.ENTITY_GLINT.bufferSize()));
        object2ObjectLinkedOpenHashMap.put(RenderType.WATER_MASK, new BufferBuilder(RenderType.WATER_MASK.bufferSize()));
    });
    private final MultiBufferSource.BufferSource bufferSource;
    private final MultiBufferSource.BufferSource effectBufferSource;
    private final OutlineBufferSource outlineBufferSource;

    public RenderBuffers() {
        this.bufferSource = MultiBufferSource.immediateWithBuffers(this.fixedBuffers, new BufferBuilder(256));
        this.effectBufferSource = MultiBufferSource.immediate(new BufferBuilder(256));
        this.outlineBufferSource = new OutlineBufferSource(this.bufferSource);
    }

    public ChunkBufferBuilderPack fixedBufferPack() {
        return this.fixedBufferPack;
    }

    public MultiBufferSource.BufferSource bufferSource() {
        return this.bufferSource;
    }

    public MultiBufferSource.BufferSource effectBufferSource() {
        return this.effectBufferSource;
    }

    public OutlineBufferSource outlineBufferSource() {
        return this.outlineBufferSource;
    }
}


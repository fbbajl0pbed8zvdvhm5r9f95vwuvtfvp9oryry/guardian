package net.minecraft.client.resource;

import com.google.common.collect.Sets;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resource.metadata.AnimationFrameResourceMetadata;

@Environment(EnvType.CLIENT)
public class AnimationMetadata implements ResourceMetadataProvider {
    private final List metadataList;
    private final int width;
    private final int height;
    private final int time;
    private final boolean interpolate;

    public AnimationMetadata(List var1, int var2, int var3, int var4, boolean var5) {
        this.metadataList = var1;
        this.width = var2;
        this.height = var3;
        this.time = var4;
        this.interpolate = var5;
    }

    public int getHeight() {
        return this.height;
    }

    public int getWidth() {
        return this.width;
    }

    public int getMetadataListSize() {
        return this.metadataList.size();
    }

    public int getTime() {
        return this.time;
    }

    public boolean shouldInterpolate() {
        return this.interpolate;
    }

    private AnimationFrameResourceMetadata get(int var1) {
        return (AnimationFrameResourceMetadata)this.metadataList.get(var1);
    }

    public int getTime(int var1) {
        AnimationFrameResourceMetadata var2 = this.get(var1);
        return var2.usesDefaultFrameTime() ? this.time : var2.getTime();
    }

    public boolean method_5964(int var1) {
        return !((AnimationFrameResourceMetadata)this.metadataList.get(var1)).usesDefaultFrameTime();
    }

    public int getIndex(int var1) {
        return ((AnimationFrameResourceMetadata)this.metadataList.get(var1)).getIndex();
    }

    public Set getIndices() {
        HashSet var1 = Sets.newHashSet();

        for (AnimationFrameResourceMetadata var3 : this.metadataList) {
            var1.add(var3.getIndex());
        }

        return var1;
    }
}


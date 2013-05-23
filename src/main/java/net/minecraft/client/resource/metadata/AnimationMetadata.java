package net.minecraft.client.resource.metadata;

import com.google.common.base.Splitter;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class AnimationMetadata {
    private static final Splitter COMMA_SPLITTER = Splitter.on(',').omitEmptyStrings();
    private List frames;

    public int getFrameCount() {
        return this.frames.size();
    }

    public int getFrameTime(int var1) {
        return AnimationMetadata__AnimationFrame.m_3940289((AnimationMetadata__AnimationFrame)this.frames.get(var1));
    }

    public int getFrameIndex(int var1) {
        return AnimationMetadata__AnimationFrame.m_9811046((AnimationMetadata__AnimationFrame)this.frames.get(var1));
    }
}


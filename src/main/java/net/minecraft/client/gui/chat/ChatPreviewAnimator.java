package net.minecraft.client.gui.chat;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.chat.Component;

@Environment(EnvType.CLIENT)
public class ChatPreviewAnimator {
    private static final long FADE_DURATION = 200L;
    @Nullable
    private Component residualPreview;
    private long fadeTime;
    private long lastTime;

    public void reset(long lastTime) {
        this.residualPreview = null;
        this.fadeTime = 0L;
        this.lastTime = lastTime;
    }

    public ChatPreviewAnimator.State get(long millis, @Nullable Component preview) {
        long l = millis - this.lastTime;
        this.lastTime = millis;
        return preview != null ? this.getEnabled(l, preview) : this.getDisabled(l);
    }

    private ChatPreviewAnimator.State getEnabled(long residualPreview, Component preview) {
        this.residualPreview = preview;
        if (this.fadeTime < 200L) {
            this.fadeTime = Math.min(this.fadeTime + residualPreview, 200L);
        }

        return new ChatPreviewAnimator.State(preview, alpha(this.fadeTime));
    }

    private ChatPreviewAnimator.State getDisabled(long l) {
        if (this.fadeTime > 0L) {
            this.fadeTime = Math.max(this.fadeTime - l, 0L);
        }

        return this.fadeTime > 0L ? new ChatPreviewAnimator.State(this.residualPreview, alpha(this.fadeTime)) : ChatPreviewAnimator.State.DISABLED;
    }

    private static float alpha(long fadeTime) {
        return (float)fadeTime / 200.0F;
    }

    @Environment(EnvType.CLIENT)
    public record State(@Nullable Component preview, float alpha) {
        public static final ChatPreviewAnimator.State DISABLED = new ChatPreviewAnimator.State(null, 0.0F);
    }
}


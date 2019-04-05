package net.minecraft.realms;

import com.google.common.util.concurrent.RateLimiter;
import java.time.Duration;
import java.util.concurrent.atomic.AtomicReference;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.chat.NarratorChatListener;
import net.minecraft.text.LiteralText;
import net.minecraft.text.MessageType;

@Environment(EnvType.CLIENT)
class RepeatedNarrator {
    final Duration repeatDelay;
    private final float permitsPerSecond;
    final AtomicReference<RepeatedNarrator.a> params;

    public RepeatedNarrator(Duration duration) {
        this.repeatDelay = duration;
        this.params = new AtomicReference<>();
        float f = (float)duration.toMillis() / 1000.0F;
        this.permitsPerSecond = 1.0F / f;
    }

    public void narrate(String string) {
        RepeatedNarrator.a lvt2 = this.params
            .updateAndGet(
                lvt2x -> lvt2x != null && string.equals(lvt2x.f_6251060) ? lvt2x : new RepeatedNarrator.a(string, RateLimiter.create(this.permitsPerSecond))
            );
        if (lvt2.f_1035948.tryAcquire(1)) {
            NarratorChatListener narratorChatListener = NarratorChatListener.INSTANCE;
            narratorChatListener.handle(MessageType.SYSTEM, new LiteralText(string));
        }
    }

    @Environment(EnvType.CLIENT)
    static class a {
        String f_6251060;
        RateLimiter f_1035948;

        a(String string, RateLimiter rateLimiter) {
            this.f_6251060 = string;
            this.f_1035948 = rateLimiter;
        }
    }
}


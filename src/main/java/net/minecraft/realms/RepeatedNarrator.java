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
    final Duration f_50895645;
    private final float f_02450140;
    final AtomicReference<RepeatedNarrator.C_16019863> f_53908473;

    public RepeatedNarrator(Duration duration) {
        this.f_50895645 = duration;
        this.f_53908473 = new AtomicReference<>();
        float f = (float)duration.toMillis() / 1000.0F;
        this.f_02450140 = 1.0F / f;
    }

    public void m_64361479(String string) {
        RepeatedNarrator.C_16019863 c_16019863 = this.f_53908473
            .updateAndGet(
                c_16019863x -> c_16019863x != null && string.equals(c_16019863x.f_10774678)
                    ? c_16019863x
                    : new RepeatedNarrator.C_16019863(string, RateLimiter.create(this.f_02450140))
            );
        if (c_16019863.f_41624410.tryAcquire(1)) {
            NarratorChatListener narratorChatListener = NarratorChatListener.INSTANCE;
            narratorChatListener.handle(MessageType.SYSTEM, new LiteralText(string));
        }
    }

    @Environment(EnvType.CLIENT)
    static class C_16019863 {
        String f_10774678;
        RateLimiter f_41624410;

        C_16019863(String string, RateLimiter rateLimiter) {
            this.f_10774678 = string;
            this.f_41624410 = rateLimiter;
        }
    }
}


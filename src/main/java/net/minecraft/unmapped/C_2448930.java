package net.minecraft.unmapped;

import com.mojang.bridge.Bridge;
import com.mojang.bridge.game.GameSession;
import com.mojang.bridge.game.GameVersion;
import com.mojang.bridge.game.Language;
import com.mojang.bridge.game.PerformanceMetrics;
import com.mojang.bridge.game.RunningGame;
import com.mojang.bridge.launcher.Launcher;
import com.mojang.bridge.launcher.SessionEventListener;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.SharedConstants;
import net.minecraft.client.FrameTimeLogger;
import net.minecraft.client.Minecraft;
import net.minecraft.client.world.ClientWorld;

@Environment(EnvType.CLIENT)
public class C_2448930 implements RunningGame {
    private final Minecraft f_7938880;
    @Nullable
    private final Launcher f_8242665;
    private SessionEventListener f_0607472 = SessionEventListener.NONE;

    public C_2448930(Minecraft minecraft) {
        this.f_7938880 = minecraft;
        this.f_8242665 = Bridge.getLauncher();
        if (this.f_8242665 != null) {
            this.f_8242665.registerGame(this);
        }
    }

    @Override
    public GameVersion getVersion() {
        return SharedConstants.m_0171173();
    }

    @Override
    public Language getSelectedLanguage() {
        return this.f_7938880.getLanguageManager().getLanguage();
    }

    @Nullable
    @Override
    public GameSession getCurrentSession() {
        ClientWorld clientWorld = this.f_7938880.world;
        return clientWorld == null ? null : new C_4524010(clientWorld, this.f_7938880.player, this.f_7938880.player.networkHandler);
    }

    @Override
    public PerformanceMetrics getPerformanceMetrics() {
        FrameTimeLogger frameTimeLogger = this.f_7938880.getFrameTimeLogger();
        long l = 2147483647L;
        long m = -2147483648L;
        long n = 0L;

        for (long o : frameTimeLogger.getFrameTimes()) {
            l = Math.min(l, o);
            m = Math.max(m, o);
            n += o;
        }

        return new C_2448930.C_0498241((int)l, (int)m, (int)(n / frameTimeLogger.getFrameTimes().length), frameTimeLogger.getFrameTimes().length);
    }

    @Override
    public void setSessionEventListener(SessionEventListener sessionEventListener) {
        this.f_0607472 = sessionEventListener;
    }

    public void m_4565421() {
        this.f_0607472.onStartGameSession(this.getCurrentSession());
    }

    public void m_8644879() {
        this.f_0607472.onLeaveGameSession(this.getCurrentSession());
    }

    @Environment(EnvType.CLIENT)
    static class C_0498241 implements PerformanceMetrics {
        private final int f_3054188;
        private final int f_1795822;
        private final int f_5498831;
        private final int f_0013312;

        public C_0498241(int i, int j, int k, int l) {
            this.f_3054188 = i;
            this.f_1795822 = j;
            this.f_5498831 = k;
            this.f_0013312 = l;
        }

        @Override
        public int getMinTime() {
            return this.f_3054188;
        }

        @Override
        public int getMaxTime() {
            return this.f_1795822;
        }

        @Override
        public int getAverageTime() {
            return this.f_5498831;
        }

        @Override
        public int getSampleCount() {
            return this.f_0013312;
        }
    }
}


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
public class C_56360206 implements RunningGame {
    private final Minecraft f_85112021;
    @Nullable
    private final Launcher f_15519248;
    private SessionEventListener f_03872991 = SessionEventListener.NONE;

    public C_56360206(Minecraft minecraft) {
        this.f_85112021 = minecraft;
        this.f_15519248 = Bridge.getLauncher();
        if (this.f_15519248 != null) {
            this.f_15519248.registerGame(this);
        }
    }

    @Override
    public GameVersion getVersion() {
        return SharedConstants.m_66841122();
    }

    @Override
    public Language getSelectedLanguage() {
        return this.f_85112021.getLanguageManager().getLanguage();
    }

    @Nullable
    @Override
    public GameSession getCurrentSession() {
        ClientWorld clientWorld = this.f_85112021.world;
        return clientWorld == null ? null : new C_79467582(clientWorld, this.f_85112021.player, this.f_85112021.player.networkHandler);
    }

    @Override
    public PerformanceMetrics getPerformanceMetrics() {
        FrameTimeLogger frameTimeLogger = this.f_85112021.getFrameTimeLogger();
        long l = 2147483647L;
        long m = -2147483648L;
        long n = 0L;

        for (long o : frameTimeLogger.getFrameTimes()) {
            l = Math.min(l, o);
            m = Math.max(m, o);
            n += o;
        }

        return new C_56360206.C_86000122((int)l, (int)m, (int)(n / frameTimeLogger.getFrameTimes().length), frameTimeLogger.getFrameTimes().length);
    }

    @Override
    public void setSessionEventListener(SessionEventListener sessionEventListener) {
        this.f_03872991 = sessionEventListener;
    }

    public void m_88036444() {
        this.f_03872991.onStartGameSession(this.getCurrentSession());
    }

    public void m_87511964() {
        this.f_03872991.onLeaveGameSession(this.getCurrentSession());
    }

    @Environment(EnvType.CLIENT)
    static class C_86000122 implements PerformanceMetrics {
        private final int f_34577514;
        private final int f_73463851;
        private final int f_57972164;
        private final int f_32571829;

        public C_86000122(int i, int j, int k, int l) {
            this.f_34577514 = i;
            this.f_73463851 = j;
            this.f_57972164 = k;
            this.f_32571829 = l;
        }

        @Override
        public int getMinTime() {
            return this.f_34577514;
        }

        @Override
        public int getMaxTime() {
            return this.f_73463851;
        }

        @Override
        public int getAverageTime() {
            return this.f_57972164;
        }

        @Override
        public int getSampleCount() {
            return this.f_32571829;
        }
    }
}


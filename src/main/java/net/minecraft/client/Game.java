package net.minecraft.client;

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
import net.minecraft.client.multiplayer.MultiPlayerLevel;
import net.minecraft.util.FrameTimer;

@Environment(EnvType.CLIENT)
public class Game implements RunningGame {
    private final Minecraft minecraft;
    @Nullable
    private final Launcher launcher;
    private SessionEventListener listener;

    public Game(Minecraft minecraft) {
        this.listener = SessionEventListener.NONE;
        this.minecraft = minecraft;
        this.launcher = Bridge.getLauncher();
        if (this.launcher != null) {
            this.launcher.registerGame(this);
        }

    }

    public GameVersion getVersion() {
        return SharedConstants.getCurrentVersion();
    }

    public Language getSelectedLanguage() {
        return this.minecraft.getLanguageManager().getSelected();
    }

    @Nullable
    public GameSession getCurrentSession() {
        MultiPlayerLevel multiPlayerLevel = this.minecraft.level;
        return multiPlayerLevel == null ? null : new Session(multiPlayerLevel, this.minecraft.player, this.minecraft.player.connection);
    }

    public PerformanceMetrics getPerformanceMetrics() {
        FrameTimer frameTimer = this.minecraft.getFrameTimer();
        long l = 2147483647L;
        long m = -2147483648L;
        long n = 0L;
        long[] var8 = frameTimer.getLog();
        int var9 = var8.length;

        for(int var10 = 0; var10 < var9; ++var10) {
            long o = var8[var10];
            l = Math.min(l, o);
            m = Math.max(m, o);
            n += o;
        }

        return new Metrics((int)l, (int)m, (int)(n / (long)frameTimer.getLog().length), frameTimer.getLog().length);
    }

    public void setSessionEventListener(SessionEventListener sessionEventListener) {
        this.listener = sessionEventListener;
    }

    public void onStartGameSession() {
        this.listener.onStartGameSession(this.getCurrentSession());
    }

    public void onLeaveGameSession() {
        this.listener.onLeaveGameSession(this.getCurrentSession());
    }

    @Environment(EnvType.CLIENT)
    static class Metrics implements PerformanceMetrics {
        private final int min;
        private final int max;
        private final int average;
        private final int samples;

        public Metrics(int i, int j, int k, int l) {
            this.min = i;
            this.max = j;
            this.average = k;
            this.samples = l;
        }

        public int getMinTime() {
            return this.min;
        }

        public int getMaxTime() {
            return this.max;
        }

        public int getAverageTime() {
            return this.average;
        }

        public int getSampleCount() {
            return this.samples;
        }
    }
}


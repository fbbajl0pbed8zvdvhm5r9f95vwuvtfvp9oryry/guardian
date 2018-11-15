package net.minecraft.client.world;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.packet.s2c.play.BossEventS2CPacket;
import net.minecraft.util.Utils;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.BossEvent;

@Environment(EnvType.CLIENT)
public class ClientBossEvent extends BossEvent {
    protected float targetProgress;
    protected long lastProgressUpdateTime;

    public ClientBossEvent(BossEventS2CPacket bossEventS2CPacket) {
        super(bossEventS2CPacket.getId(), bossEventS2CPacket.getName(), bossEventS2CPacket.getColor(), bossEventS2CPacket.getOverlay());
        this.targetProgress = bossEventS2CPacket.getProgress();
        this.progress = bossEventS2CPacket.getProgress();
        this.lastProgressUpdateTime = Utils.getTimeMillis();
        this.setHasScreenEffects(bossEventS2CPacket.hasScreenEffects());
        this.setHasMusic(bossEventS2CPacket.hasMusic());
        this.setHasFog(bossEventS2CPacket.hasFog());
    }

    @Override
    public void setProgress(float f) {
        this.progress = this.getProgress();
        this.targetProgress = f;
        this.lastProgressUpdateTime = Utils.getTimeMillis();
    }

    @Override
    public float getProgress() {
        long l = Utils.getTimeMillis() - this.lastProgressUpdateTime;
        float f = MathHelper.clamp((float)l / 100.0F, 0.0F, 1.0F);
        return MathHelper.m_59757993(f, this.progress, this.targetProgress);
    }

    public void update(BossEventS2CPacket bossEventS2CPacket) {
        switch (bossEventS2CPacket.getAction()) {
            case UPDATE_NAME:
                this.setName(bossEventS2CPacket.getName());
                break;
            case UPDATE_PCT:
                this.setProgress(bossEventS2CPacket.getProgress());
                break;
            case UPDATE_STYLE:
                this.setColor(bossEventS2CPacket.getColor());
                this.setOverlay(bossEventS2CPacket.getOverlay());
                break;
            case UPDATE_PROPERTIES:
                this.setHasScreenEffects(bossEventS2CPacket.hasScreenEffects());
                this.setHasMusic(bossEventS2CPacket.hasMusic());
        }
    }
}


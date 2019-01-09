package net.minecraft.server.world;

import com.google.common.base.Objects;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import java.util.Collection;
import java.util.Collections;
import java.util.Set;
import net.minecraft.network.packet.s2c.play.BossEventS2CPacket;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.BossEvent;

public class ServerBossEvent extends BossEvent {
    private final Set<ServerPlayerEntity> players = Sets.newHashSet();
    private final Set<ServerPlayerEntity> playersUnmodifiable = Collections.unmodifiableSet(this.players);
    private boolean visible = true;

    public ServerBossEvent(Text text, BossEvent.BossBarColor bossBarColor, BossEvent.BossBarOverlay bossBarOverlay) {
        super(MathHelper.nextUuid(), text, bossBarColor, bossBarOverlay);
    }

    @Override
    public void setProgress(float f) {
        if (f != this.progress) {
            super.setProgress(f);
            this.sendPacket(BossEventS2CPacket.Action.UPDATE_PCT);
        }
    }

    @Override
    public void setColor(BossEvent.BossBarColor bossBarColor) {
        if (bossBarColor != this.color) {
            super.setColor(bossBarColor);
            this.sendPacket(BossEventS2CPacket.Action.UPDATE_STYLE);
        }
    }

    @Override
    public void setOverlay(BossEvent.BossBarOverlay bossBarOverlay) {
        if (bossBarOverlay != this.overlay) {
            super.setOverlay(bossBarOverlay);
            this.sendPacket(BossEventS2CPacket.Action.UPDATE_STYLE);
        }
    }

    @Override
    public BossEvent setHasScreenEffects(boolean bl) {
        if (bl != this.hasScreenEffects) {
            super.setHasScreenEffects(bl);
            this.sendPacket(BossEventS2CPacket.Action.UPDATE_PROPERTIES);
        }

        return this;
    }

    @Override
    public BossEvent setHasMusic(boolean bl) {
        if (bl != this.hasMusic) {
            super.setHasMusic(bl);
            this.sendPacket(BossEventS2CPacket.Action.UPDATE_PROPERTIES);
        }

        return this;
    }

    @Override
    public BossEvent setHasFog(boolean bl) {
        if (bl != this.hasFog) {
            super.setHasFog(bl);
            this.sendPacket(BossEventS2CPacket.Action.UPDATE_PROPERTIES);
        }

        return this;
    }

    @Override
    public void setName(Text text) {
        if (!Objects.equal(text, this.name)) {
            super.setName(text);
            this.sendPacket(BossEventS2CPacket.Action.UPDATE_NAME);
        }
    }

    private void sendPacket(BossEventS2CPacket.Action action) {
        if (this.visible) {
            BossEventS2CPacket bossEventS2CPacket = new BossEventS2CPacket(action, this);

            for (ServerPlayerEntity serverPlayerEntity : this.players) {
                serverPlayerEntity.networkHandler.sendPacket(bossEventS2CPacket);
            }
        }
    }

    public void addPlayer(ServerPlayerEntity serverPlayerEntity) {
        if (this.players.add(serverPlayerEntity) && this.visible) {
            serverPlayerEntity.networkHandler.sendPacket(new BossEventS2CPacket(BossEventS2CPacket.Action.ADD, this));
        }
    }

    public void removePlayer(ServerPlayerEntity serverPlayerEntity) {
        if (this.players.remove(serverPlayerEntity) && this.visible) {
            serverPlayerEntity.networkHandler.sendPacket(new BossEventS2CPacket(BossEventS2CPacket.Action.REMOVE, this));
        }
    }

    public void clearPlayers() {
        if (!this.players.isEmpty()) {
            for (ServerPlayerEntity serverPlayerEntity : Lists.newArrayList(this.players)) {
                this.removePlayer(serverPlayerEntity);
            }
        }
    }

    public boolean isVisible() {
        return this.visible;
    }

    public void setVisible(boolean bl) {
        if (bl != this.visible) {
            this.visible = bl;

            for (ServerPlayerEntity serverPlayerEntity : this.players) {
                serverPlayerEntity.networkHandler
                    .sendPacket(new BossEventS2CPacket(bl ? BossEventS2CPacket.Action.ADD : BossEventS2CPacket.Action.REMOVE, this));
            }
        }
    }

    public Collection<ServerPlayerEntity> getPlayers() {
        return this.playersUnmodifiable;
    }
}


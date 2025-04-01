package net.minecraft.client.gui.screens.unlocks;

import com.google.common.collect.Lists;
import java.util.List;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.advancements.DisplayInfo;
import net.minecraft.client.multiplayer.ClientPlayerUnlocks;
import net.minecraft.core.Holder;
import net.minecraft.server.players.PlayerUnlock;

@Environment(EnvType.CLIENT)
public class PlayerUnlockTreeNodePosition {
    private final Holder<PlayerUnlock> node;
    @Nullable
    private final PlayerUnlockTreeNodePosition parent;
    @Nullable
    private final PlayerUnlockTreeNodePosition previousSibling;
    private final int childIndex;
    private final List<PlayerUnlockTreeNodePosition> children = Lists.newArrayList();
    private PlayerUnlockTreeNodePosition ancestor;
    @Nullable
    private PlayerUnlockTreeNodePosition thread;
    private int x;
    private float y;
    private float mod;
    private float change;
    private float shift;

    public PlayerUnlockTreeNodePosition(
        Holder<PlayerUnlock> holder,
        @Nullable PlayerUnlockTreeNodePosition playerUnlockTreeNodePosition,
        @Nullable PlayerUnlockTreeNodePosition playerUnlockTreeNodePosition2,
        ClientPlayerUnlocks clientPlayerUnlocks,
        int i,
        int j
    ) {
        this.node = holder;
        this.parent = playerUnlockTreeNodePosition;
        this.previousSibling = playerUnlockTreeNodePosition2;
        this.childIndex = i;
        this.ancestor = this;
        this.x = j;
        this.y = -1.0F;
        PlayerUnlockTreeNodePosition playerUnlockTreeNodePosition3 = null;

        for (Holder<PlayerUnlock> holder2 : clientPlayerUnlocks.getTree().getChildren(holder)) {
            playerUnlockTreeNodePosition3 = this.addChild(holder2, clientPlayerUnlocks, playerUnlockTreeNodePosition3);
        }
    }

    private PlayerUnlockTreeNodePosition addChild(
        Holder<PlayerUnlock> holder, ClientPlayerUnlocks clientPlayerUnlocks, @Nullable PlayerUnlockTreeNodePosition playerUnlockTreeNodePosition
    ) {
        if (clientPlayerUnlocks.isVisibleAtAll(holder)) {
            playerUnlockTreeNodePosition = new PlayerUnlockTreeNodePosition(
                holder, this, playerUnlockTreeNodePosition, clientPlayerUnlocks, this.children.size() + 1, this.x + 1
            );
            this.children.add(playerUnlockTreeNodePosition);
        } else {
            for (Holder<PlayerUnlock> holder2 : clientPlayerUnlocks.getTree().getChildren(holder)) {
                playerUnlockTreeNodePosition = this.addChild(holder2, clientPlayerUnlocks, playerUnlockTreeNodePosition);
            }
        }

        return playerUnlockTreeNodePosition;
    }

    private void firstWalk() {
        if (this.children.isEmpty()) {
            if (this.previousSibling != null) {
                this.y = this.previousSibling.y + 1.0F;
            } else {
                this.y = 0.0F;
            }
        } else {
            PlayerUnlockTreeNodePosition playerUnlockTreeNodePosition = null;

            for (PlayerUnlockTreeNodePosition playerUnlockTreeNodePosition2 : this.children) {
                playerUnlockTreeNodePosition2.firstWalk();
                playerUnlockTreeNodePosition = playerUnlockTreeNodePosition2.apportion(
                    playerUnlockTreeNodePosition == null ? playerUnlockTreeNodePosition2 : playerUnlockTreeNodePosition
                );
            }

            this.executeShifts();
            float f = (this.children.get(0).y + this.children.get(this.children.size() - 1).y) / 2.0F;
            if (this.previousSibling != null) {
                this.y = this.previousSibling.y + 1.0F;
                this.mod = this.y - f;
            } else {
                this.y = f;
            }
        }
    }

    private float secondWalk(float f, int i, float g) {
        this.y += f;
        this.x = i;
        if (this.y < g) {
            g = this.y;
        }

        for (PlayerUnlockTreeNodePosition playerUnlockTreeNodePosition : this.children) {
            g = playerUnlockTreeNodePosition.secondWalk(f + this.mod, i + 1, g);
        }

        return g;
    }

    private void thirdWalk(float f) {
        this.y += f;

        for (PlayerUnlockTreeNodePosition playerUnlockTreeNodePosition : this.children) {
            playerUnlockTreeNodePosition.thirdWalk(f);
        }
    }

    private void executeShifts() {
        float f = 0.0F;
        float g = 0.0F;

        for (int i = this.children.size() - 1; i >= 0; i--) {
            PlayerUnlockTreeNodePosition playerUnlockTreeNodePosition = this.children.get(i);
            playerUnlockTreeNodePosition.y += f;
            playerUnlockTreeNodePosition.mod += f;
            g += playerUnlockTreeNodePosition.change;
            f += playerUnlockTreeNodePosition.shift + g;
        }
    }

    @Nullable
    private PlayerUnlockTreeNodePosition previousOrThread() {
        if (this.thread != null) {
            return this.thread;
        } else {
            return !this.children.isEmpty() ? this.children.get(0) : null;
        }
    }

    @Nullable
    private PlayerUnlockTreeNodePosition nextOrThread() {
        if (this.thread != null) {
            return this.thread;
        } else {
            return !this.children.isEmpty() ? this.children.get(this.children.size() - 1) : null;
        }
    }

    private PlayerUnlockTreeNodePosition apportion(PlayerUnlockTreeNodePosition playerUnlockTreeNodePosition) {
        if (this.previousSibling == null) {
            return playerUnlockTreeNodePosition;
        }

        PlayerUnlockTreeNodePosition playerUnlockTreeNodePosition2 = this;
        PlayerUnlockTreeNodePosition playerUnlockTreeNodePosition3 = this;
        PlayerUnlockTreeNodePosition playerUnlockTreeNodePosition4 = this.previousSibling;
        PlayerUnlockTreeNodePosition playerUnlockTreeNodePosition5 = this.parent.children.get(0);
        float f = this.mod;
        float g = this.mod;
        float h = playerUnlockTreeNodePosition4.mod;
        float i = playerUnlockTreeNodePosition5.mod;

        while (playerUnlockTreeNodePosition4.nextOrThread() != null && playerUnlockTreeNodePosition2.previousOrThread() != null) {
            playerUnlockTreeNodePosition4 = playerUnlockTreeNodePosition4.nextOrThread();
            playerUnlockTreeNodePosition2 = playerUnlockTreeNodePosition2.previousOrThread();
            playerUnlockTreeNodePosition5 = playerUnlockTreeNodePosition5.previousOrThread();
            playerUnlockTreeNodePosition3 = playerUnlockTreeNodePosition3.nextOrThread();
            playerUnlockTreeNodePosition3.ancestor = this;
            float j = playerUnlockTreeNodePosition4.y + h - (playerUnlockTreeNodePosition2.y + f) + 1.0F;
            if (j > 0.0F) {
                playerUnlockTreeNodePosition4.getAncestor(this, playerUnlockTreeNodePosition).moveSubtree(this, j);
                f += j;
                g += j;
            }

            h += playerUnlockTreeNodePosition4.mod;
            f += playerUnlockTreeNodePosition2.mod;
            i += playerUnlockTreeNodePosition5.mod;
            g += playerUnlockTreeNodePosition3.mod;
        }

        if (playerUnlockTreeNodePosition4.nextOrThread() != null && playerUnlockTreeNodePosition3.nextOrThread() == null) {
            playerUnlockTreeNodePosition3.thread = playerUnlockTreeNodePosition4.nextOrThread();
            playerUnlockTreeNodePosition3.mod += h - g;
        } else {
            if (playerUnlockTreeNodePosition2.previousOrThread() != null && playerUnlockTreeNodePosition5.previousOrThread() == null) {
                playerUnlockTreeNodePosition5.thread = playerUnlockTreeNodePosition2.previousOrThread();
                playerUnlockTreeNodePosition5.mod += f - i;
            }

            playerUnlockTreeNodePosition = this;
        }

        return playerUnlockTreeNodePosition;
    }

    private void moveSubtree(PlayerUnlockTreeNodePosition playerUnlockTreeNodePosition, float f) {
        float g = playerUnlockTreeNodePosition.childIndex - this.childIndex;
        if (g != 0.0F) {
            playerUnlockTreeNodePosition.change -= f / g;
            this.change += f / g;
        }

        playerUnlockTreeNodePosition.shift += f;
        playerUnlockTreeNodePosition.y += f;
        playerUnlockTreeNodePosition.mod += f;
    }

    private PlayerUnlockTreeNodePosition getAncestor(
        PlayerUnlockTreeNodePosition playerUnlockTreeNodePosition, PlayerUnlockTreeNodePosition playerUnlockTreeNodePosition2
    ) {
        return this.ancestor != null && playerUnlockTreeNodePosition.parent.children.contains(this.ancestor) ? this.ancestor : playerUnlockTreeNodePosition2;
    }

    private void finalizePosition() {
        DisplayInfo displayInfo = this.node.value().display();
        displayInfo.setLocation(this.x, this.y);
        if (!this.children.isEmpty()) {
            for (PlayerUnlockTreeNodePosition playerUnlockTreeNodePosition : this.children) {
                playerUnlockTreeNodePosition.finalizePosition();
            }
        }
    }

    public static void run(Holder<PlayerUnlock> holder, ClientPlayerUnlocks clientPlayerUnlocks) {
        PlayerUnlockTreeNodePosition playerUnlockTreeNodePosition = new PlayerUnlockTreeNodePosition(holder, null, null, clientPlayerUnlocks, 1, 0);
        playerUnlockTreeNodePosition.firstWalk();
        float f = playerUnlockTreeNodePosition.secondWalk(0.0F, 0, playerUnlockTreeNodePosition.y);
        if (f < 0.0F) {
            playerUnlockTreeNodePosition.thirdWalk(-f);
        }

        playerUnlockTreeNodePosition.finalizePosition();
    }
}


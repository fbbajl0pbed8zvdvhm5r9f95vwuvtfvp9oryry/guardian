package net.minecraft.client.multiplayer;

import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.objects.Object2BooleanMap;
import it.unimi.dsi.fastutil.objects.Object2BooleanOpenHashMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screens.unlocks.PlayerUnlocksTree;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.protocol.game.ClientboundUpdatePlayerUnlocksPacket;
import net.minecraft.server.players.PlayerUnlock;
import org.slf4j.Logger;

@Environment(EnvType.CLIENT)
public class ClientPlayerUnlocks {
    private static final Logger LOGGER = LogUtils.getLogger();
    private final Object2BooleanMap<Holder<PlayerUnlock>> unlocks = new Object2BooleanOpenHashMap<>();
    private final Map<Holder<PlayerUnlock>, PlayerUnlock.UnlockVisibility> visibility = new HashMap<>();
    private final Object2BooleanOpenHashMap<Holder<PlayerUnlock>> activeExclusive = new Object2BooleanOpenHashMap<>();
    private final PlayerUnlocksTree tree = new PlayerUnlocksTree();
    @Nullable
    private ClientPlayerUnlocks.Listener listener;
    @Nullable
    private Holder<PlayerUnlock> selectedTab;

    public ClientPlayerUnlocks() {
        Set<Holder<PlayerUnlock>> set = new HashSet<>();
        BuiltInRegistries.PLAYER_UNLOCK.listElements().forEach(reference -> this.addUnlock(reference, set));
    }

    private void addUnlock(Holder<PlayerUnlock> holder, Set<Holder<PlayerUnlock>> set) {
        if (!set.contains(holder)) {
            Optional<Holder<PlayerUnlock>> optional = holder.value().parent();
            if (optional.isPresent()) {
                this.addUnlock(optional.get(), set);
            }

            this.tree.addAll(List.of(holder));
            set.add(holder);
        }
    }

    public void update(ClientboundUpdatePlayerUnlocksPacket clientboundUpdatePlayerUnlocksPacket) {
        if (clientboundUpdatePlayerUnlocksPacket.reset()) {
            this.unlocks.clear();
            this.visibility.clear();
            this.activeExclusive.clear();
        }

        this.unlocks.putAll(clientboundUpdatePlayerUnlocksPacket.obtained());
        this.visibility.putAll(clientboundUpdatePlayerUnlocksPacket.visibility());
        this.activeExclusive.putAll(clientboundUpdatePlayerUnlocksPacket.isActiveExclusive());
        if (this.listener != null) {
            this.unlocks.forEach(this.listener::onUnlockStatusChange);
            this.visibility.forEach(this.listener::onVisibilityStatusChange);
            this.activeExclusive.forEach(this.listener::onActiveExclusiveStatusChange);
        }
    }

    public void setSelectedTab(@Nullable Holder<PlayerUnlock> holder) {
        if (this.selectedTab != holder) {
            this.selectedTab = holder;
            if (this.listener != null) {
                this.listener.onSelectedTabChanged(holder);
            }
        }
    }

    public void setListener(@Nullable ClientPlayerUnlocks.Listener listener) {
        this.listener = listener;
        this.tree.setListener(listener);
        if (listener != null) {
            this.unlocks.forEach(listener::onUnlockStatusChange);
            this.visibility.forEach(listener::onVisibilityStatusChange);
            this.activeExclusive.forEach(listener::onActiveExclusiveStatusChange);
            listener.onSelectedTabChanged(this.selectedTab);
        }
    }

    public PlayerUnlocksTree getTree() {
        return this.tree;
    }

    public Set<Holder<PlayerUnlock>> getActiveUnlocks() {
        Set<Holder<PlayerUnlock>> set = new HashSet<>();
        this.unlocks.forEach((holder, boolean_) -> {
            if (boolean_) {
                set.add((Holder<PlayerUnlock>)holder);
            }
        });
        this.unlocks.forEach((holder, boolean_) -> {
            if (boolean_) {
                if (!holder.value().disables().isEmpty()) {
                    holder.value().disables().forEach(set::remove);
                }

                if (!holder.value().exclusiveKey().isEmpty() && !this.activeExclusive.getOrDefault(holder, false)) {
                    set.remove(holder);
                }
            }
        });
        return set;
    }

    public boolean isUnlocked(Holder<PlayerUnlock> holder) {
        return this.unlocks.getOrDefault(holder, false);
    }

    public boolean isActive(Holder<PlayerUnlock> holder) {
        return this.getActiveUnlocks().contains(holder);
    }

    public PlayerUnlock.UnlockVisibility getVisibility(Holder<PlayerUnlock> holder) {
        return this.visibility.getOrDefault(holder, PlayerUnlock.UnlockVisibility.INVISIBLE);
    }

    public boolean isActiveExclusive(Holder<PlayerUnlock> holder) {
        return this.activeExclusive.getOrDefault(holder, false);
    }

    public boolean isVisibleAtAll(Holder<PlayerUnlock> holder) {
        return this.getVisibility(holder) == PlayerUnlock.UnlockVisibility.INVISIBLE
            ? false
            : !holder.value().parent().isPresent() || this.isVisibleAtAll(holder.value().parent().get());
    }

    public boolean isUnlockable(Holder<PlayerUnlock> holder) {
        return this.getVisibility(holder) == PlayerUnlock.UnlockVisibility.VISIBLE;
    }

    @Environment(EnvType.CLIENT)
    public interface Listener extends PlayerUnlocksTree.Listener {
        void onUnlockStatusChange(Holder<PlayerUnlock> holder, boolean bl);

        void onVisibilityStatusChange(Holder<PlayerUnlock> holder, PlayerUnlock.UnlockVisibility unlockVisibility);

        void onActiveExclusiveStatusChange(Holder<PlayerUnlock> holder, boolean bl);

        void onSelectedTabChanged(@Nullable Holder<PlayerUnlock> holder);
    }
}


package net.minecraft.client.gui.screens.unlocks;

import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectLinkedOpenHashSet;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.core.Holder;
import net.minecraft.server.players.PlayerUnlock;
import org.slf4j.Logger;

@Environment(EnvType.CLIENT)
public class PlayerUnlocksTree {
    private static final Logger LOGGER = LogUtils.getLogger();
    private final Map<Holder<PlayerUnlock>, List<Holder<PlayerUnlock>>> nodes = new Object2ObjectOpenHashMap<>();
    private final Set<Holder<PlayerUnlock>> roots = new ObjectLinkedOpenHashSet<>();
    private final Set<Holder<PlayerUnlock>> tasks = new ObjectLinkedOpenHashSet<>();
    @Nullable
    private PlayerUnlocksTree.Listener listener;

    private void remove(Holder<PlayerUnlock> holder) {
        for (Holder<PlayerUnlock> holder2 : this.nodes.get(holder)) {
            this.remove(holder2);
        }

        LOGGER.info("Forgot about unlock {}", holder);
        this.nodes.remove(holder);
        if (holder.value().parent().isEmpty()) {
            this.roots.remove(holder);
            if (this.listener != null) {
                this.listener.onRemoveUnlocksRoot(holder);
            }
        } else {
            this.tasks.remove(holder);
            if (this.listener != null) {
                this.listener.onRemoveUnlock(holder);
            }
        }
    }

    public void remove(Set<Holder<PlayerUnlock>> set) {
        for (Holder<PlayerUnlock> holder : set) {
            if (!this.nodes.containsKey(holder)) {
                LOGGER.warn("Told to remove unlock {} but I don't know what that is", holder);
            } else {
                this.remove(holder);
            }
        }
    }

    public void addAll(Collection<Holder<PlayerUnlock>> collection) {
        List<Holder<PlayerUnlock>> list = new ArrayList<>(collection);

        while (!list.isEmpty()) {
            if (!list.removeIf(this::tryInsert)) {
                LOGGER.error("Couldn't load unlocks: {}", list);
                break;
            }
        }
    }

    private boolean tryInsert(Holder<PlayerUnlock> holder) {
        Optional<Holder<PlayerUnlock>> optional = holder.value().parent();
        List<Holder<PlayerUnlock>> list = optional.map(this.nodes::get).orElse(null);
        if (list == null && optional.isPresent()) {
            return false;
        }

        if (list != null) {
            list.add(holder);
        }

        this.nodes.put(holder, new ArrayList<>());
        if (optional.isEmpty()) {
            this.roots.add(holder);
            if (this.listener != null) {
                this.listener.onAddUnlocksRoot(holder);
            }
        } else {
            this.tasks.add(holder);
            if (this.listener != null) {
                this.listener.onAddUnlock(holder);
            }
        }

        return true;
    }

    public void clear() {
        this.nodes.clear();
        this.roots.clear();
        this.tasks.clear();
        if (this.listener != null) {
            this.listener.onUnlocksCleared();
        }
    }

    public Iterable<Holder<PlayerUnlock>> roots() {
        return this.roots;
    }

    public List<Holder<PlayerUnlock>> getChildren(Holder<PlayerUnlock> holder) {
        List<Holder<PlayerUnlock>> list = this.nodes.get(holder);
        return list == null ? List.of() : list;
    }

    public void setListener(@Nullable PlayerUnlocksTree.Listener listener) {
        this.listener = listener;
        if (listener != null) {
            for (Holder<PlayerUnlock> holder : this.roots) {
                listener.onAddUnlocksRoot(holder);
            }

            for (Holder<PlayerUnlock> holder2 : this.tasks) {
                listener.onAddUnlock(holder2);
            }
        }
    }

    @Environment(EnvType.CLIENT)
    public interface Listener {
        void onAddUnlocksRoot(Holder<PlayerUnlock> holder);

        void onRemoveUnlocksRoot(Holder<PlayerUnlock> holder);

        void onAddUnlock(Holder<PlayerUnlock> holder);

        void onRemoveUnlock(Holder<PlayerUnlock> holder);

        void onUnlocksCleared();
    }
}


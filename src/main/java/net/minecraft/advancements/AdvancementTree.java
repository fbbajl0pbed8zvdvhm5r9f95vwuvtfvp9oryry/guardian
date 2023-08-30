package net.minecraft.advancements;

import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectLinkedOpenHashSet;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import javax.annotation.Nullable;
import net.minecraft.resources.ResourceLocation;
import org.slf4j.Logger;

public class AdvancementTree {
    private static final Logger LOGGER = LogUtils.getLogger();
    private final Map<ResourceLocation, AdvancementNode> nodes = new Object2ObjectOpenHashMap();
    private final Set<AdvancementNode> roots = new ObjectLinkedOpenHashSet();
    private final Set<AdvancementNode> tasks = new ObjectLinkedOpenHashSet();
    @Nullable
    private Listener listener;

    private void remove(AdvancementNode advancementNode) {
        Iterator var2 = advancementNode.children().iterator();

        while(var2.hasNext()) {
            AdvancementNode advancementNode2 = (AdvancementNode)var2.next();
            this.remove(advancementNode2);
        }

        LOGGER.info((String)"Forgot about advancement {}", (Object)advancementNode.holder());
        this.nodes.remove(advancementNode.holder().id());
        if (advancementNode.parent() == null) {
            this.roots.remove(advancementNode);
            if (this.listener != null) {
                this.listener.onRemoveAdvancementRoot(advancementNode);
            }
        } else {
            this.tasks.remove(advancementNode);
            if (this.listener != null) {
                this.listener.onRemoveAdvancementTask(advancementNode);
            }
        }

    }

    public void remove(Set<ResourceLocation> set) {
        Iterator var2 = set.iterator();

        while(var2.hasNext()) {
            ResourceLocation resourceLocation = (ResourceLocation)var2.next();
            AdvancementNode advancementNode = (AdvancementNode)this.nodes.get(resourceLocation);
            if (advancementNode == null) {
                LOGGER.warn((String)"Told to remove advancement {} but I don't know what that is", (Object)resourceLocation);
            } else {
                this.remove(advancementNode);
            }
        }

    }

    public void addAll(Collection<AdvancementHolder> collection) {
        List<AdvancementHolder> list = new ArrayList(collection);

        while(!list.isEmpty()) {
            if (!list.removeIf(this::tryInsert)) {
                LOGGER.error((String)"Couldn't load advancements: {}", (Object)list);
                break;
            }
        }

        LOGGER.info((String)"Loaded {} advancements", (Object)this.nodes.size());
    }

    private boolean tryInsert(AdvancementHolder advancementHolder) {
        Optional<ResourceLocation> optional = advancementHolder.value().parent();
        Map var10001 = this.nodes;
        Objects.requireNonNull(var10001);
        AdvancementNode advancementNode = (AdvancementNode)optional.map(var10001::get).orElse((Object)null);
        if (advancementNode == null && optional.isPresent()) {
            return false;
        } else {
            AdvancementNode advancementNode2 = new AdvancementNode(advancementHolder, advancementNode);
            if (advancementNode != null) {
                advancementNode.addChild(advancementNode2);
            }

            this.nodes.put(advancementHolder.id(), advancementNode2);
            if (advancementNode == null) {
                this.roots.add(advancementNode2);
                if (this.listener != null) {
                    this.listener.onAddAdvancementRoot(advancementNode2);
                }
            } else {
                this.tasks.add(advancementNode2);
                if (this.listener != null) {
                    this.listener.onAddAdvancementTask(advancementNode2);
                }
            }

            return true;
        }
    }

    public void clear() {
        this.nodes.clear();
        this.roots.clear();
        this.tasks.clear();
        if (this.listener != null) {
            this.listener.onAdvancementsCleared();
        }

    }

    public Iterable<AdvancementNode> roots() {
        return this.roots;
    }

    public Collection<AdvancementNode> nodes() {
        return this.nodes.values();
    }

    @Nullable
    public AdvancementNode get(ResourceLocation resourceLocation) {
        return (AdvancementNode)this.nodes.get(resourceLocation);
    }

    @Nullable
    public AdvancementNode get(AdvancementHolder advancementHolder) {
        return (AdvancementNode)this.nodes.get(advancementHolder.id());
    }

    public void setListener(@Nullable Listener listener) {
        this.listener = listener;
        if (listener != null) {
            Iterator var2 = this.roots.iterator();

            AdvancementNode advancementNode2;
            while(var2.hasNext()) {
                advancementNode2 = (AdvancementNode)var2.next();
                listener.onAddAdvancementRoot(advancementNode2);
            }

            var2 = this.tasks.iterator();

            while(var2.hasNext()) {
                advancementNode2 = (AdvancementNode)var2.next();
                listener.onAddAdvancementTask(advancementNode2);
            }
        }

    }

    public interface Listener {
        void onAddAdvancementRoot(AdvancementNode var1);

        void onRemoveAdvancementRoot(AdvancementNode var1);

        void onAddAdvancementTask(AdvancementNode var1);

        void onRemoveAdvancementTask(AdvancementNode var1);

        void onAdvancementsCleared();
    }
}


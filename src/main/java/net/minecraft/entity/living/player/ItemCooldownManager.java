package net.minecraft.entity.living.player;

import com.google.common.collect.Maps;
import java.util.Iterator;
import java.util.Map;
import java.util.Map.Entry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.item.Item;
import net.minecraft.util.math.MathHelper;

public class ItemCooldownManager {
    private final Map<Item, ItemCooldownManager.ItemCooldownEntry> entries = Maps.newHashMap();
    private int tick;

    public boolean isCoolingDown(Item item) {
        return this.getCooldownProgress(item, 0.0F) > 0.0F;
    }

    public float getCooldownProgress(Item item, float f) {
        ItemCooldownManager.ItemCooldownEntry itemCooldownEntry = this.entries.get(item);
        if (itemCooldownEntry != null) {
            float g = itemCooldownEntry.endTick - itemCooldownEntry.startTick;
            float h = itemCooldownEntry.endTick - (this.tick + f);
            return MathHelper.clamp(h / g, 0.0F, 1.0F);
        } else {
            return 0.0F;
        }
    }

    public void update() {
        this.tick++;
        if (!this.entries.isEmpty()) {
            Iterator<Entry<Item, ItemCooldownManager.ItemCooldownEntry>> iterator = this.entries.entrySet().iterator();

            while (iterator.hasNext()) {
                Entry<Item, ItemCooldownManager.ItemCooldownEntry> entry = iterator.next();
                if (entry.getValue().endTick <= this.tick) {
                    iterator.remove();
                    this.onCooldownUpdate(entry.getKey());
                }
            }
        }
    }

    public void set(Item item, int i) {
        this.entries.put(item, new ItemCooldownManager.ItemCooldownEntry(this.tick, this.tick + i));
        this.onCooldownUpdate(item, i);
    }

    @Environment(EnvType.CLIENT)
    public void remove(Item item) {
        this.entries.remove(item);
        this.onCooldownUpdate(item);
    }

    protected void onCooldownUpdate(Item item, int i) {
    }

    protected void onCooldownUpdate(Item item) {
    }

    class ItemCooldownEntry {
        private final int startTick;
        private final int endTick;

        private ItemCooldownEntry(int i, int j) {
            this.startTick = i;
            this.endTick = j;
        }
    }
}


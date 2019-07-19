package net.minecraft;

import it.unimi.dsi.fastutil.objects.ObjectBidirectionalIterator;
import it.unimi.dsi.fastutil.objects.ObjectSortedSet;
import net.minecraft.server.world.ChunkHolder;
import net.minecraft.server.world.ChunkTicket;
import net.minecraft.server.world.ChunkTicketManager;
import net.minecraft.server.world.ThreadedAnvilChunkStorage;
import net.minecraft.util.ChunkPosDistanceLevelPropagator;

class class_3204$class_4077 extends ChunkPosDistanceLevelPropagator {
    public class_3204$class_4077(ChunkTicketManager var1) {
        super(ThreadedAnvilChunkStorage.MAX_LEVEL + 2, 16, 256);
        this.field_18255 = var1;
    }

    @Override
    protected int getInitialLevel(long id) {
        ObjectSortedSet<ChunkTicket<?>> objectSortedSet = (ObjectSortedSet<ChunkTicket<?>>)ChunkTicketManager.method_18744(this.field_18255).get(id);
        if (objectSortedSet == null) {
            return Integer.MAX_VALUE;
        }

        ObjectBidirectionalIterator<ChunkTicket<?>> objectBidirectionalIterator = objectSortedSet.iterator();
        return !objectBidirectionalIterator.hasNext() ? Integer.MAX_VALUE : objectBidirectionalIterator.next().getLevel();
    }

    @Override
    protected int getLevel(long id) {
        if (!this.field_18255.isUnloaded(id)) {
            ChunkHolder chunkHolder = this.field_18255.getChunkHolder(id);
            if (chunkHolder != null) {
                return chunkHolder.getLevel();
            }
        }

        return ThreadedAnvilChunkStorage.MAX_LEVEL + 1;
    }

    @Override
    protected void setLevel(long id, int level) {
        ChunkHolder chunkHolder = this.field_18255.getChunkHolder(id);
        int i = chunkHolder == null ? ThreadedAnvilChunkStorage.MAX_LEVEL + 1 : chunkHolder.getLevel();
        if (i != level) {
            chunkHolder = this.field_18255.setLevel(id, level, chunkHolder, i);
            if (chunkHolder != null) {
                ChunkTicketManager.method_18745(this.field_18255).add(chunkHolder);
            }
        }
    }

    public int method_18746(int i) {
        return this.applyPendingUpdates(i);
    }
}


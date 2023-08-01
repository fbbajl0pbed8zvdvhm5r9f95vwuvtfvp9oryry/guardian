package net.minecraft.server.level;

import com.mojang.datafixers.util.Pair;
import it.unimi.dsi.fastutil.longs.Long2ByteMap;
import it.unimi.dsi.fastutil.longs.Long2ByteOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.minecraft.util.SortedArraySet;
import net.minecraft.world.level.ChunkPos;

public class TickingTracker extends ChunkTracker {
    public static final int MAX_LEVEL = 33;
    private static final int INITIAL_TICKET_LIST_CAPACITY = 4;
    protected final Long2ByteMap chunks = new Long2ByteOpenHashMap();
    private final Long2ObjectOpenHashMap<SortedArraySet<Ticket<?>>> tickets = new Long2ObjectOpenHashMap();

    public TickingTracker() {
        super(34, 16, 256);
        this.chunks.defaultReturnValue((byte)33);
    }

    private SortedArraySet<Ticket<?>> getTickets(long l) {
        return (SortedArraySet)this.tickets.computeIfAbsent(l, (lx) -> {
            return SortedArraySet.create(4);
        });
    }

    private int getTicketLevelAt(SortedArraySet<Ticket<?>> sortedArraySet) {
        return sortedArraySet.isEmpty() ? 34 : ((Ticket)sortedArraySet.first()).getTicketLevel();
    }

    public void addTicket(long l, Ticket<?> ticket) {
        SortedArraySet<Ticket<?>> sortedArraySet = this.getTickets(l);
        int i = this.getTicketLevelAt(sortedArraySet);
        sortedArraySet.add(ticket);
        if (ticket.getTicketLevel() < i) {
            this.update(l, ticket.getTicketLevel(), true);
        }

    }

    public void removeTicket(long l, Ticket<?> ticket) {
        SortedArraySet<Ticket<?>> sortedArraySet = this.getTickets(l);
        sortedArraySet.remove(ticket);
        if (sortedArraySet.isEmpty()) {
            this.tickets.remove(l);
        }

        this.update(l, this.getTicketLevelAt(sortedArraySet), false);
    }

    public <T> void addTicket(TicketType<T> ticketType, ChunkPos chunkPos, int i, T object) {
        this.addTicket(chunkPos.toLong(), new Ticket(ticketType, i, object));
    }

    public <T> void removeTicket(TicketType<T> ticketType, ChunkPos chunkPos, int i, T object) {
        Ticket<T> ticket = new Ticket(ticketType, i, object);
        this.removeTicket(chunkPos.toLong(), ticket);
    }

    public void replacePlayerTicketsLevel(int i) {
        List<Pair<Ticket<ChunkPos>, Long>> list = new ArrayList();
        ObjectIterator var3 = this.tickets.long2ObjectEntrySet().iterator();

        Ticket ticket;
        while(var3.hasNext()) {
            Long2ObjectMap.Entry<SortedArraySet<Ticket<?>>> entry = (Long2ObjectMap.Entry)var3.next();
            Iterator var5 = ((SortedArraySet)entry.getValue()).iterator();

            while(var5.hasNext()) {
                ticket = (Ticket)var5.next();
                if (ticket.getType() == TicketType.PLAYER) {
                    list.add(Pair.of(ticket, entry.getLongKey()));
                }
            }
        }

        Iterator var9 = list.iterator();

        while(var9.hasNext()) {
            Pair<Ticket<ChunkPos>, Long> pair = (Pair)var9.next();
            Long long_ = (Long)pair.getSecond();
            ticket = (Ticket)pair.getFirst();
            this.removeTicket(long_, ticket);
            ChunkPos chunkPos = new ChunkPos(long_);
            TicketType<ChunkPos> ticketType = ticket.getType();
            this.addTicket(ticketType, chunkPos, i, chunkPos);
        }

    }

    protected int getLevelFromSource(long l) {
        SortedArraySet<Ticket<?>> sortedArraySet = (SortedArraySet)this.tickets.get(l);
        return sortedArraySet != null && !sortedArraySet.isEmpty() ? ((Ticket)sortedArraySet.first()).getTicketLevel() : Integer.MAX_VALUE;
    }

    public int getLevel(ChunkPos chunkPos) {
        return this.getLevel(chunkPos.toLong());
    }

    protected int getLevel(long l) {
        return this.chunks.get(l);
    }

    protected void setLevel(long l, int i) {
        if (i >= 33) {
            this.chunks.remove(l);
        } else {
            this.chunks.put(l, (byte)i);
        }

    }

    public void runAllUpdates() {
        this.runUpdates(Integer.MAX_VALUE);
    }

    public String getTicketDebugString(long l) {
        SortedArraySet<Ticket<?>> sortedArraySet = (SortedArraySet)this.tickets.get(l);
        return sortedArraySet != null && !sortedArraySet.isEmpty() ? ((Ticket)sortedArraySet.first()).toString() : "no_ticket";
    }
}


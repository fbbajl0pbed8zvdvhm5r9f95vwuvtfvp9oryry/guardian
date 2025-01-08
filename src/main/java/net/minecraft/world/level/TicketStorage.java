package net.minecraft.world.level;

import com.mojang.datafixers.util.Pair;
import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.longs.Long2ObjectMaps;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap.Entry;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.server.level.ChunkLevel;
import net.minecraft.server.level.ChunkMap;
import net.minecraft.server.level.FullChunkStatus;
import net.minecraft.server.level.Ticket;
import net.minecraft.server.level.TicketType;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.saveddata.SavedData;
import org.slf4j.Logger;

public class TicketStorage extends SavedData {
    private static final int INITIAL_TICKET_LIST_CAPACITY = 4;
    private static final Logger LOGGER = LogUtils.getLogger();
    public static final String FILE_ID = "chunks";
    private static final String TAG_TICKETS = "tickets";
    private static final String TAG_CHUNK_POS = "chunk_pos";
    private final Long2ObjectOpenHashMap<List<Ticket>> tickets;
    private final Long2ObjectOpenHashMap<List<Ticket>> deactivatedTickets;
    private LongSet chunksWithForcedTickets = new LongOpenHashSet();
    @Nullable
    private TicketStorage.ChunkUpdated loadingChunkUpdatedListener;
    @Nullable
    private TicketStorage.ChunkUpdated simulationChunkUpdatedListener;

    public static SavedData.Factory<TicketStorage> factory() {
        return new SavedData.Factory<>(TicketStorage::new, TicketStorage::load, DataFixTypes.SAVED_DATA_FORCED_CHUNKS);
    }

    private TicketStorage(Long2ObjectOpenHashMap<List<Ticket>> long2ObjectOpenHashMap, Long2ObjectOpenHashMap<List<Ticket>> long2ObjectOpenHashMap2) {
        this.tickets = long2ObjectOpenHashMap;
        this.deactivatedTickets = long2ObjectOpenHashMap2;
        this.updateForcedChunks();
    }

    public TicketStorage() {
        this(new Long2ObjectOpenHashMap<>(4), new Long2ObjectOpenHashMap<>());
    }

    public static TicketStorage load(CompoundTag compoundTag, HolderLookup.Provider provider) {
        Long2ObjectOpenHashMap<List<Ticket>> long2ObjectOpenHashMap = new Long2ObjectOpenHashMap<>();
        ListTag listTag = compoundTag.getList("tickets", 10);

        for (int i = 0; i < listTag.size(); i++) {
            CompoundTag compoundTag2 = listTag.getCompound(i);
            Ticket ticket = Ticket.load(compoundTag2);
            if (ticket == null) {
                LOGGER.warn("Failed to load invalid saved ticket: {} ", compoundTag2);
            } else {
                ChunkPos chunkPos = new ChunkPos(compoundTag2.getLong("chunk_pos"));
                List<Ticket> list = long2ObjectOpenHashMap.computeIfAbsent(chunkPos.toLong(), l -> new ObjectArrayList<>(4));
                list.add(ticket);
            }
        }

        return new TicketStorage(new Long2ObjectOpenHashMap<>(4), long2ObjectOpenHashMap);
    }

    @Override
    public CompoundTag save(CompoundTag compoundTag, HolderLookup.Provider provider) {
        ListTag listTag = new ListTag();
        this.tickets.forEach((long_, list) -> saveTicketsForChunk(listTag, long_, (List<Ticket>)list));
        this.deactivatedTickets.forEach((long_, list) -> saveTicketsForChunk(listTag, long_, (List<Ticket>)list));
        compoundTag.put("tickets", listTag);
        return compoundTag;
    }

    private static void saveTicketsForChunk(ListTag listTag, long l, List<Ticket> list) {
        for (Ticket ticket : list) {
            if (ticket.getType().persist()) {
                CompoundTag compoundTag = new CompoundTag();
                compoundTag.putLong("chunk_pos", l);
                ticket.save(compoundTag);
                listTag.add(compoundTag);
            }
        }
    }

    public void activateAllDeactivatedTickets() {
        for (Entry<List<Ticket>> entry : Long2ObjectMaps.fastIterable(this.deactivatedTickets)) {
            for (Ticket ticket : entry.getValue()) {
                this.addTicket(entry.getLongKey(), ticket);
            }
        }

        this.deactivatedTickets.clear();
    }

    public void setLoadingChunkUpdatedListener(@Nullable TicketStorage.ChunkUpdated chunkUpdated) {
        this.loadingChunkUpdatedListener = chunkUpdated;
    }

    public void setSimulationChunkUpdatedListener(@Nullable TicketStorage.ChunkUpdated chunkUpdated) {
        this.simulationChunkUpdatedListener = chunkUpdated;
    }

    public boolean hasTickets() {
        return !this.tickets.isEmpty();
    }

    public List<Ticket> getTickets(long l) {
        return this.tickets.getOrDefault(l, List.of());
    }

    private List<Ticket> getOrCreateTickets(long l) {
        return this.tickets.computeIfAbsent(l, lx -> new ObjectArrayList<>(4));
    }

    public void addTicketWithRadius(TicketType ticketType, ChunkPos chunkPos, int i) {
        Ticket ticket = new Ticket(ticketType, ChunkLevel.byStatus(FullChunkStatus.FULL) - i);
        this.addTicket(chunkPos.toLong(), ticket);
    }

    public void addTicket(Ticket ticket, ChunkPos chunkPos) {
        this.addTicket(chunkPos.toLong(), ticket);
    }

    public boolean addTicket(long l, Ticket ticket) {
        List<Ticket> list = this.getOrCreateTickets(l);

        for (Ticket ticket2 : list) {
            if (isTicketSameTypeAndLevel(ticket, ticket2)) {
                ticket2.resetTicksLeft();
                this.setDirty();
                return false;
            }
        }

        int i = getTicketLevelAt(list, true);
        int j = getTicketLevelAt(list, false);
        list.add(ticket);
        if (ticket.getType().doesSimulate() && ticket.getTicketLevel() < i && this.simulationChunkUpdatedListener != null) {
            this.simulationChunkUpdatedListener.update(l, ticket.getTicketLevel(), true);
        }

        if (ticket.getType().doesLoad() && ticket.getTicketLevel() < j && this.loadingChunkUpdatedListener != null) {
            this.loadingChunkUpdatedListener.update(l, ticket.getTicketLevel(), true);
        }

        if (ticket.getType().equals(TicketType.FORCED)) {
            this.chunksWithForcedTickets.add(l);
        }

        this.setDirty();
        return true;
    }

    private static boolean isTicketSameTypeAndLevel(Ticket ticket, Ticket ticket2) {
        return ticket2.getType() == ticket.getType() && ticket2.getTicketLevel() == ticket.getTicketLevel();
    }

    public int getTicketLevelAt(long l, boolean bl) {
        return getTicketLevelAt(this.getTickets(l), bl);
    }

    private static int getTicketLevelAt(List<Ticket> list, boolean bl) {
        Ticket ticket = getLowestTicket(list, bl);
        return ticket == null ? ChunkLevel.MAX_LEVEL + 1 : ticket.getTicketLevel();
    }

    @Nullable
    private static Ticket getLowestTicket(@Nullable List<Ticket> list, boolean bl) {
        if (list == null) {
            return null;
        }

        Ticket ticket = null;

        for (Ticket ticket2 : list) {
            if (ticket == null || ticket2.getTicketLevel() < ticket.getTicketLevel()) {
                if (bl && ticket2.getType().doesSimulate()) {
                    ticket = ticket2;
                } else if (!bl && ticket2.getType().doesLoad()) {
                    ticket = ticket2;
                }
            }
        }

        return ticket;
    }

    public void removeTicketWithRadius(TicketType ticketType, ChunkPos chunkPos, int i) {
        Ticket ticket = new Ticket(ticketType, ChunkLevel.byStatus(FullChunkStatus.FULL) - i);
        this.removeTicket(chunkPos.toLong(), ticket);
    }

    public void removeTicket(Ticket ticket, ChunkPos chunkPos) {
        this.removeTicket(chunkPos.toLong(), ticket);
    }

    public boolean removeTicket(long l, Ticket ticket) {
        List<Ticket> list = this.tickets.get(l);
        if (list == null) {
            return false;
        }

        boolean bl = false;
        Iterator<Ticket> iterator = list.iterator();

        while (iterator.hasNext()) {
            Ticket ticket2 = iterator.next();
            if (isTicketSameTypeAndLevel(ticket, ticket2)) {
                iterator.remove();
                bl = true;
                break;
            }
        }

        if (!bl) {
            return false;
        }

        if (list.isEmpty()) {
            this.tickets.remove(l);
        }

        if (ticket.getType().doesSimulate() && this.simulationChunkUpdatedListener != null) {
            this.simulationChunkUpdatedListener.update(l, getTicketLevelAt(list, true), false);
        }

        if (ticket.getType().doesLoad() && this.loadingChunkUpdatedListener != null) {
            this.loadingChunkUpdatedListener.update(l, getTicketLevelAt(list, false), false);
        }

        if (ticket.getType().equals(TicketType.FORCED)) {
            this.updateForcedChunks();
        }

        this.setDirty();
        return true;
    }

    private void updateForcedChunks() {
        this.chunksWithForcedTickets = this.getAllChunksWithTicketThat(ticket -> ticket.getType().equals(TicketType.FORCED));
    }

    public String getTicketDebugString(long l, boolean bl) {
        List<Ticket> list = this.getTickets(l);
        Ticket ticket = getLowestTicket(list, bl);
        return ticket == null ? "no_ticket" : ticket.toString();
    }

    public void purgeStaleTickets() {
        this.removeTicketIf(ticket -> {
            ticket.decreaseTicksLeft();
            return ticket.isTimedOut();
        }, null);
        this.setDirty();
    }

    public void deactivateTicketsOnClosing() {
        this.removeTicketIf(ticket -> ticket.getType() != TicketType.UNKNOWN, this.deactivatedTickets);
    }

    public void removeTicketIf(Predicate<Ticket> predicate, @Nullable Long2ObjectOpenHashMap<List<Ticket>> long2ObjectOpenHashMap) {
        ObjectIterator<Entry<List<Ticket>>> objectIterator = this.tickets.long2ObjectEntrySet().fastIterator();
        boolean bl = false;

        while (objectIterator.hasNext()) {
            Entry<List<Ticket>> entry = objectIterator.next();
            Iterator<Ticket> iterator = entry.getValue().iterator();
            boolean bl2 = false;
            boolean bl3 = false;

            while (iterator.hasNext()) {
                Ticket ticket = iterator.next();
                if (predicate.test(ticket)) {
                    if (long2ObjectOpenHashMap != null) {
                        List<Ticket> list = long2ObjectOpenHashMap.computeIfAbsent(entry.getLongKey(), l -> new ObjectArrayList<>(entry.getValue().size()));
                        list.add(ticket);
                    }

                    iterator.remove();
                    if (ticket.getType().doesLoad()) {
                        bl3 = true;
                    }

                    if (ticket.getType().doesSimulate()) {
                        bl2 = true;
                    }

                    if (ticket.getType().equals(TicketType.FORCED)) {
                        bl = true;
                    }
                }
            }

            if (bl3 || bl2) {
                if (bl3 && this.loadingChunkUpdatedListener != null) {
                    this.loadingChunkUpdatedListener.update(entry.getLongKey(), getTicketLevelAt(entry.getValue(), false), false);
                }

                if (bl2 && this.simulationChunkUpdatedListener != null) {
                    this.simulationChunkUpdatedListener.update(entry.getLongKey(), getTicketLevelAt(entry.getValue(), true), false);
                }

                this.setDirty();
                if (entry.getValue().isEmpty()) {
                    objectIterator.remove();
                }
            }
        }

        if (bl) {
            this.updateForcedChunks();
        }
    }

    public void replaceTicketLevelOfType(int i, TicketType ticketType) {
        List<Pair<Ticket, Long>> list = new ArrayList<>();

        for (Entry<List<Ticket>> entry : this.tickets.long2ObjectEntrySet()) {
            for (Ticket ticket : entry.getValue()) {
                if (ticket.getType() == ticketType) {
                    list.add(Pair.of(ticket, entry.getLongKey()));
                }
            }
        }

        for (Pair<Ticket, Long> pair : list) {
            Long long_ = pair.getSecond();
            Ticket ticket2 = pair.getFirst();
            this.removeTicket(long_, ticket2);
            TicketType ticketType2 = ticket2.getType();
            this.addTicket(long_, new Ticket(ticketType2, i));
        }
    }

    public boolean updateChunkForced(ChunkPos chunkPos, boolean bl) {
        Ticket ticket = new Ticket(TicketType.FORCED, ChunkMap.FORCED_TICKET_LEVEL);
        return bl ? this.addTicket(chunkPos.toLong(), ticket) : this.removeTicket(chunkPos.toLong(), ticket);
    }

    public LongSet getForceLoadedChunks() {
        return this.chunksWithForcedTickets;
    }

    private LongSet getAllChunksWithTicketThat(Predicate<Ticket> predicate) {
        LongOpenHashSet longOpenHashSet = new LongOpenHashSet();

        for (Entry<List<Ticket>> entry : Long2ObjectMaps.fastIterable(this.tickets)) {
            for (Ticket ticket : entry.getValue()) {
                if (predicate.test(ticket)) {
                    longOpenHashSet.add(entry.getLongKey());
                    break;
                }
            }
        }

        return longOpenHashSet;
    }

    @FunctionalInterface
    public interface ChunkUpdated {
        void update(long l, int i, boolean bl);
    }
}


package net.minecraft.server.world;

import javax.annotation.Nullable;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;
import net.minecraft.util.Util;

/**
 * Represents a chunk ticket, which specifies the reason a chunk has been loaded.
 */
public class ChunkTicket {
    private final ChunkTicketType type;
    private final int level;
    private long ticksLeft;

    @Nullable
    public static ChunkTicket fromNbt(NbtCompound nbt) {
        ChunkTicketType chunkTicketType = Registries.TICKET_TYPE.get(Identifier.tryParse(nbt.getString("type")));
        if (chunkTicketType == null) {
            return null;
        } else {
            int i = nbt.getInt("level");
            if (chunkTicketType.canExpire()) {
                long l = nbt.getLong("ticks_left");
                return new ChunkTicket(chunkTicketType, i, l);
            } else {
                return new ChunkTicket(chunkTicketType, i, 0L);
            }
        }
    }

    public void writeNbt(NbtCompound nbt) {
        Identifier identifier = Registries.TICKET_TYPE.getId(this.type);
        if (identifier == null) {
            throw new IllegalStateException("Unrecognised ticket type: " + this.type);
        }

        nbt.putString("type", identifier.toString());
        nbt.putInt("level", this.level);
        if (this.type.canExpire()) {
            nbt.putLong("ticks_left", this.ticksLeft);
        }
    }

    public ChunkTicket(ChunkTicketType type, int level) {
        this(type, level, type.expiryTicks());
    }

    private ChunkTicket(ChunkTicketType type, int level, long ticksLeft) {
        this.type = type;
        this.level = level;
        this.ticksLeft = ticksLeft;
    }

    @Override
    public String toString() {
        return this.type.canExpire()
            ? "Ticket["
                + Util.registryValueToString(Registries.TICKET_TYPE, this.type)
                + " "
                + this.level
                + "] with "
                + this.ticksLeft
                + " ticks left ( out of"
                + this.type.expiryTicks()
                + ")"
            : "Ticket[" + Util.registryValueToString(Registries.TICKET_TYPE, this.type) + " " + this.level + "] with no timeout";
    }

    public ChunkTicketType getType() {
        return this.type;
    }

    public int getLevel() {
        return this.level;
    }

    public void refreshExpiry() {
        this.ticksLeft = this.type.expiryTicks();
    }

    public void tick() {
        if (this.type.canExpire()) {
            this.ticksLeft--;
        }
    }

    public boolean isExpired() {
        return this.type.canExpire() && this.ticksLeft <= 0L;
    }
}


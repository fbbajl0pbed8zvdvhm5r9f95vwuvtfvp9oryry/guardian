package net.minecraft.server.level;

import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;

public class Ticket {
    private final TicketType type;
    private final int ticketLevel;
    private long ticksLeft;

    @Nullable
    public static Ticket load(CompoundTag compoundTag) {
        TicketType ticketType = BuiltInRegistries.TICKET_TYPE.getValue(ResourceLocation.tryParse(compoundTag.getString("type")));
        if (ticketType == null) {
            return null;
        } else {
            int i = compoundTag.getInt("level");
            if (ticketType.hasTimeout()) {
                long l = compoundTag.getLong("ticks_left");
                return new Ticket(ticketType, i, l);
            } else {
                return new Ticket(ticketType, i, 0L);
            }
        }
    }

    public void save(CompoundTag compoundTag) {
        ResourceLocation resourceLocation = BuiltInRegistries.TICKET_TYPE.getKey(this.type);
        if (resourceLocation == null) {
            throw new IllegalStateException("Unrecognised ticket type: " + this.type);
        }

        compoundTag.putString("type", resourceLocation.toString());
        compoundTag.putInt("level", this.ticketLevel);
        if (this.type.hasTimeout()) {
            compoundTag.putLong("ticks_left", this.ticksLeft);
        }
    }

    public Ticket(TicketType ticketType, int i) {
        this(ticketType, i, ticketType.timeout());
    }

    private Ticket(TicketType ticketType, int i, long l) {
        this.type = ticketType;
        this.ticketLevel = i;
        this.ticksLeft = l;
    }

    @Override
    public String toString() {
        return this.type.hasTimeout()
            ? "Ticket["
                + Util.getRegisteredName(BuiltInRegistries.TICKET_TYPE, this.type)
                + " "
                + this.ticketLevel
                + "] with "
                + this.ticksLeft
                + " ticks left ( out of"
                + this.type.timeout()
                + ")"
            : "Ticket[" + Util.getRegisteredName(BuiltInRegistries.TICKET_TYPE, this.type) + " " + this.ticketLevel + "] with no timeout";
    }

    public TicketType getType() {
        return this.type;
    }

    public int getTicketLevel() {
        return this.ticketLevel;
    }

    public void resetTicksLeft() {
        this.ticksLeft = this.type.timeout();
    }

    public void decreaseTicksLeft() {
        if (this.type.hasTimeout()) {
            this.ticksLeft--;
        }
    }

    public boolean isTimedOut() {
        return this.type.hasTimeout() && this.ticksLeft <= 0L;
    }
}


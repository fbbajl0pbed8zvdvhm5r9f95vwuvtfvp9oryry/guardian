package net.minecraft.advancement;

import net.minecraft.network.PacketByteBuf;
import net.minecraft.util.Identifier;

public record AdvancementEntry(Identifier id, Advancement value) {
    public void write(PacketByteBuf buf) {
        buf.writeIdentifier(this.id);
        this.value.write(buf);
    }

    public static AdvancementEntry read(PacketByteBuf buf) {
        return new AdvancementEntry(buf.readIdentifier(), Advancement.read(buf));
    }

    @Override
    public boolean equals(Object o) {
        return this == o ? true : o instanceof AdvancementEntry advancementEntry && this.id.equals(advancementEntry.id);
    }

    @Override
    public int hashCode() {
        return this.id.hashCode();
    }

    @Override
    public String toString() {
        return this.id.toString();
    }
}


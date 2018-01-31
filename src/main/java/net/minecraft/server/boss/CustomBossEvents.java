package net.minecraft.server.boss;

import com.google.common.collect.Maps;
import java.util.Collection;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.resource.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.text.Text;

public class CustomBossEvents {
    private final MinecraftServer server;
    private final Map<Identifier, CustomBossEvent> events = Maps.newHashMap();

    public CustomBossEvents(MinecraftServer minecraftServer) {
        this.server = minecraftServer;
    }

    @Nullable
    public CustomBossEvent get(Identifier identifier) {
        return this.events.get(identifier);
    }

    public CustomBossEvent create(Identifier identifier, Text text) {
        CustomBossEvent customBossEvent = new CustomBossEvent(identifier, text);
        this.events.put(identifier, customBossEvent);
        return customBossEvent;
    }

    public void remove(CustomBossEvent customBossEvent) {
        this.events.remove(customBossEvent.getKey());
    }

    public Collection<Identifier> getKeys() {
        return this.events.keySet();
    }

    public Collection<CustomBossEvent> getEvents() {
        return this.events.values();
    }

    public NbtCompound toNbt() {
        NbtCompound nbtCompound = new NbtCompound();

        for (CustomBossEvent customBossEvent : this.events.values()) {
            nbtCompound.put(customBossEvent.getKey().toString(), customBossEvent.toNbt());
        }

        return nbtCompound;
    }

    public void readNbt(NbtCompound nbtCompound) {
        for (String string : nbtCompound.getKeys()) {
            Identifier identifier = new Identifier(string);
            this.events.put(identifier, CustomBossEvent.fromNbt(nbtCompound.getCompound(string), identifier));
        }
    }

    public void onPlayerConnect(ServerPlayerEntity serverPlayerEntity) {
        for (CustomBossEvent customBossEvent : this.events.values()) {
            customBossEvent.onPlayerConnect(serverPlayerEntity);
        }
    }

    public void onPlayerDisconnect(ServerPlayerEntity serverPlayerEntity) {
        for (CustomBossEvent customBossEvent : this.events.values()) {
            customBossEvent.onPlayerDisconnect(serverPlayerEntity);
        }
    }
}


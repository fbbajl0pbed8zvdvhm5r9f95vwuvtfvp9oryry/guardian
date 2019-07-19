package net.minecraft.server.bossevents;

import com.google.common.collect.Maps;
import java.util.Collection;
import java.util.Iterator;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

public class CustomBossEvents {
    private final MinecraftServer server;
    private final Map<ResourceLocation, CustomBossEvent> events = Maps.newHashMap();

    public CustomBossEvents(MinecraftServer minecraftServer) {
        this.server = minecraftServer;
    }

    @Nullable
    public CustomBossEvent get(ResourceLocation resourceLocation) {
        return (CustomBossEvent)this.events.get(resourceLocation);
    }

    public CustomBossEvent create(ResourceLocation resourceLocation, Component component) {
        CustomBossEvent customBossEvent = new CustomBossEvent(resourceLocation, component);
        this.events.put(resourceLocation, customBossEvent);
        return customBossEvent;
    }

    public void remove(CustomBossEvent customBossEvent) {
        this.events.remove(customBossEvent.getTextId());
    }

    public Collection<ResourceLocation> getIds() {
        return this.events.keySet();
    }

    public Collection<CustomBossEvent> getEvents() {
        return this.events.values();
    }

    public CompoundTag save() {
        CompoundTag compoundTag = new CompoundTag();
        Iterator var2 = this.events.values().iterator();

        while(var2.hasNext()) {
            CustomBossEvent customBossEvent = (CustomBossEvent)var2.next();
            compoundTag.put(customBossEvent.getTextId().toString(), customBossEvent.save());
        }

        return compoundTag;
    }

    public void load(CompoundTag compoundTag) {
        Iterator var2 = compoundTag.getAllKeys().iterator();

        while(var2.hasNext()) {
            String string = (String)var2.next();
            ResourceLocation resourceLocation = new ResourceLocation(string);
            this.events.put(resourceLocation, CustomBossEvent.load(compoundTag.getCompound(string), resourceLocation));
        }

    }

    public void onPlayerConnect(ServerPlayer serverPlayer) {
        Iterator var2 = this.events.values().iterator();

        while(var2.hasNext()) {
            CustomBossEvent customBossEvent = (CustomBossEvent)var2.next();
            customBossEvent.onPlayerConnect(serverPlayer);
        }

    }

    public void onPlayerDisconnect(ServerPlayer serverPlayer) {
        Iterator var2 = this.events.values().iterator();

        while(var2.hasNext()) {
            CustomBossEvent customBossEvent = (CustomBossEvent)var2.next();
            customBossEvent.onPlayerDisconnect(serverPlayer);
        }

    }
}


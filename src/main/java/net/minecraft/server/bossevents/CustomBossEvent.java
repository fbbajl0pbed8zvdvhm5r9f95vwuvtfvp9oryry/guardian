package net.minecraft.server.bossevents;

import com.google.common.collect.Sets;
import java.util.Collection;
import java.util.Iterator;
import java.util.Set;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;

public class CustomBossEvent extends ServerBossEvent {
    private final ResourceLocation id;
    private final Set<UUID> players = Sets.newHashSet();
    private int value;
    private int max = 100;

    public CustomBossEvent(ResourceLocation resourceLocation, Component component) {
        super(component, BossEvent.BossBarColor.WHITE, BossEvent.BossBarOverlay.PROGRESS);
        this.id = resourceLocation;
        this.setProgress(0.0F);
    }

    public ResourceLocation getTextId() {
        return this.id;
    }

    public void addPlayer(ServerPlayer serverPlayer) {
        super.addPlayer(serverPlayer);
        this.players.add(serverPlayer.getUUID());
    }

    public void addOfflinePlayer(UUID uUID) {
        this.players.add(uUID);
    }

    public void removePlayer(ServerPlayer serverPlayer) {
        super.removePlayer(serverPlayer);
        this.players.remove(serverPlayer.getUUID());
    }

    public void removeAllPlayers() {
        super.removeAllPlayers();
        this.players.clear();
    }

    public int getValue() {
        return this.value;
    }

    public int getMax() {
        return this.max;
    }

    public void setValue(int i) {
        this.value = i;
        this.setProgress(Mth.clamp((float)i / (float)this.max, 0.0F, 1.0F));
    }

    public void setMax(int i) {
        this.max = i;
        this.setProgress(Mth.clamp((float)this.value / (float)i, 0.0F, 1.0F));
    }

    public final Component getDisplayName() {
        return ComponentUtils.wrapInSquareBrackets(this.getName()).withStyle((style) -> {
            return style.withColor(this.getColor().getFormatting()).withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, Component.literal(this.getTextId().toString()))).withInsertion(this.getTextId().toString());
        });
    }

    public boolean setPlayers(Collection<ServerPlayer> collection) {
        Set<UUID> set = Sets.newHashSet();
        Set<ServerPlayer> set2 = Sets.newHashSet();
        Iterator var4 = this.players.iterator();

        UUID uUID3;
        boolean bl2;
        Iterator var7;
        while(var4.hasNext()) {
            uUID3 = (UUID)var4.next();
            bl2 = false;
            var7 = collection.iterator();

            while(var7.hasNext()) {
                ServerPlayer serverPlayer = (ServerPlayer)var7.next();
                if (serverPlayer.getUUID().equals(uUID3)) {
                    bl2 = true;
                    break;
                }
            }

            if (!bl2) {
                set.add(uUID3);
            }
        }

        var4 = collection.iterator();

        ServerPlayer serverPlayer4;
        while(var4.hasNext()) {
            serverPlayer4 = (ServerPlayer)var4.next();
            bl2 = false;
            var7 = this.players.iterator();

            while(var7.hasNext()) {
                UUID uUID2 = (UUID)var7.next();
                if (serverPlayer4.getUUID().equals(uUID2)) {
                    bl2 = true;
                    break;
                }
            }

            if (!bl2) {
                set2.add(serverPlayer4);
            }
        }

        for(var4 = set.iterator(); var4.hasNext(); this.players.remove(uUID3)) {
            uUID3 = (UUID)var4.next();
            Iterator var11 = this.getPlayers().iterator();

            while(var11.hasNext()) {
                ServerPlayer serverPlayer3 = (ServerPlayer)var11.next();
                if (serverPlayer3.getUUID().equals(uUID3)) {
                    this.removePlayer(serverPlayer3);
                    break;
                }
            }
        }

        var4 = set2.iterator();

        while(var4.hasNext()) {
            serverPlayer4 = (ServerPlayer)var4.next();
            this.addPlayer(serverPlayer4);
        }

        return !set.isEmpty() || !set2.isEmpty();
    }

    public CompoundTag save() {
        CompoundTag compoundTag = new CompoundTag();
        compoundTag.putString("Name", Component.Serializer.toJson(this.name));
        compoundTag.putBoolean("Visible", this.isVisible());
        compoundTag.putInt("Value", this.value);
        compoundTag.putInt("Max", this.max);
        compoundTag.putString("Color", this.getColor().getName());
        compoundTag.putString("Overlay", this.getOverlay().getName());
        compoundTag.putBoolean("DarkenScreen", this.shouldDarkenScreen());
        compoundTag.putBoolean("PlayBossMusic", this.shouldPlayBossMusic());
        compoundTag.putBoolean("CreateWorldFog", this.shouldCreateWorldFog());
        ListTag listTag = new ListTag();
        Iterator var3 = this.players.iterator();

        while(var3.hasNext()) {
            UUID uUID = (UUID)var3.next();
            listTag.add(NbtUtils.createUUID(uUID));
        }

        compoundTag.put("Players", listTag);
        return compoundTag;
    }

    public static CustomBossEvent load(CompoundTag compoundTag, ResourceLocation resourceLocation) {
        CustomBossEvent customBossEvent = new CustomBossEvent(resourceLocation, Component.Serializer.fromJson(compoundTag.getString("Name")));
        customBossEvent.setVisible(compoundTag.getBoolean("Visible"));
        customBossEvent.setValue(compoundTag.getInt("Value"));
        customBossEvent.setMax(compoundTag.getInt("Max"));
        customBossEvent.setColor(BossEvent.BossBarColor.byName(compoundTag.getString("Color")));
        customBossEvent.setOverlay(BossEvent.BossBarOverlay.byName(compoundTag.getString("Overlay")));
        customBossEvent.setDarkenScreen(compoundTag.getBoolean("DarkenScreen"));
        customBossEvent.setPlayBossMusic(compoundTag.getBoolean("PlayBossMusic"));
        customBossEvent.setCreateWorldFog(compoundTag.getBoolean("CreateWorldFog"));
        ListTag listTag = compoundTag.getList("Players", 11);
        Iterator var4 = listTag.iterator();

        while(var4.hasNext()) {
            Tag tag = (Tag)var4.next();
            customBossEvent.addOfflinePlayer(NbtUtils.loadUUID(tag));
        }

        return customBossEvent;
    }

    public void onPlayerConnect(ServerPlayer serverPlayer) {
        if (this.players.contains(serverPlayer.getUUID())) {
            this.addPlayer(serverPlayer);
        }

    }

    public void onPlayerDisconnect(ServerPlayer serverPlayer) {
        super.removePlayer(serverPlayer);
    }
}


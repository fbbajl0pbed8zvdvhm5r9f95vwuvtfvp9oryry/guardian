package net.minecraft.server.boss;

import com.google.common.collect.Sets;
import java.util.Collection;
import java.util.Set;
import java.util.UUID;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.resource.Identifier;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.server.world.ServerBossEvent;
import net.minecraft.text.HoverEvent;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;
import net.minecraft.text.TextUtils;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.BossEvent;

public class CustomBossEvent extends ServerBossEvent {
    private final Identifier key;
    private final Set<UUID> players = Sets.newHashSet();
    private int value = 0;
    private int maxValue = 100;

    public CustomBossEvent(Identifier identifier, Text text) {
        super(text, BossEvent.BossBarColor.WHITE, BossEvent.BossBarOverlay.PROGRESS);
        this.key = identifier;
        this.setProgress(0.0F);
    }

    public Identifier getKey() {
        return this.key;
    }

    @Override
    public void addPlayer(ServerPlayerEntity serverPlayerEntity) {
        super.addPlayer(serverPlayerEntity);
        this.players.add(serverPlayerEntity.getUuid());
    }

    public void addPlayer(UUID uUID) {
        this.players.add(uUID);
    }

    @Override
    public void removePlayer(ServerPlayerEntity serverPlayerEntity) {
        super.removePlayer(serverPlayerEntity);
        this.players.remove(serverPlayerEntity.getUuid());
    }

    @Override
    public void clearPlayers() {
        super.clearPlayers();
        this.players.clear();
    }

    public int getValue() {
        return this.value;
    }

    public int getMaxValue() {
        return this.maxValue;
    }

    public void setValue(int i) {
        this.value = i;
        this.setProgress(MathHelper.clamp((float)i / this.maxValue, 0.0F, 1.0F));
    }

    public void setMaxValue(int i) {
        this.maxValue = i;
        this.setProgress(MathHelper.clamp((float)this.value / i, 0.0F, 1.0F));
    }

    public final Text getDisplayName() {
        Text text = TextUtils.wrapInSquareBrackets(this.getName());
        text.getStyle().setColor(this.getColor().getColor());
        text.getStyle().setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, new LiteralText(this.getKey().toString())));
        text.getStyle().setInsertion(this.getKey().toString());
        return text;
    }

    public boolean setPlayers(Collection<ServerPlayerEntity> collection) {
        Set<UUID> set = Sets.newHashSet();
        Set<ServerPlayerEntity> set2 = Sets.newHashSet();

        for (UUID uUID : this.players) {
            boolean bl = false;

            for (ServerPlayerEntity serverPlayerEntity : collection) {
                if (serverPlayerEntity.getUuid().equals(uUID)) {
                    bl = true;
                    break;
                }
            }

            if (!bl) {
                set.add(uUID);
            }
        }

        for (ServerPlayerEntity serverPlayerEntity2 : collection) {
            boolean bl2 = false;

            for (UUID uUID2 : this.players) {
                if (serverPlayerEntity2.getUuid().equals(uUID2)) {
                    bl2 = true;
                    break;
                }
            }

            if (!bl2) {
                set2.add(serverPlayerEntity2);
            }
        }

        for (UUID uUID3 : set) {
            for (ServerPlayerEntity serverPlayerEntity3 : this.getPlayers()) {
                if (serverPlayerEntity3.getUuid().equals(uUID3)) {
                    this.removePlayer(serverPlayerEntity3);
                    break;
                }
            }

            this.players.remove(uUID3);
        }

        for (ServerPlayerEntity serverPlayerEntity4 : set2) {
            this.addPlayer(serverPlayerEntity4);
        }

        return !set.isEmpty() || !set2.isEmpty();
    }

    public NbtCompound toNbt() {
        NbtCompound nbtCompound = new NbtCompound();
        nbtCompound.putString("Name", Text.Serializer.toJson(this.name));
        nbtCompound.putBoolean("Visible", this.isVisible());
        nbtCompound.putInt("Value", this.value);
        nbtCompound.putInt("Max", this.maxValue);
        nbtCompound.putString("Color", this.getColor().getId());
        nbtCompound.putString("Overlay", this.getOverlay().getId());
        nbtCompound.putBoolean("DarkenScreen", this.hasScreenEffects());
        nbtCompound.putBoolean("PlayBossMusic", this.hasMusic());
        nbtCompound.putBoolean("CreateWorldFog", this.hasFog());
        NbtList nbtList = new NbtList();

        for (UUID uUID : this.players) {
            nbtList.addElement(NbtUtils.writeUuid(uUID));
        }

        nbtCompound.put("Players", nbtList);
        return nbtCompound;
    }

    public static CustomBossEvent fromNbt(NbtCompound nbtCompound, Identifier identifier) {
        CustomBossEvent customBossEvent = new CustomBossEvent(identifier, Text.Serializer.fromJson(nbtCompound.getString("Name")));
        customBossEvent.setVisible(nbtCompound.getBoolean("Visible"));
        customBossEvent.setValue(nbtCompound.getInt("Value"));
        customBossEvent.setMaxValue(nbtCompound.getInt("Max"));
        customBossEvent.setColor(BossEvent.BossBarColor.byId(nbtCompound.getString("Color")));
        customBossEvent.setOverlay(BossEvent.BossBarOverlay.byId(nbtCompound.getString("Overlay")));
        customBossEvent.setHasScreenEffects(nbtCompound.getBoolean("DarkenScreen"));
        customBossEvent.setHasMusic(nbtCompound.getBoolean("PlayBossMusic"));
        customBossEvent.setHasFog(nbtCompound.getBoolean("CreateWorldFog"));
        NbtList nbtList = nbtCompound.getList("Players", 10);

        for (int i = 0; i < nbtList.size(); i++) {
            customBossEvent.addPlayer(NbtUtils.readUuid(nbtList.getCompound(i)));
        }

        return customBossEvent;
    }

    public void onPlayerConnect(ServerPlayerEntity serverPlayerEntity) {
        if (this.players.contains(serverPlayerEntity.getUuid())) {
            this.addPlayer(serverPlayerEntity);
        }
    }

    public void onPlayerDisconnect(ServerPlayerEntity serverPlayerEntity) {
        super.removePlayer(serverPlayerEntity);
    }
}


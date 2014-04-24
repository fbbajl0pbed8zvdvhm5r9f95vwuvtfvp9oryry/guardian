package net.minecraft.server;

import com.google.common.base.Charsets;
import com.google.common.collect.Iterators;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.io.Files;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.mojang.authlib.Agent;
import com.mojang.authlib.GameProfile;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.lang.reflect.ParameterizedType;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.LinkedList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import net.minecraft.entity.living.player.PlayerEntity;
import org.apache.commons.io.IOUtils;

public class GameProfileCache {
    public static final SimpleDateFormat DATE_FORMAT = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss Z");
    private final Map profilesByName = Maps.newHashMap();
    private final Map profilesByUuid = Maps.newHashMap();
    private final LinkedList saveQueue = Lists.newLinkedList();
    private final MinecraftServer server;
    protected final Gson gson;
    private final File file;
    private static final ParameterizedType ENTRY_TYPE = new GameProfileCache__84761093();

    public GameProfileCache(MinecraftServer var1, File var2) {
        this.server = var1;
        this.file = var2;
        GsonBuilder var3 = new GsonBuilder();
        var3.registerTypeHierarchyAdapter(GameProfileCache__Entry.class, new GameProfileCache__Serializer(this, null));
        this.gson = var3.create();
        this.load();
    }

    private static GameProfile find(MinecraftServer var0, String var1) {
        GameProfile[] var2 = new GameProfile[1];
        GameProfileCache__98013550 var3 = new GameProfileCache__98013550(var2);
        var0.getGameProfileRepository().findProfilesByNames(new String[]{var1}, Agent.MINECRAFT, var3);
        if (!var0.isOnlineMode() && var2[0] == null) {
            UUID var4 = PlayerEntity.getUuid(new GameProfile(null, var1));
            GameProfile var5 = new GameProfile(var4, var1);
            var3.onProfileLookupSucceeded(var5);
        }

        return var2[0];
    }

    public void add(GameProfile var1) {
        this.add(var1, null);
    }

    private void add(GameProfile var1, Date var2) {
        UUID var3 = var1.getId();
        if (var2 == null) {
            Calendar var4 = Calendar.getInstance();
            var4.setTime(new Date());
            var4.add(2, 1);
            var2 = var4.getTime();
        }

        String var7 = var1.getName().toLowerCase(Locale.ROOT);
        GameProfileCache__Entry var5 = new GameProfileCache__Entry(this, var1, var2, null);
        if (this.profilesByUuid.containsKey(var3)) {
            GameProfileCache__Entry var6 = (GameProfileCache__Entry)this.profilesByUuid.get(var3);
            this.profilesByName.remove(var6.getProfile().getName().toLowerCase(Locale.ROOT));
            this.profilesByName.put(var1.getName().toLowerCase(Locale.ROOT), var5);
            this.saveQueue.remove(var1);
        } else {
            this.profilesByUuid.put(var3, var5);
            this.profilesByName.put(var7, var5);
        }

        this.saveQueue.addFirst(var1);
    }

    public GameProfile get(String var1) {
        String var2 = var1.toLowerCase(Locale.ROOT);
        GameProfileCache__Entry var3 = (GameProfileCache__Entry)this.profilesByName.get(var2);
        if (var3 != null && new Date().getTime() >= GameProfileCache__Entry.m_17090283(var3).getTime()) {
            this.profilesByUuid.remove(var3.getProfile().getId());
            this.profilesByName.remove(var3.getProfile().getName().toLowerCase(Locale.ROOT));
            this.saveQueue.remove(var3.getProfile());
            var3 = null;
        }

        if (var3 != null) {
            GameProfile var4 = var3.getProfile();
            this.saveQueue.remove(var4);
            this.saveQueue.addFirst(var4);
        } else {
            GameProfile var5 = find(this.server, var2);
            if (var5 != null) {
                this.add(var5);
                var3 = (GameProfileCache__Entry)this.profilesByName.get(var2);
            }
        }

        this.save();
        return var3 == null ? null : var3.getProfile();
    }

    public String[] getNames() {
        ArrayList var1 = Lists.newArrayList(this.profilesByName.keySet());
        return var1.toArray(new String[var1.size()]);
    }

    public GameProfile get(UUID var1) {
        GameProfileCache__Entry var2 = (GameProfileCache__Entry)this.profilesByUuid.get(var1);
        return var2 == null ? null : var2.getProfile();
    }

    private GameProfileCache__Entry getEntry(UUID var1) {
        GameProfileCache__Entry var2 = (GameProfileCache__Entry)this.profilesByUuid.get(var1);
        if (var2 != null) {
            GameProfile var3 = var2.getProfile();
            this.saveQueue.remove(var3);
            this.saveQueue.addFirst(var3);
        }

        return var2;
    }

    public void load() {
        List var1 = null;
        BufferedReader var2 = null;

        label53: {
            try {
                var2 = Files.newReader(this.file, Charsets.UTF_8);
                var1 = this.gson.fromJson(var2, ENTRY_TYPE);
                break label53;
            } catch (FileNotFoundException var7) {
            } finally {
                IOUtils.closeQuietly(var2);
            }

            return;
        }

        if (var1 != null) {
            this.profilesByName.clear();
            this.profilesByUuid.clear();
            this.saveQueue.clear();

            for (GameProfileCache__Entry var4 : Lists.reverse(var1)) {
                if (var4 != null) {
                    this.add(var4.getProfile(), var4.getExpirationDate());
                }
            }
        }
    }

    public void save() {
        String var1 = this.gson.toJson(this.getSaveQueue(1000));
        BufferedWriter var2 = null;

        try {
            var2 = Files.newWriter(this.file, Charsets.UTF_8);
            var2.write(var1);
            return;
        } catch (FileNotFoundException var8) {
            return;
        } catch (IOException var9) {
        } finally {
            IOUtils.closeQuietly(var2);
        }
    }

    private List getSaveQueue(int var1) {
        ArrayList var2 = Lists.newArrayList();

        for (GameProfile var5 : Lists.newArrayList(Iterators.limit(this.saveQueue.iterator(), var1))) {
            GameProfileCache__Entry var6 = this.getEntry(var5.getId());
            if (var6 != null) {
                var2.add(var6);
            }
        }

        return var2;
    }
}


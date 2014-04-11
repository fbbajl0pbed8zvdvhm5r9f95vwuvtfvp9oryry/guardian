package net.minecraft.util;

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
import net.minecraft.class_2117;
import net.minecraft.class_2118;
import net.minecraft.class_2119;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.class_2120;
import org.apache.commons.io.IOUtils;

public class UserCache {
    public static final SimpleDateFormat EXPIRATION_DATE_FORMAT = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss Z");
    private final Map byName = Maps.newHashMap();
    private final Map byUuid = Maps.newHashMap();
    private final LinkedList profiles = Lists.newLinkedList();
    private final MinecraftServer server;
    protected final Gson gson;
    private final File cacheFile;
    private static final ParameterizedType ENTRY_LIST_TYPE = new class_2118();

    public UserCache(MinecraftServer var1, File var2) {
        this.server = var1;
        this.cacheFile = var2;
        GsonBuilder var3 = new GsonBuilder();
        var3.registerTypeHierarchyAdapter(class_2119.class, new class_2120(this, null));
        this.gson = var3.create();
        this.load();
    }

    private static GameProfile method_8188(MinecraftServer var0, String var1) {
        GameProfile[] var2 = new GameProfile[1];
        class_2117 var3 = new class_2117(var2);
        var0.getGameProfileRepo().findProfilesByNames(new String[]{var1}, Agent.MINECRAFT, var3);
        if (!var0.isOnlineMode() && var2[0] == null) {
            UUID var4 = PlayerEntity.getUuidFromProfile(new GameProfile(null, var1));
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

        String var10 = var1.getName().toLowerCase(Locale.ROOT);
        class_2119 var5 = new class_2119(this, var1, var2, null);
        synchronized (this.profiles) {
            if (this.byUuid.containsKey(var3)) {
                class_2119 var7 = (class_2119)this.byUuid.get(var3);
                this.byName.remove(var7.method_8192().getName().toLowerCase(Locale.ROOT));
                this.byName.put(var1.getName().toLowerCase(Locale.ROOT), var5);
                this.profiles.remove(var1);
            } else {
                this.byUuid.put(var3, var5);
                this.byName.put(var10, var5);
            }

            this.profiles.addFirst(var1);
        }
    }

    public GameProfile findByName(String var1) {
        String var2 = var1.toLowerCase(Locale.ROOT);
        class_2119 var3 = (class_2119)this.byName.get(var2);
        if (var3 != null && new Date().getTime() >= class_2119.method_8193(var3).getTime()) {
            this.byUuid.remove(var3.method_8192().getId());
            this.byName.remove(var3.method_8192().getName().toLowerCase(Locale.ROOT));
            synchronized (this.profiles) {
                this.profiles.remove(var3.method_8192());
            }

            var3 = null;
        }

        if (var3 != null) {
            GameProfile var9 = var3.method_8192();
            synchronized (this.profiles) {
                this.profiles.remove(var9);
                this.profiles.addFirst(var9);
            }
        } else {
            GameProfile var10 = method_8188(this.server, var2);
            if (var10 != null) {
                this.add(var10);
                var3 = (class_2119)this.byName.get(var2);
            }
        }

        this.save();
        return var3 == null ? null : var3.method_8192();
    }

    public String[] getNames() {
        ArrayList var1 = Lists.newArrayList(this.byName.keySet());
        return var1.toArray(new String[var1.size()]);
    }

    public GameProfile getByUuid(UUID var1) {
        class_2119 var2 = (class_2119)this.byUuid.get(var1);
        return var2 == null ? null : var2.method_8192();
    }

    private class_2119 method_8190(UUID var1) {
        class_2119 var2 = (class_2119)this.byUuid.get(var1);
        if (var2 != null) {
            GameProfile var3 = var2.method_8192();
            synchronized (this.profiles) {
                this.profiles.remove(var3);
                this.profiles.addFirst(var3);
            }
        }

        return var2;
    }

    public void load() {
        List var1 = null;
        BufferedReader var2 = null;

        label67: {
            try {
                var2 = Files.newReader(this.cacheFile, Charsets.UTF_8);
                var1 = this.gson.fromJson(var2, ENTRY_LIST_TYPE);
                break label67;
            } catch (FileNotFoundException var10) {
            } finally {
                IOUtils.closeQuietly(var2);
            }

            return;
        }

        if (var1 != null) {
            this.byName.clear();
            this.byUuid.clear();
            synchronized (this.profiles) {
                this.profiles.clear();
            }

            for (class_2119 var4 : Lists.reverse(var1)) {
                if (var4 != null) {
                    this.add(var4.method_8192(), var4.method_8194());
                }
            }
        }
    }

    public void save() {
        String var1 = this.gson.toJson(this.getLastAccessedEntries(1000));
        BufferedWriter var2 = null;

        try {
            var2 = Files.newWriter(this.cacheFile, Charsets.UTF_8);
            var2.write(var1);
            return;
        } catch (FileNotFoundException var8) {
            return;
        } catch (IOException var9) {
        } finally {
            IOUtils.closeQuietly(var2);
        }
    }

    private List getLastAccessedEntries(int var1) {
        ArrayList var2 = Lists.newArrayList();
        ArrayList var3;
        synchronized (this.profiles) {
            var3 = Lists.newArrayList(Iterators.limit(this.profiles.iterator(), var1));
        }

        for (GameProfile var5 : var3) {
            class_2119 var6 = this.method_8190(var5.getId());
            if (var6 != null) {
                var2.add(var6);
            }
        }

        return var2;
    }
}


package com.mojang.realmsclient.gui;

import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import com.mojang.realmsclient.dto.RealmsServer;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;

@Environment(EnvType.CLIENT)
public class RealmsServerList {
    private final Minecraft minecraft;
    private final Set<RealmsServer> removedServers = Sets.newHashSet();
    private List<RealmsServer> servers = Lists.newArrayList();

    public RealmsServerList(Minecraft minecraft) {
        this.minecraft = minecraft;
    }

    public List<RealmsServer> updateServersList(List<RealmsServer> servers) {
        List<RealmsServer> list = new ArrayList<>(servers);
        list.sort(new RealmsServer.McoServerComparator(this.minecraft.getUser().getName()));
        boolean bl = list.removeAll(this.removedServers);
        if (!bl) {
            this.removedServers.clear();
        }

        this.servers = list;
        return List.copyOf(this.servers);
    }

    public synchronized List<RealmsServer> removeItem(RealmsServer server) {
        this.servers.remove(server);
        this.removedServers.add(server);
        return List.copyOf(this.servers);
    }
}


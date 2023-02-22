package com.mojang.realmsclient.gui;

import com.mojang.realmsclient.client.RealmsClient;
import com.mojang.realmsclient.dto.RealmsNews;
import com.mojang.realmsclient.dto.RealmsNotification;
import com.mojang.realmsclient.dto.RealmsServer;
import com.mojang.realmsclient.dto.RealmsServerPlayerLists;
import com.mojang.realmsclient.gui.task.DataFetcher;
import com.mojang.realmsclient.gui.task.RepeatedDelayStrategy;
import com.mojang.realmsclient.util.RealmsPersistence;
import java.time.Duration;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.TimeUnit;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.Util;

@Environment(EnvType.CLIENT)
public class RealmsDataFetcher {
    public final DataFetcher dataFetcher;
    public final DataFetcher.Task<List<RealmsNotification>> notificationsTask;
    public final DataFetcher.Task<List<RealmsServer>> serverListUpdateTask;
    public final DataFetcher.Task<RealmsServerPlayerLists> liveStatsTask;
    public final DataFetcher.Task<Integer> pendingInvitesTask;
    public final DataFetcher.Task<Boolean> trialAvailabilityTask;
    public final DataFetcher.Task<RealmsNews> newsTask;
    public final RealmsNewsManager newsManager;

    public RealmsDataFetcher(RealmsClient realmsClient) {
        this.dataFetcher = new DataFetcher(Util.ioPool(), TimeUnit.MILLISECONDS, Util.timeSource);
        this.newsManager = new RealmsNewsManager(new RealmsPersistence());
        this.serverListUpdateTask = this.dataFetcher.createTask("server list", () -> {
            return realmsClient.listWorlds().servers;
        }, Duration.ofSeconds(60L), RepeatedDelayStrategy.CONSTANT);
        DataFetcher var10001 = this.dataFetcher;
        Objects.requireNonNull(realmsClient);
        this.liveStatsTask = var10001.createTask("live stats", realmsClient::getLiveStats, Duration.ofSeconds(10L), RepeatedDelayStrategy.CONSTANT);
        var10001 = this.dataFetcher;
        Objects.requireNonNull(realmsClient);
        this.pendingInvitesTask = var10001.createTask("pending invite count", realmsClient::pendingInvitesCount, Duration.ofSeconds(10L), RepeatedDelayStrategy.exponentialBackoff(360));
        var10001 = this.dataFetcher;
        Objects.requireNonNull(realmsClient);
        this.trialAvailabilityTask = var10001.createTask("trial availablity", realmsClient::trialAvailable, Duration.ofSeconds(60L), RepeatedDelayStrategy.exponentialBackoff(60));
        var10001 = this.dataFetcher;
        Objects.requireNonNull(realmsClient);
        this.newsTask = var10001.createTask("unread news", realmsClient::getNews, Duration.ofMinutes(5L), RepeatedDelayStrategy.CONSTANT);
        var10001 = this.dataFetcher;
        Objects.requireNonNull(realmsClient);
        this.notificationsTask = var10001.createTask("notifications", realmsClient::getNotifications, Duration.ofMinutes(5L), RepeatedDelayStrategy.CONSTANT);
    }
}


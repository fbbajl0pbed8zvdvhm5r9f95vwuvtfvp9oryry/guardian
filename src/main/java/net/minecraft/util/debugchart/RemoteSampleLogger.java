package net.minecraft.util.debugchart;

import net.minecraft.network.protocol.game.ClientboundDebugSamplePacket;
import net.minecraft.server.level.ServerPlayer;

public class RemoteSampleLogger extends AbstractSampleLogger {
    private final DebugSampleSubscriptionTracker subscriptionTracker;
    private final RemoteDebugSampleType sampleType;

    public RemoteSampleLogger(int i, DebugSampleSubscriptionTracker debugSampleSubscriptionTracker, RemoteDebugSampleType remoteDebugSampleType) {
        this(i, debugSampleSubscriptionTracker, remoteDebugSampleType, new long[i]);
    }

    public RemoteSampleLogger(int i, DebugSampleSubscriptionTracker debugSampleSubscriptionTracker, RemoteDebugSampleType remoteDebugSampleType, long[] ls) {
        super(i, ls);
        this.subscriptionTracker = debugSampleSubscriptionTracker;
        this.sampleType = remoteDebugSampleType;
    }

    @Override
    protected void useSample() {
        this.subscriptionTracker.broadcast(new ClientboundDebugSamplePacket((long[])this.sample.clone(), this.sampleType));
    }

    public void tick(int i) {
        this.subscriptionTracker.tick(i);
    }

    public boolean isEnabled() {
        return this.subscriptionTracker.shouldLogSamples(RemoteDebugSampleType.TICK_TIME);
    }

    public void subscribe(ServerPlayer serverPlayer, RemoteDebugSampleType remoteDebugSampleType) {
        this.subscriptionTracker.subscribe(serverPlayer, remoteDebugSampleType);
    }
}


package net.minecraft.client.gui.chat;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ServerboundChatPreviewPacket;
import net.minecraft.util.RandomSource;
import org.apache.commons.lang3.StringUtils;

@Environment(EnvType.CLIENT)
public class ClientChatPreview {
    private static final long MIN_REQUEST_INTERVAL_MS = 100L;
    private static final long MAX_REQUEST_INTERVAL_MS = 1000L;
    private static final long PREVIEW_VALID_AFTER_MS = 200L;
    private final Minecraft minecraft;
    private final QueryIdGenerator queryIdGenerator = new QueryIdGenerator();
    @Nullable
    private PendingPreview scheduledPreview;
    @Nullable
    private PendingPreview pendingPreview;
    private long lastRequestTime;
    @Nullable
    private Preview preview;

    public ClientChatPreview(Minecraft minecraft) {
        this.minecraft = minecraft;
    }

    public void tick() {
        PendingPreview pendingPreview = this.scheduledPreview;
        if (pendingPreview != null) {
            long l = Util.getMillis();
            if (this.isRequestReady(l)) {
                this.sendRequest(pendingPreview, l);
                this.scheduledPreview = null;
            }

        }
    }

    private void sendRequest(PendingPreview pendingPreview, long l) {
        ClientPacketListener clientPacketListener = this.minecraft.getConnection();
        if (clientPacketListener != null) {
            clientPacketListener.send((Packet)(new ServerboundChatPreviewPacket(pendingPreview.id(), pendingPreview.query())));
            this.pendingPreview = pendingPreview;
        } else {
            this.pendingPreview = null;
        }

        this.lastRequestTime = l;
    }

    private boolean isRequestReady(long l) {
        ClientPacketListener clientPacketListener = this.minecraft.getConnection();
        if (clientPacketListener == null) {
            return true;
        } else if (l < this.getEarliestNextRequest()) {
            return false;
        } else {
            return this.pendingPreview == null || l >= this.getLatestNextRequest();
        }
    }

    private long getEarliestNextRequest() {
        return this.lastRequestTime + 100L;
    }

    private long getLatestNextRequest() {
        return this.lastRequestTime + 1000L;
    }

    public void clear() {
        this.preview = null;
        this.scheduledPreview = null;
        this.pendingPreview = null;
    }

    public void request(String string) {
        string = normalizeQuery(string);
        if (string.isEmpty()) {
            this.preview = new Preview(Util.getMillis(), string, (Component)null);
            this.scheduledPreview = null;
            this.pendingPreview = null;
        } else {
            PendingPreview pendingPreview = this.scheduledPreview != null ? this.scheduledPreview : this.pendingPreview;
            if (pendingPreview == null || !pendingPreview.matches(string)) {
                this.scheduledPreview = new PendingPreview(this.queryIdGenerator.next(), string);
            }

        }
    }

    public void handleResponse(int i, @Nullable Component component) {
        if (this.scheduledPreview != null || this.pendingPreview != null) {
            if (this.pendingPreview != null && this.pendingPreview.matches(i)) {
                Component component2 = component != null ? component : Component.literal(this.pendingPreview.query());
                this.preview = new Preview(Util.getMillis(), this.pendingPreview.query(), (Component)component2);
                this.pendingPreview = null;
            } else {
                this.preview = null;
            }

        }
    }

    @Nullable
    public Component peek() {
        return (Component)Util.mapNullable(this.preview, Preview::response);
    }

    @Nullable
    public Component pull(String string) {
        if (this.preview != null && this.preview.canPull(string)) {
            Component component = this.preview.response();
            this.preview = null;
            return component;
        } else {
            return null;
        }
    }

    public boolean isActive() {
        return this.preview != null || this.scheduledPreview != null || this.pendingPreview != null;
    }

    static String normalizeQuery(String string) {
        return StringUtils.normalizeSpace(string.trim());
    }

    @Environment(EnvType.CLIENT)
    static class QueryIdGenerator {
        private static final int MAX_STEP = 100;
        private final RandomSource random = RandomSource.createNewThreadLocalInstance();
        private int lastId;

        public int next() {
            int i = this.lastId + this.random.nextInt(100);
            this.lastId = i;
            return i;
        }
    }

    @Environment(EnvType.CLIENT)
    static record PendingPreview(int id, String query) {
        PendingPreview(int i, String string) {
            this.id = i;
            this.query = string;
        }

        public boolean matches(int i) {
            return this.id == i;
        }

        public boolean matches(String string) {
            return this.query.equals(string);
        }

        public int id() {
            return this.id;
        }

        public String query() {
            return this.query;
        }
    }

    @Environment(EnvType.CLIENT)
    static record Preview(long receivedTimeStamp, String query, @Nullable Component response) {
        public Preview(long l, String string, @Nullable Component component) {
            string = ClientChatPreview.normalizeQuery(string);
            this.receivedTimeStamp = l;
            this.query = string;
            this.response = component;
        }

        public boolean canPull(String string) {
            if (this.query.equals(ClientChatPreview.normalizeQuery(string))) {
                long l = this.receivedTimeStamp + 200L;
                return Util.getMillis() >= l;
            } else {
                return false;
            }
        }

        public long receivedTimeStamp() {
            return this.receivedTimeStamp;
        }

        public String query() {
            return this.query;
        }

        @Nullable
        public Component response() {
            return this.response;
        }
    }
}


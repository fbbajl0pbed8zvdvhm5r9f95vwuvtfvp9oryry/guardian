package net.minecraft.client.multiplayer.chat.report;

import com.mojang.authlib.yggdrasil.request.AbuseReportRequest;
import com.mojang.realmsclient.dto.RealmsServer;
import java.util.Locale;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;

@Environment(EnvType.CLIENT)
public record ReportEnvironment(String clientVersion, @Nullable Server server) {
    public ReportEnvironment(String string, @Nullable Server server) {
        this.clientVersion = string;
        this.server = server;
    }

    public static ReportEnvironment local() {
        return create((Server)null);
    }

    public static ReportEnvironment thirdParty(String string) {
        return create(new Server.ThirdParty(string));
    }

    public static ReportEnvironment realm(RealmsServer realmsServer) {
        return create(new Server.Realm(realmsServer));
    }

    public static ReportEnvironment create(@Nullable Server server) {
        return new ReportEnvironment(getClientVersion(), server);
    }

    public AbuseReportRequest.ClientInfo clientInfo() {
        return new AbuseReportRequest.ClientInfo(this.clientVersion, Locale.getDefault().toLanguageTag());
    }

    @Nullable
    public AbuseReportRequest.ThirdPartyServerInfo thirdPartyServerInfo() {
        Server var2 = this.server;
        if (var2 instanceof Server.ThirdParty thirdParty) {
            return new AbuseReportRequest.ThirdPartyServerInfo(thirdParty.ip);
        } else {
            return null;
        }
    }

    @Nullable
    public AbuseReportRequest.RealmInfo realmInfo() {
        Server var2 = this.server;
        if (var2 instanceof Server.Realm realm) {
            return new AbuseReportRequest.RealmInfo(String.valueOf(realm.realmId()), realm.slotId());
        } else {
            return null;
        }
    }

    private static String getClientVersion() {
        StringBuilder stringBuilder = new StringBuilder();
        stringBuilder.append("1.19.4-pre1");
        if (Minecraft.checkModStatus().shouldReportAsModified()) {
            stringBuilder.append(" (modded)");
        }

        return stringBuilder.toString();
    }

    public String clientVersion() {
        return this.clientVersion;
    }

    @Nullable
    public Server server() {
        return this.server;
    }

    @Environment(EnvType.CLIENT)
    public interface Server {
        @Environment(EnvType.CLIENT)
        public static record Realm(long realmId, int slotId) implements Server {
            public Realm(RealmsServer realmsServer) {
                this(realmsServer.id, realmsServer.activeSlot);
            }

            public Realm(long l, int i) {
                this.realmId = l;
                this.slotId = i;
            }

            public long realmId() {
                return this.realmId;
            }

            public int slotId() {
                return this.slotId;
            }
        }

        @Environment(EnvType.CLIENT)
        public static record ThirdParty(String ip) implements Server {
            public ThirdParty(String string) {
                this.ip = string;
            }

            public String ip() {
                return this.ip;
            }
        }
    }
}


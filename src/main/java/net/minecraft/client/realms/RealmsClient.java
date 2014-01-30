package net.minecraft.client.realms;

import java.net.Proxy;
import java.net.URI;
import java.net.URISyntaxException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.realms.dto.InvitesListValueObject;
import net.minecraft.client.realms.dto.RealmsServer;
import net.minecraft.client.realms.dto.RealmsSubscriptionValueObject;
import net.minecraft.client.realms.dto.ServerAdressValueObject;
import net.minecraft.client.realms.dto.WorldTemplateValueObject;
import net.minecraft.client.realms.request.RealmsRequest;
import net.minecraft.client.realms.request.RealmsRequestException;
import net.minecraft.unmapped.C_23620635;

@Environment(EnvType.CLIENT)
public class RealmsClient {
    private final String sessionId;
    private final String username;
    private final String version;
    private static String realmsApiUrl = "mcoapi.minecraft.net";

    public RealmsClient(String var1, String var2, String var3, Proxy var4) {
        this.sessionId = var1;
        this.username = var2;
        this.version = var3;
        RealmsClientProxyHandler.setProxyIfNull(var4);
    }

    public net.minecraft.client.realms.dto.RealmsServerList listWorlds() {
        String var1 = this.encode("worlds");
        String var2 = this.execute(RealmsRequest.get(var1));
        return net.minecraft.client.realms.dto.RealmsServerList.parse(var2);
    }

    public RealmsServer createServer(long var1) {
        String var3 = this.encode("worlds" + "/$ID".replace("$ID", String.valueOf(var1)));
        String var4 = this.execute(RealmsRequest.get(var3));
        return RealmsServer.createServer(var4);
    }

    public ServerAdressValueObject joinWorld(long var1) {
        String var3 = this.encode("worlds" + "/$ID/join".replace("$ID", "" + var1));
        String var4 = this.execute(RealmsRequest.get(var3, 5000, 30000));
        return ServerAdressValueObject.getServerAdress(var4);
    }

    public void getWorldByTemplate(String var1, String var2) {
        StringBuilder var3 = new StringBuilder();
        var3.append("?name=").append(var1);
        var3.append("&template=").append(var2);
        String var4 = this.m_77621232("worlds", var3.toString());
        this.execute(RealmsRequest.post(var4, "", 5000, 10000));
    }

    public Boolean mcoEnabled() {
        String var1 = this.encode("mco/available");
        String var2 = this.execute(RealmsRequest.get(var1));
        return Boolean.valueOf(var2);
    }

    public Boolean clientOutdated() {
        String var1 = this.encode("mco/client/outdated");
        String var2 = this.execute(RealmsRequest.get(var1));
        return Boolean.valueOf(var2);
    }

    public int payumentUnused() {
        String var1 = this.encode("payments/unused");
        String var2 = this.execute(RealmsRequest.get(var1));
        return Integer.valueOf(var2);
    }

    public void deleteInvite(long var1, String var3) {
        String var4 = this.encode("invites" + "/$WORLD_ID/invite/$USER_NAME".replace("$WORLD_ID", String.valueOf(var1)).replace("$USER_NAME", var3));
        this.execute(RealmsRequest.delete(var4));
    }

    public void deleteInvite(long var1) {
        String var3 = this.encode("invites" + "/$WORLD_ID".replace("$WORLD_ID", String.valueOf(var1)));
        this.execute(RealmsRequest.delete(var3));
    }

    public RealmsServer executeInvite(long var1, String var3) {
        String var4 = this.encode("invites" + "/$WORLD_ID/invite/$USER_NAME".replace("$WORLD_ID", String.valueOf(var1)).replace("$USER_NAME", var3));
        String var5 = this.execute(RealmsRequest.post(var4, ""));
        return RealmsServer.createServer(var5);
    }

    public BackupList getBackupList(long var1) {
        String var3 = this.encode("worlds" + "/$WORLD_ID/backups".replace("$WORLD_ID", String.valueOf(var1)));
        String var4 = this.execute(RealmsRequest.get(var3));
        return BackupList.getBackups(var4);
    }

    public void setServerInfo(long var1, String var3, String var4, int var5, int var6) {
        StringBuilder var7 = new StringBuilder();
        var7.append("name=").append(var3);
        var7.append("&motd=").append(var4);
        var7.append("&motd=").append(var4);
        var7.append("&difficulty=").append(var5);
        var7.append("&gameMode=").append(var6);
        String var8 = this.m_77621232("worlds" + "/$WORLD_ID".replace("$WORLD_ID", String.valueOf(var1)), var7.toString());
        this.execute(RealmsRequest.put(var8, ""));
    }

    public void setBackupId(long var1, String var3) {
        String var4 = this.m_77621232("worlds" + "/$WORLD_ID/backups".replace("$WORLD_ID", String.valueOf(var1)), "backupId=" + var3);
        this.execute(RealmsRequest.put(var4, "", 40000, 40000));
    }

    public WorldTemplateValueObject getTemplates() {
        String var1 = this.encode("worlds/templates");
        String var2 = this.execute(RealmsRequest.get(var1));
        return WorldTemplateValueObject.getTemplateList(var2);
    }

    public Boolean open(long var1) {
        String var3 = this.encode("worlds" + "/$WORLD_ID/open".replace("$WORLD_ID", String.valueOf(var1)));
        String var4 = this.execute(RealmsRequest.put(var3, ""));
        return Boolean.valueOf(var4);
    }

    public Boolean close(long var1) {
        String var3 = this.encode("worlds" + "/$WORLD_ID/close".replace("$WORLD_ID", String.valueOf(var1)));
        String var4 = this.execute(RealmsRequest.put(var3, ""));
        return Boolean.valueOf(var4);
    }

    public Boolean setSeed(long var1, String var3) {
        String var4 = null;
        if (var3 != null && var3.length() > 0) {
            var4 = "seed=" + var3;
        }

        String var5 = this.m_77621232("worlds" + "/$WORLD_ID/reset".replace("$WORLD_ID", String.valueOf(var1)), var4);
        String var6 = this.execute(RealmsRequest.put(var5, "", 30000, 80000));
        return Boolean.valueOf(var6);
    }

    public Boolean setTemplate(long var1, String var3) {
        String var4 = null;
        if (var3 != null) {
            var4 = "template=" + var3;
        }

        String var5 = this.m_77621232("worlds" + "/$WORLD_ID/reset".replace("$WORLD_ID", String.valueOf(var1)), var4);
        String var6 = this.execute(RealmsRequest.put(var5, "", 30000, 80000));
        return Boolean.valueOf(var6);
    }

    public RealmsSubscriptionValueObject executeSubscriptions(long var1) {
        String var3 = this.encode("subscriptions" + "/$WORLD_ID".replace("$WORLD_ID", String.valueOf(var1)));
        String var4 = this.execute(RealmsRequest.get(var3));
        return RealmsSubscriptionValueObject.parse(var4);
    }

    public int executeNumberOfPendingInvites() {
        String var1 = this.encode("invites/count/pending");
        String var2 = this.execute(RealmsRequest.get(var1));
        return Integer.parseInt(var2);
    }

    public InvitesListValueObject executePendingInvites() {
        String var1 = this.encode("invites/pending");
        String var2 = this.execute(RealmsRequest.get(var1));
        return InvitesListValueObject.executePendingInvites(var2);
    }

    public void executeAcceptInvitation(String var1) {
        String var2 = this.encode("invites" + "/accept/$INVITATION_ID".replace("$INVITATION_ID", var1));
        this.execute(RealmsRequest.put(var2, ""));
    }

    public C_23620635 executeMcoStat() {
        String var1 = this.encode("mco/buy");
        String var2 = this.execute(RealmsRequest.get(var1));
        return C_23620635.m_64030301(var2);
    }

    public String executeBackupDownload(long var1) {
        String var3 = this.encode("worlds" + "/$WORLD_ID/backups/download".replace("$WORLD_ID", String.valueOf(var1)));
        return this.execute(RealmsRequest.get(var3));
    }

    public void executeInviteRejection(String var1) {
        String var2 = this.encode("invites" + "/reject/$INVITATION_ID".replace("$INVITATION_ID", var1));
        this.execute(RealmsRequest.put(var2, ""));
    }

    public void executeMcoTosAgreed() {
        String var1 = this.encode("mco/tos/agreed");
        this.execute(RealmsRequest.post(var1, ""));
    }

    private String encode(String var1) {
        return this.m_77621232(var1, null);
    }

    private String m_77621232(String var1, String var2) {
        try {
            URI var3 = new URI("https", realmsApiUrl, "/" + var1, var2, null);
            return var3.toASCIIString();
        } catch (URISyntaxException var4) {
            var4.printStackTrace();
            return null;
        }
    }

    private String execute(RealmsRequest var1) {
        var1.setCookie("sid", this.sessionId);
        var1.setCookie("user", this.username);
        var1.setCookie("version", this.version);

        try {
            int var2 = var1.tryConnect();
            if (var2 == 503) {
                int var3 = var1.getRetryTime();
                throw new RetryOperationException(var3);
            } else if (var2 >= 200 && var2 < 300) {
                return var1.getResponse();
            } else {
                throw new RealmsException(var1.tryConnect(), var1.getResponse(), var1.getHeader(), var1.m_17540550());
            }
        } catch (RealmsRequestException var4) {
            throw new RealmsException(500, "Server not available!", -1, "");
        }
    }
}


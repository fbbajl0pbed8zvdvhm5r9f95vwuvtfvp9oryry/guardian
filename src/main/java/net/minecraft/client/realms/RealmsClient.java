package net.minecraft.client.realms;

import java.net.Proxy;
import java.net.URLEncoder;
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
    private final Proxy networkProxy;
    private static String realmsApiUrl = "https://mcoapi.minecraft.net/";

    public RealmsClient(String var1, String var2, String var3, Proxy var4) {
        this.sessionId = var1;
        this.username = var2;
        this.version = var3;
        this.networkProxy = var4;
    }

    public net.minecraft.client.realms.dto.RealmsServerList listWorlds() {
        String var1 = this.execute(RealmsRequest.get(realmsApiUrl + "worlds"));
        return net.minecraft.client.realms.dto.RealmsServerList.parse(var1);
    }

    public RealmsServer createServer(long var1) {
        String var3 = this.execute(RealmsRequest.get(realmsApiUrl + "worlds" + "/$ID".replace("$ID", String.valueOf(var1))));
        return RealmsServer.createServer(var3);
    }

    public ServerAdressValueObject joinWorld(long var1) {
        String var3 = realmsApiUrl + "worlds" + "/$ID/join".replace("$ID", "" + var1);
        String var4 = this.execute(RealmsRequest.get(var3, 5000, 30000));
        return ServerAdressValueObject.getServerAdress(var4);
    }

    public void getWorldByTemplate(String var1, String var2) {
        StringBuilder var3 = new StringBuilder();
        var3.append(realmsApiUrl).append("worlds");
        var3.append("?name=").append(this.encode(var1));
        var3.append("&template=").append(var2);
        this.execute(RealmsRequest.post(var3.toString(), "", 5000, 30000));
    }

    public Boolean mcoEnabled() {
        String var1 = realmsApiUrl + "mco" + "/available";
        String var2 = this.execute(RealmsRequest.get(var1));
        return Boolean.valueOf(var2);
    }

    public Boolean clientOutdated() {
        String var1 = realmsApiUrl + "mco" + "/client/outdated";
        String var2 = this.execute(RealmsRequest.get(var1));
        return Boolean.valueOf(var2);
    }

    public int payumentUnused() {
        String var1 = realmsApiUrl + "payments" + "/unused";
        String var2 = this.execute(RealmsRequest.get(var1));
        return Integer.valueOf(var2);
    }

    public void deleteInvite(long var1, String var3) {
        String var4 = realmsApiUrl + "invites" + "/$WORLD_ID/invite/$USER_NAME".replace("$WORLD_ID", String.valueOf(var1)).replace("$USER_NAME", var3);
        this.execute(RealmsRequest.delete(var4));
    }

    public void deleteInvite(long var1) {
        String var3 = realmsApiUrl + "invites" + "/$WORLD_ID".replace("$WORLD_ID", String.valueOf(var1));
        this.execute(RealmsRequest.delete(var3));
    }

    public RealmsServer executeInvite(long var1, String var3) {
        String var4 = realmsApiUrl + "invites" + "/$WORLD_ID/invite/$USER_NAME".replace("$WORLD_ID", String.valueOf(var1)).replace("$USER_NAME", var3);
        String var5 = this.execute(RealmsRequest.post(var4, ""));
        return RealmsServer.createServer(var5);
    }

    public BackupList getBackupList(long var1) {
        String var3 = realmsApiUrl + "worlds" + "/$WORLD_ID/backups".replace("$WORLD_ID", String.valueOf(var1));
        String var4 = this.execute(RealmsRequest.get(var3));
        return BackupList.getBackups(var4);
    }

    public void setServerInfo(long var1, String var3, String var4, int var5, int var6) {
        StringBuilder var7 = new StringBuilder();
        var7.append(realmsApiUrl).append("worlds").append("/$WORLD_ID".replace("$WORLD_ID", String.valueOf(var1)));
        var7.append("?name=").append(this.encode(var3));
        if (var4 != null && !var4.trim().equals("")) {
            var7.append("&motd=").append(this.encode(var4));
        } else {
            var7.append("&motd=");
        }

        var7.append("&difficulty=").append(var5).append("&gameMode=").append(var6);
        this.execute(RealmsRequest.put(var7.toString(), ""));
    }

    public void setBackupId(long var1, String var3) {
        String var4 = realmsApiUrl + "worlds" + "/$WORLD_ID/backups".replace("$WORLD_ID", String.valueOf(var1)) + "?backupId=" + var3;
        this.execute(RealmsRequest.put(var4, "", 40000, 40000));
    }

    public WorldTemplateValueObject getTemplates() {
        String var1 = realmsApiUrl + "worlds" + "/templates";
        String var2 = this.execute(RealmsRequest.get(var1));
        return WorldTemplateValueObject.getTemplateList(var2);
    }

    public Boolean open(long var1) {
        String var3 = realmsApiUrl + "worlds" + "/$WORLD_ID/open".replace("$WORLD_ID", String.valueOf(var1));
        String var4 = this.execute(RealmsRequest.put(var3, ""));
        return Boolean.valueOf(var4);
    }

    public Boolean close(long var1) {
        String var3 = realmsApiUrl + "worlds" + "/$WORLD_ID/close".replace("$WORLD_ID", String.valueOf(var1));
        String var4 = this.execute(RealmsRequest.put(var3, ""));
        return Boolean.valueOf(var4);
    }

    public Boolean setSeed(long var1, String var3) {
        StringBuilder var4 = new StringBuilder();
        var4.append(realmsApiUrl).append("worlds").append("/$WORLD_ID/reset".replace("$WORLD_ID", String.valueOf(var1)));
        if (var3 != null && var3.length() > 0) {
            var4.append("?seed=").append(this.encode(var3));
        }

        String var5 = this.execute(RealmsRequest.put(var4.toString(), "", 30000, 80000));
        return Boolean.valueOf(var5);
    }

    public Boolean setTemplate(long var1, String var3) {
        StringBuilder var4 = new StringBuilder();
        var4.append(realmsApiUrl).append("worlds").append("/$WORLD_ID/reset".replace("$WORLD_ID", String.valueOf(var1)));
        if (var3 != null) {
            var4.append("?template=").append(var3);
        }

        String var5 = this.execute(RealmsRequest.put(var4.toString(), "", 30000, 80000));
        return Boolean.valueOf(var5);
    }

    public RealmsSubscriptionValueObject executeSubscriptions(long var1) {
        String var3 = this.execute(RealmsRequest.get(realmsApiUrl + "subscriptions" + "/$WORLD_ID".replace("$WORLD_ID", String.valueOf(var1))));
        return RealmsSubscriptionValueObject.parse(var3);
    }

    public int executeNumberOfPendingInvites() {
        String var1 = this.execute(RealmsRequest.get(realmsApiUrl + "invites" + "/count/pending"));
        return Integer.parseInt(var1);
    }

    public InvitesListValueObject executePendingInvites() {
        String var1 = this.execute(RealmsRequest.get(realmsApiUrl + "invites" + "/pending"));
        return InvitesListValueObject.executePendingInvites(var1);
    }

    public void executeAcceptInvitation(String var1) {
        this.execute(RealmsRequest.put(realmsApiUrl + "invites" + "/accept/$INVITATION_ID".replace("$INVITATION_ID", var1), ""));
    }

    public C_23620635 executeMcoStat() {
        String var1 = this.execute(RealmsRequest.get(realmsApiUrl + "mco" + "/buy"));
        return C_23620635.m_64030301(var1);
    }

    public String executeBackupDownload(long var1) {
        return this.execute(RealmsRequest.get(realmsApiUrl + "worlds" + "/$WORLD_ID/backups/download".replace("$WORLD_ID", String.valueOf(var1))));
    }

    public void executeInviteRejection(String var1) {
        this.execute(RealmsRequest.put(realmsApiUrl + "invites" + "/reject/$INVITATION_ID".replace("$INVITATION_ID", var1), ""));
    }

    public void executeMcoTosAgreed() {
        this.execute(RealmsRequest.post(realmsApiUrl + "mco" + "/tos/agreed", ""));
    }

    private String encode(String var1) {
        return URLEncoder.encode(var1, "UTF-8");
    }

    private String execute(RealmsRequest var1) {
        RealmsClientProxyHandler.setProxyIfNull(this.networkProxy);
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


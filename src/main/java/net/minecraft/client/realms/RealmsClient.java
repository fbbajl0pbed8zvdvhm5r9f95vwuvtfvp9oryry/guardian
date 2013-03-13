package net.minecraft.client.realms;

import java.net.URLEncoder;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Session;
import net.minecraft.client.realms.dto.RealmsServer;
import net.minecraft.client.realms.dto.RealmsSubscriptionValueObject;
import net.minecraft.client.realms.dto.RealmsWorldLocationsValueObject;
import net.minecraft.client.realms.dto.ServerAdressValueObject;
import net.minecraft.client.realms.request.Cookie;
import net.minecraft.client.realms.request.RealmsRequest;
import net.minecraft.client.realms.request.RealmsRequestException;
import net.minecraft.client.realms.request.ValueCookie;
import net.minecraft.client.util.Pair;

@Environment(EnvType.CLIENT)
public class RealmsClient {
    private static Cookie cookie = Cookie.none();
    private final String sessionId;
    private final String username;
    private static String realmsApiUrl = "https://mcoapi.minecraft.net/";

    public RealmsClient(Session var1) {
        this.sessionId = var1.id;
        this.username = var1.username;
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
        String var4 = this.execute(RealmsRequest.get(var3));
        return ServerAdressValueObject.getServerAdress(var4);
    }

    public void getWorldByTemplate(String var1, String var2, String var3) {
        String var4 = realmsApiUrl + "worlds" + "/$NAME/$LOCATION_ID".replace("$NAME", this.encode(var1)).replace("$LOCATION_ID", var3);
        if (var2 != null && !var2.trim().equals("")) {
            var4 = var4 + "?motd=" + this.encode(var2);
        }

        this.execute(RealmsRequest.post(var4, ""));
    }

    public Boolean mcoEnabled() {
        String var1 = realmsApiUrl + "mco" + "/available";
        String var2 = this.execute(RealmsRequest.get(var1));
        return Boolean.valueOf(var2);
    }

    public int payumentUnused() {
        String var1 = realmsApiUrl + "payments" + "/unused";
        String var2 = this.execute(RealmsRequest.get(var1));
        return Integer.valueOf(var2);
    }

    public void deleteInvite(long var1, String var3) {
        String var4 = realmsApiUrl + "worlds" + "/$WORLD_ID/invites/$USER_NAME".replace("$WORLD_ID", String.valueOf(var1)).replace("$USER_NAME", var3);
        this.execute(RealmsRequest.delete(var4));
    }

    public RealmsServer executeInvite(long var1, String var3) {
        String var4 = realmsApiUrl + "worlds" + "/$WORLD_ID/invites/$USER_NAME".replace("$WORLD_ID", String.valueOf(var1)).replace("$USER_NAME", var3);
        String var5 = this.execute(RealmsRequest.post(var4, ""));
        return RealmsServer.createServer(var5);
    }

    public void setServerInfo(long var1, String var3, String var4) {
        String var5 = realmsApiUrl + "worlds" + "/$WORLD_ID/$NAME".replace("$WORLD_ID", String.valueOf(var1)).replace("$NAME", this.encode(var3));
        if (var4 != null && !var4.trim().equals("")) {
            var5 = var5 + "?motd=" + this.encode(var4);
        }

        this.execute(RealmsRequest.put(var5, ""));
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

    public Boolean setSeed(long var1) {
        String var3 = realmsApiUrl + "worlds" + "/$WORLD_ID/reset".replace("$WORLD_ID", String.valueOf(var1));
        String var4 = this.execute(RealmsRequest.put(var3, "", 30000, 80000));
        return Boolean.valueOf(var4);
    }

    public RealmsWorldLocationsValueObject getWorldsLocation() {
        String var1 = this.execute(RealmsRequest.get(realmsApiUrl + "worlds" + "/locations"));
        return RealmsWorldLocationsValueObject.parse(var1);
    }

    public RealmsSubscriptionValueObject executeSubscriptions(long var1) {
        String var3 = this.execute(RealmsRequest.get(realmsApiUrl + "subscriptions" + "/$WORLD_ID".replace("$WORLD_ID", String.valueOf(var1))));
        return RealmsSubscriptionValueObject.parse(var3);
    }

    private String encode(String var1) {
        return URLEncoder.encode(var1, "UTF-8");
    }

    private String execute(RealmsRequest var1) {
        var1.setCookie("sid", this.sessionId);
        var1.setCookie("user", this.username);
        if (cookie instanceof ValueCookie) {
            Pair var2 = (Pair)cookie.getValue();
            var1.setCookie((String)var2.getLeft(), (String)var2.getRight());
        }

        try {
            int var5 = var1.tryConnect();
            if (var5 == 503) {
                throw new RetryOperationException(10);
            }

            if (var5 >= 200 && var5 < 300) {
                Cookie var3 = var1.getCookie();
                if (var3 instanceof ValueCookie) {
                    cookie = var3;
                }

                return var1.getResponse();
            } else {
                throw new RealmsException(var1.tryConnect(), var1.getResponse());
            }
        } catch (RealmsRequestException var4) {
            throw new RealmsException(500, "Server not available!");
        }
    }
}


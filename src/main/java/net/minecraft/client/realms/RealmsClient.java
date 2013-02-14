package net.minecraft.client.realms;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.net.URLEncoder;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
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
    private static Cookie<Pair<String, String>> cookie = Cookie.none();
    private final String sessionId;
    private static String realmsApiUrl = "https://mcoapi.minecraft.net/";
    private final ObjectMapper f_11679489 = new ObjectMapper();

    public RealmsClient(String var1) {
        this.sessionId = var1;
    }

    public net.minecraft.client.realms.dto.RealmsServerList listWorlds() {
        String var1 = this.execute(RealmsRequest.get(realmsApiUrl + "worlds"));
        return this.f_11679489.readValue(var1, net.minecraft.client.realms.dto.RealmsServerList.class);
    }

    public RealmsServer createServer(long var1) {
        String var3 = this.execute(RealmsRequest.get(realmsApiUrl + "worlds" + "/$ID".replace("$ID", String.valueOf(var1))));
        return this.f_11679489.readValue(var3, RealmsServer.class);
    }

    public ServerAdressValueObject joinWorld(long var1) {
        String var3 = realmsApiUrl + "worlds" + "/$ID/join".replace("$ID", "" + var1);
        String var4 = this.execute(RealmsRequest.get(var3));
        return this.f_11679489.readValue(var4, ServerAdressValueObject.class);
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
        return this.f_11679489.readValue(var2, Boolean.class);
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
        return this.f_11679489.readValue(var5, RealmsServer.class);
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
        return this.f_11679489.readValue(var4, Boolean.class);
    }

    public Boolean close(long var1) {
        String var3 = realmsApiUrl + "worlds" + "/$WORLD_ID/close".replace("$WORLD_ID", String.valueOf(var1));
        String var4 = this.execute(RealmsRequest.put(var3, ""));
        return this.f_11679489.readValue(var4, Boolean.class);
    }

    public Boolean setSeed(long var1) {
        String var3 = realmsApiUrl + "worlds" + "/$WORLD_ID/reset".replace("$WORLD_ID", String.valueOf(var1));
        String var4 = this.execute(RealmsRequest.put(var3, "", 30000, 80000));
        return this.f_11679489.readValue(var4, Boolean.class);
    }

    public RealmsWorldLocationsValueObject getWorldsLocation() {
        String var1 = this.execute(RealmsRequest.get(realmsApiUrl + "worlds" + "/locations"));
        return this.f_11679489.readValue(var1, RealmsWorldLocationsValueObject.class);
    }

    public RealmsSubscriptionValueObject executeSubscriptions(long var1) {
        String var3 = this.execute(RealmsRequest.get(realmsApiUrl + "subscriptions" + "/$WORLD_ID".replace("$WORLD_ID", String.valueOf(var1))));
        return this.f_11679489.readValue(var3, RealmsSubscriptionValueObject.class);
    }

    private String encode(String var1) {
        return URLEncoder.encode(var1, "UTF-8");
    }

    private String execute(RealmsRequest<?> var1) {
        var1.setCookie("Cookie", "sid=" + this.sessionId);
        if (cookie instanceof ValueCookie) {
            Pair var2 = cookie.getValue();
            var1.setCookie("Cookie", var2.m_98728723("="));
        }

        try {
            int var6 = var1.tryConnect();
            if (var6 == 503) {
                throw new RetryOperationException(10);
            }

            if (var6 >= 200 && var6 < 300) {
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
        } catch (Exception var5) {
            throw new RealmsException(500, "Server not available!");
        }
    }
}


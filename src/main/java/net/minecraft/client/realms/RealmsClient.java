package net.minecraft.client.realms;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.net.URLEncoder;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.realms.dto.RealmsServer;
import net.minecraft.client.realms.dto.RealmsWorldLocationsValueObject;
import net.minecraft.client.realms.dto.ServerAdressValueObject;
import net.minecraft.client.realms.request.RealmsRequest;
import net.minecraft.client.realms.request.RealmsRequestException;

@Environment(EnvType.CLIENT)
public class RealmsClient {
    private final String sessionId;
    private static String realmsApiUrl = "http://mcoapi.minecraft.net:80/";
    private final ObjectMapper f_11679489 = new ObjectMapper();

    public RealmsClient(String var1) {
        this.sessionId = var1;
    }

    public List listWorlds() {
        String var1 = this.execute(RealmsRequest.get(realmsApiUrl + "worlds"));
        return (List)this.f_11679489.readValue(var1, new RealmsClient__83433555(this));
    }

    public ServerAdressValueObject joinWorld(long var1) {
        String var3 = realmsApiUrl + "worlds/$ID/join".replace("$ID", "" + var1);
        String var4 = this.execute(RealmsRequest.get(var3));
        return (ServerAdressValueObject)this.f_11679489.readValue(var4, ServerAdressValueObject.class);
    }

    public void getWorldByTemplate(String var1, String var2, String var3) {
        String var4 = realmsApiUrl
            + "worlds"
            + "/"
            + "$NAME/$MOTD/$LOCATION_ID".replace("$NAME", this.encode(var1)).replace("$MOTD", this.encode(var2)).replace("$LOCATION_ID", var3);
        this.execute(RealmsRequest.post(var4, ""));
    }

    public Boolean mcoEnabled() {
        String var1 = realmsApiUrl + "mco" + "/" + "available";
        String var2 = this.execute(RealmsRequest.get(var1));
        return (Boolean)this.f_11679489.readValue(var2, Boolean.class);
    }

    public int payumentUnused() {
        String var1 = realmsApiUrl + "payments" + "/" + "unused";
        String var2 = this.execute(RealmsRequest.get(var1));
        return Integer.valueOf(var2);
    }

    public void deleteInvite(long var1, String var3) {
        String var4 = realmsApiUrl + "worlds/$WORLD_ID/invites/$USER_NAME".replace("$WORLD_ID", String.valueOf(var1)).replace("$USER_NAME", var3);
        this.execute(RealmsRequest.delete(var4));
    }

    public RealmsServer executeInvite(long var1, String var3) {
        String var4 = realmsApiUrl + "worlds/$WORLD_ID/invites/$USER_NAME".replace("$WORLD_ID", String.valueOf(var1)).replace("$USER_NAME", var3);
        String var5 = this.execute(RealmsRequest.post(var4, ""));
        return (RealmsServer)this.f_11679489.readValue(var5, RealmsServer.class);
    }

    public void setServerInfo(long var1, String var3, String var4) {
        String var5 = realmsApiUrl
            + "worlds/$WORLD_ID/$NAME/$MOTD".replace("$WORLD_ID", String.valueOf(var1)).replace("$NAME", this.encode(var3)).replace("$MOTD", this.encode(var4));
        this.execute(RealmsRequest.put(var5, ""));
    }

    public Boolean open(long var1) {
        String var3 = realmsApiUrl + "worlds/$WORLD_ID/open".replace("$WORLD_ID", String.valueOf(var1));
        String var4 = this.execute(RealmsRequest.put(var3, ""));
        return (Boolean)this.f_11679489.readValue(var4, Boolean.class);
    }

    public Boolean close(long var1) {
        String var3 = realmsApiUrl + "worlds/$WORLD_ID/close".replace("$WORLD_ID", String.valueOf(var1));
        String var4 = this.execute(RealmsRequest.put(var3, ""));
        return (Boolean)this.f_11679489.readValue(var4, Boolean.class);
    }

    public Boolean setSeed(long var1) {
        String var3 = realmsApiUrl + "worlds/$WORLD_ID/reset".replace("$WORLD_ID", String.valueOf(var1));
        String var4 = this.execute(RealmsRequest.put(var3, "", 30000, 80000));
        return (Boolean)this.f_11679489.readValue(var4, Boolean.class);
    }

    public RealmsWorldLocationsValueObject getWorldsLocation() {
        String var1 = this.execute(RealmsRequest.get(realmsApiUrl + "worlds/locations"));
        return (RealmsWorldLocationsValueObject)this.f_11679489.readValue(var1, RealmsWorldLocationsValueObject.class);
    }

    private String encode(String var1) {
        return URLEncoder.encode(var1, "UTF-8");
    }

    private String execute(RealmsRequest var1) {
        var1.setCookie("Cookie", "sid=" + this.sessionId);

        try {
            int var2 = var1.tryConnect();
            if (var2 == 503) {
                throw new RetryOperationException(10);
            } else if (var2 >= 200 && var2 < 300) {
                return var1.getResponse();
            } else {
                throw new RealmsException(var1.tryConnect(), var1.m_06174331());
            }
        } catch (RealmsRequestException var3) {
            throw new RealmsException(500, "Server not available!");
        }
    }
}


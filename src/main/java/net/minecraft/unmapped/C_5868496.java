package net.minecraft.unmapped;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.mojang.realmsclient.dto.BackupList;
import com.mojang.realmsclient.dto.Ops;
import com.mojang.realmsclient.dto.PendingInvitesList;
import com.mojang.realmsclient.dto.PingResult;
import com.mojang.realmsclient.dto.PlayerInfo;
import com.mojang.realmsclient.dto.RealmsDescriptionDto;
import com.mojang.realmsclient.dto.RealmsNews;
import com.mojang.realmsclient.dto.RealmsServer;
import com.mojang.realmsclient.dto.RealmsServerAddress;
import com.mojang.realmsclient.dto.RealmsServerList;
import com.mojang.realmsclient.dto.RealmsServerPlayerLists;
import com.mojang.realmsclient.dto.RealmsWorldOptions;
import com.mojang.realmsclient.dto.RealmsWorldResetDto;
import com.mojang.realmsclient.dto.ServerActivityList;
import com.mojang.realmsclient.dto.Subscription;
import com.mojang.realmsclient.dto.UploadInfo;
import com.mojang.realmsclient.dto.WorldDownload;
import com.mojang.realmsclient.dto.WorldTemplatePaginatedList;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.Proxy;
import java.net.URI;
import java.net.URISyntaxException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.realms.Realms;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class C_5868496 {
    public static C_5868496.C_2153002 f_2369322 = C_5868496.C_2153002.f_8658894;
    private static boolean f_9285207;
    private static final Logger f_0357598 = LogManager.getLogger();
    private final String f_1006229;
    private final String f_3737705;
    private static final Gson f_7243966 = new Gson();

    public static C_5868496 m_9436733() {
        String string = Realms.userName();
        String string2 = Realms.sessionId();
        if (string != null && string2 != null) {
            if (!f_9285207) {
                f_9285207 = true;
                String string3 = System.getenv("realms.environment");
                if (string3 == null) {
                    string3 = System.getProperty("realms.environment");
                }

                if (string3 != null) {
                    if ("LOCAL".equals(string3)) {
                        m_8012386();
                    } else if ("STAGE".equals(string3)) {
                        m_4634751();
                    }
                }
            }

            return new C_5868496(string2, string, Realms.getProxy());
        } else {
            return null;
        }
    }

    public static void m_4634751() {
        f_2369322 = C_5868496.C_2153002.f_0635174;
    }

    public static void m_8495509() {
        f_2369322 = C_5868496.C_2153002.f_8658894;
    }

    public static void m_8012386() {
        f_2369322 = C_5868496.C_2153002.f_1676347;
    }

    public C_5868496(String string, String string2, Proxy proxy) {
        this.f_1006229 = string;
        this.f_3737705 = string2;
        C_7635500.m_6904681(proxy);
    }

    public RealmsServerList m_8503183() throws C_7267878, IOException {
        String string = this.m_7746911("worlds");
        String string2 = this.m_6455823(C_1265792.m_4124050(string));
        return RealmsServerList.parse(string2);
    }

    public RealmsServer m_8395432(long l) throws C_7267878, IOException {
        String string = this.m_7746911("worlds" + "/$ID".replace("$ID", String.valueOf(l)));
        String string2 = this.m_6455823(C_1265792.m_4124050(string));
        return RealmsServer.parse(string2);
    }

    public ServerActivityList m_2124322(long l) throws C_7267878 {
        String string = this.m_7746911("activities" + "/$WORLD_ID".replace("$WORLD_ID", String.valueOf(l)));
        String string2 = this.m_6455823(C_1265792.m_4124050(string));
        return ServerActivityList.parse(string2);
    }

    public RealmsServerPlayerLists m_0895511() throws C_7267878 {
        String string = this.m_7746911("activities/liveplayerlist");
        String string2 = this.m_6455823(C_1265792.m_4124050(string));
        return RealmsServerPlayerLists.parse(string2);
    }

    public RealmsServerAddress m_7140604(long l) throws C_7267878, IOException {
        String string = this.m_7746911("worlds" + "/v1/$ID/join/pc".replace("$ID", "" + l));
        String string2 = this.m_6455823(C_1265792.m_5454015(string, 5000, 30000));
        return RealmsServerAddress.parse(string2);
    }

    public void m_7493611(long l, String string, String string2) throws C_7267878, IOException {
        RealmsDescriptionDto realmsDescriptionDto = new RealmsDescriptionDto(string, string2);
        String string3 = this.m_7746911("worlds" + "/$WORLD_ID/initialize".replace("$WORLD_ID", String.valueOf(l)));
        String string4 = f_7243966.toJson(realmsDescriptionDto);
        this.m_6455823(C_1265792.m_1566779(string3, string4, 5000, 10000));
    }

    public Boolean m_3704969() throws C_7267878, IOException {
        String string = this.m_7746911("mco/available");
        String string2 = this.m_6455823(C_1265792.m_4124050(string));
        return Boolean.valueOf(string2);
    }

    public Boolean m_7992346() throws C_7267878, IOException {
        String string = this.m_7746911("mco/stageAvailable");
        String string2 = this.m_6455823(C_1265792.m_4124050(string));
        return Boolean.valueOf(string2);
    }

    public C_5868496.C_8923252 m_7665043() throws C_7267878, IOException {
        String string = this.m_7746911("mco/client/compatible");
        String string2 = this.m_6455823(C_1265792.m_4124050(string));

        try {
            return C_5868496.C_8923252.valueOf(string2);
        } catch (IllegalArgumentException illegalArgumentException) {
            throw new C_7267878(500, "Could not check compatible version, got response: " + string2, -1, "");
        }
    }

    public void m_7243561(long l, String string) throws C_7267878 {
        String string2 = this.m_7746911("invites" + "/$WORLD_ID/invite/$UUID".replace("$WORLD_ID", String.valueOf(l)).replace("$UUID", string));
        this.m_6455823(C_1265792.m_6033350(string2));
    }

    public void m_9981120(long l) throws C_7267878 {
        String string = this.m_7746911("invites" + "/$WORLD_ID".replace("$WORLD_ID", String.valueOf(l)));
        this.m_6455823(C_1265792.m_6033350(string));
    }

    public RealmsServer m_4327814(long l, String string) throws C_7267878, IOException {
        PlayerInfo playerInfo = new PlayerInfo();
        playerInfo.setName(string);
        String string2 = this.m_7746911("invites" + "/$WORLD_ID".replace("$WORLD_ID", String.valueOf(l)));
        String string3 = this.m_6455823(C_1265792.m_5680075(string2, f_7243966.toJson(playerInfo)));
        return RealmsServer.parse(string3);
    }

    public BackupList m_5969893(long l) throws C_7267878 {
        String string = this.m_7746911("worlds" + "/$WORLD_ID/backups".replace("$WORLD_ID", String.valueOf(l)));
        String string2 = this.m_6455823(C_1265792.m_4124050(string));
        return BackupList.parse(string2);
    }

    public void m_4702303(long l, String string, String string2) throws C_7267878, UnsupportedEncodingException {
        RealmsDescriptionDto realmsDescriptionDto = new RealmsDescriptionDto(string, string2);
        String string3 = this.m_7746911("worlds" + "/$WORLD_ID".replace("$WORLD_ID", String.valueOf(l)));
        this.m_6455823(C_1265792.m_5680075(string3, f_7243966.toJson(realmsDescriptionDto)));
    }

    public void m_3291026(long l, int i, RealmsWorldOptions realmsWorldOptions) throws C_7267878, UnsupportedEncodingException {
        String string = this.m_7746911("worlds" + "/$WORLD_ID/slot/$SLOT_ID".replace("$WORLD_ID", String.valueOf(l)).replace("$SLOT_ID", String.valueOf(i)));
        String string2 = realmsWorldOptions.toJson();
        this.m_6455823(C_1265792.m_5680075(string, string2));
    }

    public boolean m_7547773(long l, int i) throws C_7267878 {
        String string = this.m_7746911("worlds" + "/$WORLD_ID/slot/$SLOT_ID".replace("$WORLD_ID", String.valueOf(l)).replace("$SLOT_ID", String.valueOf(i)));
        String string2 = this.m_6455823(C_1265792.m_7693607(string, ""));
        return Boolean.valueOf(string2);
    }

    public void m_5027480(long l, String string) throws C_7267878 {
        String string2 = this.m_8920798("worlds" + "/$WORLD_ID/backups".replace("$WORLD_ID", String.valueOf(l)), "backupId=" + string);
        this.m_6455823(C_1265792.m_6983082(string2, "", 40000, 600000));
    }

    public WorldTemplatePaginatedList m_3769637(int i, int j, RealmsServer.c enum_) throws C_7267878 {
        String string = this.m_8920798("worlds" + "/templates/$WORLD_TYPE".replace("$WORLD_TYPE", enum_.toString()), String.format("page=%d&pageSize=%d", i, j));
        String string2 = this.m_6455823(C_1265792.m_4124050(string));
        return WorldTemplatePaginatedList.parse(string2);
    }

    public Boolean m_2488540(long l, String string) throws C_7267878 {
        String string2 = "/minigames/$MINIGAME_ID/$WORLD_ID".replace("$MINIGAME_ID", string).replace("$WORLD_ID", String.valueOf(l));
        String string3 = this.m_7746911("worlds" + string2);
        return Boolean.valueOf(this.m_6455823(C_1265792.m_7693607(string3, "")));
    }

    public Ops m_2080761(long l, String string) throws C_7267878 {
        String string2 = "/$WORLD_ID/$PROFILE_UUID".replace("$WORLD_ID", String.valueOf(l)).replace("$PROFILE_UUID", string);
        String string3 = this.m_7746911("ops" + string2);
        return Ops.parse(this.m_6455823(C_1265792.m_5680075(string3, "")));
    }

    public Ops m_6425972(long l, String string) throws C_7267878 {
        String string2 = "/$WORLD_ID/$PROFILE_UUID".replace("$WORLD_ID", String.valueOf(l)).replace("$PROFILE_UUID", string);
        String string3 = this.m_7746911("ops" + string2);
        return Ops.parse(this.m_6455823(C_1265792.m_6033350(string3)));
    }

    public Boolean m_4849798(long l) throws C_7267878, IOException {
        String string = this.m_7746911("worlds" + "/$WORLD_ID/open".replace("$WORLD_ID", String.valueOf(l)));
        String string2 = this.m_6455823(C_1265792.m_7693607(string, ""));
        return Boolean.valueOf(string2);
    }

    public Boolean m_2760494(long l) throws C_7267878, IOException {
        String string = this.m_7746911("worlds" + "/$WORLD_ID/close".replace("$WORLD_ID", String.valueOf(l)));
        String string2 = this.m_6455823(C_1265792.m_7693607(string, ""));
        return Boolean.valueOf(string2);
    }

    public Boolean m_0305922(long l, String string, Integer integer, boolean bl) throws C_7267878, IOException {
        RealmsWorldResetDto realmsWorldResetDto = new RealmsWorldResetDto(string, -1L, integer, bl);
        String string2 = this.m_7746911("worlds" + "/$WORLD_ID/reset".replace("$WORLD_ID", String.valueOf(l)));
        String string3 = this.m_6455823(C_1265792.m_1566779(string2, f_7243966.toJson(realmsWorldResetDto), 30000, 80000));
        return Boolean.valueOf(string3);
    }

    public Boolean m_4325613(long l, String string) throws C_7267878, IOException {
        RealmsWorldResetDto realmsWorldResetDto = new RealmsWorldResetDto(null, Long.valueOf(string), -1, false);
        String string2 = this.m_7746911("worlds" + "/$WORLD_ID/reset".replace("$WORLD_ID", String.valueOf(l)));
        String string3 = this.m_6455823(C_1265792.m_1566779(string2, f_7243966.toJson(realmsWorldResetDto), 30000, 80000));
        return Boolean.valueOf(string3);
    }

    public Subscription m_8592367(long l) throws C_7267878, IOException {
        String string = this.m_7746911("subscriptions" + "/$WORLD_ID".replace("$WORLD_ID", String.valueOf(l)));
        String string2 = this.m_6455823(C_1265792.m_4124050(string));
        return Subscription.parse(string2);
    }

    public int m_4927553() throws C_7267878 {
        String string = this.m_7746911("invites/count/pending");
        String string2 = this.m_6455823(C_1265792.m_4124050(string));
        return Integer.parseInt(string2);
    }

    public PendingInvitesList m_9021344() throws C_7267878 {
        String string = this.m_7746911("invites/pending");
        String string2 = this.m_6455823(C_1265792.m_4124050(string));
        return PendingInvitesList.parse(string2);
    }

    public void m_0485633(String string) throws C_7267878 {
        String string2 = this.m_7746911("invites" + "/accept/$INVITATION_ID".replace("$INVITATION_ID", string));
        this.m_6455823(C_1265792.m_7693607(string2, ""));
    }

    public WorldDownload m_6795326(long l, int i) throws C_7267878 {
        String string = this.m_7746911(
            "worlds" + "/$WORLD_ID/slot/$SLOT_ID/download".replace("$WORLD_ID", String.valueOf(l)).replace("$SLOT_ID", String.valueOf(i))
        );
        String string2 = this.m_6455823(C_1265792.m_4124050(string));
        return WorldDownload.parse(string2);
    }

    public UploadInfo m_0734152(long l, String string) throws C_7267878 {
        String string2 = this.m_7746911("worlds" + "/$WORLD_ID/backups/upload".replace("$WORLD_ID", String.valueOf(l)));
        UploadInfo uploadInfo = new UploadInfo();
        if (string != null) {
            uploadInfo.setToken(string);
        }

        GsonBuilder gsonBuilder = new GsonBuilder();
        gsonBuilder.excludeFieldsWithoutExposeAnnotation();
        Gson gson = gsonBuilder.create();
        String string3 = gson.toJson(uploadInfo);
        return UploadInfo.parse(this.m_6455823(C_1265792.m_7693607(string2, string3)));
    }

    public void m_7017189(String string) throws C_7267878 {
        String string2 = this.m_7746911("invites" + "/reject/$INVITATION_ID".replace("$INVITATION_ID", string));
        this.m_6455823(C_1265792.m_7693607(string2, ""));
    }

    public void m_3179917() throws C_7267878 {
        String string = this.m_7746911("mco/tos/agreed");
        this.m_6455823(C_1265792.m_5680075(string, ""));
    }

    public RealmsNews m_4681184() throws C_7267878, IOException {
        String string = this.m_7746911("mco/v1/news");
        String string2 = this.m_6455823(C_1265792.m_5454015(string, 5000, 10000));
        return RealmsNews.parse(string2);
    }

    public void m_0668243(PingResult pingResult) throws C_7267878 {
        String string = this.m_7746911("regions/ping/stat");
        this.m_6455823(C_1265792.m_5680075(string, f_7243966.toJson(pingResult)));
    }

    public Boolean m_4131072() throws C_7267878, IOException {
        String string = this.m_7746911("trial");
        String string2 = this.m_6455823(C_1265792.m_4124050(string));
        return Boolean.valueOf(string2);
    }

    public RealmsServer m_3472589(String string, String string2) throws C_7267878, IOException {
        RealmsDescriptionDto realmsDescriptionDto = new RealmsDescriptionDto(string, string2);
        String string3 = f_7243966.toJson(realmsDescriptionDto);
        String string4 = this.m_7746911("trial");
        String string5 = this.m_6455823(C_1265792.m_1566779(string4, string3, 5000, 10000));
        return RealmsServer.parse(string5);
    }

    public void m_8434637(long l) throws C_7267878, IOException {
        String string = this.m_7746911("worlds" + "/$WORLD_ID".replace("$WORLD_ID", String.valueOf(l)));
        this.m_6455823(C_1265792.m_6033350(string));
    }

    private String m_7746911(String string) {
        return this.m_8920798(string, null);
    }

    private String m_8920798(String string, String string2) {
        try {
            URI uRI = new URI(f_2369322.f_7341565, f_2369322.f_6156381, "/" + string, string2, null);
            return uRI.toASCIIString();
        } catch (URISyntaxException uRISyntaxException) {
            uRISyntaxException.printStackTrace();
            return null;
        }
    }

    private String m_6455823(C_1265792<?> c_1265792) throws C_7267878 {
        c_1265792.m_0200763("sid", this.f_1006229);
        c_1265792.m_0200763("user", this.f_3737705);
        c_1265792.m_0200763("version", Realms.getMinecraftVersionString());

        try {
            int i = c_1265792.m_5797942();
            if (i == 503) {
                int j = c_1265792.m_5240932();
                throw new C_3507785(j);
            } else {
                String string = c_1265792.m_2465883();
                if (i >= 200 && i < 300) {
                    return string;
                } else if (i == 401) {
                    String string2 = c_1265792.m_0143409("WWW-Authenticate");
                    f_0357598.info("Could not authorize you against Realms server: " + string2);
                    throw new C_7267878(i, string2, -1, string2);
                } else if (string != null && string.length() != 0) {
                    C_4098714 c_4098714 = new C_4098714(string);
                    f_0357598.error(
                        "Realms http code: "
                            + i
                            + " -  error code: "
                            + c_4098714.m_9652854()
                            + " -  message: "
                            + c_4098714.m_1468200()
                            + " - raw body: "
                            + string
                    );
                    throw new C_7267878(i, string, c_4098714);
                } else {
                    f_0357598.error("Realms error code: " + i + " message: " + string);
                    throw new C_7267878(i, string, i, "");
                }
            }
        } catch (C_8042751 c_8042751) {
            throw new C_7267878(500, "Could not connect to Realms: " + c_8042751.getMessage(), -1, "");
        }
    }

    @Environment(EnvType.CLIENT)
    public enum C_2153002 {
        f_8658894("pc.realms.minecraft.net", "https"),
        f_0635174("pc-stage.realms.minecraft.net", "https"),
        f_1676347("localhost:8080", "http");

        public String f_6156381;
        public String f_7341565;

        C_2153002(String string, String string2) {
            this.f_6156381 = string;
            this.f_7341565 = string2;
        }
    }

    @Environment(EnvType.CLIENT)
    public enum C_8923252 {
        f_5283248,
        f_2837587,
        f_2094176;
    }
}


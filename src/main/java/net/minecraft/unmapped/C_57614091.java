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
public class C_57614091 {
    public static C_57614091.C_24882064 f_68300313 = C_57614091.C_24882064.PRODUCTION;
    private static boolean f_90540292;
    private static final Logger f_24940074 = LogManager.getLogger();
    private final String f_05429293;
    private final String f_84119640;
    private static final Gson f_89167566 = new Gson();

    public static C_57614091 m_16096503() {
        String string = Realms.m_07093479();
        String string2 = Realms.m_86331480();
        if (string != null && string2 != null) {
            if (!f_90540292) {
                f_90540292 = true;
                String string3 = System.getenv("realms.environment");
                if (string3 == null) {
                    string3 = System.getProperty("realms.environment");
                }

                if (string3 != null) {
                    if ("LOCAL".equals(string3)) {
                        m_70527161();
                    } else if ("STAGE".equals(string3)) {
                        m_62199123();
                    }
                }
            }

            return new C_57614091(string2, string, Realms.m_88013691());
        } else {
            return null;
        }
    }

    public static void m_62199123() {
        f_68300313 = C_57614091.C_24882064.STAGE;
    }

    public static void m_69341265() {
        f_68300313 = C_57614091.C_24882064.PRODUCTION;
    }

    public static void m_70527161() {
        f_68300313 = C_57614091.C_24882064.LOCAL;
    }

    public C_57614091(String string, String string2, Proxy proxy) {
        this.f_05429293 = string;
        this.f_84119640 = string2;
        C_01175706.m_11443185(proxy);
    }

    public RealmsServerList m_16609790() throws C_83700169, IOException {
        String string = this.m_97336831("worlds");
        String string2 = this.m_17677483(C_28345776.m_27813984(string));
        return RealmsServerList.m_72542841(string2);
    }

    public RealmsServer m_80564572(long l) throws C_83700169, IOException {
        String string = this.m_97336831("worlds" + "/$ID".replace("$ID", String.valueOf(l)));
        String string2 = this.m_17677483(C_28345776.m_27813984(string));
        return RealmsServer.m_56021297(string2);
    }

    public ServerActivityList m_23729863(long l) throws C_83700169 {
        String string = this.m_97336831("activities" + "/$WORLD_ID".replace("$WORLD_ID", String.valueOf(l)));
        String string2 = this.m_17677483(C_28345776.m_27813984(string));
        return ServerActivityList.m_62104464(string2);
    }

    public RealmsServerPlayerLists m_62731609() throws C_83700169 {
        String string = this.m_97336831("activities/liveplayerlist");
        String string2 = this.m_17677483(C_28345776.m_27813984(string));
        return RealmsServerPlayerLists.m_35306372(string2);
    }

    public RealmsServerAddress m_34293558(long l) throws C_83700169, IOException {
        String string = this.m_97336831("worlds" + "/v1/$ID/join/pc".replace("$ID", "" + l));
        String string2 = this.m_17677483(C_28345776.m_88500837(string, 5000, 30000));
        return RealmsServerAddress.m_23986345(string2);
    }

    public void m_75444156(long l, String string, String string2) throws C_83700169, IOException {
        RealmsDescriptionDto realmsDescriptionDto = new RealmsDescriptionDto(string, string2);
        String string3 = this.m_97336831("worlds" + "/$WORLD_ID/initialize".replace("$WORLD_ID", String.valueOf(l)));
        String string4 = f_89167566.toJson(realmsDescriptionDto);
        this.m_17677483(C_28345776.m_80880280(string3, string4, 5000, 10000));
    }

    public Boolean m_00322818() throws C_83700169, IOException {
        String string = this.m_97336831("mco/available");
        String string2 = this.m_17677483(C_28345776.m_27813984(string));
        return Boolean.valueOf(string2);
    }

    public Boolean m_23151663() throws C_83700169, IOException {
        String string = this.m_97336831("mco/stageAvailable");
        String string2 = this.m_17677483(C_28345776.m_27813984(string));
        return Boolean.valueOf(string2);
    }

    public C_57614091.C_56366272 m_37304336() throws C_83700169, IOException {
        String string = this.m_97336831("mco/client/compatible");
        String string2 = this.m_17677483(C_28345776.m_27813984(string));

        try {
            return C_57614091.C_56366272.valueOf(string2);
        } catch (IllegalArgumentException illegalArgumentException) {
            throw new C_83700169(500, "Could not check compatible version, got response: " + string2, -1, "");
        }
    }

    public void m_17210903(long l, String string) throws C_83700169 {
        String string2 = this.m_97336831("invites" + "/$WORLD_ID/invite/$UUID".replace("$WORLD_ID", String.valueOf(l)).replace("$UUID", string));
        this.m_17677483(C_28345776.m_73143087(string2));
    }

    public void m_39965513(long l) throws C_83700169 {
        String string = this.m_97336831("invites" + "/$WORLD_ID".replace("$WORLD_ID", String.valueOf(l)));
        this.m_17677483(C_28345776.m_73143087(string));
    }

    public RealmsServer m_03358905(long l, String string) throws C_83700169, IOException {
        PlayerInfo playerInfo = new PlayerInfo();
        playerInfo.m_63285773(string);
        String string2 = this.m_97336831("invites" + "/$WORLD_ID".replace("$WORLD_ID", String.valueOf(l)));
        String string3 = this.m_17677483(C_28345776.m_95512070(string2, f_89167566.toJson(playerInfo)));
        return RealmsServer.m_56021297(string3);
    }

    public BackupList m_04652218(long l) throws C_83700169 {
        String string = this.m_97336831("worlds" + "/$WORLD_ID/backups".replace("$WORLD_ID", String.valueOf(l)));
        String string2 = this.m_17677483(C_28345776.m_27813984(string));
        return BackupList.m_31694066(string2);
    }

    public void m_24659711(long l, String string, String string2) throws C_83700169, UnsupportedEncodingException {
        RealmsDescriptionDto realmsDescriptionDto = new RealmsDescriptionDto(string, string2);
        String string3 = this.m_97336831("worlds" + "/$WORLD_ID".replace("$WORLD_ID", String.valueOf(l)));
        this.m_17677483(C_28345776.m_95512070(string3, f_89167566.toJson(realmsDescriptionDto)));
    }

    public void m_42850953(long l, int i, RealmsWorldOptions realmsWorldOptions) throws C_83700169, UnsupportedEncodingException {
        String string = this.m_97336831("worlds" + "/$WORLD_ID/slot/$SLOT_ID".replace("$WORLD_ID", String.valueOf(l)).replace("$SLOT_ID", String.valueOf(i)));
        String string2 = realmsWorldOptions.m_77494343();
        this.m_17677483(C_28345776.m_95512070(string, string2));
    }

    public boolean m_76875164(long l, int i) throws C_83700169 {
        String string = this.m_97336831("worlds" + "/$WORLD_ID/slot/$SLOT_ID".replace("$WORLD_ID", String.valueOf(l)).replace("$SLOT_ID", String.valueOf(i)));
        String string2 = this.m_17677483(C_28345776.m_88384759(string, ""));
        return Boolean.valueOf(string2);
    }

    public void m_56046589(long l, String string) throws C_83700169 {
        String string2 = this.m_63226624("worlds" + "/$WORLD_ID/backups".replace("$WORLD_ID", String.valueOf(l)), "backupId=" + string);
        this.m_17677483(C_28345776.m_22543440(string2, "", 40000, 600000));
    }

    public WorldTemplatePaginatedList m_60860478(int i, int j, RealmsServer.C_50513764 c_50513764) throws C_83700169 {
        String string = this.m_63226624(
            "worlds" + "/templates/$WORLD_TYPE".replace("$WORLD_TYPE", c_50513764.toString()), String.format("page=%d&pageSize=%d", i, j)
        );
        String string2 = this.m_17677483(C_28345776.m_27813984(string));
        return WorldTemplatePaginatedList.m_14794573(string2);
    }

    public Boolean m_77270222(long l, String string) throws C_83700169 {
        String string2 = "/minigames/$MINIGAME_ID/$WORLD_ID".replace("$MINIGAME_ID", string).replace("$WORLD_ID", String.valueOf(l));
        String string3 = this.m_97336831("worlds" + string2);
        return Boolean.valueOf(this.m_17677483(C_28345776.m_88384759(string3, "")));
    }

    public Ops m_35199463(long l, String string) throws C_83700169 {
        String string2 = "/$WORLD_ID/$PROFILE_UUID".replace("$WORLD_ID", String.valueOf(l)).replace("$PROFILE_UUID", string);
        String string3 = this.m_97336831("ops" + string2);
        return Ops.m_50292172(this.m_17677483(C_28345776.m_95512070(string3, "")));
    }

    public Ops m_47780800(long l, String string) throws C_83700169 {
        String string2 = "/$WORLD_ID/$PROFILE_UUID".replace("$WORLD_ID", String.valueOf(l)).replace("$PROFILE_UUID", string);
        String string3 = this.m_97336831("ops" + string2);
        return Ops.m_50292172(this.m_17677483(C_28345776.m_73143087(string3)));
    }

    public Boolean m_76615172(long l) throws C_83700169, IOException {
        String string = this.m_97336831("worlds" + "/$WORLD_ID/open".replace("$WORLD_ID", String.valueOf(l)));
        String string2 = this.m_17677483(C_28345776.m_88384759(string, ""));
        return Boolean.valueOf(string2);
    }

    public Boolean m_91564527(long l) throws C_83700169, IOException {
        String string = this.m_97336831("worlds" + "/$WORLD_ID/close".replace("$WORLD_ID", String.valueOf(l)));
        String string2 = this.m_17677483(C_28345776.m_88384759(string, ""));
        return Boolean.valueOf(string2);
    }

    public Boolean m_03194871(long l, String string, Integer integer, boolean bl) throws C_83700169, IOException {
        RealmsWorldResetDto realmsWorldResetDto = new RealmsWorldResetDto(string, -1L, integer, bl);
        String string2 = this.m_97336831("worlds" + "/$WORLD_ID/reset".replace("$WORLD_ID", String.valueOf(l)));
        String string3 = this.m_17677483(C_28345776.m_80880280(string2, f_89167566.toJson(realmsWorldResetDto), 30000, 80000));
        return Boolean.valueOf(string3);
    }

    public Boolean m_57501364(long l, String string) throws C_83700169, IOException {
        RealmsWorldResetDto realmsWorldResetDto = new RealmsWorldResetDto(null, Long.valueOf(string), -1, false);
        String string2 = this.m_97336831("worlds" + "/$WORLD_ID/reset".replace("$WORLD_ID", String.valueOf(l)));
        String string3 = this.m_17677483(C_28345776.m_80880280(string2, f_89167566.toJson(realmsWorldResetDto), 30000, 80000));
        return Boolean.valueOf(string3);
    }

    public Subscription m_47591892(long l) throws C_83700169, IOException {
        String string = this.m_97336831("subscriptions" + "/$WORLD_ID".replace("$WORLD_ID", String.valueOf(l)));
        String string2 = this.m_17677483(C_28345776.m_27813984(string));
        return Subscription.m_76306215(string2);
    }

    public int m_88268754() throws C_83700169 {
        String string = this.m_97336831("invites/count/pending");
        String string2 = this.m_17677483(C_28345776.m_27813984(string));
        return Integer.parseInt(string2);
    }

    public PendingInvitesList m_00892144() throws C_83700169 {
        String string = this.m_97336831("invites/pending");
        String string2 = this.m_17677483(C_28345776.m_27813984(string));
        return PendingInvitesList.m_13147974(string2);
    }

    public void m_69036031(String string) throws C_83700169 {
        String string2 = this.m_97336831("invites" + "/accept/$INVITATION_ID".replace("$INVITATION_ID", string));
        this.m_17677483(C_28345776.m_88384759(string2, ""));
    }

    public WorldDownload m_82583010(long l, int i) throws C_83700169 {
        String string = this.m_97336831(
            "worlds" + "/$WORLD_ID/slot/$SLOT_ID/download".replace("$WORLD_ID", String.valueOf(l)).replace("$SLOT_ID", String.valueOf(i))
        );
        String string2 = this.m_17677483(C_28345776.m_27813984(string));
        return WorldDownload.m_17459955(string2);
    }

    public UploadInfo m_84939213(long l, String string) throws C_83700169 {
        String string2 = this.m_97336831("worlds" + "/$WORLD_ID/backups/upload".replace("$WORLD_ID", String.valueOf(l)));
        UploadInfo uploadInfo = new UploadInfo();
        if (string != null) {
            uploadInfo.m_49543767(string);
        }

        GsonBuilder gsonBuilder = new GsonBuilder();
        gsonBuilder.excludeFieldsWithoutExposeAnnotation();
        Gson gson = gsonBuilder.create();
        String string3 = gson.toJson(uploadInfo);
        return UploadInfo.m_41545102(this.m_17677483(C_28345776.m_88384759(string2, string3)));
    }

    public void m_21948637(String string) throws C_83700169 {
        String string2 = this.m_97336831("invites" + "/reject/$INVITATION_ID".replace("$INVITATION_ID", string));
        this.m_17677483(C_28345776.m_88384759(string2, ""));
    }

    public void m_83575163() throws C_83700169 {
        String string = this.m_97336831("mco/tos/agreed");
        this.m_17677483(C_28345776.m_95512070(string, ""));
    }

    public RealmsNews m_21366977() throws C_83700169, IOException {
        String string = this.m_97336831("mco/v1/news");
        String string2 = this.m_17677483(C_28345776.m_88500837(string, 5000, 10000));
        return RealmsNews.m_73419300(string2);
    }

    public void m_03667302(PingResult pingResult) throws C_83700169 {
        String string = this.m_97336831("regions/ping/stat");
        this.m_17677483(C_28345776.m_95512070(string, f_89167566.toJson(pingResult)));
    }

    public Boolean m_38897663() throws C_83700169, IOException {
        String string = this.m_97336831("trial");
        String string2 = this.m_17677483(C_28345776.m_27813984(string));
        return Boolean.valueOf(string2);
    }

    public RealmsServer m_58652090(String string, String string2) throws C_83700169, IOException {
        RealmsDescriptionDto realmsDescriptionDto = new RealmsDescriptionDto(string, string2);
        String string3 = f_89167566.toJson(realmsDescriptionDto);
        String string4 = this.m_97336831("trial");
        String string5 = this.m_17677483(C_28345776.m_80880280(string4, string3, 5000, 10000));
        return RealmsServer.m_56021297(string5);
    }

    public void m_67484212(long l) throws C_83700169, IOException {
        String string = this.m_97336831("worlds" + "/$WORLD_ID".replace("$WORLD_ID", String.valueOf(l)));
        this.m_17677483(C_28345776.m_73143087(string));
    }

    private String m_97336831(String string) {
        return this.m_63226624(string, null);
    }

    private String m_63226624(String string, String string2) {
        try {
            URI uRI = new URI(f_68300313.f_54458843, f_68300313.f_80754474, "/" + string, string2, null);
            return uRI.toASCIIString();
        } catch (URISyntaxException uRISyntaxException) {
            uRISyntaxException.printStackTrace();
            return null;
        }
    }

    private String m_17677483(C_28345776<?> c_28345776) throws C_83700169 {
        c_28345776.m_58962842("sid", this.f_05429293);
        c_28345776.m_58962842("user", this.f_84119640);
        c_28345776.m_58962842("version", Realms.m_15061106());

        try {
            int i = c_28345776.m_89221702();
            if (i == 503) {
                int j = c_28345776.m_51522356();
                throw new C_60790111(j);
            } else {
                String string = c_28345776.m_39741629();
                if (i >= 200 && i < 300) {
                    return string;
                } else if (i == 401) {
                    String string2 = c_28345776.m_90011232("WWW-Authenticate");
                    f_24940074.info("Could not authorize you against Realms server: " + string2);
                    throw new C_83700169(i, string2, -1, string2);
                } else if (string != null && string.length() != 0) {
                    C_84403597 c_84403597 = new C_84403597(string);
                    f_24940074.error(
                        "Realms http code: "
                            + i
                            + " -  error code: "
                            + c_84403597.m_43749723()
                            + " -  message: "
                            + c_84403597.m_76631351()
                            + " - raw body: "
                            + string
                    );
                    throw new C_83700169(i, string, c_84403597);
                } else {
                    f_24940074.error("Realms error code: " + i + " message: " + string);
                    throw new C_83700169(i, string, i, "");
                }
            }
        } catch (C_25116728 c_25116728) {
            throw new C_83700169(500, "Could not connect to Realms: " + c_25116728.getMessage(), -1, "");
        }
    }

    @Environment(EnvType.CLIENT)
    public enum C_24882064 {
        PRODUCTION("pc.realms.minecraft.net", "https"),
        STAGE("pc-stage.realms.minecraft.net", "https"),
        LOCAL("localhost:8080", "http");

        public String f_80754474;
        public String f_54458843;

        C_24882064(String string, String string2) {
            this.f_80754474 = string;
            this.f_54458843 = string2;
        }
    }

    @Environment(EnvType.CLIENT)
    public enum C_56366272 {
        COMPATIBLE,
        OUTDATED,
        OTHER;
    }
}


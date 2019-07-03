package com.mojang.realmsclient.dto;

import com.google.common.collect.ComparisonChain;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.realms.Realms;
import net.minecraft.unmapped.C_41700214;
import net.minecraft.unmapped.C_87704077;
import net.minecraft.unmapped.C_91987563;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class RealmsServer extends C_41700214 {
    private static final Logger f_41120394 = LogManager.getLogger();
    public long f_78917313;
    public String f_14556188;
    public String f_35696117;
    public String f_22331285;
    public RealmsServer.C_72251616 f_79840634;
    public String f_29277878;
    public String f_07898594;
    public List<PlayerInfo> f_93419705;
    public Map<Integer, RealmsWorldOptions> f_79242154;
    public boolean f_69160603;
    public boolean f_70718986;
    public int f_38956267;
    public RealmsServer.C_50513764 f_06215524;
    public int f_08327869;
    public String f_82442916;
    public int f_15939296;
    public String f_31718061;
    public RealmsServerPing f_97662301 = new RealmsServerPing();

    public String m_28769412() {
        return this.f_22331285;
    }

    public String m_20517215() {
        return this.f_35696117;
    }

    public String m_45262397() {
        return this.f_82442916;
    }

    public void m_06683008(String string) {
        this.f_35696117 = string;
    }

    public void m_97589528(String string) {
        this.f_22331285 = string;
    }

    public void m_46978506(RealmsServerPlayerList realmsServerPlayerList) {
        StringBuilder stringBuilder = new StringBuilder();
        int i = 0;

        for (String string : realmsServerPlayerList.f_25911407) {
            if (!string.equals(Realms.m_33456782())) {
                String string2 = "";

                try {
                    string2 = C_87704077.m_55317023(string);
                } catch (Exception exception) {
                    f_41120394.error("Could not get name for " + string, exception);
                    continue;
                }

                if (stringBuilder.length() > 0) {
                    stringBuilder.append("\n");
                }

                stringBuilder.append(string2);
                i++;
            }
        }

        this.f_97662301.f_08977170 = String.valueOf(i);
        this.f_97662301.f_35899672 = stringBuilder.toString();
    }

    public static RealmsServer m_60609993(JsonObject jsonObject) {
        RealmsServer realmsServer = new RealmsServer();

        try {
            realmsServer.f_78917313 = C_91987563.m_37025390("id", jsonObject, -1L);
            realmsServer.f_14556188 = C_91987563.m_42525823("remoteSubscriptionId", jsonObject, null);
            realmsServer.f_35696117 = C_91987563.m_42525823("name", jsonObject, null);
            realmsServer.f_22331285 = C_91987563.m_42525823("motd", jsonObject, null);
            realmsServer.f_79840634 = m_83130871(C_91987563.m_42525823("state", jsonObject, RealmsServer.C_72251616.CLOSED.name()));
            realmsServer.f_29277878 = C_91987563.m_42525823("owner", jsonObject, null);
            if (jsonObject.get("players") != null && jsonObject.get("players").isJsonArray()) {
                realmsServer.f_93419705 = m_28748804(jsonObject.get("players").getAsJsonArray());
                m_67352172(realmsServer);
            } else {
                realmsServer.f_93419705 = new ArrayList<>();
            }

            realmsServer.f_38956267 = C_91987563.m_95040923("daysLeft", jsonObject, 0);
            realmsServer.f_69160603 = C_91987563.m_26843440("expired", jsonObject, false);
            realmsServer.f_70718986 = C_91987563.m_26843440("expiredTrial", jsonObject, false);
            realmsServer.f_06215524 = m_32273240(C_91987563.m_42525823("worldType", jsonObject, RealmsServer.C_50513764.NORMAL.name()));
            realmsServer.f_07898594 = C_91987563.m_42525823("ownerUUID", jsonObject, "");
            if (jsonObject.get("slots") != null && jsonObject.get("slots").isJsonArray()) {
                realmsServer.f_79242154 = m_68152368(jsonObject.get("slots").getAsJsonArray());
            } else {
                realmsServer.f_79242154 = m_01200607();
            }

            realmsServer.f_82442916 = C_91987563.m_42525823("minigameName", jsonObject, null);
            realmsServer.f_08327869 = C_91987563.m_95040923("activeSlot", jsonObject, -1);
            realmsServer.f_15939296 = C_91987563.m_95040923("minigameId", jsonObject, -1);
            realmsServer.f_31718061 = C_91987563.m_42525823("minigameImage", jsonObject, null);
        } catch (Exception exception) {
            f_41120394.error("Could not parse McoServer: " + exception.getMessage());
        }

        return realmsServer;
    }

    private static void m_67352172(RealmsServer realmsServer) {
        Collections.sort(
            realmsServer.f_93419705,
            new Comparator<PlayerInfo>() {
                public int compare(PlayerInfo playerInfo, PlayerInfo playerInfo2) {
                    return ComparisonChain.start()
                        .compare(playerInfo2.m_28815843(), playerInfo.m_28815843())
                        .compare(playerInfo.m_72043454().toLowerCase(Locale.ROOT), playerInfo2.m_72043454().toLowerCase(Locale.ROOT))
                        .result();
                }
            }
        );
    }

    private static List<PlayerInfo> m_28748804(JsonArray jsonArray) {
        ArrayList<PlayerInfo> arrayList = new ArrayList<>();

        for (JsonElement jsonElement : jsonArray) {
            try {
                JsonObject jsonObject = jsonElement.getAsJsonObject();
                PlayerInfo playerInfo = new PlayerInfo();
                playerInfo.m_63285773(C_91987563.m_42525823("name", jsonObject, null));
                playerInfo.m_49294742(C_91987563.m_42525823("uuid", jsonObject, null));
                playerInfo.m_73277335(C_91987563.m_26843440("operator", jsonObject, false));
                playerInfo.m_80298065(C_91987563.m_26843440("accepted", jsonObject, false));
                playerInfo.m_19867142(C_91987563.m_26843440("online", jsonObject, false));
                arrayList.add(playerInfo);
            } catch (Exception var6) {
            }
        }

        return arrayList;
    }

    private static Map<Integer, RealmsWorldOptions> m_68152368(JsonArray jsonArray) {
        Map<Integer, RealmsWorldOptions> map = new HashMap<>();

        for (JsonElement jsonElement : jsonArray) {
            try {
                JsonObject jsonObject = jsonElement.getAsJsonObject();
                JsonParser jsonParser = new JsonParser();
                JsonElement jsonElement2 = jsonParser.parse(jsonObject.get("options").getAsString());
                RealmsWorldOptions realmsWorldOptions;
                if (jsonElement2 == null) {
                    realmsWorldOptions = RealmsWorldOptions.m_01308713();
                } else {
                    realmsWorldOptions = RealmsWorldOptions.m_65590217(jsonElement2.getAsJsonObject());
                }

                int i = C_91987563.m_95040923("slotId", jsonObject, -1);
                map.put(i, realmsWorldOptions);
            } catch (Exception var9) {
            }
        }

        for (int j = 1; j <= 3; j++) {
            if (!map.containsKey(j)) {
                map.put(j, RealmsWorldOptions.m_20294159());
            }
        }

        return map;
    }

    private static Map<Integer, RealmsWorldOptions> m_01200607() {
        HashMap<Integer, RealmsWorldOptions> hashMap = new HashMap<>();
        hashMap.put(1, RealmsWorldOptions.m_20294159());
        hashMap.put(2, RealmsWorldOptions.m_20294159());
        hashMap.put(3, RealmsWorldOptions.m_20294159());
        return hashMap;
    }

    public static RealmsServer m_56021297(String string) {
        RealmsServer realmsServer = new RealmsServer();

        try {
            JsonParser jsonParser = new JsonParser();
            JsonObject jsonObject = jsonParser.parse(string).getAsJsonObject();
            realmsServer = m_60609993(jsonObject);
        } catch (Exception exception) {
            f_41120394.error("Could not parse McoServer: " + exception.getMessage());
        }

        return realmsServer;
    }

    private static RealmsServer.C_72251616 m_83130871(String string) {
        try {
            return RealmsServer.C_72251616.valueOf(string);
        } catch (Exception exception) {
            return RealmsServer.C_72251616.CLOSED;
        }
    }

    private static RealmsServer.C_50513764 m_32273240(String string) {
        try {
            return RealmsServer.C_50513764.valueOf(string);
        } catch (Exception exception) {
            return RealmsServer.C_50513764.NORMAL;
        }
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
            .append(this.f_78917313)
            .append(this.f_35696117)
            .append(this.f_22331285)
            .append(this.f_79840634)
            .append(this.f_29277878)
            .append(this.f_69160603)
            .toHashCode();
    }

    @Override
    public boolean equals(Object object) {
        if (object == null) {
            return false;
        }

        if (object == this) {
            return true;
        }

        if (object.getClass() != this.getClass()) {
            return false;
        }

        RealmsServer realmsServer = (RealmsServer)object;
        return new EqualsBuilder()
            .append(this.f_78917313, realmsServer.f_78917313)
            .append(this.f_35696117, realmsServer.f_35696117)
            .append(this.f_22331285, realmsServer.f_22331285)
            .append(this.f_79840634, realmsServer.f_79840634)
            .append(this.f_29277878, realmsServer.f_29277878)
            .append(this.f_69160603, realmsServer.f_69160603)
            .append(this.f_06215524, this.f_06215524)
            .isEquals();
    }

    public RealmsServer clone() {
        RealmsServer realmsServer = new RealmsServer();
        realmsServer.f_78917313 = this.f_78917313;
        realmsServer.f_14556188 = this.f_14556188;
        realmsServer.f_35696117 = this.f_35696117;
        realmsServer.f_22331285 = this.f_22331285;
        realmsServer.f_79840634 = this.f_79840634;
        realmsServer.f_29277878 = this.f_29277878;
        realmsServer.f_93419705 = this.f_93419705;
        realmsServer.f_79242154 = this.m_49219736(this.f_79242154);
        realmsServer.f_69160603 = this.f_69160603;
        realmsServer.f_70718986 = this.f_70718986;
        realmsServer.f_38956267 = this.f_38956267;
        realmsServer.f_97662301 = new RealmsServerPing();
        realmsServer.f_97662301.f_08977170 = this.f_97662301.f_08977170;
        realmsServer.f_97662301.f_35899672 = this.f_97662301.f_35899672;
        realmsServer.f_06215524 = this.f_06215524;
        realmsServer.f_07898594 = this.f_07898594;
        realmsServer.f_82442916 = this.f_82442916;
        realmsServer.f_08327869 = this.f_08327869;
        realmsServer.f_15939296 = this.f_15939296;
        realmsServer.f_31718061 = this.f_31718061;
        return realmsServer;
    }

    public Map<Integer, RealmsWorldOptions> m_49219736(Map<Integer, RealmsWorldOptions> map) {
        Map<Integer, RealmsWorldOptions> map2 = new HashMap<>();

        for (Entry<Integer, RealmsWorldOptions> entry : map.entrySet()) {
            map2.put(entry.getKey(), entry.getValue().clone());
        }

        return map2;
    }

    @Environment(EnvType.CLIENT)
    public enum C_50513764 {
        NORMAL,
        MINIGAME,
        ADVENTUREMAP,
        EXPERIENCE,
        INSPIRATION;
    }

    @Environment(EnvType.CLIENT)
    public enum C_72251616 {
        CLOSED,
        OPEN,
        UNINITIALIZED;
    }

    @Environment(EnvType.CLIENT)
    public static class C_93158298 implements Comparator<RealmsServer> {
        private final String f_44075268;

        public C_93158298(String string) {
            this.f_44075268 = string;
        }

        public int compare(RealmsServer realmsServer, RealmsServer realmsServer2) {
            return ComparisonChain.start()
                .compareTrueFirst(
                    realmsServer.f_79840634.equals(RealmsServer.C_72251616.UNINITIALIZED),
                    realmsServer2.f_79840634.equals(RealmsServer.C_72251616.UNINITIALIZED)
                )
                .compareTrueFirst(realmsServer.f_70718986, realmsServer2.f_70718986)
                .compareTrueFirst(realmsServer.f_29277878.equals(this.f_44075268), realmsServer2.f_29277878.equals(this.f_44075268))
                .compareFalseFirst(realmsServer.f_69160603, realmsServer2.f_69160603)
                .compareTrueFirst(realmsServer.f_79840634.equals(RealmsServer.C_72251616.OPEN), realmsServer2.f_79840634.equals(RealmsServer.C_72251616.OPEN))
                .compare(realmsServer.f_78917313, realmsServer2.f_78917313)
                .result();
        }
    }
}


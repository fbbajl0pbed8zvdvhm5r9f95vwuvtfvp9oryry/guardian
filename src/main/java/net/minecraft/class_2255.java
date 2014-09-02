package net.minecraft;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSerializer;
import java.lang.reflect.Type;
import net.minecraft.util.JsonHelper;
import net.minecraft.world.biome.Biome;

public class class_2255 implements JsonDeserializer, JsonSerializer {
    public class_2254 deserialize(JsonElement var1, Type var2, JsonDeserializationContext var3) {
        JsonObject var4 = var1.getAsJsonObject();
        class_2254 var5 = new class_2254();

        try {
            var5.field_10094 = JsonHelper.getFloat(var4, "coordinateScale", var5.field_10094);
            var5.field_10095 = JsonHelper.getFloat(var4, "heightScale", var5.field_10095);
            var5.field_10097 = JsonHelper.getFloat(var4, "lowerLimitScale", var5.field_10097);
            var5.field_10096 = JsonHelper.getFloat(var4, "upperLimitScale", var5.field_10096);
            var5.field_10098 = JsonHelper.getFloat(var4, "depthNoiseScaleX", var5.field_10098);
            var5.field_10099 = JsonHelper.getFloat(var4, "depthNoiseScaleZ", var5.field_10099);
            var5.field_10100 = JsonHelper.getFloat(var4, "depthNoiseScaleExponent", var5.field_10100);
            var5.field_10101 = JsonHelper.getFloat(var4, "mainNoiseScaleX", var5.field_10101);
            var5.field_10102 = JsonHelper.getFloat(var4, "mainNoiseScaleY", var5.field_10102);
            var5.field_10103 = JsonHelper.getFloat(var4, "mainNoiseScaleZ", var5.field_10103);
            var5.field_10104 = JsonHelper.getFloat(var4, "baseSize", var5.field_10104);
            var5.field_10105 = JsonHelper.getFloat(var4, "stretchY", var5.field_10105);
            var5.field_10106 = JsonHelper.getFloat(var4, "biomeDepthWeight", var5.field_10106);
            var5.field_10107 = JsonHelper.getFloat(var4, "biomeDepthOffset", var5.field_10107);
            var5.field_10108 = JsonHelper.getFloat(var4, "biomeScaleWeight", var5.field_10108);
            var5.field_10109 = JsonHelper.getFloat(var4, "biomeScaleOffset", var5.field_10109);
            var5.field_10110 = JsonHelper.getInt(var4, "seaLevel", var5.field_10110);
            var5.field_10111 = JsonHelper.getBoolean(var4, "useCaves", var5.field_10111);
            var5.field_10112 = JsonHelper.getBoolean(var4, "useDungeons", var5.field_10112);
            var5.field_10113 = JsonHelper.getInt(var4, "dungeonChance", var5.field_10113);
            var5.field_10114 = JsonHelper.getBoolean(var4, "useStrongholds", var5.field_10114);
            var5.field_10115 = JsonHelper.getBoolean(var4, "useVillages", var5.field_10115);
            var5.field_10116 = JsonHelper.getBoolean(var4, "useMineShafts", var5.field_10116);
            var5.field_10117 = JsonHelper.getBoolean(var4, "useTemples", var5.field_10117);
            var5.field_10118 = JsonHelper.getBoolean(var4, "useMonuments", var5.field_10118);
            var5.field_10040 = JsonHelper.getBoolean(var4, "useRavines", var5.field_10040);
            var5.field_10041 = JsonHelper.getBoolean(var4, "useWaterLakes", var5.field_10041);
            var5.field_10042 = JsonHelper.getInt(var4, "waterLakeChance", var5.field_10042);
            var5.field_10043 = JsonHelper.getBoolean(var4, "useLavaLakes", var5.field_10043);
            var5.field_10044 = JsonHelper.getInt(var4, "lavaLakeChance", var5.field_10044);
            var5.field_10045 = JsonHelper.getBoolean(var4, "useLavaOceans", var5.field_10045);
            var5.field_10046 = JsonHelper.getInt(var4, "fixedBiome", var5.field_10046);
            if (var5.field_10046 >= 38 || var5.field_10046 < -1) {
                var5.field_10046 = -1;
            } else if (var5.field_10046 >= Biome.HELL.id) {
                var5.field_10046 += 2;
            }

            var5.field_10047 = JsonHelper.getInt(var4, "biomeSize", var5.field_10047);
            var5.field_10048 = JsonHelper.getInt(var4, "riverSize", var5.field_10048);
            var5.field_10049 = JsonHelper.getInt(var4, "dirtSize", var5.field_10049);
            var5.field_10050 = JsonHelper.getInt(var4, "dirtCount", var5.field_10050);
            var5.field_10051 = JsonHelper.getInt(var4, "dirtMinHeight", var5.field_10051);
            var5.field_10052 = JsonHelper.getInt(var4, "dirtMaxHeight", var5.field_10052);
            var5.field_10053 = JsonHelper.getInt(var4, "gravelSize", var5.field_10053);
            var5.field_10054 = JsonHelper.getInt(var4, "gravelCount", var5.field_10054);
            var5.field_10055 = JsonHelper.getInt(var4, "gravelMinHeight", var5.field_10055);
            var5.field_10056 = JsonHelper.getInt(var4, "gravelMaxHeight", var5.field_10056);
            var5.field_10057 = JsonHelper.getInt(var4, "graniteSize", var5.field_10057);
            var5.field_10058 = JsonHelper.getInt(var4, "graniteCount", var5.field_10058);
            var5.field_10059 = JsonHelper.getInt(var4, "graniteMinHeight", var5.field_10059);
            var5.field_10060 = JsonHelper.getInt(var4, "graniteMaxHeight", var5.field_10060);
            var5.field_10061 = JsonHelper.getInt(var4, "dioriteSize", var5.field_10061);
            var5.field_10062 = JsonHelper.getInt(var4, "dioriteCount", var5.field_10062);
            var5.field_10063 = JsonHelper.getInt(var4, "dioriteMinHeight", var5.field_10063);
            var5.field_10064 = JsonHelper.getInt(var4, "dioriteMaxHeight", var5.field_10064);
            var5.field_10065 = JsonHelper.getInt(var4, "andesiteSize", var5.field_10065);
            var5.field_10068 = JsonHelper.getInt(var4, "andesiteCount", var5.field_10068);
            var5.field_10069 = JsonHelper.getInt(var4, "andesiteMinHeight", var5.field_10069);
            var5.field_10070 = JsonHelper.getInt(var4, "andesiteMaxHeight", var5.field_10070);
            var5.field_10071 = JsonHelper.getInt(var4, "coalSize", var5.field_10071);
            var5.field_10072 = JsonHelper.getInt(var4, "coalCount", var5.field_10072);
            var5.field_10073 = JsonHelper.getInt(var4, "coalMinHeight", var5.field_10073);
            var5.field_10074 = JsonHelper.getInt(var4, "coalMaxHeight", var5.field_10074);
            var5.field_10075 = JsonHelper.getInt(var4, "ironSize", var5.field_10075);
            var5.field_10076 = JsonHelper.getInt(var4, "ironCount", var5.field_10076);
            var5.field_10077 = JsonHelper.getInt(var4, "ironMinHeight", var5.field_10077);
            var5.field_10078 = JsonHelper.getInt(var4, "ironMaxHeight", var5.field_10078);
            var5.field_10079 = JsonHelper.getInt(var4, "goldSize", var5.field_10079);
            var5.field_10080 = JsonHelper.getInt(var4, "goldCount", var5.field_10080);
            var5.field_10081 = JsonHelper.getInt(var4, "goldMinHeight", var5.field_10081);
            var5.field_10082 = JsonHelper.getInt(var4, "goldMaxHeight", var5.field_10082);
            var5.field_10083 = JsonHelper.getInt(var4, "redstoneSize", var5.field_10083);
            var5.field_10084 = JsonHelper.getInt(var4, "redstoneCount", var5.field_10084);
            var5.field_10085 = JsonHelper.getInt(var4, "redstoneMinHeight", var5.field_10085);
            var5.field_10086 = JsonHelper.getInt(var4, "redstoneMaxHeight", var5.field_10086);
            var5.field_10087 = JsonHelper.getInt(var4, "diamondSize", var5.field_10087);
            var5.field_10088 = JsonHelper.getInt(var4, "diamondCount", var5.field_10088);
            var5.field_10089 = JsonHelper.getInt(var4, "diamondMinHeight", var5.field_10089);
            var5.field_10090 = JsonHelper.getInt(var4, "diamondMaxHeight", var5.field_10090);
            var5.field_10091 = JsonHelper.getInt(var4, "lapisSize", var5.field_10091);
            var5.field_10092 = JsonHelper.getInt(var4, "lapisCount", var5.field_10092);
            var5.field_10093 = JsonHelper.getInt(var4, "lapisCenterHeight", var5.field_10093);
            var5.field_10066 = JsonHelper.getInt(var4, "lapisSpread", var5.field_10066);
        } catch (Exception var7) {
        }

        return var5;
    }

    public JsonElement serialize(class_2254 var1, Type var2, JsonSerializationContext var3) {
        JsonObject var4 = new JsonObject();
        var4.addProperty("coordinateScale", var1.field_10094);
        var4.addProperty("heightScale", var1.field_10095);
        var4.addProperty("lowerLimitScale", var1.field_10097);
        var4.addProperty("upperLimitScale", var1.field_10096);
        var4.addProperty("depthNoiseScaleX", var1.field_10098);
        var4.addProperty("depthNoiseScaleZ", var1.field_10099);
        var4.addProperty("depthNoiseScaleExponent", var1.field_10100);
        var4.addProperty("mainNoiseScaleX", var1.field_10101);
        var4.addProperty("mainNoiseScaleY", var1.field_10102);
        var4.addProperty("mainNoiseScaleZ", var1.field_10103);
        var4.addProperty("baseSize", var1.field_10104);
        var4.addProperty("stretchY", var1.field_10105);
        var4.addProperty("biomeDepthWeight", var1.field_10106);
        var4.addProperty("biomeDepthOffset", var1.field_10107);
        var4.addProperty("biomeScaleWeight", var1.field_10108);
        var4.addProperty("biomeScaleOffset", var1.field_10109);
        var4.addProperty("seaLevel", var1.field_10110);
        var4.addProperty("useCaves", var1.field_10111);
        var4.addProperty("useDungeons", var1.field_10112);
        var4.addProperty("dungeonChance", var1.field_10113);
        var4.addProperty("useStrongholds", var1.field_10114);
        var4.addProperty("useVillages", var1.field_10115);
        var4.addProperty("useMineShafts", var1.field_10116);
        var4.addProperty("useTemples", var1.field_10117);
        var4.addProperty("useMonuments", var1.field_10118);
        var4.addProperty("useRavines", var1.field_10040);
        var4.addProperty("useWaterLakes", var1.field_10041);
        var4.addProperty("waterLakeChance", var1.field_10042);
        var4.addProperty("useLavaLakes", var1.field_10043);
        var4.addProperty("lavaLakeChance", var1.field_10044);
        var4.addProperty("useLavaOceans", var1.field_10045);
        var4.addProperty("fixedBiome", var1.field_10046);
        var4.addProperty("biomeSize", var1.field_10047);
        var4.addProperty("riverSize", var1.field_10048);
        var4.addProperty("dirtSize", var1.field_10049);
        var4.addProperty("dirtCount", var1.field_10050);
        var4.addProperty("dirtMinHeight", var1.field_10051);
        var4.addProperty("dirtMaxHeight", var1.field_10052);
        var4.addProperty("gravelSize", var1.field_10053);
        var4.addProperty("gravelCount", var1.field_10054);
        var4.addProperty("gravelMinHeight", var1.field_10055);
        var4.addProperty("gravelMaxHeight", var1.field_10056);
        var4.addProperty("graniteSize", var1.field_10057);
        var4.addProperty("graniteCount", var1.field_10058);
        var4.addProperty("graniteMinHeight", var1.field_10059);
        var4.addProperty("graniteMaxHeight", var1.field_10060);
        var4.addProperty("dioriteSize", var1.field_10061);
        var4.addProperty("dioriteCount", var1.field_10062);
        var4.addProperty("dioriteMinHeight", var1.field_10063);
        var4.addProperty("dioriteMaxHeight", var1.field_10064);
        var4.addProperty("andesiteSize", var1.field_10065);
        var4.addProperty("andesiteCount", var1.field_10068);
        var4.addProperty("andesiteMinHeight", var1.field_10069);
        var4.addProperty("andesiteMaxHeight", var1.field_10070);
        var4.addProperty("coalSize", var1.field_10071);
        var4.addProperty("coalCount", var1.field_10072);
        var4.addProperty("coalMinHeight", var1.field_10073);
        var4.addProperty("coalMaxHeight", var1.field_10074);
        var4.addProperty("ironSize", var1.field_10075);
        var4.addProperty("ironCount", var1.field_10076);
        var4.addProperty("ironMinHeight", var1.field_10077);
        var4.addProperty("ironMaxHeight", var1.field_10078);
        var4.addProperty("goldSize", var1.field_10079);
        var4.addProperty("goldCount", var1.field_10080);
        var4.addProperty("goldMinHeight", var1.field_10081);
        var4.addProperty("goldMaxHeight", var1.field_10082);
        var4.addProperty("redstoneSize", var1.field_10083);
        var4.addProperty("redstoneCount", var1.field_10084);
        var4.addProperty("redstoneMinHeight", var1.field_10085);
        var4.addProperty("redstoneMaxHeight", var1.field_10086);
        var4.addProperty("diamondSize", var1.field_10087);
        var4.addProperty("diamondCount", var1.field_10088);
        var4.addProperty("diamondMinHeight", var1.field_10089);
        var4.addProperty("diamondMaxHeight", var1.field_10090);
        var4.addProperty("lapisSize", var1.field_10091);
        var4.addProperty("lapisCount", var1.field_10092);
        var4.addProperty("lapisCenterHeight", var1.field_10093);
        var4.addProperty("lapisSpread", var1.field_10066);
        return var4;
    }
}


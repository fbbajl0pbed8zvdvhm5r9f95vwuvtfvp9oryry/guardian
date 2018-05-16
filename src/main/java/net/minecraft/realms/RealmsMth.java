package net.minecraft.realms;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.MathHelper;
import org.apache.commons.lang3.StringUtils;

@Environment(EnvType.CLIENT)
public class RealmsMth {
    public static float m_71564150(float f) {
        return MathHelper.sin(f);
    }

    public static double m_57300053(Random random, double d, double e) {
        return MathHelper.nextDouble(random, d, e);
    }

    public static int m_66804249(float f) {
        return MathHelper.ceil(f);
    }

    public static int m_64330100(double d) {
        return MathHelper.floor(d);
    }

    public static int m_85752355(int i, int j) {
        return MathHelper.floorDiv(i, j);
    }

    public static float m_97827316(float f) {
        return MathHelper.abs(f);
    }

    public static int m_18296594(int i, int j, int k) {
        return MathHelper.clamp(i, j, k);
    }

    public static double m_79222023(double d, double e, double f) {
        return MathHelper.clampedLerp(d, e, f);
    }

    public static int m_54535995(double d) {
        return MathHelper.ceil(d);
    }

    public static boolean m_31052742(String string) {
        return StringUtils.isEmpty(string);
    }

    public static long m_47049658(double d) {
        return MathHelper.lfloor(d);
    }

    public static float m_02620745(double d) {
        return MathHelper.sqrt(d);
    }

    public static double m_98970008(double d, double e, double f) {
        return MathHelper.clamp(d, e, f);
    }

    public static int m_31648973(String string, int i) {
        return MathHelper.parseInt(string, i);
    }

    public static double m_56400806(String string, double d) {
        return MathHelper.m_43724551(string, d);
    }

    public static int m_25643123(int i) {
        return MathHelper.log2(i);
    }

    public static int m_03448365(double d) {
        return MathHelper.m_72650130(d);
    }

    public static int m_24513609(int i) {
        return MathHelper.smallestEncompassingPowerOfTwo(i);
    }

    public static float m_98680246(float f) {
        return MathHelper.sqrt(f);
    }

    public static float m_97628228(float f) {
        return MathHelper.cos(f);
    }

    public static int m_49819098(String string, int i, int j) {
        return MathHelper.parseInt(string, i, j);
    }

    public static int m_14901382(double d) {
        return MathHelper.fastFloor(d);
    }

    public static double m_20697979(double d, double e) {
        return MathHelper.absMax(d, e);
    }

    public static float m_83542748(Random random, float f, float g) {
        return MathHelper.nextFloat(random, f, g);
    }

    public static double m_69292211(double d) {
        return MathHelper.wrapDegrees(d);
    }

    public static float m_12177740(float f) {
        return MathHelper.wrapDegrees(f);
    }

    public static float m_98239895(float f, float g, float h) {
        return MathHelper.clamp(f, g, h);
    }

    public static double m_93210823(String string, double d, double e) {
        return MathHelper.m_48186030(string, d, e);
    }

    public static int m_66290035(int i, int j) {
        return MathHelper.roundUp(i, j);
    }

    public static double m_69839170(long[] ls) {
        return MathHelper.average(ls);
    }

    public static int m_82291599(float f) {
        return MathHelper.floor(f);
    }

    public static int m_11660260(int i) {
        return MathHelper.abs(i);
    }

    public static int m_76728091(Random random, int i, int j) {
        return MathHelper.nextInt(random, i, j);
    }
}


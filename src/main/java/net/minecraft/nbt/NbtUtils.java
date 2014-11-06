package net.minecraft.nbt;

import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.Property;
import java.util.UUID;
import net.minecraft.text.StringUtils;

public final class NbtUtils {
    public static GameProfile readProfile(NbtCompound var0) {
        String var1 = null;
        String var2 = null;
        if (var0.contains("Name", 8)) {
            var1 = var0.getString("Name");
        }

        if (var0.contains("Id", 8)) {
            var2 = var0.getString("Id");
        }

        if (StringUtils.isStringEmpty(var1) && StringUtils.isStringEmpty(var2)) {
            return null;
        }

        UUID var3;
        try {
            var3 = UUID.fromString(var2);
        } catch (Throwable var12) {
            var3 = null;
        }

        GameProfile var4 = new GameProfile(var3, var1);
        if (var0.contains("Properties", 10)) {
            NbtCompound var5 = var0.getCompound("Properties");

            for (String var7 : var5.getKeys()) {
                NbtList var8 = var5.getList(var7, 10);

                for (int var9 = 0; var9 < var8.size(); var9++) {
                    NbtCompound var10 = var8.getCompound(var9);
                    String var11 = var10.getString("Value");
                    if (var10.contains("Signature", 8)) {
                        var4.getProperties().put(var7, new Property(var7, var11, var10.getString("Signature")));
                    } else {
                        var4.getProperties().put(var7, new Property(var7, var11));
                    }
                }
            }
        }

        return var4;
    }

    public static NbtCompound writeProfile(NbtCompound var0, GameProfile var1) {
        if (!StringUtils.isStringEmpty(var1.getName())) {
            var0.putString("Name", var1.getName());
        }

        if (var1.getId() != null) {
            var0.putString("Id", var1.getId().toString());
        }

        if (!var1.getProperties().isEmpty()) {
            NbtCompound var2 = new NbtCompound();

            for (String var4 : var1.getProperties().keySet()) {
                NbtList var5 = new NbtList();

                for (Property var7 : var1.getProperties().get(var4)) {
                    NbtCompound var8 = new NbtCompound();
                    var8.putString("Value", var7.getValue());
                    if (var7.hasSignature()) {
                        var8.putString("Signature", var7.getSignature());
                    }

                    var5.addElement(var8);
                }

                var2.put(var4, var5);
            }

            var0.put("Properties", var2);
        }

        return var0;
    }

    public static boolean matches(NbtElement var0, NbtElement var1, boolean var2) {
        if (var0 == var1) {
            return true;
        }

        if (var0 == null) {
            return true;
        }

        if (var1 == null) {
            return false;
        }

        if (!var0.getClass().equals(var1.getClass())) {
            return false;
        }

        if (var0 instanceof NbtCompound) {
            NbtCompound var9 = (NbtCompound)var0;
            NbtCompound var10 = (NbtCompound)var1;

            for (String var12 : var9.getKeys()) {
                NbtElement var13 = var9.get(var12);
                if (!matches(var13, var10.get(var12), var2)) {
                    return false;
                }
            }

            return true;
        } else if (var0 instanceof NbtList && var2) {
            NbtList var3 = (NbtList)var0;
            NbtList var4 = (NbtList)var1;
            if (var3.size() == 0) {
                return var4.size() == 0;
            }

            for (int var5 = 0; var5 < var3.size(); var5++) {
                NbtElement var6 = var3.getElement(var5);
                boolean var7 = false;

                for (int var8 = 0; var8 < var4.size(); var8++) {
                    if (matches(var6, var4.getElement(var8), var2)) {
                        var7 = true;
                        break;
                    }
                }

                if (!var7) {
                    return false;
                }
            }

            return true;
        } else {
            return var0.equals(var1);
        }
    }
}


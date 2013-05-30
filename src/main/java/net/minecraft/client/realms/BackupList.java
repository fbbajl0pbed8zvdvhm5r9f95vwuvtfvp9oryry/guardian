package net.minecraft.client.realms;

import argo.jdom.JdomParser;
import argo.jdom.JsonNode;
import argo.jdom.JsonRootNode;
import argo.saj.InvalidSyntaxException;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.realms.dto.ServerDataValueObject;

@Environment(EnvType.CLIENT)
public class BackupList {
    public List backupList;

    public static BackupList getBackups(String var0) {
        BackupList var1 = new BackupList();
        var1.backupList = new ArrayList();

        try {
            JsonRootNode var2 = new JdomParser().parse(var0);
            if (var2.isArrayNode("backups")) {
                for (JsonNode var4 : var2.getArrayNode("backups")) {
                    var1.backupList.add(ServerDataValueObject.getServerData(var4));
                }
            }
        } catch (InvalidSyntaxException var5) {
        } catch (IllegalArgumentException var6) {
        }

        return var1;
    }
}


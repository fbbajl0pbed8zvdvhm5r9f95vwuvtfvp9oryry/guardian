package net.minecraft.client.realms.dto;

import argo.jdom.JdomParser;
import argo.jdom.JsonRootNode;
import argo.saj.InvalidSyntaxException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class ServerAdressValueObject extends ValueObject {
    public String serverAddress;

    public static ServerAdressValueObject getServerAdress(String var0) {
        ServerAdressValueObject var1 = new ServerAdressValueObject();

        try {
            JsonRootNode var2 = new JdomParser().parse(var0);
            var1.serverAddress = var2.getStringValue("address");
        } catch (InvalidSyntaxException var3) {
        } catch (IllegalArgumentException var4) {
        }

        return var1;
    }
}


package net.minecraft.client.realms.dto;

import argo.jdom.JdomParser;
import argo.jdom.JsonRootNode;
import argo.saj.InvalidSyntaxException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class RealmsSubscriptionValueObject extends ValueObject {
    public long startDate;
    public int daysLeft;

    public static RealmsSubscriptionValueObject parse(String var0) {
        RealmsSubscriptionValueObject var1 = new RealmsSubscriptionValueObject();

        try {
            JsonRootNode var2 = new JdomParser().parse(var0);
            var1.startDate = Long.parseLong(var2.getNumberValue("startDate"));
            var1.daysLeft = Integer.parseInt(var2.getNumberValue("daysLeft"));
        } catch (InvalidSyntaxException var3) {
        } catch (IllegalArgumentException var4) {
        }

        return var1;
    }
}


package net.minecraft.client.realms.request;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class GetRequest extends RealmsRequest<GetRequest> {
    public GetRequest(String var1, int var2, int var3) {
        super(var1, var2, var3);
    }

    public GetRequest init() {
        try {
            this.connection.setDoInput(true);
            this.connection.setDoOutput(true);
            this.connection.setUseCaches(false);
            this.connection.setRequestMethod("GET");
            return this;
        } catch (Exception var2) {
            throw new RealmsRequestException("Failed URL: " + this.url, var2);
        }
    }
}


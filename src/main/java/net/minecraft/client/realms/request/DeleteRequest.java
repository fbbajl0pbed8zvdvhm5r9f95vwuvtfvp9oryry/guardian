package net.minecraft.client.realms.request;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class DeleteRequest extends RealmsRequest<DeleteRequest> {
    public DeleteRequest(String var1, int var2, int var3) {
        super(var1, var2, var3);
    }

    public DeleteRequest init() {
        try {
            this.connection.setDoOutput(true);
            this.connection.setRequestMethod("DELETE");
            this.connection.connect();
            return this;
        } catch (Exception var2) {
            throw new RealmsRequestException("Failed URL: " + this.url, var2);
        }
    }
}


package net.minecraft.client.realms.request;

import java.io.OutputStream;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class PutRequest extends RealmsRequest<PutRequest> {
    private byte[] data;

    public PutRequest(String var1, byte[] var2, int var3, int var4) {
        super(var1, var3, var4);
        this.data = var2;
    }

    public PutRequest init() {
        try {
            this.connection.setDoOutput(true);
            this.connection.setDoInput(true);
            this.connection.setRequestMethod("PUT");
            OutputStream var1 = this.connection.getOutputStream();
            var1.write(this.data);
            var1.flush();
            return this;
        } catch (Exception var2) {
            throw new RealmsRequestException("Failed URL: " + this.url, var2);
        }
    }
}


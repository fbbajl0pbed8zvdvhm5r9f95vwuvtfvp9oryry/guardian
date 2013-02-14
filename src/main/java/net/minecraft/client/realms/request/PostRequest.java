package net.minecraft.client.realms.request;

import java.io.OutputStream;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class PostRequest extends RealmsRequest<PostRequest> {
    private byte[] data;

    public PostRequest(String var1, byte[] var2, int var3, int var4) {
        super(var1, var3, var4);
        this.data = var2;
    }

    public PostRequest init() {
        try {
            this.connection.setDoInput(true);
            this.connection.setDoOutput(true);
            this.connection.setUseCaches(false);
            this.connection.setRequestMethod("POST");
            OutputStream var1 = this.connection.getOutputStream();
            var1.write(this.data);
            var1.flush();
            return this;
        } catch (Exception var2) {
            throw new RealmsRequestException("Failed URL: " + this.url, var2);
        }
    }
}


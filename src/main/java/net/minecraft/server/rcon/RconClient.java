package net.minecraft.server.rcon;

import java.io.BufferedInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.Socket;
import java.net.SocketTimeoutException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.server.dedicated.DedicatedServerAccess;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.SERVER)
public class RconClient extends RconBase {
    private static final Logger LOGGER = LogManager.getLogger();
    private boolean authenticated;
    private Socket socket;
    private final byte[] packetBuffer = new byte[1460];
    private final String password;

    RconClient(DedicatedServerAccess dedicatedServerAccess, Socket socket) {
        super(dedicatedServerAccess, "RCON Client");
        this.socket = socket;

        try {
            this.socket.setSoTimeout(0);
        } catch (Exception exception) {
            this.running = false;
        }

        this.password = dedicatedServerAccess.getStringProperty("rcon.password", "");
        this.info("Rcon connection from: " + socket.getInetAddress());
    }

    @Override
    public void run() {
        try {
            try {
                while (this.running) {
                    BufferedInputStream bufferedInputStream = new BufferedInputStream(this.socket.getInputStream());
                    int i = bufferedInputStream.read(this.packetBuffer, 0, 1460);
                    if (10 > i) {
                        return;
                    }

                    int j = 0;
                    int k = BufferHelper.getIntLE(this.packetBuffer, 0, i);
                    if (k != i - 4) {
                        return;
                    }

                    j += 4;
                    int l = BufferHelper.getIntLE(this.packetBuffer, j, i);
                    j += 4;
                    int m = BufferHelper.getIntLE(this.packetBuffer, j);
                    j += 4;
                    switch (m) {
                        case 2:
                            if (this.authenticated) {
                                String string2 = BufferHelper.getString(this.packetBuffer, j, i);

                                try {
                                    this.execute(l, this.server.runRconCommand(string2));
                                } catch (Exception exception) {
                                    this.execute(l, "Error executing: " + string2 + " (" + exception.getMessage() + ")");
                                }
                                break;
                            }

                            this.executeUnknown();
                            break;
                        case 3:
                            String string = BufferHelper.getString(this.packetBuffer, j, i);
                            j += string.length();
                            if (!string.isEmpty() && string.equals(this.password)) {
                                this.authenticated = true;
                                this.execute(l, 2, "");
                                break;
                            }

                            this.authenticated = false;
                            this.executeUnknown();
                            break;
                        default:
                            this.execute(l, String.format("Unknown request %s", Integer.toHexString(m)));
                    }
                }

                return;
            } catch (SocketTimeoutException var17) {
            } catch (IOException var18) {
            } catch (Exception exception2) {
                LOGGER.error("Exception whilst parsing RCON input", exception2);
            }
        } finally {
            this.close();
        }
    }

    private void execute(int i, int j, String string) throws IOException {
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream(1248);
        DataOutputStream dataOutputStream = new DataOutputStream(byteArrayOutputStream);
        byte[] bs = string.getBytes("UTF-8");
        dataOutputStream.writeInt(Integer.reverseBytes(bs.length + 10));
        dataOutputStream.writeInt(Integer.reverseBytes(i));
        dataOutputStream.writeInt(Integer.reverseBytes(j));
        dataOutputStream.write(bs);
        dataOutputStream.write(0);
        dataOutputStream.write(0);
        this.socket.getOutputStream().write(byteArrayOutputStream.toByteArray());
    }

    private void executeUnknown() throws IOException {
        this.execute(-1, 2, "");
    }

    private void execute(int i, String string) throws IOException {
        int j = string.length();

        do {
            int k = 4096 <= j ? 4096 : j;
            this.execute(i, 0, string.substring(0, k));
            string = string.substring(k);
            j = string.length();
        } while (0 != j);
    }

    private void close() {
        if (null != this.socket) {
            try {
                this.socket.close();
            } catch (IOException iOException) {
                this.warn("IO: " + iOException.getMessage());
            }

            this.socket = null;
        }
    }
}


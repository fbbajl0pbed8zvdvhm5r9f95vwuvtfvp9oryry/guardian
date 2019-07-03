package net.minecraft.unmapped;

import com.mojang.realmsclient.dto.RegionPingResult;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.net.SocketAddress;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class C_2507640 {
    public static List<RegionPingResult> m_9150041(C_2507640.C_2614274... c_2614274s) {
        for (C_2507640.C_2614274 c_2614274 : c_2614274s) {
            m_9506371(c_2614274.f_2753511);
        }

        List<RegionPingResult> list = new ArrayList<>();

        for (C_2507640.C_2614274 c_26142742 : c_2614274s) {
            list.add(new RegionPingResult(c_26142742.f_8491583, m_9506371(c_26142742.f_2753511)));
        }

        Collections.sort(list, new Comparator<RegionPingResult>() {
            public int compare(RegionPingResult regionPingResult, RegionPingResult regionPingResult2) {
                return regionPingResult.ping() - regionPingResult2.ping();
            }
        });
        return list;
    }

    private static int m_9506371(String string) {
        int i = 700;
        long l = 0L;
        Socket socket = null;

        for (int j = 0; j < 5; j++) {
            try {
                SocketAddress socketAddress = new InetSocketAddress(string, 80);
                socket = new Socket();
                long m = m_2453371();
                socket.connect(socketAddress, 700);
                l += m_2453371() - m;
            } catch (Exception exception) {
                l += 700L;
            } finally {
                m_8341274(socket);
            }
        }

        return (int)(l / 5.0);
    }

    private static void m_8341274(Socket socket) {
        try {
            if (socket != null) {
                socket.close();
            }
        } catch (Throwable var2) {
        }
    }

    private static long m_2453371() {
        return System.currentTimeMillis();
    }

    public static List<RegionPingResult> m_4655317() {
        return m_9150041(C_2507640.C_2614274.values());
    }

    @Environment(EnvType.CLIENT)
    enum C_2614274 {
        f_7485944("us-east-1", "ec2.us-east-1.amazonaws.com"),
        f_8254113("us-west-2", "ec2.us-west-2.amazonaws.com"),
        f_8789708("us-west-1", "ec2.us-west-1.amazonaws.com"),
        f_5762992("eu-west-1", "ec2.eu-west-1.amazonaws.com"),
        f_5029198("ap-southeast-1", "ec2.ap-southeast-1.amazonaws.com"),
        f_7242747("ap-southeast-2", "ec2.ap-southeast-2.amazonaws.com"),
        f_3584134("ap-northeast-1", "ec2.ap-northeast-1.amazonaws.com"),
        f_0277925("sa-east-1", "ec2.sa-east-1.amazonaws.com");

        private final String f_8491583;
        private final String f_2753511;

        C_2614274(String string, String string2) {
            this.f_8491583 = string;
            this.f_2753511 = string2;
        }
    }
}


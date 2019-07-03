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
public class C_67443695 {
    public static List<RegionPingResult> m_00946564(C_67443695.C_35094801... c_35094801s) {
        for (C_67443695.C_35094801 c_35094801 : c_35094801s) {
            m_10058277(c_35094801.f_55977571);
        }

        List<RegionPingResult> list = new ArrayList<>();

        for (C_67443695.C_35094801 c_350948012 : c_35094801s) {
            list.add(new RegionPingResult(c_350948012.f_95481045, m_10058277(c_350948012.f_55977571)));
        }

        Collections.sort(list, new Comparator<RegionPingResult>() {
            public int compare(RegionPingResult regionPingResult, RegionPingResult regionPingResult2) {
                return regionPingResult.m_87695114() - regionPingResult2.m_87695114();
            }
        });
        return list;
    }

    private static int m_10058277(String string) {
        int i = 700;
        long l = 0L;
        Socket socket = null;

        for (int j = 0; j < 5; j++) {
            try {
                SocketAddress socketAddress = new InetSocketAddress(string, 80);
                socket = new Socket();
                long m = m_88298172();
                socket.connect(socketAddress, 700);
                l += m_88298172() - m;
            } catch (Exception exception) {
                l += 700L;
            } finally {
                m_21797262(socket);
            }
        }

        return (int)(l / 5.0);
    }

    private static void m_21797262(Socket socket) {
        try {
            if (socket != null) {
                socket.close();
            }
        } catch (Throwable var2) {
        }
    }

    private static long m_88298172() {
        return System.currentTimeMillis();
    }

    public static List<RegionPingResult> m_52966169() {
        return m_00946564(C_67443695.C_35094801.values());
    }

    @Environment(EnvType.CLIENT)
    enum C_35094801 {
        US_EAST_1("us-east-1", "ec2.us-east-1.amazonaws.com"),
        US_WEST_2("us-west-2", "ec2.us-west-2.amazonaws.com"),
        US_WEST_1("us-west-1", "ec2.us-west-1.amazonaws.com"),
        EU_WEST_1("eu-west-1", "ec2.eu-west-1.amazonaws.com"),
        AP_SOUTHEAST_1("ap-southeast-1", "ec2.ap-southeast-1.amazonaws.com"),
        AP_SOUTHEAST_2("ap-southeast-2", "ec2.ap-southeast-2.amazonaws.com"),
        AP_NORTHEAST_1("ap-northeast-1", "ec2.ap-northeast-1.amazonaws.com"),
        SA_EAST_1("sa-east-1", "ec2.sa-east-1.amazonaws.com");

        private final String f_95481045;
        private final String f_55977571;

        C_35094801(String string, String string2) {
            this.f_95481045 = string;
            this.f_55977571 = string2;
        }
    }
}


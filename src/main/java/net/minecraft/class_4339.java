package net.minecraft;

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
public class class_4339 {
    public static List<RegionPingResult> method_20984(class_4339.class_4340... enums) {
        for (class_4339.class_4340 enum_ : enums) {
            method_20982(enum_.field_19574);
        }

        List<RegionPingResult> list = new ArrayList<>();

        for (class_4339.class_4340 enum_2 : enums) {
            list.add(new RegionPingResult(enum_2.field_19573, method_20982(enum_2.field_19574)));
        }

        Collections.sort(list, new Comparator<RegionPingResult>() {
            public int method_20986(RegionPingResult regionPingResult, RegionPingResult regionPingResult2) {
                return regionPingResult.ping() - regionPingResult2.ping();
            }
        });
        return list;
    }

    private static int method_20982(String string) {
        int i = 700;
        long l = 0L;
        Socket socket = null;

        for (int j = 0; j < 5; j++) {
            try {
                SocketAddress socketAddress = new InetSocketAddress(string, 80);
                socket = new Socket();
                long m = method_20985();
                socket.connect(socketAddress, 700);
                l += method_20985() - m;
            } catch (Exception exception) {
                l += 700L;
            } finally {
                method_20983(socket);
            }
        }

        return (int)(l / 5.0);
    }

    private static void method_20983(Socket socket) {
        try {
            if (socket != null) {
                socket.close();
            }
        } catch (Throwable var2) {
        }
    }

    private static long method_20985() {
        return System.currentTimeMillis();
    }

    public static List<RegionPingResult> method_20981() {
        return method_20984(class_4339.class_4340.values());
    }

    @Environment(EnvType.CLIENT)
    enum class_4340 {
        US_EAST_1("us-east-1", "ec2.us-east-1.amazonaws.com"),
        US_WEST_2("us-west-2", "ec2.us-west-2.amazonaws.com"),
        US_WEST_1("us-west-1", "ec2.us-west-1.amazonaws.com"),
        EU_WEST_1("eu-west-1", "ec2.eu-west-1.amazonaws.com"),
        AP_SOUTHEAST_1("ap-southeast-1", "ec2.ap-southeast-1.amazonaws.com"),
        AP_SOUTHEAST_2("ap-southeast-2", "ec2.ap-southeast-2.amazonaws.com"),
        AP_NORTHEAST_1("ap-northeast-1", "ec2.ap-northeast-1.amazonaws.com"),
        SA_EAST_1("sa-east-1", "ec2.sa-east-1.amazonaws.com");

        private final String field_19573;
        private final String field_19574;

        class_4340(String string, String string2) {
            this.field_19573 = string;
            this.field_19574 = string2;
        }
    }
}


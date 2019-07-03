package net.minecraft.unmapped;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.net.HttpURLConnection;
import java.net.MalformedURLException;
import java.net.Proxy;
import java.net.URL;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public abstract class C_28345776<T extends C_28345776<T>> {
    protected HttpURLConnection f_07645494;
    private boolean f_64897268;
    protected String f_15187981;

    public C_28345776(String string, int i, int j) {
        try {
            this.f_15187981 = string;
            Proxy proxy = C_01175706.m_65290380();
            if (proxy != null) {
                this.f_07645494 = (HttpURLConnection)new URL(string).openConnection(proxy);
            } else {
                this.f_07645494 = (HttpURLConnection)new URL(string).openConnection();
            }

            this.f_07645494.setConnectTimeout(i);
            this.f_07645494.setReadTimeout(j);
        } catch (MalformedURLException malformedURLException) {
            throw new C_25116728(malformedURLException.getMessage(), malformedURLException);
        } catch (IOException iOException) {
            throw new C_25116728(iOException.getMessage(), iOException);
        }
    }

    public void m_58962842(String string, String string2) {
        m_10157127(this.f_07645494, string, string2);
    }

    public static void m_10157127(HttpURLConnection httpURLConnection, String string, String string2) {
        String string3 = httpURLConnection.getRequestProperty("Cookie");
        if (string3 == null) {
            httpURLConnection.setRequestProperty("Cookie", string + "=" + string2);
        } else {
            httpURLConnection.setRequestProperty("Cookie", string3 + ";" + string + "=" + string2);
        }
    }

    public int m_51522356() {
        return m_60260706(this.f_07645494);
    }

    public static int m_60260706(HttpURLConnection httpURLConnection) {
        String string = httpURLConnection.getHeaderField("Retry-After");

        try {
            return Integer.valueOf(string);
        } catch (Exception exception) {
            return 5;
        }
    }

    public int m_89221702() {
        try {
            this.m_89194075();
            return this.f_07645494.getResponseCode();
        } catch (Exception exception) {
            throw new C_25116728(exception.getMessage(), exception);
        }
    }

    public String m_39741629() {
        try {
            this.m_89194075();
            String string = null;
            if (this.m_89221702() >= 400) {
                string = this.m_73445952(this.f_07645494.getErrorStream());
            } else {
                string = this.m_73445952(this.f_07645494.getInputStream());
            }

            this.m_21808984();
            return string;
        } catch (IOException iOException) {
            throw new C_25116728(iOException.getMessage(), iOException);
        }
    }

    private String m_73445952(InputStream inputStream) throws IOException {
        if (inputStream == null) {
            return "";
        }

        InputStreamReader inputStreamReader = new InputStreamReader(inputStream, "UTF-8");
        StringBuilder stringBuilder = new StringBuilder();

        for (int i = inputStreamReader.read(); i != -1; i = inputStreamReader.read()) {
            stringBuilder.append((char)i);
        }

        return stringBuilder.toString();
    }

    private void m_21808984() {
        byte[] bs = new byte[1024];

        try {
            int i = 0;
            InputStream inputStream = this.f_07645494.getInputStream();

            while (inputStream.read(bs) > 0) {
            }

            inputStream.close();
            return;
        } catch (Exception exception) {
            try {
                InputStream inputStream2 = this.f_07645494.getErrorStream();
                int j = 0;
                if (inputStream2 != null) {
                    while (inputStream2.read(bs) > 0) {
                    }

                    inputStream2.close();
                    return;
                }
            } catch (IOException var9) {
                return;
            }
        } finally {
            if (this.f_07645494 != null) {
                this.f_07645494.disconnect();
            }
        }
    }

    protected T m_89194075() {
        if (this.f_64897268) {
            return (T)this;
        }

        T c_28345776 = this.m_63456235();
        this.f_64897268 = true;
        return c_28345776;
    }

    protected abstract T m_63456235();

    public static C_28345776<?> m_27813984(String string) {
        return new C_28345776.C_21255416(string, 5000, 60000);
    }

    public static C_28345776<?> m_88500837(String string, int i, int j) {
        return new C_28345776.C_21255416(string, i, j);
    }

    public static C_28345776<?> m_95512070(String string, String string2) {
        return new C_28345776.C_40529679(string, string2, 5000, 60000);
    }

    public static C_28345776<?> m_80880280(String string, String string2, int i, int j) {
        return new C_28345776.C_40529679(string, string2, i, j);
    }

    public static C_28345776<?> m_73143087(String string) {
        return new C_28345776.C_05829564(string, 5000, 60000);
    }

    public static C_28345776<?> m_88384759(String string, String string2) {
        return new C_28345776.C_21192271(string, string2, 5000, 60000);
    }

    public static C_28345776<?> m_22543440(String string, String string2, int i, int j) {
        return new C_28345776.C_21192271(string, string2, i, j);
    }

    public String m_90011232(String string) {
        return m_56354334(this.f_07645494, string);
    }

    public static String m_56354334(HttpURLConnection httpURLConnection, String string) {
        try {
            return httpURLConnection.getHeaderField(string);
        } catch (Exception exception) {
            return "";
        }
    }

    @Environment(EnvType.CLIENT)
    public static class C_05829564 extends C_28345776<C_28345776.C_05829564> {
        public C_05829564(String string, int i, int j) {
            super(string, i, j);
        }

        public C_28345776.C_05829564 m_62652146() {
            try {
                this.f_07645494.setDoOutput(true);
                this.f_07645494.setRequestMethod("DELETE");
                this.f_07645494.connect();
                return this;
            } catch (Exception exception) {
                throw new C_25116728(exception.getMessage(), exception);
            }
        }
    }

    @Environment(EnvType.CLIENT)
    public static class C_21192271 extends C_28345776<C_28345776.C_21192271> {
        private final String f_74733577;

        public C_21192271(String string, String string2, int i, int j) {
            super(string, i, j);
            this.f_74733577 = string2;
        }

        public C_28345776.C_21192271 m_82220296() {
            try {
                if (this.f_74733577 != null) {
                    this.f_07645494.setRequestProperty("Content-Type", "application/json; charset=utf-8");
                }

                this.f_07645494.setDoOutput(true);
                this.f_07645494.setDoInput(true);
                this.f_07645494.setRequestMethod("PUT");
                OutputStream outputStream = this.f_07645494.getOutputStream();
                OutputStreamWriter outputStreamWriter = new OutputStreamWriter(outputStream, "UTF-8");
                outputStreamWriter.write(this.f_74733577);
                outputStreamWriter.close();
                outputStream.flush();
                return this;
            } catch (Exception exception) {
                throw new C_25116728(exception.getMessage(), exception);
            }
        }
    }

    @Environment(EnvType.CLIENT)
    public static class C_21255416 extends C_28345776<C_28345776.C_21255416> {
        public C_21255416(String string, int i, int j) {
            super(string, i, j);
        }

        public C_28345776.C_21255416 m_67016303() {
            try {
                this.f_07645494.setDoInput(true);
                this.f_07645494.setDoOutput(true);
                this.f_07645494.setUseCaches(false);
                this.f_07645494.setRequestMethod("GET");
                return this;
            } catch (Exception exception) {
                throw new C_25116728(exception.getMessage(), exception);
            }
        }
    }

    @Environment(EnvType.CLIENT)
    public static class C_40529679 extends C_28345776<C_28345776.C_40529679> {
        private final String f_73273250;

        public C_40529679(String string, String string2, int i, int j) {
            super(string, i, j);
            this.f_73273250 = string2;
        }

        public C_28345776.C_40529679 m_61518472() {
            try {
                if (this.f_73273250 != null) {
                    this.f_07645494.setRequestProperty("Content-Type", "application/json; charset=utf-8");
                }

                this.f_07645494.setDoInput(true);
                this.f_07645494.setDoOutput(true);
                this.f_07645494.setUseCaches(false);
                this.f_07645494.setRequestMethod("POST");
                OutputStream outputStream = this.f_07645494.getOutputStream();
                OutputStreamWriter outputStreamWriter = new OutputStreamWriter(outputStream, "UTF-8");
                outputStreamWriter.write(this.f_73273250);
                outputStreamWriter.close();
                outputStream.flush();
                return this;
            } catch (Exception exception) {
                throw new C_25116728(exception.getMessage(), exception);
            }
        }
    }
}


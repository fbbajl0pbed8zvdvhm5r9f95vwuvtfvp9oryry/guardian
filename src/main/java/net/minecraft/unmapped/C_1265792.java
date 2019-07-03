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
public abstract class C_1265792<T extends C_1265792<T>> {
    protected HttpURLConnection f_6742116;
    private boolean f_5642885;
    protected String f_8273756;

    public C_1265792(String string, int i, int j) {
        try {
            this.f_8273756 = string;
            Proxy proxy = C_7635500.m_2346750();
            if (proxy != null) {
                this.f_6742116 = (HttpURLConnection)new URL(string).openConnection(proxy);
            } else {
                this.f_6742116 = (HttpURLConnection)new URL(string).openConnection();
            }

            this.f_6742116.setConnectTimeout(i);
            this.f_6742116.setReadTimeout(j);
        } catch (MalformedURLException malformedURLException) {
            throw new C_8042751(malformedURLException.getMessage(), malformedURLException);
        } catch (IOException iOException) {
            throw new C_8042751(iOException.getMessage(), iOException);
        }
    }

    public void m_0200763(String string, String string2) {
        m_5538233(this.f_6742116, string, string2);
    }

    public static void m_5538233(HttpURLConnection httpURLConnection, String string, String string2) {
        String string3 = httpURLConnection.getRequestProperty("Cookie");
        if (string3 == null) {
            httpURLConnection.setRequestProperty("Cookie", string + "=" + string2);
        } else {
            httpURLConnection.setRequestProperty("Cookie", string3 + ";" + string + "=" + string2);
        }
    }

    public int m_5240932() {
        return m_6337441(this.f_6742116);
    }

    public static int m_6337441(HttpURLConnection httpURLConnection) {
        String string = httpURLConnection.getHeaderField("Retry-After");

        try {
            return Integer.valueOf(string);
        } catch (Exception exception) {
            return 5;
        }
    }

    public int m_5797942() {
        try {
            this.m_8162853();
            return this.f_6742116.getResponseCode();
        } catch (Exception exception) {
            throw new C_8042751(exception.getMessage(), exception);
        }
    }

    public String m_2465883() {
        try {
            this.m_8162853();
            String string = null;
            if (this.m_5797942() >= 400) {
                string = this.m_4914186(this.f_6742116.getErrorStream());
            } else {
                string = this.m_4914186(this.f_6742116.getInputStream());
            }

            this.m_9483160();
            return string;
        } catch (IOException iOException) {
            throw new C_8042751(iOException.getMessage(), iOException);
        }
    }

    private String m_4914186(InputStream inputStream) throws IOException {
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

    private void m_9483160() {
        byte[] bs = new byte[1024];

        try {
            int i = 0;
            InputStream inputStream = this.f_6742116.getInputStream();

            while (inputStream.read(bs) > 0) {
            }

            inputStream.close();
            return;
        } catch (Exception exception) {
            try {
                InputStream inputStream2 = this.f_6742116.getErrorStream();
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
            if (this.f_6742116 != null) {
                this.f_6742116.disconnect();
            }
        }
    }

    protected T m_8162853() {
        if (this.f_5642885) {
            return (T)this;
        }

        T c_1265792 = this.m_8809233();
        this.f_5642885 = true;
        return c_1265792;
    }

    protected abstract T m_8809233();

    public static C_1265792<?> m_4124050(String string) {
        return new C_1265792.C_8577495(string, 5000, 60000);
    }

    public static C_1265792<?> m_5454015(String string, int i, int j) {
        return new C_1265792.C_8577495(string, i, j);
    }

    public static C_1265792<?> m_5680075(String string, String string2) {
        return new C_1265792.C_0400230(string, string2, 5000, 60000);
    }

    public static C_1265792<?> m_1566779(String string, String string2, int i, int j) {
        return new C_1265792.C_0400230(string, string2, i, j);
    }

    public static C_1265792<?> m_6033350(String string) {
        return new C_1265792.C_5451662(string, 5000, 60000);
    }

    public static C_1265792<?> m_7693607(String string, String string2) {
        return new C_1265792.C_0450784(string, string2, 5000, 60000);
    }

    public static C_1265792<?> m_6983082(String string, String string2, int i, int j) {
        return new C_1265792.C_0450784(string, string2, i, j);
    }

    public String m_0143409(String string) {
        return m_4602446(this.f_6742116, string);
    }

    public static String m_4602446(HttpURLConnection httpURLConnection, String string) {
        try {
            return httpURLConnection.getHeaderField(string);
        } catch (Exception exception) {
            return "";
        }
    }

    @Environment(EnvType.CLIENT)
    public static class C_0400230 extends C_1265792<C_1265792.C_0400230> {
        private final String f_9270420;

        public C_0400230(String string, String string2, int i, int j) {
            super(string, i, j);
            this.f_9270420 = string2;
        }

        public C_1265792.C_0400230 m_8809233() {
            try {
                if (this.f_9270420 != null) {
                    this.f_6742116.setRequestProperty("Content-Type", "application/json; charset=utf-8");
                }

                this.f_6742116.setDoInput(true);
                this.f_6742116.setDoOutput(true);
                this.f_6742116.setUseCaches(false);
                this.f_6742116.setRequestMethod("POST");
                OutputStream outputStream = this.f_6742116.getOutputStream();
                OutputStreamWriter outputStreamWriter = new OutputStreamWriter(outputStream, "UTF-8");
                outputStreamWriter.write(this.f_9270420);
                outputStreamWriter.close();
                outputStream.flush();
                return this;
            } catch (Exception exception) {
                throw new C_8042751(exception.getMessage(), exception);
            }
        }
    }

    @Environment(EnvType.CLIENT)
    public static class C_0450784 extends C_1265792<C_1265792.C_0450784> {
        private final String f_0227488;

        public C_0450784(String string, String string2, int i, int j) {
            super(string, i, j);
            this.f_0227488 = string2;
        }

        public C_1265792.C_0450784 m_8809233() {
            try {
                if (this.f_0227488 != null) {
                    this.f_6742116.setRequestProperty("Content-Type", "application/json; charset=utf-8");
                }

                this.f_6742116.setDoOutput(true);
                this.f_6742116.setDoInput(true);
                this.f_6742116.setRequestMethod("PUT");
                OutputStream outputStream = this.f_6742116.getOutputStream();
                OutputStreamWriter outputStreamWriter = new OutputStreamWriter(outputStream, "UTF-8");
                outputStreamWriter.write(this.f_0227488);
                outputStreamWriter.close();
                outputStream.flush();
                return this;
            } catch (Exception exception) {
                throw new C_8042751(exception.getMessage(), exception);
            }
        }
    }

    @Environment(EnvType.CLIENT)
    public static class C_5451662 extends C_1265792<C_1265792.C_5451662> {
        public C_5451662(String string, int i, int j) {
            super(string, i, j);
        }

        public C_1265792.C_5451662 m_8809233() {
            try {
                this.f_6742116.setDoOutput(true);
                this.f_6742116.setRequestMethod("DELETE");
                this.f_6742116.connect();
                return this;
            } catch (Exception exception) {
                throw new C_8042751(exception.getMessage(), exception);
            }
        }
    }

    @Environment(EnvType.CLIENT)
    public static class C_8577495 extends C_1265792<C_1265792.C_8577495> {
        public C_8577495(String string, int i, int j) {
            super(string, i, j);
        }

        public C_1265792.C_8577495 m_8809233() {
            try {
                this.f_6742116.setDoInput(true);
                this.f_6742116.setDoOutput(true);
                this.f_6742116.setUseCaches(false);
                this.f_6742116.setRequestMethod("GET");
                return this;
            } catch (Exception exception) {
                throw new C_8042751(exception.getMessage(), exception);
            }
        }
    }
}


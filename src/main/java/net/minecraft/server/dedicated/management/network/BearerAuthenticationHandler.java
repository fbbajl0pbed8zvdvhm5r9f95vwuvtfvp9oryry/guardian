package net.minecraft.server.dedicated.management.network;

import com.mojang.logging.LogUtils;
import io.netty.buffer.Unpooled;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import io.netty.channel.ChannelHandler.Sharable;
import io.netty.handler.codec.http.DefaultFullHttpResponse;
import io.netty.handler.codec.http.HttpHeaderNames;
import io.netty.handler.codec.http.HttpRequest;
import io.netty.handler.codec.http.HttpResponseStatus;
import io.netty.handler.codec.http.HttpVersion;
import io.netty.util.AttributeKey;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import net.minecraft.network.encryption.BearerToken;
import org.slf4j.Logger;

@Sharable
public class BearerAuthenticationHandler extends ChannelInboundHandlerAdapter {
    private final Logger LOGGER = LogUtils.getLogger();
    private static final AttributeKey<Boolean> AUTHENTICATED_KEY = AttributeKey.valueOf("authenticated");
    public static final String AUTHORIZATION_HEADER = "Authorization";
    public static final String BEARER_PREFIX = "Bearer ";
    private final BearerToken token;

    public BearerAuthenticationHandler(BearerToken token) {
        this.token = token;
    }

    @Override
    public void channelRead(ChannelHandlerContext context, Object object) throws Exception {
        String string = this.getHostAddress(context);
        if (object instanceof HttpRequest httpRequest) {
            BearerAuthenticationHandler.Result result = this.authenticate(httpRequest);
            if (!result.isSuccessful()) {
                this.LOGGER.debug("Authentication rejected for connection with ip {}: {}", string, result.getMessage());
                context.channel().attr(AUTHENTICATED_KEY).set(false);
                this.sendUnauthorizedError(context, result.getMessage());
                return;
            }

            context.channel().attr(AUTHENTICATED_KEY).set(true);
        }

        Boolean boolean_ = context.channel().attr(AUTHENTICATED_KEY).get();
        if (Boolean.TRUE.equals(boolean_)) {
            super.channelRead(context, object);
        } else {
            this.LOGGER.debug("Dropping unauthenticated connection with ip {}", string);
            context.close();
        }
    }

    private BearerAuthenticationHandler.Result authenticate(HttpRequest request) {
        return !this.isAuthenticated(request)
            ? BearerAuthenticationHandler.Result.failure("Invalid or missing API key")
            : BearerAuthenticationHandler.Result.success();
    }

    private boolean isAuthenticated(HttpRequest request) {
        String string = request.headers().get("Authorization");
        if (string == null || string.trim().isEmpty()) {
            return false;
        } else if (string.startsWith("Bearer ")) {
            String string2 = string.substring("Bearer ".length()).trim();
            return this.tokenMatches(string2);
        } else {
            return false;
        }
    }

    public boolean tokenMatches(String requestToken) {
        if (requestToken != null && !requestToken.isEmpty()) {
            byte[] bs = requestToken.getBytes(StandardCharsets.UTF_8);
            byte[] cs = this.token.secretKey().getBytes(StandardCharsets.UTF_8);
            return MessageDigest.isEqual(bs, cs);
        } else {
            return false;
        }
    }

    private String getHostAddress(ChannelHandlerContext context) {
        InetSocketAddress inetSocketAddress = (InetSocketAddress)context.channel().remoteAddress();
        return inetSocketAddress.getAddress().getHostAddress();
    }

    private void sendUnauthorizedError(ChannelHandlerContext context, String message) {
        String string = "{\"error\":\"Unauthorized\",\"message\":\"" + message + "\"}";
        byte[] bs = string.getBytes(StandardCharsets.UTF_8);
        DefaultFullHttpResponse defaultFullHttpResponse = new DefaultFullHttpResponse(
            HttpVersion.HTTP_1_1, HttpResponseStatus.UNAUTHORIZED, Unpooled.wrappedBuffer(bs)
        );
        defaultFullHttpResponse.headers().set(HttpHeaderNames.CONTENT_TYPE, "application/json");
        defaultFullHttpResponse.headers().set(HttpHeaderNames.CONTENT_LENGTH, bs.length);
        defaultFullHttpResponse.headers().set(HttpHeaderNames.CONNECTION, "close");
        context.writeAndFlush(defaultFullHttpResponse).addListener(future -> context.close());
    }

    static class Result {
        private final boolean successful;
        private final String message;

        private Result(boolean successful, String message) {
            this.successful = successful;
            this.message = message;
        }

        public static BearerAuthenticationHandler.Result success() {
            return new BearerAuthenticationHandler.Result(true, null);
        }

        public static BearerAuthenticationHandler.Result failure(String message) {
            return new BearerAuthenticationHandler.Result(false, message);
        }

        public boolean isSuccessful() {
            return this.successful;
        }

        public String getMessage() {
            return this.message;
        }
    }
}


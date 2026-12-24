package per.chowh.bot.config;

import io.lettuce.core.SocketOptions;
import jdk.net.ExtendedSocketOptions;
import org.springframework.boot.data.redis.autoconfigure.LettuceClientOptionsBuilderCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.io.IOException;
import java.net.SocketOption;
import java.nio.channels.SocketChannel;
import java.util.Set;

@Configuration(proxyBeanMethods = false)
public class RedisConfig {


    // tcp保活配置，
    @Bean
    public LettuceClientOptionsBuilderCustomizer lettuceKeepAliveCustomizer() {
        return builder -> {
            if (!supportsExtendedKeepAlive()) {
                // Lettuce 的布尔重载只配置 SO_KEEPALIVE，使用系统默认的探测间隔和次数。
                SocketOptions options = builder.build().getSocketOptions();
                builder.socketOptions(options.mutate().keepAlive(options.isKeepAlive()).build());
            }
        };
    }

    private static boolean supportsExtendedKeepAlive() {
        try (SocketChannel channel = SocketChannel.open()) {
            Set<SocketOption<?>> options = channel.supportedOptions();
            return options.contains(ExtendedSocketOptions.TCP_KEEPCOUNT)
                    && options.contains(ExtendedSocketOptions.TCP_KEEPIDLE)
                    && options.contains(ExtendedSocketOptions.TCP_KEEPINTERVAL);
        } catch (IOException e) {
            return false;
        }
    }
}

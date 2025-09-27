package net.midproxy.main;

import net.fabricmc.api.ClientModInitializer;
import net.midproxy.main.config.Config;
import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.function.Consumer;

public class MidProxy implements ClientModInitializer {

    public static Logger LOGGER = LoggerFactory.getLogger("MidProxy");

    @Override
    public void onInitializeClient() {
        LOGGER.info("MID Proxy addon loaded! Current status: {}", Config.INSTANCE.enabled ? "enabled" : "disabled");
    }

    public static void manageRequestAsynchronousWithProxy(String targetUrl, Consumer<String> onSuccess, Runnable onFailure) {
        new Thread(() -> {
            try {
                LOGGER.info("Using a proxy to request data");

                Proxy proxy = new Proxy(Proxy.Type.SOCKS, new InetSocketAddress(Config.INSTANCE.address, Integer.parseInt(Config.INSTANCE.port)));
                URLConnection connection = new URL(targetUrl).openConnection(proxy);
                connection.setConnectTimeout(Config.INSTANCE.timeout);
                connection.setReadTimeout(Config.INSTANCE.timeout);

                connection.connect();
                String result = new String(connection.getInputStream().readAllBytes(), StandardCharsets.UTF_8);

                LOGGER.info("Finished proxy data request");

                if (!result.isEmpty()) onSuccess.accept(result);
                else onFailure.run();
            }
            catch (SocketTimeoutException e) {
                MinecraftClient.getInstance().inGameHud.getChatHud().addMessage(
                        Text.literal("Failed to reach Monumenta API using proxy: timed out.")
                                .setStyle(Style.EMPTY.withColor(Formatting.RED)));
                onFailure.run();
            }
            catch (Exception e) {
                MinecraftClient.getInstance().inGameHud.getChatHud().addMessage(
                        Text.literal("An error occurred trying to request data from Monumenta API using proxy.")
                                .setStyle(Style.EMPTY.withColor(Formatting.RED)));
                onFailure.run();
                e.printStackTrace();
            }
        }).start();
    }
}

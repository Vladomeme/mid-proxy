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

                LOGGER.info("Finished proxy data request: {}", result.isEmpty() ? "failure" : "success");

                if (!result.isEmpty()) {
                    MinecraftClient.getInstance().inGameHud.getChatHud().addMessage(
                            Text.literal("[MID Proxy] Monumenta Item Dictionary data request is finished.")
                                    .setStyle(Style.EMPTY.withColor(Formatting.GREEN)));
                    onSuccess.accept(result);
                    return;
                }
            }
            catch (SocketTimeoutException e) {
                MinecraftClient.getInstance().inGameHud.getChatHud().addMessage(
                        Text.literal("[MID Proxy] Monumenta Item Dictionary data request timed out, API or proxy might be unreachable. Try again later.")
                                .setStyle(Style.EMPTY.withColor(Formatting.RED)));
            }
            catch (Exception e) {
                MinecraftClient.getInstance().inGameHud.getChatHud().addMessage(
                        Text.literal("[MID Proxy] An error occurred during an Monumenta Item Dictionary data request.")
                                .setStyle(Style.EMPTY.withColor(Formatting.RED)));
                e.printStackTrace();
            }
            onFailure.run();
        }).start();
    }
}

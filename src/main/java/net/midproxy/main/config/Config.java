package net.midproxy.main.config;

import com.google.gson.Gson;
import com.google.gson.stream.JsonWriter;
import dev.isxander.yacl3.api.ConfigCategory;
import dev.isxander.yacl3.api.Option;
import dev.isxander.yacl3.api.YetAnotherConfigLib;
import dev.isxander.yacl3.api.controller.*;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import org.apache.commons.io.IOUtils;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.Reader;

public class Config {

    public boolean enabled = true;
    public String address = "127.0.0.1";
    public String port = "1080";
    public int timeout = 20000;

    private static final File FILE = new File(FabricLoader.getInstance().getConfigDir().toFile(), "mid-proxy.json");

    public static final Config INSTANCE = read();

    public static Config read() {
        if (!FILE.exists())
            return new Config().write();

        Reader reader = null;
        try {
            return new Gson().fromJson(reader = new FileReader(FILE), Config.class);
        }
        catch (Exception e) {
            throw new RuntimeException(e);
        }
        finally {
            IOUtils.closeQuietly(reader);
        }
    }

    public Config write() {
        Gson gson = new Gson();
        JsonWriter writer = null;
        try {
            writer = gson.newJsonWriter(new FileWriter(FILE));
            writer.setIndent("    ");
            gson.toJson(gson.toJsonTree(this, Config.class), writer);
        }
        catch (Exception e) {
            throw new RuntimeException(e);
        }
        finally {
            IOUtils.closeQuietly(writer);
        }
        return this;
    }

    public Screen create(Screen parent) {
        return YetAnotherConfigLib.createBuilder()
                .save(this::write)
                .title(Text.literal("MID Proxy Addon"))

                .category(ConfigCategory.createBuilder()
                        .name(Text.literal("Connection"))

                        .option(Option.<Boolean>createBuilder()
                                .name(Text.literal("Enabled"))
                                .binding(true, () -> enabled, newVal -> enabled = newVal)
                                .controller(TickBoxControllerBuilder::create).build())

                        .option(Option.<String>createBuilder()
                                .name(Text.literal("Address"))
                                .binding("127.0.0.1", () -> address, newVal -> address = newVal)
                                .controller(StringControllerBuilder::create).build())

                        .option(Option.<String>createBuilder()
                                .name(Text.literal("Port"))
                                .binding("1080", () -> port, newVal -> {
                                    try {
                                        Integer.parseInt(newVal);
                                        port = newVal;
                                    }catch (NumberFormatException e) {
                                        port = "1080";
                                    }
                                })
                                .controller(StringControllerBuilder::create).build())

                        .option(Option.<Integer>createBuilder()
                                .name(Text.literal("Timeout (ms)"))
                                .binding(20000, () -> timeout, newVal -> timeout = newVal)
                                .controller(IntegerFieldControllerBuilder::create).build())
                        .build())
                .build()
                .generateScreen(parent);
    }
}

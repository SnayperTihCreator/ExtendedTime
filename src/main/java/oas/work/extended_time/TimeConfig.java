package oas.work.extended_time;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonSyntaxException;
import net.neoforged.fml.loading.FMLPaths;
import org.slf4j.Logger;
import com.mojang.logging.LogUtils;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

public class TimeConfig {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final File CONFIG_FILE = FMLPaths.CONFIGDIR.get().resolve("extended_time.json").toFile();
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    public static void save(double minutes) {
        try {
            if (!CONFIG_FILE.getParentFile().exists()) {
                CONFIG_FILE.getParentFile().mkdirs();
            }
            JsonObject json = new JsonObject();
            json.addProperty("day_duration_minutes", minutes);
            try (FileWriter writer = new FileWriter(CONFIG_FILE)) {
                GSON.toJson(json, writer);
            }
        } catch (IOException e) {
            LOGGER.error("[ExtendedTime] Failed to save config.", e);
        }
    }

    public static double load() {
        if (!CONFIG_FILE.exists()) {
            save(-1);
            return -1;
        }
        try (FileReader reader = new FileReader(CONFIG_FILE)) {
            JsonObject json = GSON.fromJson(reader, JsonObject.class);
            if (json != null && json.has("day_duration_minutes")) {
                return json.get("day_duration_minutes").getAsDouble();
            }
        } catch (JsonSyntaxException | IllegalStateException e) {
            LOGGER.error("[ExtendedTime] Corrupt config detected! Resetting to default...");
            try {
                if (CONFIG_FILE.delete()) save(-1);
            } catch (Exception ex) {
                LOGGER.error("[ExtendedTime] Critical failure while resetting config.", ex);
            }
        } catch (Exception e) {
            LOGGER.error("[ExtendedTime] Unexpected error reading config.", e);
        }
        return -1;
    }
}
package dev.tonyd365.theatricalboost;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import net.fabricmc.loader.api.FabricLoader;

/** config/theatricalboost.json. */
public final class Config {
    public enum Quality { OFF, FULL, HALF, QUARTER, AUTO }

    public Quality quality = Quality.AUTO;
    /** What AUTO aims for, in frames a second. */
    public int targetFps = 60;
    /** The cheaper beam shader (takes effect when resources reload). */
    public boolean shader = true;

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("theatricalboost.json");
    }

    static Config load() {
        try {
            if (Files.exists(file())) {
                Config c = GSON.fromJson(Files.readString(file()), Config.class);
                if (c != null) {
                    c.quality = c.quality == null ? Quality.AUTO : c.quality;
                    c.targetFps = Math.max(10, Math.min(240, c.targetFps));
                    return c;
                }
            }
        } catch (IOException | RuntimeException e) {
            TheatricalBoost.LOGGER.warn("Can't read theatricalboost.json, using the defaults", e);
        }
        return new Config();
    }

    void save() {
        try {
            Files.writeString(file(), GSON.toJson(this));
        } catch (IOException e) {
            TheatricalBoost.LOGGER.warn("Can't save theatricalboost.json", e);
        }
    }
}

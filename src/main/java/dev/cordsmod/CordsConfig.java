package dev.cordsmod;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Files;
import java.nio.file.Path;

public class CordsConfig {
    /** Placeholders: {x} {y} {z} {dim} {name} */
    public String format = "My coords: {x} {y} {z} ({dim})";
    public String privateCommand = "msg";   // used by /cords and /cords <player>
    public String publicCommand = "tell";   // used by /cordspublic <player>
    public boolean decimals = false;        // false = whole blocks, true = 1 decimal

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("cords.json");
    public static CordsConfig INSTANCE = new CordsConfig();

    public static void load() {
        try {
            if (Files.exists(FILE)) {
                CordsConfig c = GSON.fromJson(Files.readString(FILE), CordsConfig.class);
                if (c != null) INSTANCE = c;
            } else save();
        } catch (Exception e) { e.printStackTrace(); }
    }

    public static void save() {
        try { Files.writeString(FILE, GSON.toJson(INSTANCE)); } catch (Exception e) { e.printStackTrace(); }
    }
}

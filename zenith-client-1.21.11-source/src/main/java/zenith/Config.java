package zenith;

import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import java.nio.file.*;
import java.util.*;

public class Config {
    public Map<String, Boolean> on = new HashMap<>();
    public float fireHeight = 0.35f;     // 0 = invisible, 1 = vanilla
    public int fov = 120;
    public int cullDistance = 48;        // blocks
    public int particleDistance = 24;    // blocks
    public boolean presetApplied = false;
    public String discordUrl = "https://discord.com";
    public String capeListUrl = "";      // raw text file, one username per line
    public List<String> capeUsers = new ArrayList<>();

    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("zenith.json");

    public static Config load() {
        try {
            if (Files.exists(FILE)) {
                Config c = new GsonBuilder().create().fromJson(Files.readString(FILE), Config.class);
                if (c != null) return c;
            }
        } catch (Exception e) { Zenith.LOG.warn("Bad config, using defaults", e); }
        return new Config();
    }

    public void save() {
        try { Files.writeString(FILE, new GsonBuilder().setPrettyPrinting().create().toJson(this)); }
        catch (Exception e) { Zenith.LOG.warn("Could not save config", e); }
    }
}

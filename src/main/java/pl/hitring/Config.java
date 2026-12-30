package pl.hitring;

import com.google.gson.Gson;
import net.fabricmc.loader.api.FabricLoader;
import java.nio.file.Files;
import java.nio.file.Path;

public class Config {
    public boolean enabled = true;
    public boolean wave = true;
    public int color = 0;          // 0 = tecza
    public float radius = 0.8f;
    public int seconds = 3;

    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("hitring.json");

    public static Config load() {
        try {
            Config c = new Gson().fromJson(Files.readString(FILE), Config.class);
            if (c != null) return c;
        } catch (Exception ignored) {}
        return new Config();
    }

    public void save() {
        try { Files.writeString(FILE, new Gson().toJson(this)); }
        catch (Exception e) { e.printStackTrace(); }
    }
}

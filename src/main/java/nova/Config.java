package nova;
import java.nio.file.*;
import java.util.Properties;
import net.fabricmc.loader.api.FabricLoader;

public class Config {
  public enum Mod {
    FPS("Paparan FPS"), CPS("Kiraan CPS"), KEYS("Keystrokes"), COORDS("Koordinat"), SPRINT("Auto Sprint");
    public final String label; public boolean on = true;
    Mod(String l) { label = l; }
  }
  private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("nova.properties");
  public static void load() {
    Properties p = new Properties();
    try (var in = Files.newInputStream(FILE)) { p.load(in); } catch (Exception e) { return; }
    for (Mod m : Mod.values()) m.on = Boolean.parseBoolean(p.getProperty(m.name(), "true"));
  }
  public static void save() {
    Properties p = new Properties();
    for (Mod m : Mod.values()) p.setProperty(m.name(), "" + m.on);
    try (var out = Files.newOutputStream(FILE)) { p.store(out, "Nova"); } catch (Exception e) { e.printStackTrace(); }
  }
}

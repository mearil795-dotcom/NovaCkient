package nova;
import java.nio.file.*;
import java.util.Properties;
import net.fabricmc.loader.api.FabricLoader;

public class Config {
  public enum Mod {
    FPS("Paparan FPS", 6, 6), CPS("Kiraan CPS", 6, 25), KEYS("Keystrokes", 6, 66),
    COORDS("Koordinat", 6, 44), SPRINT("Auto Sprint", -1, -1),
    PING("Ping", 6, 134), ARMOR("Paparan Armor", 90, 6);
    public final String label; public boolean on = true;
    public final int dx, dy; public int x, y, w, h;
    Mod(String l, int px, int py) { label = l; dx = x = px; dy = y = py; }
  }
  private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("nova.properties");
  public static void load() {
    Properties p = new Properties();
    try (var in = Files.newInputStream(FILE)) {
      p.load(in);
      for (Mod m : Mod.values()) {
        m.on = Boolean.parseBoolean(p.getProperty(m.name(), "true"));
        m.x = Integer.parseInt(p.getProperty(m.name() + ".x", "" + m.dx));
        m.y = Integer.parseInt(p.getProperty(m.name() + ".y", "" + m.dy));
      }
    } catch (Exception e) { /* guna default */ }
  }
  public static void save() {
    Properties p = new Properties();
    for (Mod m : Mod.values()) {
      p.setProperty(m.name(), "" + m.on);
      p.setProperty(m.name() + ".x", "" + m.x);
      p.setProperty(m.name() + ".y", "" + m.y);
    }
    try (var out = Files.newOutputStream(FILE)) { p.store(out, "Nova"); } catch (Exception e) { e.printStackTrace(); }
  }
}

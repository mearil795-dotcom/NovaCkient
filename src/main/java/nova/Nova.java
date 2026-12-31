package nova;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public class Nova implements ClientModInitializer {
  private boolean sprinting;
  private int ticks;
  @Override public void onInitializeClient() {
    Config.load();
    var category = KeyBinding.Category.create(Identifier.of("novaclient", "main"));
    var menu = KeyBindingHelper.registerKeyBinding(new KeyBinding(
        "key.novaclient.menu", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, category));
    HudElementRegistry.addLast(Identifier.of("novaclient", "hud"), Hud::render);
    ClientTickEvents.END_CLIENT_TICK.register(mc -> {
      while (menu.wasPressed()) mc.setScreen(new MenuScreen());
      if (ticks++ % 20 == 0) mc.getWindow().setTitle("Nova Client V3");
      if (mc.currentScreen != null && mc.currentScreen.getClass() == TitleScreen.class)
        mc.setScreen(new NovaTitleScreen());
      if (mc.player == null) return;
      if (Config.Mod.SPRINT.on) { mc.options.sprintKey.setPressed(true); sprinting = true; }
      else if (sprinting) { mc.options.sprintKey.setPressed(false); sprinting = false; }
    });
  }
}

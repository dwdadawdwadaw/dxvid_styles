package de.dxvid.styles;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public class DxvidStyles implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        Styles.load();
        KeyBinding open = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "Dxvid Styles öffnen", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_G,
            KeyBinding.Category.create(Identifier.of("dxvidstyles", "main"))));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (open.wasPressed()) client.setScreen(new StyleScreen());
        });
    }
}

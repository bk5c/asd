package com.example.mediumplace;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.item.BlockItem;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import org.lwjgl.glfw.GLFW;

public class MediumPlaceClient implements ClientModInitializer {

    private static final int[] DELAYS = {1, 3, 5};
    private static final String[] NAMES = {"Fast", "Medium", "Slow"};

    private static KeyBinding toggleKey;
    private static KeyBinding delayKey;

    private static boolean enabled = false;
    private static int delayIndex = 1; // Medium
    private static int cooldown = 0;

    @Override
    public void onInitializeClient() {
        toggleKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.mediumplace.toggle",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_R,
                "key.categories.mediumplace"
        ));

        delayKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.mediumplace.delay",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_G,
                "key.categories.mediumplace"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(this::onTick);
    }

    private void onTick(MinecraftClient client) {
        if (client.player == null || client.world == null || client.interactionManager == null) {
            return;
        }

        while (toggleKey.wasPressed()) {
            enabled = !enabled;
            cooldown = 0;
            client.player.sendMessage(Text.literal("Medium Place: " + (enabled ? "ON" : "OFF")
                    + " (" + NAMES[delayIndex] + ")"), true);
        }

        while (delayKey.wasPressed()) {
            delayIndex = (delayIndex + 1) % DELAYS.length;
            client.player.sendMessage(Text.literal("Place speed: " + NAMES[delayIndex]
                    + " (" + DELAYS[delayIndex] + " tick)"), true);
        }

        if (!enabled || client.currentScreen != null) {
            return;
        }

        if (cooldown > 0) {
            cooldown--;
            return;
        }

        if (!(client.player.getMainHandStack().getItem() instanceof BlockItem)) {
            return;
        }

        if (!(client.crosshairTarget instanceof BlockHitResult hit)
                || hit.getType() != HitResult.Type.BLOCK) {
            return;
        }

        ActionResult result = client.interactionManager.interactBlock(client.player, Hand.MAIN_HAND, hit);
        if (result.isAccepted()) {
            if (result.shouldSwingHand()) {
                client.player.swingHand(Hand.MAIN_HAND);
            }
            cooldown = DELAYS[delayIndex];
        }
    }
}

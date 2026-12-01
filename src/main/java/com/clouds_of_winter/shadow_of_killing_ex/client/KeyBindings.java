package com.clouds_of_winter.shadow_of_killing_ex.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraftforge.client.settings.KeyConflictContext;
import org.lwjgl.glfw.GLFW;

public class KeyBindings {
    public static final String KEY_CATEGORY = "key.category.shadow_of_killing";
    public static final String KEY_BLOCK = "key.shadow_of_killing.block";

    public static final KeyMapping BLOCK_KEY = new KeyMapping(
            KEY_BLOCK,
            KeyConflictContext.IN_GAME,
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_R,
            KEY_CATEGORY
    );
}
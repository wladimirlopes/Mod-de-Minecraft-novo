package com.reddiamond.client;

import net.minecraft.client.KeyMapping;
import org.lwjgl.glfw.GLFW;

public final class Keys {
    private Keys() {}

    public static final String CATEGORY = "key.categories.reddiamond";
    public static final KeyMapping PROGRESS = new KeyMapping("key.reddiamond.progress", GLFW.GLFW_KEY_H, CATEGORY);
    public static final KeyMapping POWERS = new KeyMapping("key.reddiamond.powers", GLFW.GLFW_KEY_G, CATEGORY);
    public static final KeyMapping BOOST = new KeyMapping("key.reddiamond.boost", GLFW.GLFW_KEY_V, CATEGORY);
}

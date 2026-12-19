package io.github.ivanils0n.chunkmap;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;

/** Teclas do mod (mudam em Opções > Controles > Teclas, categoria ChunkMap). */
public final class Keys {
	private static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(Identifier.fromNamespaceAndPath("chunkmap", "chunkmap"));
	public static final KeyMapping OPEN_MAP = key("open_map", InputConstants.KEY_M);
	public static final KeyMapping WAYPOINT = key("waypoint", InputConstants.KEY_B);
	public static final KeyMapping ZOOM_IN = key("zoom_in", InputConstants.KEY_EQUALS);
	public static final KeyMapping ZOOM_OUT = key("zoom_out", InputConstants.KEY_MINUS);
	public static final KeyMapping WAYPOINT_LIST = key("waypoint_list", InputConstants.KEY_U);
	public static final KeyMapping CAVE = key("cave_mode", InputConstants.KEY_K);
	public static final KeyMapping TOGGLE = key("toggle_minimap", InputConstants.UNKNOWN.getValue());

	private Keys() {}

	private static KeyMapping key(String name, int code) {
		return KeyMappingHelper.registerKeyMapping(new KeyMapping("key.chunkmap." + name, InputConstants.Type.KEYBOARD, code, CATEGORY));
	}

	/** Carrega a classe (registra as teclas). */
	static void init() {}
}

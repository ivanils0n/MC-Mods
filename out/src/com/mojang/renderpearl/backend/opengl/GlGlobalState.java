package com.mojang.renderpearl.backend.opengl;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.sdl.SDLVideo;

@Environment(EnvType.CLIENT)
class GlGlobalState {
	private static long currentWindow = 0L;
	private static long currentContext = 0L;

	static boolean isWindowCurrent(final long window) {
		return window == currentWindow;
	}

	static boolean isContextCurrent(final long context) {
		return context == currentContext;
	}

	static void makeCurrent(final long window, final long context) {
		if (currentWindow != window || currentContext != context) {
			currentWindow = window;
			currentContext = context;
			SDLVideo.SDL_GL_MakeCurrent(window, context);
		}
	}
}

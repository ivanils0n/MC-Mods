package net.minecraft.client.renderer.pipeline.variant;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class VariantValuesList<T> {
	private final List<T> values = new ArrayList<>();

	public T add(final T variant) {
		this.values.add(variant);
		return variant;
	}

	public List<T> values() {
		return Collections.unmodifiableList(this.values);
	}
}

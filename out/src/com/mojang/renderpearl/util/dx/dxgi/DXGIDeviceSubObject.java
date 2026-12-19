package com.mojang.renderpearl.util.dx.dxgi;

import java.lang.foreign.MemorySegment;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class DXGIDeviceSubObject extends DXGIObject {
	public DXGIDeviceSubObject(final MemorySegment address) {
		super(address);
	}
}

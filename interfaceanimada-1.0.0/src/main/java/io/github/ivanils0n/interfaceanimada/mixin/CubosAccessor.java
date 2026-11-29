package io.github.ivanils0n.interfaceanimada.mixin;

import net.minecraft.client.model.geom.builders.CubeDefinition;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.List;

/** Cubos com deformação e faces escolhidas ao mesmo tempo (o CubeListBuilder não tem esse addBox). */
@Mixin(CubeListBuilder.class)
public interface CubosAccessor {
	@Accessor("cubes")
	List<CubeDefinition> interfaceanimada$cubos();
}

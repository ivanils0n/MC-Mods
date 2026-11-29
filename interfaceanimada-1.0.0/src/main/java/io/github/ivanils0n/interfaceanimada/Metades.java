package io.github.ivanils0n.interfaceanimada;

import io.github.ivanils0n.interfaceanimada.mixin.CubosAccessor;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDefinition;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.core.Direction;

import java.util.EnumSet;
import java.util.Set;

/**
 * Braço ou perna em duas metades: a de cima (no ombro/quadril) e, como filha, a de baixo no cotovelo/joelho. As faces
 * de dentro da junta não são desenhadas e a ponta (mão/pé) é uma tampa com a textura certa da ponta do membro.
 */
final class Metades {
	private static final Set<Direction> LADOS = EnumSet.of(Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST);
	private static final Set<Direction> CIMA = EnumSet.of(Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST, Direction.DOWN);
	/** Face da ponta (maior y do cubo, com a textura de baixo do membro). */
	private static final Set<Direction> PONTA = EnumSet.of(Direction.UP);

	private Metades() {}

	/** Membro de u, v (textura), cubo começando em x0 com largura w; braço começa 2 px acima do pivô (y0 = -2), perna em 0. */
	static void criar(PartDefinition pai, String nome, int u, int v, float x0, float w, float y0, float def, boolean espelho) {
		CubeDeformation d = new CubeDeformation(def);
		CubeListBuilder cima = CubeListBuilder.create();
		cubo(cima, u, v, x0, y0, w, 6, d, espelho, CIMA);
		PartDefinition parte = pai.addOrReplaceChild(nome, cima, PartPose.ZERO);
		CubeListBuilder baixo = CubeListBuilder.create();
		cubo(baixo, u, v + 6, x0, 0, w, 6, d, espelho, LADOS);
		cubo(baixo, u, v, x0, 6, w, 0, d, espelho, PONTA);
		parte.addOrReplaceChild("baixo", baixo, PartPose.offset(0, y0 + 6, 0));
	}

	private static void cubo(CubeListBuilder b, int u, int v, float x0, float y0, float w, float h, CubeDeformation d, boolean espelho, Set<Direction> faces) {
		((CubosAccessor) b).interfaceanimada$cubos().add(new CubeDefinition(null, u, v, x0, y0, -2, w, h, 4, d, espelho, 1, 1, faces));
	}

	/** Põe o membro na pose do esqueleto: pivô e giro da metade de cima e dobra da de baixo. */
	static void posar(ModelPart cima, int membro, boolean fino) {
		Corpo.pose(membro, fino, cima);
		cima.getChild("baixo").xRot = Corpo.dobra(membro);
	}
}

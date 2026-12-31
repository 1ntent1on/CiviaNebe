package net.thecivia.nebe;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.fog.FogData;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.material.FogType;

/**
 * Obloha serveru pozná svět podle vzdáleností mlhy z biomu. Mody jako Distant Horizons, Voxy nebo Sodium Extra je přepisují,
 * proto se ve světech s vlastní oblohou vracejí na hodnoty biomu, ať je změnil kdokoli.
 */
public final class Mlha {
	/** Kolik snímků po vstupu do světa se hodnoty zapíšou do logu; biomy se do té doby stihnou prolnout. */
	private static final int ZAPSAT_PO = 200;
	private static volatile boolean zapnuto;
	private static int snimku;

	private Mlha() {}

	static void nastav(boolean ano) {
		zapnuto = ano;
		snimku = 0;
	}

	public static void oprav(FogData mlha, Camera kamera, ClientLevel svet, float cast) {
		if (!zapnuto || mlha == null) return;
		// Voda, láva, sníh, slepota a temnota mají vlastní mlhu, ta zůstává.
		if (kamera.getFogType() != FogType.NONE) return;
		if (kamera.entity() instanceof LivingEntity e && (e.hasEffect(MobEffects.BLINDNESS) || e.hasEffect(MobEffects.DARKNESS))) return;
		float od = kamera.attributeProbe().getValue(EnvironmentAttributes.FOG_START_DISTANCE, cast);
		float po = kamera.attributeProbe().getValue(EnvironmentAttributes.FOG_END_DISTANCE, cast);
		float bylo = mlha.environmentalStart, byloDo = mlha.environmentalEnd;
		// Déšť a boss mlhu přibližují, tu hra spočítala správně; vrací se jen mlha, kterou někdo odsunul.
		boolean blizsi = mlha.shouldCreateBossFog || svet.getRainLevel(cast) > 0;
		if (!blizsi || byloDo > po) {
			mlha.environmentalStart = od;
			mlha.environmentalEnd = po;
		}
		if (++snimku == ZAPSAT_PO) {
			CiviaNebe.LOG.info("Mlha z biomu {} až {}, před úpravou {} až {}", od, po, bylo, byloDo);
			if (oblohaVypnuta()) CiviaNebe.LOG.warn("Sodium Extra má vypnutou oblohu (Details > Sky), vlastní obloha proto nebude vidět");
		}
	}

	/** Reflexí, aby na Sodium Extra mod nezávisel; když se jeho třídy změní, jen se nic nezapíše. */
	private static boolean oblohaVypnuta() {
		if (!FabricLoader.getInstance().isModLoaded("sodium-extra")) return false;
		try {
			Object volby = Class.forName("me.flashyreese.mods.sodiumextra.client.SodiumExtraClientMod").getMethod("options").invoke(null);
			Object detaily = volby.getClass().getField("detailSettings").get(volby);
			return !detaily.getClass().getField("sky").getBoolean(detaily);
		} catch (ReflectiveOperationException | RuntimeException | LinkageError e) {
			return false;
		}
	}
}

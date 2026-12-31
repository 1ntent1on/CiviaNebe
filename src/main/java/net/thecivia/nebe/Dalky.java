package net.thecivia.nebe;

import com.seibel.distanthorizons.api.DhApi;
import net.fabricmc.loader.api.FabricLoader;

/**
 * Distant Horizons přepíše mlhu hry obřími čísly. Zmizí tím mlha z biomů a obloha serveru, která podle mlhy pozná svět.
 * Vypíná se jen přes API, do nastavení hráče se nic neukládá a po ukončení hry platí zase jeho volba.
 */
final class Dalky {
	private static final boolean JE = FabricLoader.getInstance().isModLoaded("distanthorizons");
	private static boolean vypnute;

	static void nastav(boolean vypnout) {
		if (!JE || vypnout == vypnute) return;
		try {
			if (Api.nastav(vypnout)) {
				vypnute = vypnout;
				CiviaNebe.LOG.info("Distant Horizons: {}", vypnout ? "vypnuté" : "podle hráče");
			} else {
				CiviaNebe.LOG.warn("Distant Horizons nejde přepnout");
			}
		} catch (RuntimeException | LinkageError e) {
			CiviaNebe.LOG.warn("Distant Horizons nejde přepnout", e);
		}
	}

	/** Zvlášť, aby se třídy Distant Horizons nenačítaly, když mod chybí. */
	private static final class Api {
		static boolean nastav(boolean vypnout) {
			if (DhApi.Delayed.configs == null) return false;
			var grafika = DhApi.Delayed.configs.graphics();
			// Samotné vypnutí vykreslování mlhu nevrátí, řídí ji zvláštní volba.
			var mlha = grafika.fog().enableVanillaFog();
			var kresleni = grafika.renderingEnabled();
			return vypnout ? mlha.setValue(true) & kresleni.setValue(false) : mlha.clearValue() & kresleni.clearValue();
		}
	}
}

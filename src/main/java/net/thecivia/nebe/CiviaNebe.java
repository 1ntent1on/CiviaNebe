package net.thecivia.nebe;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.loader.api.FabricLoader;
import net.irisshaders.iris.api.v0.IrisApi;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ServerData;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Vypne shadery Irisu a Distant Horizons ve světech s vlastní oblohou a po odchodu je vrátí. Rozhoduje se jen při změně světa. */
public final class CiviaNebe implements ClientModInitializer {
	static final Logger LOG = LoggerFactory.getLogger("CiviaNebe");
	/** Přechod mezi servery za proxy nechá hru chvíli beze světa; teprve po téhle době jde o odpojení. */
	private static final int ODPOJENI_TICKU = 60;

	private static Nastaveni nastaveni;
	/** Iris si vypnutí ukládá natrvalo. Dokud soubor existuje, vypnul shadery mod, ne hráč. */
	private static Path znacka;
	private static boolean vypnuto;
	private static ClientLevel minuly;
	private static int bezSveta;

	@Override
	public void onInitializeClient() {
		Path config = FabricLoader.getInstance().getConfigDir();
		nastaveni = Nastaveni.nacti(config.resolve("civianebe.json"));
		znacka = config.resolve("civianebe-vypnuto");
		vypnuto = Files.exists(znacka);
		// Hra minule skončila ve vypnutém světě: vrátit hned v menu.
		if (vypnuto) bezSveta = ODPOJENI_TICKU;
	}

	public static void tick(Minecraft mc) {
		if (znacka == null) return;
		ClientLevel svet = mc.level;
		if (svet == null) {
			minuly = null;
			if (bezSveta++ != ODPOJENI_TICKU) return;
			Dalky.nastav(false);
			if (vypnuto) zapni("mimo svět");
			return;
		}
		bezSveta = 0;
		if (svet != minuly) {
			minuly = svet;
			String klic = svet.dimension().identifier().toString();
			String adresa = adresa(mc);
			boolean vypnout = nastaveni.nasServer(adresa) && nastaveni.vypnoutVe(klic);
			LOG.info("Svět {} na {}: shadery {}", klic, adresa, vypnout ? "vypnout" : "nechat");
			Dalky.nastav(vypnout);
			Mlha.nastav(vypnout);
			if (vypnout) vypni(klic);
			else if (vypnuto) zapni(klic);
		} else if (vypnuto && zapnute()) {
			// Hráč si je v tomhle světě zapnul sám.
			zapomen();
		}
	}

	private static String adresa(Minecraft mc) {
		if (mc.hasSingleplayerServer()) return "singleplayer";
		ServerData server = mc.getCurrentServer();
		return server == null ? "" : server.ip;
	}

	private static boolean zapnute() {
		return IrisApi.getInstance().getConfig().areShadersEnabled();
	}

	private static void vypni(String kde) {
		if (!zapnute()) return;
		try {
			Files.writeString(znacka, kde);
		} catch (IOException e) {
			LOG.error("Nejde zapsat {}, shadery nechávám zapnuté", znacka, e);
			return;
		}
		vypnuto = true;
		prepni(false, kde);
	}

	private static void zapni(String kde) {
		if (!zapnute()) prepni(true, kde);
		zapomen();
	}

	private static void zapomen() {
		vypnuto = false;
		try {
			Files.deleteIfExists(znacka);
		} catch (IOException e) {
			LOG.error("Nejde smazat {}", znacka, e);
		}
	}

	private static void prepni(boolean zapnout, String kde) {
		long od = System.nanoTime();
		IrisApi.getInstance().getConfig().setShadersEnabledAndApply(zapnout);
		LOG.info("Shadery {} ({}), {} ms", zapnout ? "zapnuté" : "vypnuté", kde, (System.nanoTime() - od) / 1_000_000);
	}
}

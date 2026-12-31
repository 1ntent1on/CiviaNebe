package net.thecivia.nebe;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;

/** Soubor config/civianebe.json. Výchozí světy jsou v kódu, hráč jen přidává nebo vynechává. */
final class Nastaveni {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

	/** Spawn, Nether a End. Světy mimo namespace minecraft (třeba Hlubina) platí samy, kromě arén. */
	private static final List<String> VYPNOUT = List.of(
		"minecraft:spawn", "minecraft:zabi_vesnice", "minecraft:the_nether", "minecraft:the_end");
	private static final List<String> NECHAT = List.of("civiaareny:*");

	List<String> servery = List.of("thecivia.net");
	List<String> vypnout_navic = List.of();
	List<String> nechat_zapnute = List.of();

	static Nastaveni nacti(Path soubor) {
		try {
			if (Files.exists(soubor)) {
				Nastaveni n = GSON.fromJson(Files.readString(soubor), Nastaveni.class);
				if (n != null && n.servery != null && n.vypnout_navic != null && n.nechat_zapnute != null) return n;
				CiviaNebe.LOG.warn("{} není úplný, platí výchozí nastavení", soubor);
				return new Nastaveni();
			}
			Nastaveni n = new Nastaveni();
			Files.createDirectories(soubor.getParent());
			Files.writeString(soubor, GSON.toJson(n));
			return n;
		} catch (IOException | RuntimeException e) {
			CiviaNebe.LOG.warn("{} nejde přečíst, platí výchozí nastavení", soubor, e);
			return new Nastaveni();
		}
	}

	/** Adresa bez portu; platí i subdomény. Hra pro jednoho hráče má adresu „singleplayer“. */
	boolean nasServer(String adresa) {
		String a = adresa.toLowerCase(Locale.ROOT).strip();
		int port = a.lastIndexOf(':');
		if (port >= 0) a = a.substring(0, port);
		if (a.endsWith(".")) a = a.substring(0, a.length() - 1);
		for (String s : servery) {
			String v = s.toLowerCase(Locale.ROOT);
			if (a.equals(v) || a.endsWith("." + v)) return true;
		}
		return false;
	}

	boolean vypnoutVe(String svet) {
		if (sedi(nechat_zapnute, svet)) return false;
		if (sedi(vypnout_navic, svet) || sedi(VYPNOUT, svet)) return true;
		return !svet.startsWith("minecraft:") && !sedi(NECHAT, svet);
	}

	private static boolean sedi(List<String> vzory, String svet) {
		for (String v : vzory) {
			if (v.endsWith("*") ? svet.startsWith(v.substring(0, v.length() - 1)) : v.equals(svet)) return true;
		}
		return false;
	}
}

# CiviaNebe

Malý klientský mod pro hráče serveru TheCivia, kteří hrají se shadery přes [Iris](https://modrinth.com/mod/iris).

Některé světy na serveru mají vlastní oblohu, mlhu a barvy. Shaderpack je překreslí po svém, takže je hráč neuvidí. Mod v těchto světech shadery sám vypne a po odchodu je zase zapne.

Stejně zachází s [Distant Horizons](https://modrinth.com/mod/distanthorizons). Ten ve výchozím nastavení vypíná mlhu hry, a bez ní se vlastní obloha nevykreslí ani s vypnutými shadery. Bez Distant Horizons mod funguje také.

Mlhu z biomu v těch světech vrací i tehdy, když ji změní jiný mod, třeba Sodium Extra.

## Instalace
1. Minecraft 26.4 nebo 26.4.1 s [Fabric Loaderem](https://fabricmc.net/use/installer/), [Sodium](https://modrinth.com/mod/sodium) a [Iris](https://modrinth.com/mod/iris) 1.12 nebo novější. Vyzkoušeno na obou.
2. `civianebe-<verze>.jar` dát do složky `mods`.

Nic dalšího se nenastavuje a Fabric API není potřeba.

## Kde se shadery vypnou
- Spawn, Nether a End
- světy s vlastní dimenzí, třeba Hlubina (kromě arén)

Platí to jen na `thecivia.net` a jeho subdoménách. Jinde a ve hře pro jednoho hráče mod nic nedělá.

## Chování
- Kdo má shadery vypnuté sám, tomu je mod nikdy nezapne.
- Klávesa K funguje dál. Když si hráč shadery zapne ručně, zůstanou zapnuté do dalšího přechodu mezi světy.
- Když hra spadne ve světě s vypnutými shadery, mod je při dalším spuštění vrátí.
- Vzdálený terén z Distant Horizons v těch světech není vidět. Do jeho nastavení se nic neukládá.
- Zapnutí shaderů načítá celý shaderpack, hra se při něm na pár vteřin zastaví. Vypnutí je hned.

## Obloha pořád chybí?
- Sodium Extra: v Details musí být zapnuté Sky.
- V `logs/latest.log` hledejte řádky `CiviaNebe`. Pár vteřin po vstupu do světa tam mod píše mlhu z biomu a mlhu před úpravou.

## Nastavení
`config/civianebe.json`, změna platí po restartu hry:

| Klíč | Význam |
|---|---|
| `servery` | domény, na kterých mod funguje, včetně subdomén |
| `vypnout_navic` | další světy, kde se mají shadery vypnout, třeba `minecraft:overworld` nebo `muj_svet:*` |
| `nechat_zapnute` | světy, kde se shadery vypínat nemají, třeba `minecraft:the_nether` |

Název světa mod píše do logu při každém přechodu.

## Sestavení
JDK 25 a `./gradlew build`, jar je v `build/libs`.

## English
Client-side Fabric mod for players of the TheCivia server. It turns Iris shaders and Distant Horizons rendering off in worlds that use a custom sky and fog, and turns them back on when you leave. It does nothing on other servers.

Licence: MIT

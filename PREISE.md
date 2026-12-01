# EuroBank – vollständige Minecraft-Preisliste

EuroBank vergibt automatisch einen Kauf- und Verkaufspreis für **jedes Item**, das die auf dem Server installierte Paper-Version als Item kennt. Dazu gehören auch Items aus Nether und Ende sowie Werkzeuge, Rüstung, Nahrung, Blöcke und seltene Gegenstände.

## Bank

| Funktion | Preis |
|---|---:|
| Weiteres Bankkonto erstellen | 250.000,00 € |

## Bereits festgelegte Sonderpreise

| Item | Kaufpreis pro Stück | Verkaufspreis pro Stück |
|---|---:|---:|
| Leuchtfeuer (Beacon) | 500.000,01 € | 500.000,01 € |
| Diamant | 10,01 € | 10,01 € |
| Smaragd | 100,00 € | 100,00 € |

## Preisregeln für alle weiteren Items

Die Preise sind bewusst spielerfreundliche Startwerte und werden nach Materialgruppen automatisch festgelegt:

| Gruppe / Beispiele | Grundpreis pro Stück |
|---|---:|
| Netherite, Elytra, Drachenei, Totem, Dreizack, Leuchtfeuer, Netherstern | 100.000,00 € |
| Diamant, Uralte Trümmer, Shulker, goldener Apfel, Aderlass-Kern | 2.500,00 € |
| Smaragd, Enderperle, Lohenrute, Ghastträne, Phantomhaut | 250,00 € |
| Gold, Amethyst, Prismarin, Quarz, Schleim, Honig, Obsidian | 50,00 € |
| Eisen, Kupfer, Lapislazuli, Redstone, Kohle, Faden, Leder | 15,00 € |
| Holz, Stämme, Bretter, Stein, Erde, Sand, Kies, Bruchstein | 2,00 € |
| Sonstige Items | 5,00 € |

Werkzeuge, Waffen, Bögen, Schilde und Rüstungsteile erhalten den dreifachen Grundpreis ihrer Materialgruppe. Die drei oben genannten Sonderpreise haben Vorrang.

## Im Spiel

- `/shop` öffnet den vollständigen Shop.
- Der Shop ist in Seiten aufgeteilt; mit den Pfeilen kann man durch alle Items blättern.
- Linksklick kauft ein Item, Rechtsklick verkauft eines.
- Die Preise aller Items werden beim Start automatisch in `plugins/EuroBank/config.yml` unter `shop.items` gespeichert. So bleiben die generierten Werte auf dem Server fest und können dort angepasst werden.

**Wichtig:** Die genaue Item-Auswahl richtet sich nach der Minecraft-/Paper-Version des Servers. Neue Items einer neueren Version erhalten automatisch einen Preis.

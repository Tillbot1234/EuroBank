# EuroBank

Minecraft-Paper-Plugin mit virtueller Euro-Waehrung, Bankkonten und Item-Handel.

## Enthaltene Funktionen
- Virtuelles Bargeld pro Spieler und mehrere benannte Bankkonten
- Ein Bankkonto kostet **250.000,00 €**
- `/bank`: Konto-Menue oeffnen
- `/bank create <Name>`: weiteres Konto kaufen und benennen
- `/deposit <Kontoname> <Betrag>`: Bargeld einzahlen
- `/withdraw <Kontoname> <Betrag>`: Geld abheben
- `/balance`: Bargeld und Kontostaende anzeigen
- `/shop`: Item-Handel oeffnen; Linksklick kauft ein Item, Rechtsklick verkauft eines
- Spielerdaten bleiben in `plugins/EuroBank/data.yml` gespeichert
- Admin-Befehl: `/eurobank give <Spieler> <Betrag>` (Permission `eurobank.admin`, standardmaessig OP)

## Preise pro Item
| Item | Kaufpreis | Verkaufspreis |
|---|---:|---:|
| Leuchtfeuer | 500.000,01 € | 500.000,01 € |
| Diamant | 10,01 € | 10,01 € |
| Smaragd | 100,00 € | 100,00 € |

Die Preise sind in der Java-Klasse `EuroBank.java` hinterlegt und koennen spaeter angepasst werden.

## Bauen
Das Projekt verwendet Java 25 und Paper API 26.3. GitHub Actions baut bei jedem Push die Plugin-JAR und stellt sie als Workflow-Artefakt **EuroBank** bereit.

## Aternos-Hinweis
Aternos erlaubt keinen direkten Upload beliebiger eigener Plugin-JAR-Dateien. EuroBank kann dort erst installiert werden, wenn es in der Aternos-Pluginbibliothek verfuegbar ist. Eine selbst gebaute JAR umgeht diese Beschraenkung nicht.

## Taste B
Ein normales Bukkit/Paper-Plugin kann die clientseitige Taste **B** bei Vanilla-Clients nicht direkt abfangen. Daher oeffnet `/bank` das Kontenue.

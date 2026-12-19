# FirestarSniezynki ❄

Świąteczny event dla serwera Paper 1.21.x: waluta **śnieżynki**, prezenty z animacją otwierania,
**Pomocnik Grincha** (sklep) i **Elf** (ulepszanie prezentów).

## Budowanie (GitHub)
1. Wrzuć całą zawartość tego folderu do repozytorium na GitHubie.
2. Zakładka **Actions → Build** (odpali się sam po pushu).
3. Pobierz artefakty: `FirestarSniezynki-jar` (plugin) i `FirestarSniezynki-resourcepack` (pack).

## Instalacja
- `FirestarSniezynki-1.0.0.jar` → `plugins/`, restart serwera. (PlaceholderAPI opcjonalne.)
- Resource pack → hostuj zip (np. GitHub Release / dysk) i wpisz w `server.properties`:
  `resource-pack=<link>` oraz `resource-pack-sha1=<sha1>` (`sha1sum plik.zip`).
  Bez packa itemy wyglądają jak zwykły papier.

## Komendy
| Komenda | Opis |
|---|---|
| `/sniezki` (`saldo`, `sklep`, `top`) | saldo, sklep, ranking |
| `/grinch` | sklep Pomocnika Grincha (komenda do NPC) |
| `/elf` | ulepszanie prezentów (komenda do NPC) |
| `/sa` | panel admina (GUI) |
| `/sa give/take/set <gracz> <ilość>` | zarządzanie śnieżynkami |
| `/sa turbo <2\|3\|4> [czas] [gracz]` | TURBO (np. `/sa turbo 3 1h`), `/sa turbo stop` |
| `/sa prezent <gracz> <poziom> [ilość]` | wydanie prezentu |
| `/sa drop <poziom>` | menu do edycji dropu z prezentu (waga, ogłoszenie, usuwanie, item z ręki) |
| `/sa drop <poziom> list\|add\|remove\|waga\|nazwa\|broadcast\|reset` | to samo komendami (zapis w `drops.yml`) |
| `/sa szansa <%>`, `/sa ilosc <min> <max>`, `/sa kopanie <on\|off>` | ustawienia dropu |

NPC (Citizens): komenda `grinch` / `elf` wykonywana **jako gracz**.

## Uprawnienia
`firestar.sniezki.admin` – panel i komendy `/sa` (domyślnie OP).

## Placeholdery (PlaceholderAPI)
`%sniezynki_balance%`, `%sniezynki_balance_formatted%`, `%sniezynki_mined%`, `%sniezynki_turbo%`,
`%sniezynki_top_1_name%`, `%sniezynki_top_1_value%`

## Custom model data (resource pack)
| Wartość | Co |
|---|---|
| 4001 | śnieżynka |
| 4101–4103 | prezenty poz. 1–3 |
| 4111–4113 | prezenty otwarte (animacja) |

Własne tekstury: podmień PNG w `resourcepack/assets/firestar/textures/item/` albo
przegeneruj pack: `python3 tools/generate_resourcepack.py` (wymaga `pip install pillow`).
Pack jest pod Minecrafta 1.21.4+ (`items/paper.json`); dla starszych działa też override w `models/item/paper.json`.

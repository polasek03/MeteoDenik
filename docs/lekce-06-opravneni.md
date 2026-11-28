# Lekce 06 — Oprávnění polohy v MeteoDeníku (Cvičení 6.2)

Měření a snímky obrazovky byly pořízeny na emulátoru `Medium_Phone_API_37.0` (Android 17 / API 37.0) při simulované poloze Zlína (`adb emu geo fix 17.6683 49.2265`).

## Přehled 4 stavů oprávnění `ACCESS_COARSE_LOCATION`

| Stav (`StavOpravneni`) | Akce uživatele / situace | `shouldShowRequestPermissionRationale` | Chování UI v `PolohaKarta` | Snímek obrazovky |
|---|---|---|---|---|
| `NEZNAMY` | První spuštění před prvním dotazem (nebo po resetu příznaků); klik na **Zjistit moji polohu** | `false` | Tlačítko rovnou spustí systémový dialog pro přibližnou polohu | [lekce-06-stav-1-neznamy.png](lekce-06-stav-1-neznamy.png) |
| `ODMITNUTO` | Uživatel poprvé zvolí **Don't allow** a klikne na **Zjistit moji polohu** znovu | `true` | Nejprve se zobrazí konkrétní vysvětlení přínosu a tlačítko **Pokračovat**; až po jeho stisku přijde druhý systémový dialog | [lekce-06-stav-2-odmitnuto.png](lekce-06-stav-2-odmitnuto.png) |
| `ODMITNUTO_NATRVALO` | Uživatel podruhé zvolí **Don't allow** (od Androidu 11 platí „2× ne = trvalé zamítnutí“) | `false` (v callbacku po zamítnutí) | Karta vysvětlí, že aplikace funguje i bez polohy (výběr měst ručně), a nabídne **pouze** zde tlačítko **Otevřít nastavení** (`ACTION_APPLICATION_DETAILS_SETTINGS`); další systémový dialog se už neotevírá | [lekce-06-stav-3-odmitnuto-natrvalo.png](lekce-06-stav-3-odmitnuto-natrvalo.png) |
| `UDELENO` | Uživatel zvolí **While using the app** (nebo povolí polohu v Nastavení a vrátí se přes `ON_RESUME`) | — | Karta ověří oprávnění před čtením polohy, načte poslední polohu přes `LocationManager` v bloku `try`/`catch (SecurityException)` a vypíše souřadnice (např. `49.2252, 17.6569`); pokud je poloha `null`, zobrazí text `poloha_nedostupna` | [lekce-06-stav-4-udeleno.png](lekce-06-stav-4-udeleno.png) |

### Snímky obrazovky

1. **`NEZNAMY` — systémový dialog při první žádosti:**  
   ![Stav NEZNAMY](lekce-06-stav-1-neznamy.png)

2. **`ODMITNUTO` — vysvětlení před druhým dialogem:**  
   ![Stav ODMITNUTO](lekce-06-stav-2-odmitnuto.png)

3. **`ODMITNUTO_NATRVALO` — informační text a přechod do Nastavení:**  
   ![Stav ODMITNUTO_NATRVALO](lekce-06-stav-3-odmitnuto-natrvalo.png)

4. **`UDELENO` — udělené oprávnění a zobrazené souřadnice:**  
   ![Stav UDELENO](lekce-06-stav-4-udeleno.png)

## Proč se trvalé zamítnutí vyhodnocuje v callbacku a ne při startu

Metoda `ActivityCompat.shouldShowRequestPermissionRationale(...)` vrací `false` ve **dvou** naprosto odlišných situacích:
1. ještě před prvním zobrazením dialogu (`NEZNAMY` — uživatel o oprávnění ještě nikdy nerozhodoval),
2. po trvalém zamítnutí (`ODMITNUTO_NATRVALO` — uživatel 2× odmítl nebo zaškrtl, aby se aplikace neptala znovu).

Kdyby aplikace kontrolovala `shouldShowRequestPermissionRationale` při startu, nedokázala by odlišit nového uživatele od uživatele s trvale zamítnutým oprávněním. Správný rozlišovací moment nastává **až v callbacku `rememberLauncherForActivityResult`**: právě proběhl dialog a uživatel odmítl (`povoleno == false`). Pokud je přitom `shouldShowRequestPermissionRationale == true`, jde o první odmítnutí (`ODMITNUTO`), pokud je `false`, systém už dialog příště neukáže (`ODMITNUTO_NATRVALO`).

## Proč jsme zvolili `ACCESS_COARSE_LOCATION` místo `ACCESS_FINE_LOCATION`

- **`ACCESS_COARSE_LOCATION`** poskytuje přibližnou polohu s přesností řádově **~3 km²** (úroveň čtvrti / města; i při simulované poloze Zlína `49.2265, 17.6683` systém aplikaci předal zaokrouhlenou hodnotu `49.2252, 17.6569`).
- **`ACCESS_FINE_LOCATION`** poskytuje přesnou GPS polohu na **~5–50 metrů** (konkrétní dům nebo ulice).

Pro aplikaci **MeteoDeník**, která zjišťuje počasí pro **město**, je přibližná poloha plně dostačující. Zvolením `ACCESS_COARSE_LOCATION` dodržujeme **princip nejmenších oprávnění (least privilege)** — nežádáme po uživateli citlivější údaje, než aplikace skutečně potřebuje, čímž zvyšujeme důvěru uživatele i šanci na udělení souhlasu. K deklaraci GPS hardwaru v manifestu je proto navíc uvedeno `android:required="false"`, aby aplikace běžela i na zařízeních bez GPS modulu.

## Poznámky k testování na emulátoru

- **Reset příznaků zamítnutí mezi pokusy:**
  ```powershell
  adb shell pm revoke com.example.meteodenik android.permission.ACCESS_COARSE_LOCATION
  adb shell pm clear-permission-flags com.example.meteodenik android.permission.ACCESS_COARSE_LOCATION user-set user-fixed
  adb shell "dumpsys package com.example.meteodenik | grep LOCATION"
  ```
- **Simulace polohy Zlína (nejdříve zeměpisná délka, pak šířka):**
  ```powershell
  adb emu geo fix 17.6683 49.2265
  ```
  *(Poznámka: Na čistě spuštěném emulátoru může `getLastKnownLocation` zpočátku vracet `null`, dokud si polohu nevyžádá alespoň jedna aplikace, např. Mapy Google. V kódu je proto stav `null` výslovně ošetřen hláškou `poloha_nedostupna`.)*

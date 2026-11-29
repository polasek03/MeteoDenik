# Lekce 11 — Cvičení 11.2: Doklady tří stavů UI a tří různých chyb

Ověřeno na emulátoru `Medium_Phone_API_37.0`. Všechny dočasné zásahy pro vyvolání chyb v `Sit.kt` a `MeteoApi.kt` byly po pořízení dokladů vráceny zpět.

## 1. Chyba spojení (`JINA_CHYBA_SITE` — letadlový režim po prvním načtení)

- **Vyvolání:** Po úvodním načtení reálných teplot zapnut letadlový režim (`adb shell cmd connectivity airplane-mode enable`) a stisknuto **Obnovit** (`vynutit = true`). Protože IP adresa `api.open-meteo.com` již byla v DNS cache, vznikla výjimka `ConnectException`.
- **Hláška v UI:** `Spojení se nepovedlo dokončit.` + tlačítko `Zkusit znovu`.
- **Chování dat:** Již načtené teploty (`Zlín -1,3 °C · jasno`, `Brno -1,6 °C · polojasno`, `Ostrava -3,6 °C · jasno`) zůstaly na obrazovce viditelné.
- **Obnovení:** Po vypnutí letadlového režimu a klepnutí na **Zkusit znovu** chybový pruh zmizel a data se znovu načetla.
- **Logcat (`tag:Sit`):**
  ```text
  11-29 16:16:08.299  4022  4022 W Sit     : Síťové volání selhalo: ConnectException: Failed to connect to api.open-meteo.com/157.90.83.168:443
  11-29 16:16:08.299  4022  4022 W Sit     : java.net.ConnectException: Failed to connect to api.open-meteo.com/157.90.83.168:443
  ```
- **Snímek obrazovky:**

![Chyba spojení v letadlovém režimu](lekce-11-chyba-offline.png)

## 2. Vypršení časového limitu (`SERVER_NEODPOVIDA`)

- **Vyvolání:** Dočasně nastaveno `.readTimeout(1, TimeUnit.MILLISECONDS)` v `Sit.kt`, studený start aplikace.
- **Hláška v UI:** `Server neodpovídá. Zkuste to prosím za chvíli.` + tlačítko `Zkusit znovu`.
- **Logcat (`tag:Sit`):**
  ```text
  11-29 16:17:40.270  4675  4675 W Sit     : Síťové volání selhalo: SocketTimeoutException: Read timed out
  11-29 16:17:40.270  4675  4675 W Sit     : java.net.SocketTimeoutException: Read timed out
  ```
- **Snímek obrazovky:**

![Chyba timeoutu serveru](lekce-11-chyba-timeout.png)

## 3. Chyba požadavku HTTP 404 (`CHYBA_POZADAVKU`)

- **Vyvolání:** Dočasně změněna cesta na `@GET("v1/neexistuje")` v `MeteoApi.kt`, studený start aplikace.
- **Hláška v UI:** `Data se nepovedlo načíst. Zkuste město odebrat a přidat znovu.` + tlačítko `Zkusit znovu`.
- **Logcat (`tag:Sit`):**
  ```text
  11-29 16:18:22.863  4848  4848 W Sit     : Síťové volání selhalo: HttpException(404): HTTP 404 Not Found
  11-29 16:18:22.863  4848  4848 W Sit     : retrofit2.HttpException: HTTP 404 Not Found
  ```
- **Snímek obrazovky:**

![Chyba HTTP 404](lekce-11-chyba-404.png)

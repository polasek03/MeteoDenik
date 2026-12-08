# Lekce 09 — Cvičení 9.1 a 9.2: Doklady běhu korutin a WorkManageru

Ověřeno na emulátoru `Medium_Phone_API_37.0` v českém jazykovém nastavení (`cs`) nad aktuálním kódem na větvi `lekce-09`.

---

## 1. Cvičení 9.1 — Main-safe korutina (`HistorieZdroj`) a `StrictMode`

- **Spuštění:** Klepnutí na tlačítko **Načti historii** (`HistorieViewModel.nactiHistorii("Zlín")`).
- **Výstup v UI:** Po 2 s se zobrazilo 7 náhodných teplot (`20,8 °C · 12,0 °C · 12,4 °C · 7,2 °C · 10,2 °C · 4,2 °C · 12,0 °C`), přičemž seznam měst zůstal po celou dobu načítání responzivní a `StrictMode` nezaznamenal žádné porušení na hlavním vlákně.
- **Logcat (`tag:Vlakna` — přepnutí `main` → `DefaultDispatcher-worker-1` → `main`):**
  ```text
  12-03 22:54:54.808  7749  7749 D Vlakna  : HistorieViewModel před voláním: main
  12-03 22:54:54.809  7749  7779 D Vlakna  : HistorieZdroj začátek (Zlín): DefaultDispatcher-worker-1
  12-03 22:54:56.810  7749  7779 D Vlakna  : HistorieZdroj konec (Zlín): DefaultDispatcher-worker-1
  12-03 22:54:56.811  7749  7749 D Vlakna  : HistorieViewModel po volání: main
  ```
- **Snímek obrazovky:**

![Načtená týdenní historie](lekce-09-historie.png)

---

## 2. Cvičení 9.2 — Periodická úloha (`HistorieWorker` + `AktualizaceWorker`) přes WorkManager a Hilt

### Stav úlohy v UI (`NENAPLÁNOVÁNO` → `RUNNING` → `ENQUEUED`)

Po klepnutí na **Naplánovat historii** (`Planovac.naplanujAktualizaciHistorie`) se stav úlohy `"historie-aktualizace"` sledovaný přes `WorkManager.getInstance(context).getWorkInfosForUniqueWorkFlow(...)` automaticky přepnul z `NENAPLÁNOVÁNO` na `RUNNING` a po doběhnutí úvodního pokusu zpět do `ENQUEUED`:

![Stav úlohy RUNNING během běhu HistorieWorker](lekce-09-workmanager-running.png)

![Stav úlohy ENQUEUED po doběhnutí HistorieWorker](lekce-09-workmanager-enqueued.png)

### Ověření podmínek a intervalu přes `dumpsys jobscheduler`

Po úspěšném prvním běhu má periodická úloha nastavenou 15minutovou periodu (`Minimum latency: +14m49s843ms`), podmínky `BATTERY_NOT_LOW` (`batteryNotLow=true`) a `CONNECTIVITY` (`INTERNET&TRUSTED&VALIDATED`) a exponenciální backoff od 30 s (`Backoff: policy=1 initial=+30s0ms`). Po simulovaném selhání (`1 ze 4`) se aktivuje exponenciální backoff (~30 s):

```text
  JOB androidx.work.systemjobscheduler:u0a238/2: 85d1966 #HistorieWorker#@androidx.work.systemjobscheduler@com.example.meteodenik/androidx.work.impl.background.systemjob.SystemJobService
    u0a238 tag=*job*r/#HistorieWorker#@androidx.work.systemjobscheduler@com.example.meteodenik/androidx.work.impl.background.systemjob.SystemJobService
    Source: uid=u0a238 user=0 pkg=com.example.meteodenik
    JobInfo:
      Service: com.example.meteodenik/androidx.work.impl.background.systemjob.SystemJobService
      Priority: 300 [DEFAULT]
      Requires: charging=false batteryNotLow=true deviceIdle=false
      Extras: mParcelledData.dataSize=248
      Network type: NetworkRequest [ NONE id=0, [ Capabilities: INTERNET&TRUSTED&VALIDATED&NOT_VCN_MANAGED&NOT_BANDWIDTH_CONSTRAINED Uid: 10238 UnderlyingNetworks: Null] ]
      Minimum latency: +27s53ms
      Backoff: policy=1 initial=+30s0ms
      Trace tag: HistorieWorker
    Required constraints: BATTERY_NOT_LOW TIMING_DELAY CONNECTIVITY FLEXIBILITY [0x90200002]
    Satisfied constraints: BATTERY_NOT_LOW CONNECTIVITY FLEXIBILITY DEVICE_NOT_DOZING BACKGROUND_NOT_RESTRICTED WITHIN_QUOTA [0x13600002]
    Unsatisfied constraints: TIMING_DELAY [0x80000000]
```

### Vynucené spuštění a diagnostika (`jobscheduler run` + `WM-DiagnosticsWrkr`)

- **Úspěšné provedení `HistorieWorker` a `AktualizaceWorker` v Logcatu:**
  ```text
  12-03 15:32:12.689  7444  7444 D WM-WorkerWrapper: Starting work for com.example.meteodenik.prace.HistorieWorker
  12-03 15:32:12.700  7444  7558 D Vlakna  : HistorieZdroj začátek (Zlín): DefaultDispatcher-worker-2
  12-03 15:32:14.710  7444  7558 D Vlakna  : HistorieZdroj konec (Zlín): DefaultDispatcher-worker-2
  12-03 15:32:14.710  7444  7558 I HistorieWorker: Historie pro Zlín stažena: 7 dnů (pokus 1)
  12-03 15:32:14.718  7444  7504 I WM-WorkerWrapper: Worker result SUCCESS for Work [ id=72e1f6a7-600b-461b-a883-08af3aee9d0f, tags={ com.example.meteodenik.prace.HistorieWorker,meteo } ]
  12-03 15:32:19.601  7444  7444 D WM-WorkerWrapper: Starting work for com.example.meteodenik.prace.AktualizaceWorker
  12-03 15:32:20.910  7444  7558 I AktualizaceWorker: Počasí obnoveno (pokus 1)
  12-03 15:32:20.914  7444  7502 I WM-WorkerWrapper: Worker result SUCCESS for Work [ id=9ca60325-7227-4dc0-b2fb-85f44dfe414d, tags={ com.example.meteodenik.prace.AktualizaceWorker,meteo } ]
  ```

- **Ošetření chyby (`Result.retry()`) a vynucené spuštění přes `jobscheduler`:**
  ```powershell
  adb shell cmd jobscheduler run -f -n androidx.work.systemjobscheduler com.example.meteodenik 1
  # výstup: Running job [FORCED]
  ```
  ```text
  12-03 22:56:09.629  8008  8008 D WM-WorkerWrapper: Starting work for com.example.meteodenik.prace.HistorieWorker
  12-03 22:56:11.653  8008  8099 W HistorieWorker: Stažení historie pro Zlín selhalo (pokus 1): Historie není k dispozici
  12-03 22:56:11.659  8008  8022 I WM-WorkerWrapper: Worker result RETRY for Work [ id=30329899-8461-4ce0-b0e3-ea35db23f7c9, tags={ com.example.meteodenik.prace.HistorieWorker,meteo } ]
  12-03 22:56:14.564  8008  8026 D WM-WorkerWrapper: Delaying execution for com.example.meteodenik.prace.HistorieWorker because it is being executed before schedule.
  12-03 22:56:14.566  8008  8026 D WM-WorkerWrapper: Status for 30329899-8461-4ce0-b0e3-ea35db23f7c9 is ENQUEUED; not doing any work and rescheduling for later execution
  ```

- **Diagnostika WorkManageru (`adb shell am broadcast -a "androidx.work.diagnostics.REQUEST_DIAGNOSTICS" -p "com.example.meteodenik"`):**
  ```text
  I WM-DiagnosticsWrkr: Enqueued work:
  I WM-DiagnosticsWrkr:  Id                                    Class Name                                        Job Id  State     Unique Name            Tags
  I WM-DiagnosticsWrkr: 30329899-8461-4ce0-b0e3-ea35db23f7c9  com.example.meteodenik.prace.HistorieWorker       2       ENQUEUED  historie-aktualizace   com.example.meteodenik.prace.HistorieWorker,meteo
  ```

---

## 3. Doplnění screenshotu z Android Studia (Background Task Inspector)

Screenshot samotného okna **App Inspection › Background Task Inspector › Task Details** v Android Studiu nejde pořídit z terminálu nad emulátorem — před odevzdáním stačí:
1. V Android Studiu spustit aplikaci v režimu `debug` na emulátoru a klepnout na **Naplánovat historii**.
2. Otevřít **View › Tool Windows › App Inspection**, vybrat proces `com.example.meteodenik` a přepnout na kartu **Background Task Inspector**.
3. Kliknout na řádek `HistorieWorker` a uložit snímek pravého panelu **Task Details** (viditelné `Enqueued`, značka `meteo`, podmínky `Network must be connected` + `Requires battery not low`) například jako `docs/lekce-09-inspector.png`.

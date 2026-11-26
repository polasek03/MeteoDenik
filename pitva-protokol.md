# Cvičení 4.1 — Dekompilační protokol

Analyzovaný soubor: `app/src/main/java/com/example/meteodenik/cv04/pitva/Pitva.kt` (balíček `com.example.meteodenik.cv04.pitva`).

## Tabulka generovaných členů

| Co jsem napsal | Jak se jmenuje generovaný člen (přesný podpis) | Kolik řádků bych psal v Javě ručně |
| --- | --- | --- |
| `data class Zapis(val mesto: String, val teplota: Double, val poznamka: String = "")` | `public final class Zapis` — konstruktory: `public Zapis(String, double, String)`, `public Zapis(String, double, String, int, DefaultConstructorMarker)`; metody: `getMesto()`, `getTeplota()`, `getPoznamka()`, `component1()`, `component2()`, `component3()`, `copy(String, double, String)`, `copy$default(Zapis, String, double, String, int, Object)`, `toString()`, `hashCode()`, `equals(Object)` | ~70 řádků |
| `object Prevody { const val ABSOLUTNI_NULA = -273.15; fun naFahrenheita(...) }` | `public final class Prevody` — `public static final Prevody INSTANCE`, `public static final double ABSOLUTNI_NULA`, `private Prevody()`, `public final double naFahrenheita(double)` | ~12 řádků |
| `fun Double.zaokrouhlenoNaDesetiny(): Double` | `public static final double zaokrouhlenoNaDesetiny(double)` ve třídě `PitvaKt` | ~5 řádků |
| `fun prumer(zapisy: List<Zapis>, vyber: (Zapis) -> Double): Double` | `public static final double prumer(java.util.List<Zapis>, kotlin.jvm.functions.Function1<? super Zapis, java.lang.Double>)` ve třídě `PitvaKt` | ~15 řádků |
| `suspend fun nactiPoZdrzeni(zapisy: List<Zapis>): List<Zapis>` | `public static final java.lang.Object nactiPoZdrzeni(java.util.List<Zapis>, kotlin.coroutines.Continuation<? super java.util.List<Zapis>>)` ve třídě `PitvaKt` + stavová třída `PitvaKt$nactiPoZdrzeni$1 extends ContinuationImpl` (`label`, `L$0`, `result`, `invokeSuspend(Object)`) | ~70 řádků |

## Odpovědi na otázky

1. **Kolik metod má dekompilovaná třída `Zapis` a které z nich nemají ve zdrojovém kódu Kotlinu ani náznak?**
   Dekompilovaná třída `Zapis` má **11 metod** (a k tomu zvlášť **2 konstruktory**). K trojici getterů odpovídajících vlastnostem (`getMesto()`, `getTeplota()`, `getPoznamka()`) přidává kompilátor dalších **8 metod**, které v kotlinovém zápisu nejsou vůbec vidět: `component1()`, `component2()`, `component3()`, `copy(...)`, `copy$default(...)`, `toString()`, `hashCode()` a `equals(Object)`.

2. **Proč má `Zapis` v dekompilované podobě konstruktor navíc — ten s parametry `int` a `DefaultConstructorMarker`? S čím to souvisí v kotlinovém zdrojáku?**
   Souvisí to s výchozí hodnotou `val poznamka: String = ""`, protože JVM na úrovni bajtkódu výchozí hodnoty parametrů nepodporuje. Kompilátor proto vygeneruje pomocný syntetický konstruktor, který v parametru `int` dostane bitovou masku říkající, které argumenty volající vynechal a mají se doplnit výchozí hodnotou. Parametr `DefaultConstructorMarker` pak slouží k odlišení signatury od běžných konstruktorů, aby nedošlo ke kolizi přetížení.

3. **Jaký je první parametr metody `zaokrouhlenoNaDesetiny` a co z toho plyne pro to, jestli je funkce polymorfní?**
   Metoda `zaokrouhlenoNaDesetiny` se přeloží do třídy `PitvaKt` jako `public static final double zaokrouhlenoNaDesetiny(double)` a jejím prvním parametrem je samotná hodnota přijímače typu `double` (v dekompilátu pojmenovaná `$this$zaokrouhlenoNaDesetiny`). Protože jde o statickou metodu, o tom, která funkce se zavolá, rozhoduje kompilátor už při překladu podle deklarovaného typu proměnné (statický dispatch). Rozšiřující funkce proto není polymorfní a nelze ji přepsat přes virtuální tabulku podle skutečného typu za běhu.

4. **Jaký typ má druhý parametr funkce `prumer` a co to prozrazuje o tom, jak JVM reprezentuje funkci jako hodnotu?**
   Druhý parametr má typ `kotlin.jvm.functions.Function1` (konkrétně `Function1<? super Zapis, java.lang.Double>`) a uvnitř smyčky se na něm volá metoda `invoke(Object)`. Protože JVM nemá funkci jako samostatný datový typ, zabalí kompilátor předanou lambdu do objektu implementujícího rozhraní `Function1`. Práce s funkcí jako s hodnotou tedy na JVM probíhá přes běžnou referenci na objekt a volání jeho metody `invoke`.

5. **Co se stalo s návratovým typem funkce `nactiPoZdrzeni` a proč se v ní objevil `switch`?**
   Návratový typ se změnil z `List<Zapis>` na `java.lang.Object` a přibyl skrytý parametr `Continuation`, protože funkce musí umět vrátit buď hotový seznam, nebo speciální značku `COROUTINE_SUSPENDED` při pozastavení. Kompilátor funkci přemění na stavový automat řízený polem `label` a přepínačem `switch` (v bajtkódu `tableswitch`), aby po dokončení `delay(50)` mohla pokračovat přesně od místa pozastavení bez blokování vlákna.

# Лаборатори №12 — Загварт суурилсан тест ба мини model checker

**Оюутан:** Я. Төгөлдөр  
**Оюутны код:** B242270806

## Орчны мэдээлэл

`java -version`:

```text
openjdk version "21.0.13.1" 2026-11-17 LTS
OpenJDK Runtime Environment Microsoft-16059585 (build 21.0.13.1+2-LTS)
OpenJDK 64-Bit Server VM Microsoft-16059585 (build 21.0.13.1+2-LTS, mixed mode, sharing)
```

`mvn -version`:

```text
Apache Maven 3.9.9 (8e8579a9e76f7d015ee5ec7bfcdc97d260186937)
Maven home: C:\Program Files\JetBrains\IntelliJ IDEA 2025.2.5\plugins\maven\lib\maven3
Java version: 21.0.13.1, vendor: Microsoft, runtime: C:\Program Files\Microsoft\jdk-21.0.13.102-hotspot
Default locale: en_US, platform encoding: UTF-8
OS name: "windows 11", version: "10.0", arch: "amd64", family: "windows"
```

## A. FSM загвар

```mermaid
stateDiagram-v2
    [*] --> IDLE : new GumballMachine(n) [n > 0]
    [*] --> SOLD_OUT : new GumballMachine(n) [n == 0]

    IDLE --> READY : insertCoin / hasCoin=true, return true
    IDLE --> IDLE : ejectCoin / return false
    IDLE --> IDLE : turnCrank / return false
    IDLE --> IDLE : refill(n) [n > 0] / gumballs += n, return true

    READY --> READY : insertCoin / илүү зоосыг буцаана, return false
    READY --> IDLE : ejectCoin / hasCoin=false, return true
    READY --> IDLE : turnCrank [gumballs > 1] / бохь гаргана, hasCoin=false
    READY --> SOLD_OUT : turnCrank [gumballs == 1] / сүүлийн бохь гаргана
    READY --> READY : refill(n) [n > 0] / gumballs += n, return true

    SOLD_OUT --> SOLD_OUT : insertCoin / зоосыг буцаана, return false
    SOLD_OUT --> SOLD_OUT : ejectCoin / return false
    SOLD_OUT --> SOLD_OUT : turnCrank / return false
    SOLD_OUT --> IDLE : refill(n) [n > 0] / gumballs += n, return true

    note right of IDLE
        refill(n) [n <= 0] нь бүх төлөвт
        false буцааж, төлөвийг өөрчлөхгүй.
    end note
```

Диаграмд үндсэн 13 шилжилт, байгуулагчийн 2 эхлэл, мөн `refill(n <= 0)`-ийн
үл тоомсорлогдох тохиолдлыг тэмдэглэв. `READY + turnCrank` нь үлдэгдлийн guard-аас
хамаарч `IDLE` эсвэл `SOLD_OUT` руу очих хоёр тусдаа шилжилт болно.

## B. Шилжилтийн 100% хамралттай тест

| № | Эх төлөв | Event | Guard | Очих төлөв | Тестийн нэр |
|---:|---|---|---|---|---|
| 1 | `[*]` | `new GumballMachine(n)` | `n > 0` | `IDLE` | `constructorWithPositiveGumballsStartsInIdle` |
| 2 | `[*]` | `new GumballMachine(n)` | `n == 0` | `SOLD_OUT` | `constructorWithZeroGumballsStartsSoldOut` |
| 3 | `IDLE` | `insertCoin` | — | `READY` | `idleInsertCoinMovesToReady` |
| 4 | `IDLE` | `ejectCoin` | — | `IDLE` | `idleEjectCoinStaysIdle` |
| 5 | `IDLE` | `turnCrank` | — | `IDLE` | `idleTurnCrankStaysIdle` |
| 6 | `IDLE` | `refill(n)` | `n > 0` | `IDLE` | `idleRefillStaysIdleAndAddsGumballs` |
| 7 | `READY` | `insertCoin` | — | `READY` | `readyInsertCoinStaysReadyAndRejectsExtraCoin` |
| 8 | `READY` | `ejectCoin` | — | `IDLE` | `readyEjectCoinMovesToIdle` |
| 9 | `READY` | `turnCrank` | `gumballs > 1` | `IDLE` | `readyTurnCrankWithMoreThanOneGumballMovesToIdle` |
| 10 | `READY` | `turnCrank` | `gumballs == 1` | `SOLD_OUT` | `readyTurnCrankWithLastGumballMovesToSoldOut` |
| 11 | `READY` | `refill(n)` | `n > 0` | `READY` | `readyRefillStaysReadyAndAddsGumballs` |
| 12 | `SOLD_OUT` | `insertCoin` | — | `SOLD_OUT` | `soldOutInsertCoinStaysSoldOut` |
| 13 | `SOLD_OUT` | `ejectCoin` | — | `SOLD_OUT` | `soldOutEjectCoinStaysSoldOut` |
| 14 | `SOLD_OUT` | `turnCrank` | — | `SOLD_OUT` | `soldOutTurnCrankStaysSoldOut` |
| 15 | `SOLD_OUT` | `refill(n)` | `n > 0` | `IDLE` | `soldOutRefillMovesToIdle` |
| Нэмэлт | Бүх төлөв | `refill(n)` | `n <= 0` | Өөрчлөлтгүй | `nonPositiveRefillIsIgnoredInEveryState` |

`results/mvn-test-B.txt`-д **Tests run: 16, Failures: 0, Errors: 0, Skipped: 0**,
`BUILD SUCCESS` гарсан. Энэ нь загварт бичсэн 13 үндсэн шилжилт, хоёр эхлэл болон
хүчингүй `refill`-ийн жишээнүүд сонгосон oracle-уудын дагуу ажилласныг батална.
Гэхдээ зөвхөн тус тусын шилжилтийг шалгасан тул бүх боломжит event-ийн дараалал дээр
I1–I3 инвариант үргэлж хадгалагдана гэдгийг баталж чадахгүй.

## C. Мини bounded model checker

`ExplorerTest` нь `insertCoin`, `ejectCoin`, `turnCrank`, `refill(2)` гэсэн дөрвөн
event-ийн 0–5 урттай бүх дарааллыг эхний бохь `0`, `1`, `3` байх гурван
тохиолдол бүр дээр iterative deepening дарааллаар ажиллуулсан. Иймээс
`3 × (4^0 + 4^1 + ... + 4^5) = 4095` гүйцэтгэлийг шалгав.

Алдаатай starter дээрх `results/checker-bug.txt`-ийн гол үр дүн:

```text
Checked sequences: 4095
Violating sequences: 196
Shortest counterexample: initialGumballs=1, events=[INSERT_COIN, TURN_CRANK], violated=I3: hasCoin <=> state == READY
Tests run: 1, Failures: 1, Errors: 0, Skipped: 0
BUILD FAILURE
```

Хамгийн богино сөрөг жишээ нь нэг бохьтой машинаас эхлээд `insertCoin → turnCrank`
хийх дараалал байв. Сүүлийн бохь гарсны дараа төлөв `SOLD_OUT` болсон ч `hasCoin=true`
хэвээр үлдсэн тул I3 зөрчигдсөн. B хэсгийн `readyTurnCrankWithLastGumballMovesToSoldOut`
тест очих төлөв, үлдэгдэл, `dispensed`-ийг шалгасан боловч `hasCoin`-ийг oracle-доо
оруулаагүй учраас энэ алдааг алдсан; checker харин бүх дарааллын дараа I1–I3-ыг
нэгэн ижил байдлаар шалгасан тул илрүүлсэн.

## D. Регресс тест, засвар ба дахин баталгаажуулалт

Сөрөг жишээг `counterexampleLastGumballClearsCoin` регресс тест болгож нэмээд кодыг
засахаас өмнө ажиллуулахад `results/mvn-test-regression-red.txt`-д
**Tests run: 17, Failures: 1**, `BUILD FAILURE` гарсан. Унасан assertion нь
`expected: <false> but was: <true>` буюу `SOLD_OUT` төлөвт зоос үлдсэнийг шууд батлав.

Засварын diff:

```diff
 if (gumballs > 0) {
     hasCoin = false;
     state = State.IDLE;
 } else {
+    hasCoin = false;
     state = State.SOLD_OUT;
 }
```

Засварын дараах `results/checker-clean.txt`:

```text
Checked sequences: 4095
Violating sequences: 0
Shortest counterexample: none
Tests run: 1, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

Эцсийн `results/mvn-test-final.txt`-д GumballMachine-ийн 17 тест, Explorer-ийн нэг
тест буюу нийт **Tests run: 18, Failures: 0, Errors: 0, Skipped: 0**, `BUILD SUCCESS`
гарсан. Энэ нь сонгосон гурван эхлэл, дөрвөн event, хамгийн ихдээ таван алхмын хүрээнд
I1–I3 зөрчөөгүйг батална. Харин гүн 5-аас урт дараалал, өөр эхний үлдэгдэл,
`refill(2)`-оос өөр параметр болон шалгаагүй шинж чанарыг хамрахгүй тул “программ
алдаагүй” гэсэн хязгааргүй ерөнхий баталгаа биш.

## Дүгнэлт

FSM загвар нь системийн төлөв, event, guard бүрийг ил болгож, 13 шилжилт болон хоёр эхлэлээс тусдаа тест системтэй гаргахад тусалсан.
Шилжилтийн тестүүд сонгосон оролт бүрийн буцаах утга, очих төлөв, өгөгдлийн өөрчлөлтийг ойлгомжтой шалгасан ч oracle-д ороогүй `hasCoin` алдааг анзаараагүй.
Инвариант шалгалт нь нэг шилжилтийн жишээнээс илүү өргөн хүрээгээр бүх 4095 богино дараалалд I1–I3-ыг ижил дүрмээр тулгасан.
Ингэснээр хамгийн богино `initial=1; insertCoin → turnCrank` сөрөг жишээ гарч, алдааг давтах регресс тестийг яг таг бичих боломжтой болсон.
Засварын дараа шилжилтийн тест, регресс тест, checker гурвуулаа ногоон болсон нь жишээнд суурилсан тест ба шинж чанарт суурилсан шалгалт бие биеэ нөхдөгийг харуулав.
Гэхдээ bounded checker зөвхөн сонгосон эхлэл, event, параметр, гүн дотор бүрэн тул түүний ногоон үр дүн хязгааргүй баталгаа биш.
TLA+ шиг формал хэрэгсэл нь энэ лабын FSM, боломжит дарааллын хайлт, инвариант шалгалтыг илүү том төлөвийн орон зай болон concurrency-д системтэйгээр өргөтгөж, гараар бичсэн explorer-ийн ажлыг ерөнхий болгоно.


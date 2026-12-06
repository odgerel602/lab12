# Лаборатори №12 — Загварт суурилсан тест ба мини model checker

**Овог нэр:** С.Одгэрэл  
**Оюутны код:** B232270099

## Орчны хувилбар

```text
> java -version
openjdk version "17.0.21.0.2" 2026-10-22 LTS
OpenJDK Runtime Environment Microsoft-15779939 (build 17.0.21.0.2+1-LTS)
OpenJDK 64-Bit Server VM Microsoft-15779939 (build 17.0.21.0.2+1-LTS, mixed mode, sharing)

> mvn -version
Apache Maven 3.9.16 (2bdd9fddda4b155ebf8000e807eb73fd829a51d5)
Maven home: C:\Users\Surface\Downloads\apache-maven-3.9.16-bin\apache-maven-3.9.16
Java version: 17.0.21.0.2, vendor: Microsoft, runtime: C:\Program Files\Microsoft\jdk-17.0.21.21-hotspot
Default locale: en_US, platform encoding: Cp1252
OS name: "windows 11", version: "10.0", arch: "amd64", family: "windows"
```

## A. Mermaid FSM

```mermaid
stateDiagram-v2
    [*] --> IDLE : new GumballMachine(n) [n > 0]
    [*] --> SOLD_OUT : new GumballMachine(n) [n == 0]

    IDLE --> READY : insertCoin [ ] / hasCoin=true
    IDLE --> IDLE : ejectCoin [ ] / false
    IDLE --> IDLE : turnCrank [ ] / false
    IDLE --> IDLE : refill(n) [n > 0] / true

    READY --> READY : insertCoin [ ] / false
    READY --> IDLE : ejectCoin [ ] / true
    READY --> IDLE : turnCrank [gumballs > 1] / бохь гаргана
    READY --> SOLD_OUT : turnCrank [gumballs == 1] / бохь гаргана
    READY --> READY : refill(n) [n > 0] / true

    SOLD_OUT --> SOLD_OUT : insertCoin [ ] / false
    SOLD_OUT --> SOLD_OUT : ejectCoin [ ] / false
    SOLD_OUT --> SOLD_OUT : turnCrank [ ] / false
    SOLD_OUT --> IDLE : refill(n) [n > 0] / true
```

## B. Шилжилтийн хамралт

| № | Эх төлөв | Event | Guard | Очих төлөв | Тестийн нэр |
|---|---|---|---|---|---|
| 0 | — | constructor(n>0) | n > 0 | IDLE | `initialPositiveGumballsStartsIdle` |
| 1 | — | constructor(n=0) | n == 0 | SOLD_OUT | `initialZeroGumballsStartsSoldOut` |
| 2 | IDLE | insertCoin | — | READY | `idleInsertCoinMovesToReady` |
| 3 | IDLE | ejectCoin | — | IDLE (өөрчлөлтгүй) | `idleEjectCoinIsRejected` |
| 4 | IDLE | turnCrank | — | IDLE (өөрчлөлтгүй) | `idleTurnCrankIsRejected` |
| 5 | IDLE | refill(n) | n > 0; n <= 0 нь өөрчлөлтгүй | IDLE / өөрчлөлтгүй | `idleRefillPositiveAddsGumballsAndStaysIdle`, `refillNonPositiveIsRejectedWithoutChange` |
| 6 | READY | insertCoin | — | READY (нэмэлт зоос буцаана) | `readyInsertCoinRejectsExtraCoin` |
| 7 | READY | ejectCoin | — | IDLE | `readyEjectCoinMovesToIdle` |
| 8 | READY | turnCrank | gumballs > 1 | IDLE | `readyTurnCrankWithGumballsRemainingMovesToIdle` |
| 9 | READY | turnCrank | gumballs == 1 | SOLD_OUT | `readyTurnCrankWithLastGumballMovesToSoldOut` |
| 10 | READY | refill(n) | n > 0 | READY | `readyRefillPositiveAddsGumballsAndStaysReady` |
| 11 | SOLD_OUT | insertCoin | — | SOLD_OUT (зоос буцаана) | `soldOutInsertCoinRejectsCoin` |
| 12 | SOLD_OUT | ejectCoin | — | SOLD_OUT (өөрчлөлтгүй) | `soldOutEjectCoinIsRejected` |
| 13 | SOLD_OUT | turnCrank | — | SOLD_OUT (өөрчлөлтгүй) | `soldOutTurnCrankIsRejected` |
| 14 | SOLD_OUT | refill(n) | n > 0 | IDLE | `soldOutRefillPositiveMovesToIdle` |

B хэсгийн GumballMachineTest-ийг ажиллуулсан үр дүн (`results/mvn-test-B.txt`): **Tests run: 16, Failures: 1, Errors: 0, Skipped: 0** (15 мөр, 5-р мөрөнд 2 тест). D1-д регресс тест нэмэгдсэний дараа GumballMachineTest **17 тест** болсон.

### Юуг баталгаажуулсан бэ?

Хүснэгтэд нийт 15 мөр байгаа бөгөөд үүнээс 2 нь бүтээгч (constructor), үлдсэн 13 нь төлөв хоорондын шилжилтийг шалгана. Мөр бүр дор хаяж нэг тесттэй. Харин 5-р мөрөнд хоёр өөр нөхцөл шалгасан учраас нийт 16 тест болж байна.

Тест бүр үйлдэл хийсний дараа дараах зүйлсийг шалгадаг:

- Машины шинэ төлөв зөв эсэх
- Буцаах утга (true эсвэл false) зөв эсэх
- Бохьны үлдсэн тоо зөв эсэх
- Гаргасан бохьны тоо зөв эсэх
- Зоос байгаа эсэх (hasCoin)

### Юуг баталгаажуулаагүй вэ?

Эдгээр тестүүд нь тус тусдаа үйлдлүүдийг шалгаж байгаа боловч олон үйлдэл дараалан хийх үед гарч болох алдааг бүрэн шалгаж чадаагүй. Өөрөөр хэлбэл, өмнөх үйлдлийн дараа үлдсэн төлөвөөс шалтгаалж дараагийн алхамд гарах алдааг системтэйгээр шалгаагүй.

Жишээ нь, машин эхэндээ 1 бохьтой байхад дараах үйлдлүүдийг дарааллаар хийе:

`INSERT_COIN → TURN_CRANK → REFILL_2 → TURN_CRANK`

Эхний удаа бариул эргүүлсний дараа машин SOLD_OUT болсон ч hasCoin утга true хэвээр үлддэг (I3 зөрчил 2-р алхамд аль хэдийн гарна). Дараа нь бохь нэмэхэд машин IDLE төлөвт шилжсэн ч зоосны мэдээлэл хэвээр үлддэг. Өөрөөр хэлбэл машин IDLE төлөвт байхдаа дотроо зоос байгаа гэж үздэг. Сүүлийн TURN_CRANK нь IDLE-д зөв татгалзагдах (false) боловч I3 зөрчил хэвээр байна.

Энэ алдааг B хэсгийн 9-р мөрийн тест (`readyTurnCrankWithLastGumballMovesToSoldOut`) барьсан. Гэхдээ тэр тест TURN_CRANK-ийн дараа hasCoin-г шалгадаг байсан учраас л барьсан — тэр нэг assert байгаагүй бол алдаа илрэхгүй өнгөрөх байсан. Мөн REFILL хийсний дараа зоос IDLE төлөв рүү «дамжиж» үлдэх тохиолдлыг шалгах тест B-д байхгүй. C хэсгийн шалгагч харин алхам бүрийн дараа I1–I3-г шалгадаг тул энэ жишээг results/checker-bug.txt файлд I3 зөрчил байдлаар бүртгэсэн (`REFILL_2 -> TURN_CRANK` агуулсан 11 зөрчилтэй дараалал байна).

Мөн анхны утгуудын хувьд дараах зүйлсийг бүрэн шалгаагүй байна. B хэсгийн тестүүдэд эхний бохь 0, 1, 3, дүүргэлт (refill) −2, 0, 2 гэсэн цөөн утга ашигласан. Тиймээс дараах нөхцөлүүд шалгалтад хамрагдаагүй:

- Эхний бохь 2 гэсэн утга
- 100 болон Integer.MAX_VALUE зэрэг их утгууд
- 1, 3 болон их тоогоор дүүргэх (refill) тохиолдлууд

C хэсгийн шалгагч ч мөн адил зөвхөн [0, 1, 3] гэсэн утгууд болон REFILL_2 үйлдлийг ашигласан байна. Иймээс бусад утга болон дүүргэлтийн нөхцөлүүдэд алдаа байгаа эсэхийг бүрэн баталгаажуулж чадаагүй.

Ерөнхийдөө: B хэсгийн тестүүд үндсэн үйлдлүүд болон төлөвийн шилжилтүүдийг шалгаж чадсан ч олон үйлдлийн дараалал, өмнөх төлөвөөс хамаарах алдаа, мөн том болон өөр төрлийн анхны утгуудыг хангалттай хамарч чадаагүй.

`results/mvn-test-B.txt`-д нэг улаан regression байна: `readyTurnCrankWithLastGumballMovesToSoldOut` тестийн `assertFalse(machine.hasCoin())` assert дээр hasCoin нь `true` гэсэн алдаатай утгыг барьсан.

## C. Мини bounded model checker

`ExplorerTest` нь гүн 0–5 хүртэл 4 үйл явдлын бүх дарааллыг iterative deepening-ээр, эхлэх бохь `[0, 1, 3]` утгуудаар шалгадаг.

`results/checker-bug.txt`-ийн тодорхой үр дүн:

- Шалгасан гүйцэтгэл: **4095**
- Зөрчилтэй дараалал: **196**
- Хамгийн богино сөрөг жишээ:
  - Эхний бохь: `1`
  - Гүн: `2`
  - Дараалал: `INSERT_COIN -> TURN_CRANK`
  - Зөрчил: `I3`
  - Үр дүн: бохь дууссан боловч `SOLD_OUT` төлөвтэй `hasCoin == true` үлдсэн.

Iterative deepening нь гүн 0, 1, 2, ... гэж дарааллаар шалгадаг тул хамгийн түрүүнд олдсон зөрчил нь хамгийн богино сөрөг жишээ байх баталгаатай (энд гүн 2). Энэ сөрөг жишээнээс харахад алдаа нь `turnCrank` сүүлийн бохийг гаргаад `SOLD_OUT` руу шилжихдээ `hasCoin` талбарыг цэвэрлэхгүй байгаа явдал юм.

**B хэсэг энэ алдааг барьсан уу?** Тийм. `readyTurnCrankWithLastGumballMovesToSoldOut` тест (9-р мөр) нь яг `INSERT_COIN -> TURN_CRANK` (эхний бохь 1) дарааллыг хийдэг бөгөөд `assertFalse(machine.hasCoin())` дээр `expected: <false> but was: <true>` гэж унасан. Энэ нь checker-ийн олсон хамгийн богино сөрөг жишээтэй яг ижил. Гэхдээ B тест үүнийг зөвхөн тэр шилжилтийн дараа `hasCoin`-ийг шалгахаар бичсэн тул барьсан; checker харин 196 зөрчилтэй дарааллыг бүгдийг нь олж, алдаа өөр урт дараалалд ч гарч байгааг харуулсан.

## D. Алдаа засах ба дахин баталгаажуулах

`turnCrank()` бохь үлдэгдэл 0 болсны дараа `state`-ийг `SOLD_OUT` болгож байсан боловч `hasCoin` талбарыг цэвэрлээгүй нь нууц алдаа байв.

Засварын өмнө `soldOutAfterLastCrankClearsInsertedCoin` регресс тест болон өмнөх `readyTurnCrankWithLastGumballMovesToSoldOut` тестийг хамруулж улаан болсон; `results/mvn-test-regression-red.txt`-д **17 тест, 2 failure** бүртгэгдсэн.

Эцэст нь `turnCrank()`-ийн `gumballs == 0` салбарт `hasCoin = false` нэмэгдэв. Энэ нь D2 засварын зөвхөн `src/main` өөрчлөлт бөгөөд D1-д засварын өмнөх улаан тест тусдаа commit хийгдсэн.

Засварын дараах бодит үр дүн:

- `results/checker-clean.txt` (ExplorerTest): **Шалгасан дараалал нийт: 4095, Зөрчилтэй дараалал: 0**, `Tests run: 1, Failures: 0, Errors: 0` — BUILD SUCCESS.
- `results/mvn-test-final.txt` (`mvn clean test`): ExplorerTest **1** тест + GumballMachineTest **17** тест = **Tests run: 18, Failures: 0, Errors: 0, Skipped: 0** — BUILD SUCCESS. Өмнө улаан байсан `readyTurnCrankWithLastGumballMovesToSoldOut` ба `soldOutAfterLastCrankClearsInsertedCoin` хоёулаа ногоон болсон.

**Diff:** `GumballMachine.java`-ийн `else` блокид зөвхөн `hasCoin = false;` мөр нэмэгдсэн.

### Гүн 5-д хязгаарлагдсан баталгаа

`гүн 5-д зөрчилгүй` дүгнэлт нь машинд бодитойгоор үзсэн event set, 3 эхний бохь утга, 0–5 хүртэлх sequence бүрт инвариант зөрчихгүй гэдгийг батална. Энэ нь бүх боломжит бохь утга, өөр event set, илүү урт sequence, эсвэл бусад I4 нэмэлт шинэлэг инвариантыг бүхэлд нь батлахгүй. Тиймээс bounded proof болон formal exhaustive proof биш; зөвхөн тодорхой хязгаарын дотор төгсгөлтэй model checking баталгаа юм.

### AI өсгөлт

**AI ашиглалтын тодруулга:** Эхний хувилбарын код, тест, commit-уудыг GitHub Copilot agent ашиглан хийсэн (тиймээс commit-ууд «Copilot» нэртэй). Дахин илгээлтийн README засварыг Claude-ын тусламжтай хийж, бүх тоог `results/` доторх файлуудтай тулгаж шалгасан.

Лабын эхэнд AI туслахад FSM болон инвариант саналгуулаад өөрийн тайлбартай тулгалсан. AI-ийн дүгнэлтээр нэмэлт зөрчдөхүйц тохиолдлын шинэ утгатай инвариант гараагүй: I1 бохь сөрөг болохгүй, I2 SOLD_OUT-г бохь дуусахтай уялдуулах, I3 зоосны төлөвийг READY-тэй уялдуулах нь машины чухал нөхцөлүүд хэвээр байлаа. Нэмэлт утга олсон өөр шинжээр `dispensed >= 0` үүсч болох боловч энэ лабын тодорхой I1-I3 төгсгөлийн шинэ зүйл биш бөгөөд чухал системийн condition биш.

## Дүгнэлт

**Загварт суурилсан тест (B)** нь FSM диаграмын сум бүрийг нэг тесттэй холбож, 2 эхлэл + 13 шилжилтийн 100% хамралтыг хангасан. Энэ арга нь шилжилт бүрийн очих төлөв, буцаах утгыг тодорхой шалгахад хүчтэй, гэхдээ олон event-ийн хослолыг шалгадаггүй.

**Bounded model checker (C)** нь 4 event-ийн 0–5 урттай бүх дарааллыг 3 эхний утгаар (нийт 4095 гүйцэтгэл) автоматаар үүсгэж, алхам бүрийн дараа I1–I3-ийг шалгасан. Алдаатай кодонд 196 зөрчил олж, хамгийн богино сөрөг жишээ `INSERT_COIN -> TURN_CRANK`-ийг (гүн 2, I3) гаргасан.

**Хоёр арга ижил алдааг барьсан:** B-ийн 9-р мөрийн тест `hasCoin` үлдсэнийг нэг шилжилт дээр барьсан бол C нь тэр алдаа ямар ч урт дараалалд гарч болохыг харуулсан. D хэсэгт `hasCoin = false` нэг мөр нэмснээр checker 4095/0, `mvn clean test` 18/18 ногоон болсон.

**Хязгаарлалт:** «Гүн 5 хүртэл зөрчилгүй» гэдэг нь зөвхөн тэр хязгаар доторх баталгаа бөгөөд formal proof биш.

**TLA+ лаб энэ лабын аль хэсгийг томсгох вэ?** C хэсгийг (мини model checker). Бидний checker event-ийн *дараалал*-ыг гүн 5 хүртэл тоолж, ижил төлөвт хүрсэн дарааллыг давхар шалгадаг. TLA+/TLC харин *төлөв* (state, gumballs, hasCoin)-ийг хадгалж, хүрч болох бүх төлөвийг гүний хязгааргүйгээр бүрэн шалгана. I1–I3 нь TLA+-д `INVARIANT` болж, `refill` төлөвийн орон зайг хязгааргүй болгодог тул `MaxGumballs` гэх `CONSTANT`-аар хязгаарлана. Мөн TLA+ нь fairness нөхцөлтэйгээр (жишээ нь `WF_vars(TurnCrank)`) «READY төлөвөөс эцэст нь IDLE эсвэл SOLD_OUT руу шилжинэ» гэх мэт temporal (liveness) шинж чанарыг шалгаж чадна — бидний Java checker зөвхөн инвариант шалгадаг тул үүнийг хийж чадахгүй.

# Лаборатори №12 — Загварт суурилсан тест ба мини model checker

**Овог нэр:** С.Одгэрэл  
**Оюутны код:** B232270099

## Орчны хувилбар

```text
openjdk version "17.0.21.0.2" 2026-10-22 LTS
OpenJDK Runtime Environment Microsoft-15779939 (build 17.0.21.0.2+1-LTS)
OpenJDK 64-Bit Server VM Microsoft-15779939 (build 17.0.21.21-hotspot)
Microsoft
Apache Maven 3.9.16 (b2dd9fddc1ac...)
Maven home: C:\Users\Surface\Downloads\apache-maven-3.9.16-bin\apache-maven-3.9.16
Java version: 17.0.21.0.2, vendor: Microsoft, runtime: C:\Program Files\Microsoft\jdk-17.0.21.21-hotspot
OS name: "windows 11"
```

> Дээрх java/mvn -version командын үнэн эх гаралт лабораторийн гүйцэтгэлийн тайланд бүрэн хадгалагдана.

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
    READY --> IDLE : turnCrank [gumballs > 1] / boхь гаргана
    READY --> SOLD_OUT : turnCrank [gumballs == 1] / boхь гаргана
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
| 5 | IDLE | refill(n) | n > 0 | IDLE | `idleRefillPositiveAddsGumballsAndStaysIdle` |
| 6 | READY | insertCoin | — | READY (нэмэлт зоос буцаана) | `readyInsertCoinRejectsExtraCoin` |
| 7 | READY | ejectCoin | — | IDLE | `readyEjectCoinMovesToIdle` |
| 8 | READY | turnCrank | gumballs > 1 | IDLE | `readyTurnCrankWithGumballsRemainingMovesToIdle` |
| 9 | READY | turnCrank | gumballs == 1 | SOLD_OUT | `readyTurnCrankWithLastGumballMovesToSoldOut` |
| 10 | READY | refill(n) | n > 0 | READY | `readyRefillPositiveAddsGumballsAndStaysReady` |
| 11 | SOLD_OUT | insertCoin | — | SOLD_OUT (зоос буцаана) | `soldOutInsertCoinRejectsCoin` |
| 12 | SOLD_OUT | ejectCoin | — | SOLD_OUT (өөрчлөлтгүй) | `soldOutEjectCoinIsRejected` |
| 13 | SOLD_OUT | turnCrank | — | SOLD_OUT (өөрчлөлтгүй) | `soldOutTurnCrankIsRejected` |
| 14 | SOLD_OUT | refill(n) | n > 0 | IDLE | `soldOutRefillPositiveMovesToIdle` |
| 15 | дурын | refill(n) | n <= 0 | өөрчлөлтгүй | `refillNonPositiveIsRejectedWithoutChange` |

16 тусдаа JUnit тест ажилласан: **16 тест, 1 failure, 0 error**.

**Юу батлав:** Бэлтгэл болон event-ийн шууд нөхцөлүүд, очих төлөв, буцаах утга, бохьны үлдэгдэл, dispensed тоог тусдаа шалгадаг.

**Юу батлахгүй:** Тестүүд тусдаа схемийн бүх төлөв-үйл явдалд хүрэхэд лойд; олон үйл явдлын нийлбэрийн бүх богино дараалал, мөн бүх инвариантын системтэй зөрчил тус бүрийг системтэйгээр сурталчилдаггүй.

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

Эхний зөрчил нь гүн 2-д үүсдэг тул DFS-ээс ялгаатайгаар iterative deepening ашигласан. Энэ хамгийн богино сөрөг жишээгэс харахад алдаа нь `turnCrank` бохь дуусах үед `hasCoin` талбарыг цэвэрлэхгүй байх явдал юм.

Хэсэг B аль цагт үүнийг **барьсан**: `readyTurnCrankWithLastGumballMovesToSoldOut` тестийн `assertFalse(machine.hasCoin())` нь яг энэ I3 зөрчлийг барьсан. Цөөн хэдэн богино дарааллыг хамрахад хязгаарлагдсан хэдий ч захиалгатай B тест нь шууд охирог тэр нөхцөлийг батлав.

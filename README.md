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

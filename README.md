# Lab12 — Загварт суурилсан тест (FSV)

**Оюутан:** Б. Аззаяа
**Оюутны код:** B242270803

## Орчин

```
Picked up JAVA_TOOL_OPTIONS: -Dstdout.encoding=UTF-8 -Dstderr.encoding=UTF-8
java version "27" 2026-09-15
Java(TM) SE Runtime Environment (build 27+35-2325)
Java HotSpot(TM) 64-Bit Server VM (build 27+35-2325, mixed mode, sharing)

Picked up JAVA_TOOL_OPTIONS: -Dstdout.encoding=UTF-8 -Dstderr.encoding=UTF-8
Apache Maven 3.10.2 (61b8bc355f4c4325463c22aa9afe4e7811a290f8)
Maven home: C:\Users\dell\AppData\Roaming\Code\User\globalStorage\pleiades.java-extension-pack-jdk\maven\latest
Java version: 27, vendor: Oracle Corporation, runtime: C:\Program Files\Java\jdk-27
Default locale: en_US, platform encoding: UTF-8, time zone: Asia/Ulaanbaatar
OS name: "windows 11", version: "10.0", arch: "amd64", family: "windows"
```

## Хэсэг A. FSM диаграм

```mermaid
stateDiagram-v2
    [*] --> IDLE : new GumballMachine(n) [n > 0]
    [*] --> SOLD_OUT : new GumballMachine(n) [n == 0]

    IDLE --> READY : insertCoin / hasCoin=true (true)
    IDLE --> IDLE : ejectCoin / үл тоомсорлоно (false)
    IDLE --> IDLE : turnCrank / үл тоомсорлоно (false)
    IDLE --> IDLE : refill(n>0) / gumballs += n (true)

    READY --> READY : insertCoin / илүү зоос буцаана (false)
    READY --> IDLE : ejectCoin / зоос буцаана (true)
    READY --> IDLE : turnCrank [gumballs > 1] / бохь гаргана (true)
    READY --> SOLD_OUT : turnCrank [gumballs == 1] / бохь гаргана (true)
    READY --> READY : refill(n>0) / gumballs += n (true)

    SOLD_OUT --> SOLD_OUT : insertCoin / зоос буцаана (false)
    SOLD_OUT --> SOLD_OUT : ejectCoin / үл тоомсорлоно (false)
    SOLD_OUT --> SOLD_OUT : turnCrank / үл тоомсорлоно (false)
    SOLD_OUT --> IDLE : refill(n>0) / gumballs += n (true)
```

`refill(n <= 0)` нь дурын төлөвт false буцааж юу ч өөрчлөхгүй (хүснэгтийн 14-р мөр).
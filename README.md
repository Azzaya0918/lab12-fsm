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

## Хэсэг B. Шилжилтийн хүснэгт ба тестүүд

| № | Эх төлөв | Event | Guard | Очих төлөв | Тестийн нэр |
|---|---|---|---|---|---|
| 0a | [*] | new(n) | n > 0 | IDLE | init_positive_goesIdle |
| 0b | [*] | new(n) | n == 0 | SOLD_OUT | init_zero_goesSoldOut |
| 1 | IDLE | insertCoin | – | READY | idle_insertCoin_goesReady |
| 2 | IDLE | ejectCoin | – | IDLE | idle_ejectCoin_ignored |
| 3 | IDLE | turnCrank | – | IDLE | idle_turnCrank_ignored |
| 4 | IDLE | refill(n>0) | n > 0 | IDLE | idle_refill_addsGumballsStaysIdle |
| 5 | READY | insertCoin | – | READY | ready_insertCoin_ignored |
| 6 | READY | ejectCoin | – | IDLE | ready_ejectCoin_goesIdle |
| 7 | READY | turnCrank | gumballs > 1 | IDLE | ready_turnCrank_gumballsGt1_goesIdle |
| 8 | READY | turnCrank | gumballs == 1 | SOLD_OUT | ready_turnCrank_lastGumball_goesSoldOut |
| 9 | READY | refill(n>0) | n > 0 | READY | ready_refill_addsGumballsStaysReady |
| 10 | SOLD_OUT | insertCoin | – | SOLD_OUT | soldOut_insertCoin_rejected |
| 11 | SOLD_OUT | ejectCoin | – | SOLD_OUT | soldOut_ejectCoin_ignored |
| 12 | SOLD_OUT | turnCrank | – | SOLD_OUT | soldOut_turnCrank_ignored |
| 13 | SOLD_OUT | refill(n>0) | n > 0 | IDLE | soldOut_refill_goesIdle |
| 14 | дурын | refill(n<=0) | n <= 0 | өөрчлөлтгүй | refill_nonPositive_rejectedNoChange |

### 2. Үр дүн

`results/mvn-test-B.txt` тайлангийн дагуу нийт **16** тест ажилласнаас **15** нь амжилттай тэнцэж, **1** нь унасан байна. Унасан тест нь `ready_turnCrank_lastGumball_goesSoldOut` бөгөөд `assertFalse(m.hasCoin())` нөхцөл дээр унажээ.

* **Баталгаажсан зүйлс:** Тэнцсэн 15 тест нь тус тусын шилжилтийн цэг дээрх төлөв, буцаах утга болон үлдэгдэл бохийн тоо спецификацийн шаардлагад нийцэж байгааг баталсан. Эдгээр тестээр дараах зүйлсийг шалгасан:
  * *[15 тестийн нэрсийг энд жагсааж нэмнэ]*
* **Баталгаажиж чадаагүй зүйлс:** Тест бүр нэг тодорхой эхлэл төлөвөөс ганц удаагийн шилжилтийг шалгадаг тул олон үйлдэл (`event`) дараалан өрнөх үед төлөв болон дотоод талбаруудын уялдаа зөрж болзошгүйг шууд баталж чадахгүй. `ready_turnCrank_lastGumball_goesSoldOut` тест дээр `assertFalse(m.hasCoin())` унасан нь сүүлийн бохийг гаргаж `SoldOut` төлөвт шилжих үед зоосны төлөв эсвэл холбогдох талбаруудын төлөвлөгдөөгүй зөрүү гарсан байж болохыг харуулж байна.

---

### Дүгнэлт

Нэгж тестүүд дан шилжилтийн түвшинд спецификацийн логикийн ихэнх хэсгийг зөв ажиллаж байгааг баталсан ч сүүлийн бохийн шилжилттэй холбоотой нэг доголдлыг илрүүллээ. Цаашид унасан `ready_turnCrank_lastGumball_goesSoldOut` тестийн шалтгааныг шинжилж засах бөгөөд олон шат дараалсан үйлдлийн дараалал шалгах тестүүдийг нэмж бичвэл төлөв ба талбаруудын зөрүүг илүү бүрэн илрүүлэх боломжтой.
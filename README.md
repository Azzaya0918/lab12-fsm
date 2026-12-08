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
  * * * **Эхлэл:** `init_positive_goesIdle` (n > 0 үед IDLE), `init_zero_goesSoldOut` (n == 0 үед SOLD_OUT)
  * **IDLE төлөв:** `idle_insertCoin_goesReady`, `idle_ejectCoin_ignored`, `idle_turnCrank_ignored`, `idle_refill_addsGumballsStaysIdle`
  * **READY төлөв:** `ready_insertCoin_ignored`, `ready_ejectCoin_goesIdle`, `ready_turnCrank_gumballsGt1_goesIdle`, `ready_refill_addsGumballsStaysReady`
  * **SOLD_OUT төлөв:** `soldOut_insertCoin_rejected`, `soldOut_ejectCoin_ignored`, `soldOut_turnCrank_ignored`, `soldOut_refill_goesIdle`
  * **Буруу оролт:** `refill_nonPositive_rejectedNoChange` (n <= 0 үед юу ч өөрчлөгдөхгүй)
*
* **Баталгаажиж чадаагүй зүйлс:** Тест бүр нэг тодорхой эхлэл төлөвөөс ганц удаагийн шилжилтийг шалгадаг тул олон үйлдэл (`event`) дараалан өрнөх үед төлөв болон дотоод талбаруудын уялдаа зөрж болзошгүйг шууд баталж чадахгүй. `ready_turnCrank_lastGumball_goesSoldOut` тест дээр `assertFalse(m.hasCoin())` унасан нь сүүлийн бохийг гаргаж `SoldOut` төлөвт шилжих үед зоосны төлөв эсвэл холбогдох талбаруудын төлөвлөгдөөгүй зөрүү гарсан байж болохыг харуулж байна.

---

### Дүгнэлт

Нэгж тестүүд дан шилжилтийн түвшинд спецификацийн логикийн ихэнх хэсгийг зөв ажиллаж байгааг баталсан ч сүүлийн бохийн шилжилттэй холбоотой нэг доголдлыг илрүүллээ. Цаашид унасан `ready_turnCrank_lastGumball_goesSoldOut` тестийн шалтгааныг шинжилж засах бөгөөд олон шат дараалсан үйлдлийн дараалал шалгах тестүүдийг нэмж бичвэл төлөв ба талбаруудын зөрүүг илүү бүрэн илрүүлэх боломжтой.

## Хэсэг C

Шалгагчаар (`results/checker-bug.txt` үр дүнгийн дагуу) нийт **4,095** үйлдлийн дарааллыг шалгахад **196** дараалал дээр зөрчил илэрлээ.

* **Хамгийн богино зөрчилтэй жишээ:** Эхний бохийн тоо `1` байхад `INSERT` хийж, дараа нь `CRANK` ажиллуулахад эцсийн төлөв `SOLD_OUT`, `hasCoin=true`, `gumballs=0` болж байна. Ингэснээр `I3` инвариант (`hasCoin` нь зөвхөн `READY` төлөвт л `true` байх ёстой) зөрчигдөж байгаа юм.
* ***Хэсэг B ба Хэсэг C-ийн харьцуулалт:** `B` хэсэг дэх `ready_turnCrank_lastGumball_goesSoldOut` тест энэ төрлийн доголдлыг илрүүлсэн нь голчлон тестийг бичсэн хүн `hasCoin`-ий утгыг тусгайлан шалгах `assert` бичсэнтэй холбоотой. Хэрэв уг `hasCoin` шалгалт байгаагүй бол сүүлийн бохь дуусаж `SOLD_OUT` төлөвт шилжсэн эсэх зэрэг зөвхөн төлөв эсвэл үлдэгдэл бохийн тоонд төвлөрсөн шалгалтууд амжилттай болж, `B` хэсгийн 16 тест бүгд ногоон гарах байв. Нэгж тестүүд тусдаа ганц шилжилтийг заасан цэгт нь шалгадаг бол шалгагч (`checker`) нь олон дарааллын төгсгөл бүрд ерөнхий инвариант нөхцөлүүдийг автоматаар нягталдаг тул далд үлдэх байсан төлөв-талбарын зөрүүг илүү өргөн хүрээнд барьж чадаж байна.

## Хэсэг D. Засвар

### D.1 Алдааны шалтгаан

Алдаа `GumballMachine.turnCrank()` метод дотор байсан. Метод нэг бохь гаргаад, `gumballs`-ийг
нэгээр хасаж, `dispensed`-ийг нэгээр нэмдэг. Харин зоосны тэмдэг `hasCoin = false`-ийг зөвхөн
`if (gumballs > 0)` салбарт цэвэрлэж байсан. Тиймээс сүүлчийн бохийг гаргасан үед (`else`
салбар, төлөв `SOLD_OUT` болох үед) `hasCoin` нь `true` хэвээр үлдэж байв.

Үр дүнд I3 инвариант (`hasCoin` нь зөвхөн төлөв `READY` үед үнэн байх ёстой) зөрчигдсөн.
Checker-ийн олсон хамгийн богино сөрөг жишээ нь эхний бохь = 1 үед `[INSERT, CRANK]` дараалал
бөгөөд төгсгөлд `state=SOLD_OUT`, `hasCoin=true`, `gumballs=0` болсон. Энэ нь төлөв болон
бохийн тоо зөв (`SOLD_OUT`, 0) байсан ч зоосны тэмдэг зөрсөн, өөрөөр хэлбэл талбаруудын
хоорондын уялдаа алдагдсан алдаа юм.

### D.2 Засвар

`hasCoin = false` мөрийг `if`-ийн өмнө гаргасан. Ингэснээр бохь гаргасны дараа ямар ч салбарт
зоосны тэмдэг цэвэрлэгдэнэ. Өөрчлөлт нь зөвхөн `src/main/.../GumballMachine.java` файлд,
нэг мөр нэмж нэг мөр хассан.

```diff
@@ -60,8 +60,8 @@
         if (state != State.READY) return false;
         gumballs--;
         dispensed++;
+        hasCoin = false;
         if (gumballs > 0) {
-            hasCoin = false;
             state = State.IDLE;
         } else {
             state = State.SOLD_OUT;
```

### D.3 Улаан → ногоон

| Үе шат | Ажилласан зүйл | Үр дүн | Файл |
|---|---|---|---|
| D1 (засвараас өмнө) | `GumballMachineTest`, 17 тест | 2 унасан: `ready_turnCrank_lastGumball_goesSoldOut`, `regression_lastGumballSold_coinFlagCleared` | `results/mvn-test-regression-red.txt` |
| D2 (засварын дараа) | `ExplorerTest`, 4095 дараалал | зөрчил 0 | `results/checker-clean.txt` |
| D2 (засварын дараа) | `mvn clean test`, 18 тест | 0 унасан, `BUILD SUCCESS` | `results/mvn-test-final.txt` |

Регресс тест `regression_lastGumballSold_coinFlagCleared` нь checker-ийн олсон сөрөг жишээг
(эхний бохь = 1, `insertCoin()`, `turnCrank()`) энгийн unit-тест болгон тогтоосон. Засвараас
өмнө улаан, дараа нь ногоон болсон нь засвар яг тэр алдааг арилгасныг харуулна. Мөн энэ тест
байгаа учир ирээдүйд алдаа дахин орвол шууд баригдана.

### D.4 Хязгаарлалт

Checker-ийн "зөрчил 0" гэсэн үр дүн нь системд алдаа байхгүй гэсэн баталгаа биш, зөвхөн
шалгасан орчинд зөрчил олдоогүй гэсэн үг. Дараах зүйлс шалгагдаагүй:

- **Гүн.** Зөвхөн 5 event хүртэлх дарааллыг шалгасан. Илүү урт дарааллаар л илрэх алдаа байж болно.
- **Параметр.** `refill` зөвхөн `n = 2`-оор, эхний бохь зөвхөн `{0, 1, 3}`-аар шалгагдсан.
  Том утга, сөрөг утга, `Integer.MAX_VALUE`-тэй холбоотой халилт шалгагдаагүй.
- **Инвариант.** Зөвхөн I1, I2, I3-ыг шалгасан. Жишээ нь `dispensed` тоо нь `turnCrank`-ийн
  амжилттай дуудлагын тоотой тэнцүү байх зэрэг өөр шаардлага шалгагдаагүй.
- **Загварын нарийвчлал.** Checker нь бодит `GumballMachine` классыг шууд ажиллуулдаг ч
  спецификацыг (FSM диаграм) өөрөө уншдаггүй. Диаграм буруу бол checker түүнийг мэдэхгүй.

Иймээс энэ үр дүнг "гүн 5, дээрх параметрийн хүрээнд I1-I3 хадгалагдана" гэж ойлгох нь зөв.
Хязгааргүй гүн, бүх утгыг шалгахад TLA+ зэрэг албан ёсны хэрэгсэл хэрэгтэй.

## Дүгнэлт

Загвараас гаргасан шилжилтийн тестүүд (Хэсэг B) нь FSM-ийн шилжилт бүр спецификацаар зөв ажиллаж байгааг нэг нэгээр нь нотолж, 16 тестийн 15 нь тэнцсэн ба нэг нь (`ready_turnCrank_lastGumball_goesSoldOut`) `hasCoin` дээр унасан. Гэхдээ тэдгээр нь зөвхөн assert-ийг шалгадаг тул "аль талбарыг шалгах вэ" гэдгийг бичигч өөрөө шийддэг, шалгаагүй талбарт алдаа үлдэж болно. Инвариант шалгалт (Хэсэг C) нь өөр ойлголт өгсөн: бүх дарааллын төгсгөлд "төлөв, `hasCoin`, бохийн тоо хоорондоо зөрөх ёсгүй" гэсэн ерөнхий дүрмийг шалгаж, 4095 дарааллын 196-д нь зөрчил, хамгийн богино сөрөг жишээ болох `[INSERT, CRANK]`-ийг (эхний бохь 1) өөрөө олсон. Өөрөөр хэлбэл шилжилтийн тест "энэ тохиолдол зөв үү" гэж асуудаг бол инвариант шалгалт "ямар ч дарааллаар хэзээ ч эвдэрдэггүй юу" гэж асуудаг тул тэдгээр нь бие биенээ нөхдөг. Хоёр аргыг хамт ашигласнаар алдааг олж, регресс тестээр тогтоож (D1 улаан), засаад (D2 ногоон: 18 тест, зөрчил 0) батлах бүтэн мөчлөг хийгдсэн. Гэхдээ "гүн 5-д зөрчилгүй" нь "алдаагүй" гэсэн баталгаа биш, учир нь зөвхөн 4 event, `refill(2)`, эхний бохь `{0, 1, 3}`, гүн 5 хүртэлх хүрээг шалгасан. TLA+ шиг багаж энэ лабын "хайлтын хүрээ"-г том болгодог: бидний checker дарааллын гүнийг 5-аар хязгаарлаж, бүх дарааллыг шууд тоолдог бол TLC нь хүрч болох төлвийн бүх орон зайг (давтагдсан төлвийг нэг л удаа тоолж) судалж, хязгаарыг хол давуулдаг. Мөн TLA+ нь код биш загварыг (спецификацыг) өөрийг нь шалгадаг тул алдааг код бичихээс өмнө, дизайны шатанд олж чадна, мөн "эцэстээ заавал бохь гарна" гэх мэт цаг хугацааны шинж чанарыг (liveness) шалгаж чаддаг бол манай checker зөвхөн "хэзээ ч эвдрэхгүй" гэсэн инвариантыг шалгадаг. Иймээс энэ лабаас сурсан гол зүйл нь тест, инвариант шалгалт, албан ёсны загварчлал гурав тус тусдаа ялгаатай баталгаа өгдөг бөгөөд аль ч нь дангаараа "алдаагүй" гэж батлахгүй.
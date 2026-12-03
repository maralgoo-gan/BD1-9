# V-1-9 — Designing a Thread Pool • БД2
Java 17+ / Swing. Бэлэн ExecutorService ашиглаагүй. БД1-ийн тайлан, II-4-13 review, вебээр харагдсан эх кодын хэсэгт үндэслэн сэргээн хэрэгжүүлсэн БД2 хувилбар; эх репог бүхэлд нь clone хийж чадаагүй тул merge-ээс өмнө diff шалгана.

## Quick Start
```bash
git clone https://github.com/maralgoo-gan/BD1-9.git
cd BD1-9
git checkout v2.0.0  # нийтэлсний дараа
bash run.sh
bash test.sh
```
ZIP хувилбарыг задлаад `bash run.sh`, `bash test.sh` ажиллуулж болно. Windows: `run.bat` (JDK PATH-д байх ёстой; Windows дээр туршаагүй). JDK 21.0.12.1 дээр `--release 17`-оор compile хийсэн; нэмэлт dependency байхгүй. GUI-д график дэлгэц; Linux-д тест Xvfb ашиглаж болно.

## Шинэ боломж
- Timeline нь бүтэн TaskView түүхээс зурагдана; event log 4000-аар хязгаарлагдана.
- FAILED улбар, CANCELLED хар саарал, STOPPED улаан. API/UI worker 1–32, queue 1–1000.
- Snapshot 100 мс тутамд UI-аас авна; өөрчлөгдсөн хүснэгтийн мөр шинэчлэгдэнэ.
- Shutdown: хүлээгдэж буй ажлыг цуцална; ажил өөрөө CancellationException шидвэл CANCELLED, хэвийн буцвал COMPLETED.
- FIFO, producer, lifecycle, history, race болон GUI тестүүд.

![Бодит GUI](docs/completed.png)

## Баримт
`docs/` дотор тайлан, гарын авлага, постер, бодит тестийн гаралт. `examples/scenarios.txt` туршилтын өгөгдөл. Санал P1–P12-ийн шийдвэр тайланд бий.

## AI ба хамтын ажиллагаа
БД2 хувилбар, тест, баримтыг ChatGPT-ийн тусламжтай боловсруулж, Linux орчинд ажиллуулсан. БД1-ийн AI хэрэглээ, гишүүн тус бүрийн commit/үүрэг баталгаажаагүй; баг өөрсдөө нягтална. Гишүүдийн өмнөөс commit хийгээгүй. Төлөвлөсөн release tag: `v2.0.0` (одоогоор GitHub-д нийтлээгүй).

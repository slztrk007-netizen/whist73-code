# Teslime kadar yapılacaklar (Türkçe)

Kod, testler, belgeler, rapor ve video senaryosu hazır. Aşağıdakiler **yalnızca sizin yapabileceğiniz** işler.

## 1. Kendi bilgisayarınızda doğrulayın (30 dk)
- JDK 17+ kurun → `build.sh` (Windows: `build.bat`) → **22 passed** görmelisiniz.
- `java -jar whist.jar` ile oynayın.
- İsterseniz arayüz testlerini de çalıştırın (README → "GUI workflow tests") → **13 passed**.

## 2. İsim, numara, grup kodu
- `README.md` başı, `report/CS2001_Whist_Report.docx` kapak sayfası (Group G__, Student A/B).

## 3. Git deposu
Klasörde tek bir başlangıç commit'i olan bir Git deposu var. GitHub'da boş bir depo açıp:
```
git remote add origin https://github.com/KULLANICI/cs2001-whist.git
git push -u origin main
```
Bundan sonra **her biriniz kendi bölümündeki** iyileştirmeleri ayrı commit'lerle ekleyin
(ör. bir test, bir arayüz düzeltmesi, rapor bölümü). Değerlendirme commit sayısına değil, işe ve sözlüye bakıyor.

## 4. Raporu tamamlayın (`report/CS2001_Whist_Report.docx`)
- Bölüm 12 katkı tablosunu gerçek bölüşümünüzle düzeltin, depo linkini yazın.
- Ek C (AI beyanı): kullandığınız araçları ve **kendi kontrol ettiğiniz/düzelttiğiniz** 2–3 gerçek örneği yazın.
- Word'de kaydedin → **Dosya › Farklı Kaydet › PDF** → `report/CS2001_Whist_Report.pdf` dosyasının üzerine yazın.
- `docs/AI_USE_STATEMENT.md` ve `docs/CONTRIBUTION.md` dosyalarını da aynı bilgilerle doldurun.

## 5. Sözlü sınava hazırlık
`docs/ORAL_EXAM_PREP.md`: 10 soru + 7 olası canlı değişiklik. Hepsini birer kez kendiniz deneyin.
İkiniz de **bütün** projeyi anlatabilmelisiniz.

## 6. Video (15–20 dk)
`docs/VIDEO_SCRIPT.md` dakika dakika senaryo. İkinizin de sesi/görüntüsü olmalı, slayt değil gerçek program gösterilmeli.

## 7. Teslim paketi
- `build/` klasörünü ve `whist.jar` dışındaki geçici dosyaları silin (`.git` kalabilir).
- Klasörü `CS2001_G??_Whist.zip` adıyla sıkıştırın (?? = grup numaranız).
- Zip'i boş bir klasöre açın, README'yi adım adım izleyip derlenip çalıştığını görün.
- Video dosyasını/linkini kılavuzun istediği kanaldan ekleyin.

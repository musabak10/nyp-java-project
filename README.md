<div align="center">

# 🎓 YTÜ Course Registration

**Ders kayıt ve ders programı sistemi** 📚
BLM2012 Nesneye Yönelik Programlama dönem projesi

![Java](https://img.shields.io/badge/Java-21-3F5C9A?logo=openjdk&logoColor=white)
![Swing](https://img.shields.io/badge/GUI-Swing-4FA57A)
![Dependencies](https://img.shields.io/badge/dependencies-none-lightgrey)

<img src="docs/images/login.png" alt="Davutpaşa Kışlası çizimli giriş ekranı" width="85%">

</div>

---

## ✨ Neler yapabiliyor?

| | Rol | Yapabildikleri |
|---|---|---|
| 🧑‍🎓 | **Öğrenci** | Dönemlere göre ders arama, kayıt olma, bekleme listesine girme, ders bırakma, haftalık program, notlar ve GPA |
| 👩‍🏫 | **Akademisyen** | Verdiği dersler, haftalık program, kayıtlı öğrenciler, not girme, raporlar |
| 🛠️ | **Admin** | Öğrenci, akademisyen, ders, sınıf, bölüm, dönem ve section yönetimi, kayıt zamanı, raporlar, thread simülasyonu |

**Kayıt olurken kontrol edilenler** ✅

- 🗓️ Kayıt dönemi açık mı?
- 🏛️ Ders öğrencinin bölümüne açık mı?
- 🔗 Ön koşul dersleri geçilmiş mi? (en az DD)
- 📏 Kredi limiti aşılıyor mu? (GPA 3.00 ve üstü: 28, altı: 25)
- ⏰ Saatler başka bir dersle çakışıyor mu?
- 💺 Kontenjan var mı?

## 📸 Ekranlar

| 🔎 Ders arama | 📅 Haftalık program |
|---|---|
| ![Ders arama](docs/images/courses.png) | ![Haftalık program](docs/images/timetable.png) |
| 📝 **Kayıtlar** | 🧵 **Thread simülasyonu** |
| ![Kayıtlar](docs/images/registration.png) | ![Thread simülasyonu](docs/images/simulation.png) |

> Görüntülerdeki kişiler ve id'ler örnektir.

## 🚀 Çalıştırma

**Gereken:** JDK 21 ☕ (başka kütüphane gerekmez)

**IntelliJ IDEA ile:** Projeyi aç, `project_nyp/src/obs_project/Main.java` dosyasını çalıştır ▶️

**Terminal ile:**

```bash
javac -d out -sourcepath project_nyp/src project_nyp/src/obs_project/Main.java
java -cp out obs_project.Main
```

🔑 İlk giriş: id `admin`, şifre `1234`

**Boş sistemi doldurma sırası**

1. 🏛️ **Courses and rooms:** bölüm, ders ve sınıf ekle
2. 👥 **Students / Academicians:** kişileri ekle (id'ler otomatik üretilir: `S482913`, `A857362`)
3. 🗓️ **Semesters:** dönem ekle
4. ⏱️ **Registration:** kayıt zamanını ayarla
5. ➕ **Course search > Add section:** section aç

## 🧵 Eş zamanlılık

**1. Aynı anda kayıt:** 200 öğrenci, her biri kendi thread'inde, 5 section'a aynı anda kaydolmaya çalışır.

| Mod | Sonuç |
|---|---|
| 🔒 Senkronize | Kontenjan aşılmaz, sayılar tutarlıdır |
| 🔓 Senkronize değil | Kontenjan aşılır, `enrolledCount` güncellemeleri kaybolur |

`EnrollmentManager.enroll` tek kilitle çalışır: kontrol ve sayacı artırma bölünemez bir adımdır. Simülasyon gerçek verilere dokunmaz.

**2. Arka planda rapor:** Raporlar ayrı bir thread'de hazırlanır, ekran donmaz. Rapor sürerken gelen yeni istek **sıraya alınır** 📥

## 🗂️ Proje yapısı

```
project_nyp/src/obs_project/
├── 👤 Person, Student, Academician, Admin
├── 📘 Course, Section, TimeSlot, Classroom, Semester
├── 🧾 Enrollment, Transcript, LetterGrade
├── ⚙️ SectionManager, EnrollmentManager, LoginManager
├── 🔍 PrerequisiteChecker, TimetableConflictChecker, GpaCalculator
├── 🧵 ReportGenerator, EnrollmentSimulation
├── 💾 FileManager
└── 🎨 gui/   ekranlar ve ortak bileşenler
```

## 💾 Veriler

Her değişiklik anında `data/` klasöründeki metin dosyalarına yazılır; veritabanı kullanılmaz. Bu klasör repoya **eklenmez** 🔐, çünkü şifreler dosyada düz yazı olarak durur.

## 🚧 Yapılacaklar

- [ ] JUnit 5 testleri
- [ ] `PrerequisiteChecker` için sınıf (year) kuralı

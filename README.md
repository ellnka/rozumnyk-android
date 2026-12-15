# Розумник: математика і мова (Android)

Навчальний застосунок для 3–4 класу: олімпіадна математика (3 клас, 4 клас, «Малюк») і українська мова (тести та письмові завдання).
Увесь вміст — це HTML-сторінки в `app/src/main/assets/www/`. Нативна частина — одна `MainActivity` з WebView, який відкриває сторінки через `WebViewAssetLoader` за адресою `https://appassets.androidplatform.net/assets/www/index.html`. Тому застосунок працює без інтернету, а прогрес зберігається в `localStorage` на пристрої.

| Що | Значення |
|---|---|
| applicationId | `ua.olimpiady.rozumnyk` (після першого завантаження в Play змінити вже не можна) |
| minSdk / targetSdk | 26 / 36 (Google Play з 31.08.2026 вимагає target 36) |
| Збірка | AGP 8.13.0, Gradle 8.14.3 (wrapper), JDK 17, Java без Kotlin |
| Залежності | лише `androidx.webkit:webkit` |

## Структура

```
app/src/main/
  AndroidManifest.xml
  java/ua/olimpiady/rozumnyk/MainActivity.java   WebView, «Назад», відступи для edge-to-edge
  assets/www/                                     index.html (вибір предмета), math.html, ukr.html, шрифти
  res/                                            значок (адаптивний + монохромний), теми світла/темна
.github/workflows/android.yml                     збірка APK і AAB у GitHub Actions
```

Кнопка «Назад» спершу передається сторінці (`window.appBack()`): закриває діалог або виходить із тесту на головний екран предмета; далі повертає до вибору предмета і лише потім закриває застосунок.

## Як зібрати

### Android Studio
1. File → Open → папка проєкту. Дочекайтеся Gradle Sync.
2. Run на телефоні або емуляторі.
3. Для Google Play: Build → Generate Signed App Bundle → створіть upload-ключ (або виберіть наявний) → release. Готовий файл: `app/build/outputs/bundle/release/app-release.aab`.

### GitHub Actions
Workflow збирає debug-APK і release-AAB на кожен push у `main` (або вручну: Actions → «Збірка Android» → Run workflow). Файли з’являються в артефактах запуску. `versionCode` дорівнює номеру запуску, тож кожна збірка має новий номер.

Щоб AAB був підписаний, додайте в Settings → Secrets and variables → Actions:

| Секрет | Що це |
|---|---|
| `KEYSTORE_BASE64` | upload-ключ у base64: `base64 -w0 upload.jks` |
| `KEYSTORE_PASSWORD` | пароль сховища ключів |
| `KEY_ALIAS` | псевдонім ключа |
| `KEY_PASSWORD` | пароль ключа |

Створити upload-ключ можна так:
```
keytool -genkeypair -v -keystore upload.jks -alias upload -keyalg RSA -keysize 2048 -validity 10000
```
Ключ і паролі зберігайте окремо й не додавайте в репозиторій (`*.jks` уже в `.gitignore`). Google Play сам підписує застосунок для користувачів (Play App Signing), а upload-ключ лише підтверджує, що оновлення від вас.

## Закрите тестування в Google Play

1. Play Console → Create app: назва «Розумник: математика і мова», мова українська, застосунок, безкоштовний.
2. Заповніть розділи з `play-store/store-listing.md`: сторінку в магазині, графіку, політику конфіденційності (опублікуйте `play-store/privacy-policy.html` на будь-якому сайті й вставте посилання; не забудьте вписати свою пошту), рейтинг вмісту, цільову аудиторію, безпеку даних.
3. Testing → Closed testing → створіть трек, додайте тестувальників (список email або Google-група), завантажте AAB, надішліть на перевірку.
4. Після схвалення надішліть тестувальникам посилання для участі: вони встановлять застосунок із Google Play.

Швидший варіант для родини — Internal testing (до 100 тестувальників, без повної перевірки).

Для нових особистих акаунтів розробника (створених після 13.11.2023) вихід у відкритий доступ (Production) можливий лише після закритого тесту з щонайменше 12 тестувальниками, які були в ньому 14 днів поспіль.

## Як оновити завдання

1. Замініть файли в `app/src/main/assets/www/` (`math.html`, `ukr.html`).
2. Збільште `versionCode` (у GitHub Actions це відбувається автоматично) і зберіть новий AAB.
3. Завантажте його новим випуском у той самий трек тестування.

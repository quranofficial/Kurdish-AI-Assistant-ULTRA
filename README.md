# Kurdish AI Assistant ULTRA MAX

> یاریدەدەری زیرەکی دەستکردی کوردیی سۆرانی بۆ Android

## ئامانج
ئەپێکی Android ـی پیشەیی بە Kotlin و Jetpack Compose، بە پشتیوانی زمانی کوردیی سۆرانی، دەنگ، بینین، یارمەتیی مۆبایل و ٤٨ مۆدیولی جیاواز.

## دۆخی پەرەپێدان
ئەم repository ـە بنەمای سەرەتایی پرۆژەکەیە. هەر مۆدیولێک تا کاتێک API، مۆڵەت، پەسەندکردن و تاقیکردنەوەی پێویستی تەواو نەبێت، بە تایبەتمەندیی تەواو و چالاک ناژمێردرێت.

## تەکنەلۆژیا
- Android / Kotlin
- Jetpack Compose + Material 3
- MVVM و پێکهاتەی مۆدیولار
- Backend ـی پارێزراو بۆ API keys و AI providers
- GitHub Actions بۆ build و CI

## دەستپێکردن
1. Android Studio ـی نوێ دابگرە.
2. ئەم repository ـە clone بکە.
3. پڕۆژەکە لە Android Studio بکەرەوە.
4. Gradle Sync و پاشان Run بکە.

## پاراستنی نهێنی
هیچ API key، password، token یان service-role key مەخە ناو APK یان Git. هەموو نهێنییەکان دەبێت لە backend ـدا بمێننەوە و لە GitHub Actions Secrets/Environment ـەکان بەکاربهێنرێن.

## Android permissions
Microphone، Camera، Location، Notifications و Accessibility تەنها بە ڕەزامەندیی ڕوونی بەکارهێنەر داوا دەکرێن. Accessibility بۆ کردارە سنووردارەکانە، نەک کۆنترۆڵی بێ‌سنووری مۆبایل.

## CI
Workflow ـی GitHub Actions لە `.github/workflows/android.yml` هەیە بۆ build ـی Debug APK.

## بەشداری
هەر مۆدیولێک بە جیاوازی لەگەڵ تاقیکردنەوە و بەڵگەنامەی پێویست زیاد دەکرێت.

IRONFALL - prototipe battle royale 2D + splash screen (Android, Java + XML)

Nama game: IRONFALL (original). Logo: perisai oranye dengan huruf I.
Warna: latar #0B0F19, aksen #FF8A3D.

Cara pasang:
1. Android Studio -> New Project -> Empty Views Activity
   - Language: Java, package com.example.battleroyale, minSdk 21
2. Timpa/tambah file sesuai folder app/src/main di zip:
   - AndroidManifest.xml (SplashActivity jadi launcher)
   - java/.../SplashActivity.java (baru), MainActivity.java, GameView.java
   - res/layout/activity_splash.xml, activity_main.xml
   - res/drawable/ic_logo.xml, progress_accent.xml
   - res/values/colors.xml, strings.xml
3. Run. Splash tampil 3 detik lalu masuk game.

assets/logo_ironfall.svg adalah versi SVG logo untuk dipakai di luar Android.
Belum dikompilasi/diuji langsung; kirim pesan error kalau ada.

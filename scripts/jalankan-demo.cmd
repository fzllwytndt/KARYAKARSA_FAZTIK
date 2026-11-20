@echo off
chcp 65001 >nul
setlocal EnableDelayedExpansion
title Demo KARYAKARSA FAZTIK

rem ============================================================
rem  Menjalankan demo aplikasi KARYAKARSA FAZTIK satu klik.
rem  Urutan: nyalakan emulator Small Phone 2 -> buka Android
rem  Studio -> pasang APK -> buka aplikasi di emulator.
rem ============================================================

rem ---------- pengaturan ----------
set "SDK=C:\Android\sdk"
set "AVD=Small_Phone_2"
set "PROYEK=D:\KULIAH\semester 7\PAK TRIYONO\TUGAS\KaryaKarsaClone"
set "STUDIO=C:\Program Files\Android\Android Studio\bin\studio64.exe"
set "PAKET=com.scriptsmiths.karyakarsa"
set "AKTIVITAS=.MainActivity"
set "APK=%PROYEK%\app\build\outputs\apk\debug\KARYAKARSA-FAZTIK-debug.apk"

rem 1 = Android Studio ikut dibuka, 0 = hanya emulator + aplikasi (lebih cepat)
set "BUKA_STUDIO=1"
rem 1 = bangun ulang APK dulu lewat Gradle (tambah ~1-2 menit), 0 = pakai APK yang ada
set "BANGUN_ULANG=0"

rem Argumen dari baris perintah menimpa pengaturan di atas
if /i "%~1"=="tanpa-studio" set "BUKA_STUDIO=0"
if /i "%~1"=="bangun-ulang" set "BANGUN_ULANG=1"

set "PATH=%SDK%\platform-tools;%SDK%\emulator;%PATH%"

echo.
echo ==========================================================
echo   DEMO KARYAKARSA FAZTIK - Kelompok 10
echo ==========================================================
echo.

rem ---------- 1. periksa perkakas ----------
if not exist "%SDK%\platform-tools\adb.exe" (
    echo [GAGAL] adb.exe tidak ditemukan di %SDK%\platform-tools
    goto selesai_gagal
)
if not exist "%SDK%\emulator\emulator.exe" (
    echo [GAGAL] emulator.exe tidak ditemukan di %SDK%\emulator
    goto selesai_gagal
)

rem ---------- 2. buka Android Studio lebih dulu (biar jalan paralel) ----------
if "%BUKA_STUDIO%"=="1" (
    if exist "%STUDIO%" (
        echo [1/5] Membuka Android Studio...
        start "" "%STUDIO%" "%PROYEK%"
    ) else (
        echo [1/5] Android Studio tidak ditemukan, dilewati.
    )
) else (
    echo [1/5] Android Studio dilewati sesuai pengaturan.
)

rem ---------- 3. emulator: pakai yang sudah jalan, atau nyalakan ----------
echo [2/5] Memeriksa emulator...
adb start-server >nul 2>&1
call :cari_emulator

if defined SERIAL (
    echo       Emulator sudah berjalan: !SERIAL!
) else (
    echo       Menyalakan AVD %AVD%, mohon tunggu...
    start "" emulator -avd %AVD%
    set /a TUNGGU=0
    :ulang_cari
    ping -n 4 127.0.0.1 >nul
    call :cari_emulator
    if defined SERIAL goto emulator_ada
    set /a TUNGGU+=1
    if !TUNGGU! lss 40 goto ulang_cari
    echo [GAGAL] Emulator tidak muncul setelah 2 menit.
    goto selesai_gagal
)
:emulator_ada

rem ---------- 4. tunggu sistem Android selesai boot ----------
echo [3/5] Menunggu Android siap...
adb -s !SERIAL! wait-for-device
set /a TUNGGU=0
:ulang_boot
set "BOOT="
for /f "tokens=*" %%s in ('adb -s !SERIAL! shell getprop sys.boot_completed 2^>nul') do set "BOOT=%%s"
if "!BOOT:~0,1!"=="1" goto boot_siap
ping -n 3 127.0.0.1 >nul
set /a TUNGGU+=1
if !TUNGGU! lss 60 goto ulang_boot
echo [GAGAL] Android tidak selesai boot.
goto selesai_gagal
:boot_siap
echo       Android siap.
adb -s !SERIAL! shell input keyevent KEYCODE_WAKEUP >nul 2>&1

rem ---------- 5. bangun ulang bila diminta ----------
if "%BANGUN_ULANG%"=="1" (
    echo [4/5] Membangun ulang APK lewat Gradle...
    pushd "%PROYEK%"
    call gradlew.bat assembleDebug
    set "HASIL=!ERRORLEVEL!"
    popd
    if not "!HASIL!"=="0" (
        echo [GAGAL] Gradle build gagal. Lihat pesan di atas.
        goto selesai_gagal
    )
)

rem ---------- 6. pasang APK ----------
if not exist "%APK%" (
    echo [4/5] APK belum ada, membangun dulu...
    pushd "%PROYEK%"
    call gradlew.bat assembleDebug
    set "HASIL=!ERRORLEVEL!"
    popd
    if not "!HASIL!"=="0" (
        echo [GAGAL] Gradle build gagal.
        goto selesai_gagal
    )
)

echo [4/5] Memasang aplikasi ke emulator...
adb -s !SERIAL! install -r "%APK%"
if not "!ERRORLEVEL!"=="0" (
    echo       Pemasangan ulang gagal, mencoba hapus dulu...
    adb -s !SERIAL! uninstall %PAKET% >nul 2>&1
    adb -s !SERIAL! install "%APK%"
    if not "!ERRORLEVEL!"=="0" (
        echo [GAGAL] APK tidak bisa dipasang.
        goto selesai_gagal
    )
)

rem ---------- 7. jalankan aplikasi ----------
echo [5/5] Membuka aplikasi...
adb -s !SERIAL! shell am start -n %PAKET%/%AKTIVITAS% >nul 2>&1
if not "!ERRORLEVEL!"=="0" (
    echo [GAGAL] Aplikasi tidak bisa dijalankan.
    goto selesai_gagal
)

echo.
echo ==========================================================
echo   BERHASIL - aplikasi berjalan di emulator %AVD%
echo ==========================================================
ping -n 3 127.0.0.1 >nul
exit /b 0

:cari_emulator
set "SERIAL="
for /f "tokens=1,2" %%a in ('adb devices') do (
    if "%%b"=="device" (
        set "KANDIDAT=%%a"
        if "!KANDIDAT:~0,9!"=="emulator-" set "SERIAL=%%a"
    )
)
exit /b 0

:selesai_gagal
echo.
echo Tekan tombol apa saja untuk menutup jendela ini.
pause >nul
exit /b 1

@echo off
setlocal EnableExtensions EnableDelayedExpansion
title Maestro - Jalankan SATU fitur
cd /d "%~dp0"

echo ==========================================================
echo   KARYAKARSA FAZTIK - Pengujian Otomatis (SATU FITUR)
echo ==========================================================

call "%~dp0_siapkan_lingkungan.bat"
if errorlevel 1 goto selesai_gagal

set "PILIH=%~1"
if defined PILIH goto normalkan

:menu
echo.
echo   01  Navigasi
echo   02  Pencarian dan filter
echo   03  Koleksi (bookmark)
echo   04  Reader novel dan komik
echo   05  Alur Kakoin  ^(fitur sampel, cocok untuk demo^)
echo   06  Bab premium beruntun
echo   07  Masuk, daftar, keluar
echo   08  Ulasan dan rating
echo   09  Komentar bab
echo   10  Karya Saya ^(unggah karya^)
echo   11  Ganti kata sandi
echo   12  Lupa kata sandi
echo   13  Profil, mode gelap, reset data
echo   14  Admin
echo.
set "PILIH="
set /p PILIH=Ketik nomor fitur (01-14) lalu tekan Enter: 

:normalkan
set "PILIH=0!PILIH!"
set "PILIH=!PILIH:~-2!"
set "FLOW="
for %%F in ("%~dp0flows\!PILIH!_*.yaml") do set "FLOW=%%~nxF"
if not defined FLOW (
    echo.
    echo Nomor "!PILIH!" tidak dikenal.
    if not "%~1"=="" goto selesai_gagal
    goto menu
)

for /f "delims=" %%t in ('powershell -nologo -noprofile -command "Get-Date -Format yyyyMMdd_HHmmss"') do set "TS=%%t"
set "NAMA=!FLOW:.yaml=!"
set "OUT=%~dp0hasil\!TS!_!NAMA!"
mkdir "!OUT!" >nul 2>&1

echo.
echo ----------------------------------------------------------
echo   Menjalankan: !FLOW!
echo   Jangan menyentuh emulator sampai selesai.
echo ----------------------------------------------------------
pushd "%~dp0flows"
call "%MAESTRO%" --device emulator-5554 test --test-output-dir="!OUT!" "!FLOW!"
set "HASIL=!ERRORLEVEL!"
popd

echo.
echo ==========================================================
if "!HASIL!"=="0" (
    echo   HASIL: [LULUS]  !NAMA!
) else (
    echo   HASIL: [GAGAL]  !NAMA!   ^(kode !HASIL!^)
)
echo   Laporan dan screenshot: !OUT!
echo ==========================================================
if not defined NOPAUSE pause
exit /b !HASIL!

:selesai_gagal
echo.
echo Persiapan gagal. Perbaiki pesan di atas, lalu jalankan lagi.
if not defined NOPAUSE pause
exit /b 1

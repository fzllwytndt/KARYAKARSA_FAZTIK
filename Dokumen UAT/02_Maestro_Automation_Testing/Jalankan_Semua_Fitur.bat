@echo off
setlocal EnableExtensions EnableDelayedExpansion
title Maestro - Jalankan SEMUA fitur
cd /d "%~dp0"

echo ==========================================================
echo   KARYAKARSA FAZTIK - Pengujian Otomatis (SEMUA FITUR)
echo   Perkiraan waktu: 40-60 menit. Jangan menyentuh emulator.
echo ==========================================================

call "%~dp0_siapkan_lingkungan.bat"
if errorlevel 1 goto selesai_gagal

rem --- daftar flow: dari argumen (mis. 01 05 09) atau semua flow bernomor 01-14
set "DAFTAR="
if not "%~1"=="" (
    for %%A in (%*) do (
        set "NOMOR=0%%A"
        set "NOMOR=!NOMOR:~-2!"
        for %%F in ("%~dp0flows\!NOMOR!_*.yaml") do set "DAFTAR=!DAFTAR! %%~nF"
    )
) else (
    for %%F in ("%~dp0flows\??_*.yaml") do (
        set "N=%%~nF"
        if not "!N:~0,2!"=="00" set "DAFTAR=!DAFTAR! %%~nF"
    )
)
if not defined DAFTAR (
    echo Tidak ada flow yang cocok.
    goto selesai_gagal
)

for /f "delims=" %%t in ('powershell -nologo -noprofile -command "Get-Date -Format yyyyMMdd_HHmmss"') do set "TS=%%t"
set "OUTROOT=%~dp0hasil\!TS!"
mkdir "!OUTROOT!" >nul 2>&1
set "RINGKAS=!OUTROOT!\ringkasan.txt"
set /a LULUS=0
set /a GAGAL=0
set /a NO=0
set /a TOTAL=0
for %%N in (!DAFTAR!) do set /a TOTAL+=1

echo.
echo Flow yang akan dijalankan ^(!TOTAL!^):!DAFTAR!
echo Hasil disimpan di: !OUTROOT!
echo.

pushd "%~dp0flows"
for %%N in (!DAFTAR!) do (
    set /a NO+=1
    echo ----------------------------------------------------------
    echo   [!NO!/!TOTAL!] %%N
    echo ----------------------------------------------------------
    mkdir "!OUTROOT!\%%N" >nul 2>&1
    call "%MAESTRO%" --device emulator-5554 test --test-output-dir="!OUTROOT!\%%N" "%%N.yaml"
    if errorlevel 1 (
        set /a GAGAL+=1
        >>"!RINGKAS!" echo [GAGAL]  %%N
        echo   ^>^> [GAGAL] %%N
    ) else (
        set /a LULUS+=1
        >>"!RINGKAS!" echo [LULUS]  %%N
        echo   ^>^> [LULUS] %%N
    )
    echo.
)
popd

echo ==========================================================
echo   RINGKASAN
echo ==========================================================
type "!RINGKAS!"
echo ----------------------------------------------------------
echo   Lulus: !LULUS!   Gagal: !GAGAL!   Total: !TOTAL!
echo   Laporan dan screenshot: !OUTROOT!
echo ==========================================================
>>"!RINGKAS!" echo.
>>"!RINGKAS!" echo Lulus: !LULUS!  Gagal: !GAGAL!  Total: !TOTAL!
if not defined NOPAUSE pause
if !GAGAL! GTR 0 exit /b 1
exit /b 0

:selesai_gagal
echo.
echo Persiapan gagal. Perbaiki pesan di atas, lalu jalankan lagi.
if not defined NOPAUSE pause
exit /b 1

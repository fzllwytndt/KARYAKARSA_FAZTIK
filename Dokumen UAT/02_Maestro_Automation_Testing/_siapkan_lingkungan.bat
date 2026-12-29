@echo off
rem Pembantu: menyiapkan lingkungan uji. Dipanggil oleh Jalankan_Satu_Fitur.bat dan Jalankan_Semua_Fitur.bat.
rem Exit code 0 = siap, 1 = gagal. Sengaja tanpa blok ( ) di sekitar loop supaya %VAR% selalu dihitung ulang.

set "MAESTRO=C:\Users\asus\tools\maestro\maestro\bin\maestro.bat"
set "SDK=C:\Android\sdk"
set "ADB=%SDK%\platform-tools\adb.exe"
set "EMU=%SDK%\emulator\emulator.exe"
set "AVD=coba"
set "MYSQLD=C:\xampp\mysql\bin\mysqld.exe"
set "MYSQLINI=C:\xampp\mysql\data_uat\my.ini"
set "APK=%~dp0..\..\app\build\outputs\apk\debug\KARYAKARSA-FAZTIK-debug.apk"
set "ANDROID_HOME=%SDK%"
if not defined JAVA_HOME set "JAVA_HOME=C:\Program Files\Android\Android Studio\jbr"

echo.
echo [1/5] Memeriksa Maestro...
if exist "%MAESTRO%" goto maestro_ok
echo      GAGAL: Maestro tidak ditemukan di %MAESTRO%
exit /b 1
:maestro_ok
echo      OK

echo [2/5] Memeriksa MySQL (port 3306)...
netstat -ano | findstr /R /C:":3306 .*LISTENING" >nul
if not errorlevel 1 goto mysql_ok
echo      MySQL belum menyala. Menyalakan instance pengujian...
start "" /min "%MYSQLD%" --defaults-file="%MYSQLINI%" --standalone --port=3306 --bind-address=127.0.0.1
set /a TUNGGU=0
:tunggu_mysql
ping -n 3 127.0.0.1 >nul
set /a TUNGGU+=1
netstat -ano | findstr /R /C:":3306 .*LISTENING" >nul
if not errorlevel 1 goto mysql_ok
if %TUNGGU% LSS 15 goto tunggu_mysql
echo      GAGAL: MySQL tidak mau menyala. Periksa C:\xampp\mysql\data_uat\*.err
exit /b 1
:mysql_ok
echo      OK

echo [3/5] Memeriksa backend (http://localhost:3001)...
set "KODE=000"
for /f %%c in ('curl -s -o nul -m 10 -w "%%{http_code}" http://localhost:3001/api/works') do set "KODE=%%c"
if "%KODE%"=="200" goto backend_ok
echo      GAGAL: backend menjawab kode %KODE%.
echo      Nyalakan APACHE lewat XAMPP Control Panel, lalu jalankan file ini lagi.
exit /b 1
:backend_ok
echo      OK

echo [4/5] Memeriksa emulator...
"%ADB%" start-server >nul 2>&1
"%ADB%" devices | findstr /R /C:"emulator-[0-9]*.device$" >nul
if not errorlevel 1 goto emulator_ok
echo      Emulator belum menyala. Menyalakan "%AVD%" (tunggu 1-3 menit)...
start "" /min "%EMU%" -avd %AVD%
"%ADB%" wait-for-device
set /a TUNGGU=0
:tunggu_boot
"%ADB%" shell getprop sys.boot_completed 2>nul | findstr /B "1" >nul
if not errorlevel 1 goto boot_ok
set /a TUNGGU+=1
if %TUNGGU% GEQ 60 goto boot_gagal
ping -n 4 127.0.0.1 >nul
goto tunggu_boot
:boot_gagal
echo      GAGAL: emulator tidak selesai menyala.
exit /b 1
:boot_ok
ping -n 6 127.0.0.1 >nul
:emulator_ok
echo      OK

echo [5/5] Memeriksa aplikasi terpasang...
"%ADB%" shell pm list packages com.scriptsmiths.karyakarsa | findstr /C:"com.scriptsmiths.karyakarsa" >nul
if not errorlevel 1 goto app_ok
if exist "%APK%" goto pasang_apk
echo      GAGAL: aplikasi belum terpasang dan APK tidak ditemukan.
echo      Pasang dari Android Studio (tombol Run), lalu jalankan file ini lagi.
exit /b 1
:pasang_apk
echo      Aplikasi belum terpasang. Memasang APK...
"%ADB%" install -r "%APK%" >nul
if not errorlevel 1 goto app_ok
echo      GAGAL memasang APK.
exit /b 1
:app_ok
echo      OK
echo.
echo Lingkungan siap.
exit /b 0

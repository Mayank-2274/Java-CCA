@echo off
setlocal
rem Launcher: prefer native EXE; fallback to jar in dist\AppointmentManager.jar
set ROOT=%~dp0
set EXE=%ROOT%dist\output\AppointmentManagerStable\AppointmentManagerStable.exe
if exist "%EXE%" (
	start "" "%EXE%" %*
	goto :eof
)
set JAR=%ROOT%dist\AppointmentManager.jar
if exist "%JAR%" (
	java -jar "%JAR%" %*
	goto :eof
)
echo Could not find native EXE or JAR to launch.
echo Build the project to produce dist\AppointmentManager.jar or place your EXE at dist\output\AppointmentManagerStable\AppointmentManagerStable.exe
pause

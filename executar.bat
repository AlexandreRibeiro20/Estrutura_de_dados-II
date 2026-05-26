@echo off
chcp 65001 >nul
cls
echo Compilando o sistema...
javac Edge.java Graph.java VertexCoverSolver.java Main.java
if %errorlevel% neq 0 (
    echo [ERRO] Falha na compilacao. Verifique o codigo.
    pause
    exit /b 1
)
echo Compilacao concluida com sucesso!
echo.
java "-Dfile.encoding=UTF-8" "-Dstdout.encoding=UTF-8" Main
pause

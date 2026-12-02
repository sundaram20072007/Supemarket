#!/usr/bin/env bash
set -e

mkdir -p out

echo "Compiling Java source files..."
if ! javac -d out $(find src -name "*.java"); then
    echo ""
    echo "[ERROR] Compilation failed! Please check the errors above."
    exit 1
fi

echo "Compilation successful. Launching Supermarket Management System..."
java -cp out com.supermarket.Main

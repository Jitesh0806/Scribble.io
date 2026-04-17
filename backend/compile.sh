#!/bin/bash
echo "Compiling Scribble.io Patterns Project..."
mkdir -p out
find src/main/java -name "*.java" > sources.txt
javac -d out @sources.txt
if [[ $? -eq 0 ]]; then
    echo "✓ Compilation successful!"
    echo "Run with: java -cp out com.scribble.server.ScribbleServer"
else
    echo "✗ Compilation failed."
fi

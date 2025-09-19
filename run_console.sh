#!/bin/bash

echo "Starting SplitWise Console Application..."
echo

# Check if Java is installed
if ! command -v java &> /dev/null; then
    echo "Error: Java is not installed or not in PATH"
    echo "Please install Java 11 or later"
    exit 1
fi

echo "Compiling application..."
mkdir -p build
javac -cp "src/main/java" -d "build" src/main/java/com/splitwise/ConsoleSplitWiseApplication.java

if [ $? -ne 0 ]; then
    echo "Error: Compilation failed"
    exit 1
fi

echo "Starting application..."
java -cp "build" com.splitwise.ConsoleSplitWiseApplication


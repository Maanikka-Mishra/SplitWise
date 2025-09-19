#!/bin/bash

echo "Starting SplitWise with Backend..."
echo

# Check if Node.js is installed
if ! command -v node &> /dev/null; then
    echo "Error: Node.js is not installed"
    echo "Please install Node.js from https://nodejs.org/"
    exit 1
fi

# Check if package.json exists
if [ ! -f "package.json" ]; then
    echo "Error: package.json not found"
    exit 1
fi

echo "Installing dependencies..."
npm install

if [ $? -ne 0 ]; then
    echo "Error: Failed to install dependencies"
    exit 1
fi

echo "Starting backend server..."
echo
echo "The SplitWise application will be available at:"
echo "- Backend API: http://localhost:3000/api"
echo "- Frontend: http://localhost:3000"
echo
echo "Press Ctrl+C to stop the server"
echo

# Try to open in default browser
if command -v xdg-open &> /dev/null; then
    xdg-open http://localhost:3000
elif command -v open &> /dev/null; then
    open http://localhost:3000
fi

npm start


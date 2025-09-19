#!/bin/bash

echo "Starting SplitWise Website..."
echo

# Check if we have the required files
if [ ! -f "index.html" ]; then
    echo "Error: index.html not found"
    exit 1
fi

if [ ! -f "styles.css" ]; then
    echo "Error: styles.css not found"
    exit 1
fi

if [ ! -f "script.js" ]; then
    echo "Error: script.js not found"
    exit 1
fi

echo "Opening SplitWise website in your default browser..."
echo
echo "The website will open in your browser."
echo "You can also manually open index.html in any web browser."
echo

# Try to open in default browser
if command -v xdg-open &> /dev/null; then
    xdg-open index.html
elif command -v open &> /dev/null; then
    open index.html
else
    echo "Please open index.html in your web browser manually"
fi

echo "Website should now be open in your browser!"
echo
echo "Features available:"
echo "- Dashboard with expense overview"
echo "- Add and manage expenses"
echo "- Add and manage users"
echo "- Add and manage groups"
echo "- Analytics and insights"
echo "- All data is stored in browser memory (not saved)"
echo


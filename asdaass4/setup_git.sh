#!/bin/bash

# Initialize git if not already
git init

# Remove all files from the index (not the filesystem) to ensure .gitignore is respected
# This is safe because we will re-add everything effectively immediately
git rm -r --cached . > /dev/null 2>&1

# Add all files, respecting the new .gitignore
git add .

# Check for large files in the staging area
echo "Checking for files larger than 50MB..."
large_files=$(find . -not -path '*/.*' -type f -size +50M)

if [ -n "$large_files" ]; then
    echo "WARNING: The following files are larger than 50MB and might cause issues with GitHub:"
    echo "$large_files"
    echo "Please remove them or use Git LFS."
else
    echo "No large files found (over 50MB)."
fi

# Commit
git commit -m "Prepare project for GitHub upload with proper .gitignore"

echo "Git repository prepared."
echo "To upload to GitHub, run:"
echo "git remote add origin <YOUR_GITHUB_REPO_URL>"
echo "git branch -M main"
echo "git push -u origin main"

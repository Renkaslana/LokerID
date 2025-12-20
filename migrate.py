#!/usr/bin/env python3
"""
Migration Script: Update LokerID Project to use JobFinder API
"""

import os
import shutil

# Paths
OLD_PROJECT = r"C:\Users\DELL\AndroidStudioProjects\LokerID"
NEW_PROJECT = r"C:\Users\DELL\AndroidStudioProjects\LokerID-GitHub-UI"

def copy_file(src, dest):
    """Copy file from source to destination"""
    try:
        shutil.copy2(src, dest)
        print(f"✅ Copied: {os.path.basename(dest)}")
        return True
    except Exception as e:
        print(f"❌ Error copying {os.path.basename(dest)}: {e}")
        return False

def main():
    print("🚀 Starting migration...")
    print(f"From: {OLD_PROJECT}")
    print(f"To: {NEW_PROJECT}")
    print()
    
    # Copy JobDetail model
    copy_file(
        os.path.join(OLD_PROJECT, "app/src/main/java/com/lokerid/app/data/model/JobDetail.kt"),
        os.path.join(NEW_PROJECT, "app/src/main/java/com/lokerid/app/data/model/JobDetail.kt")
    )
    
    print()
    print("✅ Migration files copied!")
    print("⚠️  Now you need to manually update:")
    print("   1. JobApiService.kt - Add real API endpoints")
    print("   2. RetrofitClient.kt - Update base URL")
    print("   3. JobRepository.kt - Remove mock data")
    print("   4. Delete MockJobDataSource.kt")

if __name__ == "__main__":
    main()

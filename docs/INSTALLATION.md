# Install the Phase 1 scaffold into the GitHub repository

1. Clone `https://github.com/heibaihaiermao/Bulk-SMS-Text.git` into a local working folder.
2. Put `GroupText-Phase1-Scaffold.zip` and `Install-GroupText-Phase1.ps1` beside the cloned folder (or put both in the repository root).
3. Run the PowerShell installer from the repository root:

   ```powershell
   .\Install-GroupText-Phase1.ps1 -ProjectRoot (Get-Location).Path
   ```

   The script extracts the project files, downloads the Gradle 9.6.0 wrapper JAR from the official Gradle source tag, verifies the JAR using its Git blob hash, and refuses to overwrite existing files unless `-Force` is supplied.

4. Verify the project before committing:

   ```powershell
   .\gradlew.bat :app:lintDebug :app:testDebugUnitTest :app:assembleDebug
   ```

5. Inspect and commit the scaffold only after the build succeeds. Keep `local.properties` untracked; it is ignored by `.gitignore`.

The installer does not create a Git commit or push anything to GitHub.

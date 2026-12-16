# Publish and build Hannibomb from Termux

The source uses GitHub Actions for the Android ARM64 build. Termux only needs to import the source, authenticate with GitHub CLI, create the repository, and dispatch the workflow; Rust, Java, the Android SDK/NDK, and Gradle run on the GitHub-hosted builder.

## First setup

1. Download `hannibomb-github-actions-source.zip` and `hannibomb-termux-setup.sh` into the phone's Download folder.
2. In Termux, run:

   ```bash
   pkg update -y
   pkg install -y git gh unzip coreutils findutils
   termux-setup-storage
   bash ~/storage/downloads/hannibomb-termux-setup.sh \
     ~/storage/downloads/hannibomb-github-actions-source.zip hannibomb private
   ```

3. Complete GitHub CLI's browser/device login when asked. The script creates a new repository under the authenticated account, pushes `main`, starts `.github/workflows/build.yml`, waits for it, and downloads the workflow artifact under `~/storage/downloads/Hannibomb-Actions-<run-id>/`.

The default repository visibility is private. Change the final argument from `private` to `public` to publish it publicly. If `hannibomb` already exists, use a new repository name such as `hannibomb-source` as the second argument.

## Build again after changing source

```bash
cd ~/Hannibomb-Source
git add -A
git commit -m "Update Hannibomb"
git push
gh workflow run build.yml --repo "$(gh repo view --json nameWithOwner --jq .nameWithOwner)" --ref main
```

The build workflow needs no repository secrets. The Manager's release APK falls back to the local debug signing configuration when no private signing file is present. Keep keystores and passwords out of Git.

After the first import, build again from the project directory with `bash tools/termux-build.sh`. That script commits and pushes changed source, dispatches `build.yml`, waits for the run, and downloads its artifacts.

#!/data/data/com.termux/files/usr/bin/bash
# Commit local Hannibomb source changes, push main, dispatch GitHub Actions,
# wait for the arm64 module build, and download the resulting artifacts.
set -Eeuo pipefail

say() { printf '\n[Hannibomb] %s\n' "$*"; }
die() { printf '\n[Hannibomb:ERROR] %s\n' "$*" >&2; exit 1; }

for cmd in git gh; do
  command -v "$cmd" >/dev/null 2>&1 || die "Perintah '$cmd' belum terpasang. Jalankan: pkg install git gh -y"
done

ROOT_DIR="$(git rev-parse --show-toplevel 2>/dev/null || true)"
[[ -n "$ROOT_DIR" ]] || die "Jalankan skrip dari dalam clone Hannibomb."
cd "$ROOT_DIR"

gh auth status --hostname github.com >/dev/null 2>&1 || die "Login GitHub belum aktif. Jalankan: gh auth login --hostname github.com --git-protocol https --web"
FULL_REPO="$(gh repo view --json nameWithOwner --jq .nameWithOwner 2>/dev/null || true)"
[[ -n "$FULL_REPO" ]] || die "Folder ini belum terhubung ke repository GitHub. Jalankan skrip setup Hannibomb terlebih dahulu."

git add -A
if ! git diff --cached --quiet; then
  git commit -m "Update Hannibomb source"
  git push origin main
else
  say "Tidak ada perubahan source; memakai commit main terbaru."
  git pull --ff-only origin main
fi

say "Menjalankan build.yml pada $FULL_REPO..."
PREVIOUS_RUN_ID="$(gh run list --repo "$FULL_REPO" --workflow build.yml --branch main --limit 1 --json databaseId --jq '.[0].databaseId // empty' 2>/dev/null || true)"
gh workflow run build.yml --repo "$FULL_REPO" --ref main
RUN_ID=''
for attempt in $(seq 1 30); do
  RUN_ID="$(gh run list --repo "$FULL_REPO" --workflow build.yml --branch main --limit 1 --json databaseId --jq '.[0].databaseId // empty' 2>/dev/null || true)"
  [[ -n "$RUN_ID" && "$RUN_ID" != "$PREVIOUS_RUN_ID" ]] && break
  sleep 4
done
[[ -n "$RUN_ID" ]] || die "Workflow terkirim, tetapi RUN_ID belum muncul. Buka https://github.com/$FULL_REPO/actions"
RUN_URL="$(gh run view "$RUN_ID" --repo "$FULL_REPO" --json url --jq .url 2>/dev/null || echo "https://github.com/$FULL_REPO/actions/runs/$RUN_ID")"
say "Menunggu: $RUN_URL"
gh run watch "$RUN_ID" --repo "$FULL_REPO" --exit-status

if [[ -d "$HOME/storage/downloads" ]]; then
  OUT_DIR="$HOME/storage/downloads/Hannibomb-Actions-$RUN_ID"
else
  OUT_DIR="$HOME/Hannibomb-Actions-$RUN_ID"
fi
mkdir -p "$OUT_DIR"
gh run download "$RUN_ID" --repo "$FULL_REPO" --dir "$OUT_DIR"
say "Build selesai. Artifact tersimpan di: $OUT_DIR"

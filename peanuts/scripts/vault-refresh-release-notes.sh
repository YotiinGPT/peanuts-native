#!/usr/bin/env bash
set -u
for pair in 0.1.18.2:39:47892713606 0.1.18.3:40:47896360386 0.1.18.4:41:47898846188 0.1.18.5:42:47899382484; do
  IFS=: read -r version build runid <<< "$pair"
  tag="bl2-v$version-alpha-build.$build"
  if ! gh release view "$tag" --json tagName >/dev/null 2>&1; then
    echo "$tag: not published or inaccessible; skipped"
    continue
  fi
  tmp="$(mktemp)"
  cat "docs/vault-release-notes/$version.md" > "$tmp"
  printf '\nBuild #%s — https://github.com/%s/actions/runs/%s\n' "$build" "$GITHUB_REPOSITORY" "$runid" >> "$tmp"
  if gh release edit "$tag" --notes-file "$tmp"; then
    echo "$tag: description updated"
  else
    echo "::warning::Could not update $tag"
  fi
  rm -f "$tmp"
done

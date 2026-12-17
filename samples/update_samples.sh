#!/bin/bash
# Refreshes the feed samples the tests run against: <source>.xml for each feed in constants.kt.
# jurnalmm.ro-<date>.xml are older copies of jurnalmm's feed (web.archive.org), kept for their ads.

cd "$(dirname "$0")" || exit 1

grep -E '^\s*(source|url) = ' ../src/main/kotlin/com/emilburzo/service/constants.kt \
  | sed -E 's/.*"([^"]+)".*/\1/' \
  | paste - - \
  | while read -r source url; do
      echo "$source"
      # the app's user agent (OkHttp's default): some sites answer other clients differently
      if curl -sSfL -m 30 -A okhttp/4.9.3 -o "$source.tmp" "$url" && grep -q '<rss' "$source.tmp"; then
        mv "$source.tmp" "$source.xml"
      else
        echo "  no feed at $url, sample not updated" >&2
        rm -f "$source.tmp"
      fi
    done

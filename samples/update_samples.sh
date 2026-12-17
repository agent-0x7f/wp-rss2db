#!/bin/bash
# Refreshes the feed samples the tests run against: <source>.xml for each feed in constants.kt.
# jurnalmm.ro-<date>.xml are older copies of jurnalmm's feed (web.archive.org), kept for their ads.

cd "$(dirname "$0")" || exit 1

# the app's user agent: some sites answer other clients differently
user_agent="$(sed -nE 's/.*USER_AGENT = "([^"]+)".*/\1/p' ../src/main/kotlin/com/emilburzo/service/http/http.kt)"

grep -E '^\s*(source|url) = ' ../src/main/kotlin/com/emilburzo/service/constants.kt \
  | sed -E 's/.*"([^"]+)".*/\1/' \
  | paste - - \
  | while read -r source url; do
      echo "$source"
      # a query string of its own gets past stale caches (maramuresonline.ro's lasts 30 days)
      if curl -sSfL -m 30 -A "$user_agent" -o "$source.tmp" "$url?t=$(date +%s)" && grep -q '<rss' "$source.tmp"; then
        mv "$source.tmp" "$source.xml"
      else
        echo "  no feed at $url, sample not updated" >&2
        rm -f "$source.tmp"
      fi
    done

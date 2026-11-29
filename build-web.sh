#!/usr/bin/env bash
# Builds the web version of Uniparty (for iPhone / iPad and any browser): docs/gioca/index.html, ONE file with
# everything inside (game code, page, icon). The game core is the same Java code as the Android app, compiled to
# JavaScript with TeaVM (downloaded once from Maven Central into .deps/teavm/, verified by SHA-256).
# The games for two over Wi-Fi need the Android app: a web page can't use the local network that way.
#
# Requirements: JDK 17+, python3, curl.
set -euo pipefail

ROOT="$(cd "$(dirname "$0")" && pwd)"
cd "$ROOT"
DEPS="$ROOT/.deps/teavm"
BUILD="$ROOT/build/web"
# Google's mirror of Maven Central (the main host often answers "slow down" to scripts)
MIRRORS="https://maven-central.storage-download.googleapis.com/maven2 https://repo1.maven.org/maven2"
V=0.17.0
mkdir -p "$DEPS"

fetch() { # group artifact version sha256
    local g="$1" a="$2" v="$3" sha="$4" f="$DEPS/$2-$3.jar"
    if [ ! -f "$f" ]; then
        echo "downloading $a-$v"
        local ok=0
        for try in 1 2 3 4 5 6; do
            for m in $MIRRORS; do
                if curl -fsSL -o "$f.tmp" "$m/${g//.//}/$a/$v/$a-$v.jar"; then ok=1; break 2; fi
            done
            sleep 2
        done
        [ "$ok" = 1 ] || { echo "cannot download $a-$v"; exit 1; }
        mv "$f.tmp" "$f"
    fi
    echo "$sha  $f" | sha256sum -c --quiet -
}

fetch org.teavm teavm-tooling $V fbbcd0cb218267ffcf4acbd7c1f2c95601003e9a81036fefddf9ab99772a2f96
fetch org.teavm teavm-core $V 560e35ffd70535f4ebc120916e97d736b94221b79096f6cbb697270a7a578f19
fetch org.teavm teavm-classlib $V 85a57ea6e5160aed6ba3a432ab7e0288f859fa216d32fa7ef07ec1be6a2e3f2f
fetch org.teavm teavm-jso $V 58b337b93924106bf819c45890c7c231a0c740145afe77795f1e0f099f621d71
fetch org.teavm teavm-jso-apis $V 32d28e39957a41404f53a14c2447d980c7b5074a92414d0972014f448a46fcb2
fetch org.teavm teavm-jso-impl $V ac27263840abed0828a6de4849f30e5a878231b9ab4e956ee621b56133e41f77
fetch org.teavm teavm-platform $V 8a4cf8f10b9bbdb0874d80a7144e43913a299388472c2ff9a411602acc9b5d1f
fetch org.teavm teavm-interop $V 5c8511d71ae6f6d2ca913130393b64a959303e521727b2d9c1a9b1e14519216f
fetch org.teavm teavm-metaprogramming-api $V 00f053ad35ff78312e48eebbf4e1c6cf5f7a1e759b2432ba0b60d6f111bb3bdd
fetch org.teavm teavm-metaprogramming-impl $V 6d2467f92848fb77891a4990e90bdab3e821a08cb5384065eb4a72f9cad22ec9
fetch org.teavm teavm-extension-apis $V 9e867f3760b1c8d86cdb18ec70e429c23fd933021c8c3bb0cc0b727eac3202c0
fetch org.teavm teavm-extension-spi $V 257c8fd341f9eb93052b9eec17c0bb9136bb3d2b1a70f3c4f60061bb203e5260
fetch org.teavm teavm-extension-spi-util $V d94e8d4478c4186d18b657cb67654851d38b9f51d372dc7e7e54e0f3a24347c9
fetch org.teavm teavm-relocated-libs-asm $V 59deba713805038fb9ceb76f002e3ae0e9660ec9815875917f08e0a235b7b1a2
fetch org.teavm teavm-relocated-libs-asm-analysis $V 8ce092f26dc44cffbfd6a23067b0ae43e32f9ddb29efd6e4eed93095a454b04a
fetch org.teavm teavm-relocated-libs-asm-commons $V b877abd3af4f9ae2650aa0cb3577fcbdd66a9a1a1181d545d5f1f20070ea5924
fetch org.teavm teavm-relocated-libs-asm-tree $V e0bd21e6734b1f060c0553c66fe20292f49d146858aec1f1ecfe21f6417885f6
fetch org.teavm teavm-relocated-libs-asm-util $V c69ce1813eaa66643361b70b3f07c13ca924185280c237c832774a2f85eaf431
fetch org.teavm teavm-relocated-libs-hppc $V 7b82fedf747e0bf5d7a50acece86a8a684901e469165a3c5621c653128df4cd6
fetch org.teavm teavm-relocated-libs-rhino $V ea776a11f0233ba9e3fd12faf81cca2101b42443d0d22084e2627898fd7ee76e
fetch commons-cli commons-cli 1.11.0 8f7f8605d68e15bf32db61ec94eac6fdafc51b1bdbe1e0e0802b57d23f387792
fetch com.jcraft jzlib 1.1.3 89b1360f407381bf61fde411019d8cbd009ebb10cff715f3669017a031027560
fetch joda-time joda-time 2.12.2 8d4d807adc8e92a83913d9ccd61e634b4907c78d88f3016d06b3b3d2b4795a02

quiet() { grep -v -e '^Picked up JAVA_TOOL_OPTIONS' || true; }
CP=$(ls "$DEPS"/teavm-*-$V.jar "$DEPS"/commons-cli-1.11.0.jar "$DEPS"/jzlib-1.1.3.jar "$DEPS"/joda-time-2.12.2.jar | tr '\n' ':')

echo "== levels"
python3 tools/genlevels.py levels/levels.txt app/src/it/pixelquest/core/Levels.java

rm -rf "$BUILD"
mkdir -p "$BUILD/classes" "$BUILD/tool" "$BUILD/js" "$BUILD/icons" "$BUILD/desktop"

echo "== compile (game core + web layer; the Wi-Fi link is replaced by web/stub/Net.java)"
SRC=$(ls app/src/it/pixelquest/core/*.java | grep -v '/Net\.java$')
javac -Xlint:-options --release 8 -encoding UTF-8 -cp "$CP" -d "$BUILD/classes" $SRC web/stub/it/pixelquest/core/Net.java \
    web/src/it/pixelquest/web/*.java 2>&1 | quiet
test -f "$BUILD/classes/it/pixelquest/web/WebMain.class"

echo "== java -> javascript (TeaVM $V)"
javac -Xlint:-options -cp "$CP" -d "$BUILD/tool" web/tools/WebBuild.java 2>&1 | quiet
java -cp "$BUILD/tool:$CP" WebBuild "$BUILD/classes" "$BUILD/js" $(echo "$CP" | tr ':' ' ') 2>&1 | quiet | grep -v '^$'
test -f "$BUILD/js/uniparty.js"

echo "== icon"
javac -Xlint:-options --release 8 -d "$BUILD/desktop" app/src/it/pixelquest/core/*.java desktop/src/it/pixelquest/core/*.java desktop/src/it/pixelquest/desktop/*.java 2>&1 | quiet
java -cp "$BUILD/desktop" it.pixelquest.desktop.IconGen "$BUILD/icons" 2>&1 | quiet

echo "== page"
OUT=docs/gioca/index.html   # one file: GitHub Pages serves it, or send it as it is
mkdir -p docs/gioca "$BUILD/artifact"
python3 - "$BUILD/js/uniparty.js" "$BUILD/icons/ic_launcher.png" web/index.html "$OUT" "$BUILD/artifact/index.html" <<'PY'
import base64, re, sys
js = open(sys.argv[1], encoding="utf-8").read().replace("</script", "<\\/script")
icon = base64.b64encode(open(sys.argv[2], "rb").read()).decode()
page = open(sys.argv[3], encoding="utf-8").read().replace("@@ICON@@", icon)
one = page.replace("@@TEAVM@@", js)
open(sys.argv[4], "w", encoding="utf-8").write(one)
print("OK -> %s (%d KB, everything inside)" % (sys.argv[4], len(one.encode()) // 1024))
# the same page as content for a hosted page that wraps it (game code beside it, in uniparty.js)
body = page.replace("<script>\n@@TEAVM@@\n</script>", '<script src="uniparty.js"></script>')
head = re.search(r"<head>(.*?)</head>", body, re.S).group(1)
head = "\n".join(l for l in head.split("\n") if "charset" not in l and 'name="viewport"' not in l)
inner = re.search(r"<body>(.*?)</body>", body, re.S).group(1)
part = '<meta name="claude:viewport-fit-sides" content="cover">' + head + inner
open(sys.argv[5], "w", encoding="utf-8").write(part)
PY
cp "$BUILD/js/uniparty.js" "$BUILD/artifact/uniparty.js"

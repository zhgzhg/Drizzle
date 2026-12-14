<h1>Drizzle</h1>
<img alt="Drizzle" src="https://raw.githubusercontent.com/zhgzhg/Drizzle/master/drizzle-logo.svg?sanitize=true" />

> *The declarative package manager plugin for Arduino IDE [v1.8.x](https://github.com/arduino/Arduino)*

Drizzle installs libraries, platforms, boards, picks board-specific settings, and even installs other Arduino IDE tools
with a single click. __The preferences are described into the sketch's comments or in a separate JSON file__. Switching
between Arduino projects with different settings or compiling them on different environments has never been easier! 

![Build Distribution Jar](https://github.com/zhgzhg/Drizzle/workflows/Build%20Distribution%20Jar/badge.svg)

How It Works
------------

Drizzle operates on top of Arduino IDE's library and board manager. It enables them to provide components, which now
can be described in text form. Because the only change in the sketch is the addition of a few _comments_ or editing
_a separate JSON file_, the sketch will remain compatible with Arduino IDEs which don't have Drizzle installed.


How to Use
----------

1. Create a comment inside the main file of your Arduino sketch (preferably at the beginning).

2. Use markers like `@DependsOn`, `@BoardManager`, `@BoardSettings`, `@Board`, `@Preferences`, and `@ArduinoTool`
to describe the sketch's requirements.
   
   1. You may use some of the __Tools → Drizzle → Auto-generate ... marker__ UI options to let Drizzle fill them as
      a C-style comment at the beginning of your main sketch file, based on IDE's current settings. Depending on
      the environment the result might require adjustments.

3. Save your sketch.


<img alt="Drizzle Sample Usage GIF" src="https://raw.githubusercontent.com/zhgzhg/Drizzle/master/drizzle-sample-usage.gif" />


An example:

```
/*
 * Hello World Arduino sketch.
 *
 * This sketch depends on the libraries and settings described below. You can either manually download
 * them via the Library Manager and select the needed options by hand, or do all of the above
 * via the "Tools -> Drizzle -> Apply Markers" menu command.
 *
 * @BoardManager esp8266::^2.6.3::https://arduino.esp8266.com/stable/package_esp8266com_index.json
 * @Board esp8266::esp8266::NodeMCU 1.0 (ESP-12E Module)
 * @BoardSettings esp8266::NodeMCU 1.0 (ESP-12E Module)::Flash Frequency->40MHz||Flash Mode->QIO
 *
 * @DependsOn Arduino_CRC32::1.0.0
 * @DependsOn Arduino Cloud Provider Examples::*
 * @DependsOn BMP280_DEV::(>= 1.0.8 && < 1.0.16)
 *
 * @Preferences esp8266::esp8266::NodeMCU 1.0 (ESP-12E Module)::compiler.cpp.extra_flags=-std=gnu++14 -DTEST123
 *
 * @ArduinoTool Drizzle::(<0.18.0)::https://github.com/zhgzhg/Drizzle/releases/download/0.18.0/drizzle-0.18.0-dist.zip
 */

// Your sample code follows below just as usual

void setup() {
  pinMode(LED_BUILTIN, OUTPUT);
}

void loop() {
  digitalWrite(LED_BUILTIN, HIGH);
  delay(1000);
  digitalWrite(LED_BUILTIN, LOW);
  delay(1000);
}
```
Like that the code self-explains its dependencies, so anyone interested in compiling it can do that with 2 clicks:

* __Tools → Drizzle → Apply Markers__ menu
* __Verify / Upload__ button

Using and combining Drizzle's markers is always optional.


Alternative Usage
-----------------

The __drizzle.json__ file can be used instead of the annotated comments in the main sketch file, if it's placed next to
it, for describing dependencies and settings. In this case __drizzle.json__ becomes the only settings/dependencies
source, and any Drizzle markers found in the source code will be ignored.

> __Watch out:__ nothing tells you that the markers are ignored. While a __drizzle.json__ exists, editing the markers
> in the sketch has no effect, and `--parse` on a sketch file still shows them (see [CLI Extras](#cli-extras)). And if
> __drizzle.json__ can't be read, e.g. because of a JSON syntax error, the IDE reports the error in its console and
> quietly falls back to the markers.

An example for __drizzle.json__ can read in the [CLI Extras](#cli-extras) section.
 

How to Install
--------------

1. Download the "-dist" ZIP file from the [Releases](https://github.com/zhgzhg/Drizzle/releases)' assets.
2. Unzip it inside **Arduino's installation directory** / **tools**
3. Restart Arduino IDE


How to Update
-------------

When Arduino IDE is opened, Drizzle checks for a newer version and offers to install it. Once it's downloaded, the IDE
restarts: it quits like __File → Quit__ does, asking about unsaved changes first, and starts again the way it was
started (e.g. through `arduino_debug.exe`), with the same sketches open. If you cancel quitting, the new version gets
loaded the next time the IDE starts.

__Tools → Drizzle → Restart Arduino IDE__ restarts the IDE the same way at any time, e.g. after installing tools
marked with `@ArduinoTool`. While an upload, another Drizzle action or a remote command runs, it refuses and says
why.

For a manual update follow the steps in [How to Install](#how-to-Install) .


Supported Markers
-----------------

* __@BoardManager__ _platform_name_::_platform_version_[::_url_of_the_board_manager_json_]
  * Install platforms a.k.a. boards
  * __Respects the first valid marker that's found. The rest will be ignored.__
  * Examples:
    * `@BoardManager Arduino AVR Boards::1.6.4`
    * `@BoardManager esp8266::^2.6.3::https://arduino.esp8266.com/stable/package_esp8266com_index.json`
    * `@BoardManager esp32::>1.0.3::https://dl.espressif.com/dl/package_esp32_index.json`
    * `@BoardManager Raspberry Pi Pico/RP2040::~1.6::https://github.com/earlephilhower/arduino-pico/releases/download/global/package_rp2040_index.json`


* __@Board__ [_provider_package_name_::]_platform_name_::_board_id_ | _board_name_
  * Selects the id/name of the target board. **The ID matching is with priority!**
  * __Respects the first valid marker that's found. The rest will be ignored.__
  * __Not specifying provider package name would make Drizzle to attempt resolving it automatically.__
  * Examples:
    * `@Board arduino::Arduino AVR Boards::Arduino Nano`
    * `@Board esp8266::NodeMCU 1.0 (ESP-12E Module)`
    * `@Board esp32::ESP32 Wrover Module`
    * `@Board esp32::esp32::esp32wrover`
    * `@Board rp2040::Raspberry Pi Pico/RP2040::Raspberry Pi Pico`


* __@DependsOn__ _library_name_::(_library_version_ | _library_uri_)
  * Downloads libraries or installs local ones.
  * __More__ than 1 marker can be used.
  * _library_name_ must be unique. In case of duplicated library names, the first one will be respected.
  * The version can be either specified directly or via conditional expressions.
    * Full list of the supported expressions at: https://github.com/npm/node-semver#ranges
    * In case _library_uri_ is specified instead of _library_version_:
      * _library_name_ must be unique, but is not required to precisely match the actual library name
      * HTTP or HTTPS protocol is supported for .ZIP files directly specified in the URI, or GIT repositories
      * HTTP(S) URLs for git can end with `#tag_or_commit_or_branch_name` reference - see the examples below
      * file:/// prefix can be used to point to local directory containing the library, or to a concrete .ZIP file
  * To achieve better control any transitive dependencies won't be automatically installed, but will be listed in the logs.
  * Examples:
    * `@DependsOn Arduino_CRC32::1.0.0`
    * `@DependsOn Arduino Cloud Provider Examples::*`
    * `@DependsOn BMP280_DEV::(>= 1.0.8 && < 1.0.16)`
  * Examples with files:
    * `@DependsOn Local BMP280_DEV::file:///C:/Users/John/Desktop/BMP280_DEV-1.0.15.zip`
    * `@DependsOn Local BMP280_DEV::file:///C:/Users/John/Desktop/BMP280_DEV_DIRECTORY`
    * `@DependsOn Github's BMP280_DEV::https://github.com/MartinL1/BMP280_DEV/archive/master.zip`
    * `@DependsOn Github's BMP280_DEV::https://github.com/MartinL1/BMP280_DEV.git`
    * `@DependsOn Github's BMP280_DEV::https://github.com/MartinL1/BMP280_DEV.git#V1.0.21`


* __@BoardSettings__ _platform_name_::_board_id_ | _board_name_::_menu_path_[->_option_][||_another_menu_path_->option...]
  * Clicks on the UI options provided by a particular board (and platform)
  * Board ID or name can be used. **Board ID matching is attempted first.**
  * __More__ than 1 marker can be used.
  * To match all platforms and/or board ids or board names a `*` can be used
  * To describe the path to the particular option `->` can be used
  * To separate multiple menu paths `||` can be used
  * Menu matching is case-sensitive
  * Menu matching will be performed in the order of definition and __will stop immediately once a match is found__ for the menu: when
    several matching markers set the same menu, the first one wins, and the later ones still set the other menus. Always define the
    concrete rules in the beginning, and the less concrete at the end.  
  * Examples:
    * `@BoardSettings esp32::esp32wrover::Flash Frequency->40MHz`
    * `@BoardSettings esp32::ESP32 Wrover Module::Flash Frequency->40MHz`
    * `@BoardSettings esp32::*::Flash Frequency->40MHz||PSRAM->Disabled`
    * `@BoardSettings *::*::Upload Speed->115200`

* __@Preferences__ [_provider_package_name_::]_platform_name_::_board_id_ | _board_name_::definition=value[||another_definition=another_value...]
  * At compile time automatically appends arbitrary runtime preference definitions
  * Board ID or name can be used. **Board ID matching is attempted first.**
  * __More__ than 1 marker can be used.
  * All the markers are attempted to be applied while matching against the current selected board.
  * To match all provider packages, platforms, and/or board ids or board names a `*` can be used
  * The matching is case-sensitive
  * The matching will be performed in the order of definition - from top to bottom and from left to right and __will stop immediately once a match is found__
    for the definition: when several matching markers define the same preference, the first one wins, and the later ones still add their other definitions.
Always define the concrete rules in the beginning, and the less concrete at the end.
  * Examples:
    * `@Preferences esp32::esp32::esp32wrover::compiler.cpp.extra_flags=-std=gnu++17 -MMD -c -DMY_DEFINITION||compiler.c.extra_flags=-DMYDEFINITION2`
    * `@Preferences *::esp32::*::compiler.cpp.extra_flags=-std=gnu++14`
    * `@Preferences *::*::compiler.cpp.extra_flags=-std=gnu++14`

* __@ArduinoTool__ _tool_name_::_version_::_tool_zip_url_
  * Installs an Arduino tool from __ZIP__ archive into the IDE. The tool is unzipped inside Arduino IDE's installation directory / tools,
    and will require restarting the IDE in order to be activated.
  * This marker __works a bit different compared to _@DependsOn___. It performs __supervising work rather than actual dependency version
    management__. It should be used with caution as it has the potential of installing unwanted software. 
  * The _version_ __field serves as a condition__ when _tool_zip_url_ to be installed.
  * Version information of the already installed tool is obtained from the meta information inside the JAR file. If it doesn't contain
    _MANIFEST.MF,_ or it's lacking an _Implementation-Version_ entry no actions will be taken. Otherwise, Drizzle will attempt installing the
    tool from _tool_zip_url_.
  * The _tool_name_ must match the name of the directory containing the actual tool. It has to be unique. In the case of several duplicating
    names the first one will be respected.
  * Examples:
    * `@ArduinoTool Drizzle::(<0.18.0)::https://github.com/zhgzhg/Drizzle/releases/download/0.18.0/drizzle-0.18.0-dist.zip`
    * `@ArduinoTool Drizzle::*::file:///C:/Users/John/Drizzle/drizzle.zip`
    * `@ArduinoTool EspExceptionDecoder::(<=1.0.0)::https://github.com/me-no-dev/EspExceptionDecoder/releases/download/2.0.3/EspExceptionDecoder-2.0.3.zip`


CLI Extras
----------

Drizzle offers CLI parsing of any Arduino sketch file, printing the recognized marker settings in JSON format. The reverse operation, where
from JSON file Drizzle markers will be produced is also supported.

`--parse` behaves differently for a sketch folder and for a sketch file:

* __Sketch folder__ (`--parse ./my-project`): like the IDE, it respects __drizzle.json__. If the folder contains one,
  its settings are printed in the same JSON format and the markers are ignored; otherwise the markers of the main sketch
  file (`my-project.ino`) are. An unreadable __drizzle.json__ makes it fail with exit code -5 instead of falling back
  to the markers.
* __Sketch file__ (`--parse ./my-project/my-project.ino`): it always parses that file's markers, even when a
  __drizzle.json__ sits next to it.

For e.g. `java -jar drizzle-0.18.0-with-deps.jar --parse hello-world.ino` will produce:

```
{
  "board_manager": {
    "platform": "esp8266",
    "version": "^2.6.3",
    "url": "https://arduino.esp8266.com/stable/package_esp8266com_index.json"
  },
  "board": {
    "providerPackage": "esp8266",
    "platform": "esp8266",
    "name": "NodeMCU 1.0 (ESP-12E Module)"
  },
  "board_settings": [
    {
      "board": {
        "platform": "esp8266",
        "name": "NodeMCU 1.0 (ESP-12E Module)"
      },
      "clickable_options": [
        [
          "Flash Frequency",
          "40MHz"
        ],
        [
          "Flash Mode",
          "QIO"
        ]
      ]
    }
  ],
  "libraries": {
    "BMP280_DEV": {
      "version": "(>= 1.0.8 && < 1.0.16)",
      "arduinoCliFmt": "BMP280_DEV@1.0.8"
    },
    "Arduino_CRC32": {
      "version": "1.0.0",
      "arduinoCliFmt": "Arduino_CRC32@1.0.0"
    },
    "Arduino Cloud Provider Examples": {
      "version": "*",
      "arduinoCliFmt": "Arduino Cloud Provider Examples"
    }
  },
  "preferences": [
    {
      "board": {
        "providerPackage": "esp8266",
        "platform": "esp8266",
        "name": "NodeMCU 1.0 (ESP-12E Module)"
      },
      "preferences": {
        "compiler.cpp.extra_flags": "-std=gnu++14 -DTEST123"
      }
    }
  ],
  "arduino_ide_tools": {
    "Drizzle": {
      "version": "(<0.18.0)",
      "url": "https://github.com/zhgzhg/Drizzle/releases/download/0.18.0/drizzle-0.18.0-dist.zip"
    }
  }
}
```

Executing on the above JSON `java -jar drizzle-0.18.0-with-deps.jar --rev-parse hello-world.json` will produce:

```
@BoardManager esp8266::^2.6.3::https://arduino.esp8266.com/stable/package_esp8266com_index.json
@Board esp8266::esp8266::NodeMCU 1.0 (ESP-12E Module)
@BoardSettings esp8266::NodeMCU 1.0 (ESP-12E Module)::Flash Frequency->40MHz||Flash Mode->QIO
@DependsOn BMP280_DEV::(>= 1.0.8 && < 1.0.16)
@DependsOn Arduino_CRC32::1.0.0
@DependsOn Arduino Cloud Provider Examples::*
@Preferences esp8266::esp8266::NodeMCU 1.0 (ESP-12E Module)::compiler.cpp.extra_flags=-std=gnu++14 -DTEST123
@ArduinoTool Drizzle::(<0.18.0)::https://github.com/zhgzhg/Drizzle/releases/download/0.18.0/drizzle-0.18.0-dist.zip
```


Using in Automated CI/CD Environments
-------------------------------------

With the help Drizzle's JSON output, `jq`, and `arduino-cli` (or its
predecessor `arduino-builder`) an automatic compilation from the command
line can be achieved. A couple of examples are given below:

Assuming the execution happens inside
[arduinoci/ci-arduino-cli container](https://hub.docker.com/r/arduinoci/ci-arduino-cli/tags).

#### Install Drizzle:

```
DRIZZLE_VER="0.18.0"

set -x
if [[ ! -f "Drizzle/tool/drizzle-$DRIZZLE_VER-with-deps.jar" ]]; then
  apt update && apt -y install wget unzip jq openjdk-17-jdk-headless
  rm -fr Drizzle
  wget https://github.com/zhgzhg/Drizzle/releases/download/$DRIZZLE_VER/drizzle-$DRIZZLE_VER-dist.zip
  unzip drizzle-$DRIZZLE_VER-dist.zip
fi
```

#### Produce Drizzle JSON file:

Parse the project folder, not the `.ino` file, so a __drizzle.json__ of the project is respected just like in the IDE:

```
java -jar Drizzle/tool/drizzle-$DRIZZLE_VER-with-deps.jar --parse ./my-project >my-project.json
```

#### Install custom boards from URL, update indexes:

```
arduino-cli core update-index --additional-urls $(jq -r .board_manager.url ./my-project.json)
arduino-cli update
```

#### Extract FQBN, install libraries, extract compile preferences, and run a compilation:

```
set -x

ARDUINO_LIBRARY_ENABLE_UNSAFE_INSTALL="true" # allows installation from external HTTPS / GIT locations

FQBN=$(jq -r '[.board.providerPackage,.board.platform,.board.name] | "\(.[0]):\(.[1]):\(.[2])"' ./my-project.json)

PP=$(jq -r '[.board.providerPackage] | "\(.[0])"' ./my-project.json)
PF=$(jq -r '[.board.platform] | "\(.[0])"' ./my-project.json)
BN=$(jq -r '[.board.name] | "\(.[0])"' ./my-project.json)

while IFS= read -r lib ;
do
  arduino-cli lib install -v $lib
done <<< $(jq -r '.libraries | map(.arduinoCliFmt) | .[]' ./my-project.json)
BPS=$(jq -r 'first(.preferences | to_entries | .[] | select(((.value.board.providerPackage == "'"$PP"'" and .value.board.platform == "'"$PF"'") or (.value.board.providerPackage == "'*'" and .value.board.platform == "'*'")) and .value.board.name == "'"$BN"'")) | .value.preferences | to_entries | map("--build-property \"" + .key + "=" + .value + "\"") | join(" ")' ./my-project.json)
eval "BPSE=($BPS)"


arduino-cli compile -v --fqbn "$FQBN" "${BPSE[@]}" ./my-project
```


Remote Control (for LLM agents and scripts)
-------------------------------------------

Inside Arduino IDE __1.8.19__, Drizzle accepts commands from programs running on the same computer: an LLM agent
or a script can compile a sketch exactly like the __Verify__ button does, upload it like the __Upload__ button does,
read what the board prints in the __Serial Monitor__, apply the markers, or get auto-generated markers, while the
user watches the results in the IDE.

When the IDE starts, Drizzle writes a launcher that starts its CLI with the IDE's own Java:

* Windows: `%USERPROFILE%\.drizzle\bin\drizzle.cmd`
* Linux / macOS: `~/.drizzle/bin/drizzle`

```
drizzle --remote list                                   # running IDEs and their open sketches
drizzle --remote open --sketch ~/Arduino/blink
drizzle --remote apply-markers --sketch ~/Arduino/blink
drizzle --remote compile --sketch ~/Arduino/blink       # errors come back as file/line/column/message
drizzle --remote compile --sketch ~/Arduino/blink --export   # also saves the binaries into the sketch folder
drizzle --remote list-ports                             # what Tools > Port offers, with USB ids and recognised boards
drizzle --remote upload --sketch ~/Arduino/blink --port COM5
drizzle --remote serial-open --baud 115200              # Tools > Serial Monitor
drizzle --remote serial-log --from upload --wait-for-regex "READY" --timeout 20
drizzle --remote autogen-markers --sketch ~/Arduino/blink --mode all
drizzle --remote list-fqbns
drizzle --remote cancel <job-id>                        # stops a running command
```

Every command prints one JSON object, and the exit code tells what to do next (see `drizzle --help`). Commands
refuse to work over unsaved changes in the IDE; files changed, added or deleted on disk get reloaded in the IDE
first. Only one command runs at a time. `apply-markers`, `compile`, `upload` and `autogen-markers` also don't overlap
with Drizzle actions started in the IDE, __Verify__ or __Upload__: whichever starts second is refused as busy. A
remote command that hangs (e.g. on a stalled download) can be stopped from the IDE via
__Tools → Drizzle → Cancel Remote Command__.

`compile --export` works like __Sketch → Export compiled Binary__: the IDE also copies the compiled binaries into the
sketch folder (some platforms, like esp32, add more in a subfolder), and the result lists the files it added or
changed; files a later export rewrites unchanged aren't listed again. It fails when nothing gets exported, e.g.
because the board's platform doesn't support exporting, and, as in the IDE, for read-only sketches such as the
bundled examples.

`upload` selects the port given with `--port` as __Tools → Port__ would, and pauses an open Serial Monitor or Plotter
during the upload, as the __Upload__ button does. With `--programmer <id>` (see `list-programmers`) it works like
__Upload Using Programmer__. It doesn't show the IDE's dialogs: when no port is selected, or a network board asks for
its password, it fails and tells why instead.

While the IDE's __Serial Monitor__ or __Serial Plotter__ is open, Drizzle records what it receives, in memory, with
each line's arrival time, along with what happens meanwhile: uploads, pauses, closing, a new baud rate. `serial-log`
returns the lines in batches, from the start, the last upload, a line number or a time, up to a time or the newest
line; it can also wait for a line matching `--wait-for-regex`, or simply collect what arrives for `--timeout` seconds.
It doesn't run as a job, so it works while other commands run. `serial-open` opens the Serial Monitor like
__Tools → Serial Monitor__ (optionally choosing `--port` and `--baud`), `serial-send --text` sends a line to the board
like the monitor's input field, and `serial-close` closes the monitor to free the port for other programs. The windows
stay visible; what remote commands do with them shows in the IDE's console, and __Clear__ also clears the record.
Monitors of network boards aren't recorded.

[skills/drizzle-arduino/SKILL.md](skills/drizzle-arduino/SKILL.md) is a ready-made skill that teaches an LLM agent
(e.g. Claude Code) how to use it. To install it for all your projects:

```
npx skills add https://github.com/zhgzhg/Drizzle.git -g --skill drizzle-arduino
```

Without `-g` it's installed into the current project only. Alternatively, copy the `skills/drizzle-arduino` folder
into your agent's skills folder, e.g. `~/.claude/skills/` for Claude Code.

The skill itself is only a pointer: it has the agent run `drizzle --guide`, which prints the instructions of the
installed Drizzle, and `drizzle --guide markers`, the reference for the markers and __drizzle.json__. Since these come
with Drizzle, the skill stays current when Drizzle gets updated; it needs installing only once.

How it works and how it's protected:

* The HTTP API listens on the loopback interface only, on a random port.
* Each running IDE writes `instance-<pid>.properties` with the port and a random token into `~/.drizzle/instances`,
  next to the launcher. Requests without the token, and requests coming from web pages, are rejected.
* The CLI finds the IDE that has the sketch open, and deletes the files of IDEs that are no longer running.
* `apply-markers` does what __Tools → Drizzle → Apply Markers__ does, including installing platforms from
  `@BoardManager` URLs. Only point it at sketches you trust.


How To Compile
--------------

1. `mvnw com.googlecode.maven-download-plugin:download-maven-plugin:wget@install-arduino-libs`
2. `mvnw clean package`

# sim-fix-agent

Java agent that null-guards `SimulatorDeviceType.intFromNumberOrString` in
JetBrains IDEs so iOS simulators are detected again after installing
Xcode 27 beta.

## Background

**This agent implements the workaround documented in YouTrack ticket
[KMT-2632][].**

The ticket describes a `NullPointerException` in
`SimulatorDeviceType.intFromNumberOrString` that prevents iOS simulators from
appearing in JetBrains IDEs after Xcode 27 beta is installed. The workaround
— null-guarding the problematic method via a Java agent — is taken directly
from the discussion in that ticket. Check [KMT-2632][] for the latest status
on an official fix from JetBrains.

[KMT-2632]: https://youtrack.jetbrains.com/issue/KMT-2632

## Requirements

- JDK 17 or newer (`javac`, `jar`, `curl` on `PATH`)

## Build

From the project root, run `./build.sh`, or the equivalent commands by hand:

```sh
mkdir -p build/classes
curl -fsSL -o build/asm.jar \
  https://repo1.maven.org/maven2/org/ow2/asm/asm/9.7.1/asm-9.7.1.jar
unzip -o -q build/asm.jar -d build/asm
javac --release 17 -cp build/asm.jar -d build/classes src/SimFixAgent.java
jar cfm sim-fix-agent.jar manifest.txt -C build/classes . -C build/asm org
```

Output: `sim-fix-agent.jar` (~130 KB, ASM bundled in).

## Verify (optional)

```sh
mkdir -p smoke/classes
javac --release 17 -d smoke/classes \
  smoke/src/com/jetbrains/cidr/execution/simulatorSupport/SimulatorDeviceType.java \
  smoke/src/SmokeTest.java
java -cp smoke/classes SmokeTest                       # reproduces the NPE
java -javaagent:sim-fix-agent.jar -cp smoke/classes SmokeTest   # null returns 0
```

## Install

1. In the IDE: **Help → Edit Custom VM Options…**
2. Add one line, using the absolute path to the jar:
   ```
   -javaagent:/absolute/path/to/sim-fix-agent.jar
   ```
3. Restart the IDE.

On startup, `idea.log` should show:

```
[sim-fix-agent] loaded; will patch com/jetbrains/cidr/execution/simulatorSupport/SimulatorDeviceType
[sim-fix-agent] patched com/jetbrains/cidr/execution/simulatorSupport/SimulatorDeviceType
```

The second line fires the first time the iOS code touches that class.

## Uninstall

Remove the `-javaagent:` line from custom VM options and restart.

## Failure mode

If JetBrains refactors the target class so the patch no longer applies, the
agent logs `patch failed, leaving class untouched` and falls through — the IDE
boots normally, just without the fix.

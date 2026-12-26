# AA RegEx

AA RegEx is a custom Automation Anywhere package that adds regular-expression actions for bots:

- **RegEx partial match** checks whether any part of an input string matches a regex pattern.
- **Extract named RegEx group** finds all matches and returns the values captured by a specified named group as a list.

Both actions support choosing whether matching is case-sensitive.

## Using the actions

Patterns use [Java regex syntax](https://docs.oracle.com/en/java/javase/11/docs/api/java.base/java/util/regex/Pattern.html).

- **Match case** is off by default. When it is off, case is ignored for all letters, including accented ones.
- **Extract named RegEx group** needs a named group in the pattern, such as `(?<name>\w+)`. Group names can contain only letters and digits, and must start with a letter.
- A match in which the group took no part adds nothing to the list. For example, extracting `digit` from `a1 b a2` with `a(?<digit>\d)|b` returns `1` and `2`. The list can therefore be shorter than the number of matches, so don't pair up lists from different groups by position when a group is optional.
- The bot gets an error if the pattern is empty or invalid, if the named group is not in the pattern, or if matching takes longer than 60 seconds.

## Requirements

- Java 11
- The package SDK libraries required by the Gradle build in the `libs` directory

## Build

From the repository root, run:

```text
./gradlew.bat clean build shadowJar
```

In PowerShell, the equivalent command is:

```powershell
.\gradlew.bat clean build shadowJar
```

The Gradle wrapper downloads and uses the configured Gradle version. The build and Shadow JAR outputs are written under `build/`.

# Go to Implementation in Right Split

[English](README.md) | [中文](README.zh-CN.md)

Local IntelliJ IDEA plugin that adds an editor action:

```text
Go to Implementation in Right Split
```

It keeps the current call-site editor in place and opens the resolved declaration or implementation in the right editor split.

## Usage

- Put the caret on a method/class/reference.
- Use editor right-click menu → `Go to Implementation in Right Split`.
- Or use the shortcut:

```text
Ctrl + Alt + B
```

On a Windows keyboard connected to macOS, this shortcut uses the physical `Ctrl` and `Alt` keys.

## Documentation Language

This repository provides documentation in English and Simplified Chinese:

- [English](README.md)
- [中文](README.zh-CN.md)

The plugin action name stays in English for now:

```text
Go to Implementation in Right Split
```

Keeping the action name in English makes it easy to search from IntelliJ IDEA's `Find Action`.

## Behavior

- One implementation: opens it in the right split.
- Multiple implementations: shows a chooser, then opens the selected target in the right split.
- No implementation but declaration exists: opens the declaration.
- No target: shows an info dialog.

## Build

```bash
./gradlew test
./gradlew buildPlugin
```

The plugin zip is generated under:

```text
build/distributions/
```

## Install

In IntelliJ IDEA:

```text
Settings → Plugins → ⚙ → Install Plugin from Disk
```

Select:

```text
build/distributions/idea-go-to-implementation-split-0.1.0.zip
```

Restart IDEA if prompted.

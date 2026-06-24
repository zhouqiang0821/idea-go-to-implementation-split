# Go to Implementation in Right Split

[English](README.md) | [中文](README.zh-CN.md)

一个本地 IntelliJ IDEA 插件，用来新增编辑器动作：

```text
Go to Implementation in Right Split
```

它会保留当前调用入口所在的编辑器位置，并把解析到的声明或实现打开到右侧编辑器分屏中。

## 使用方式

- 把光标放到方法、类、接口方法调用或其他引用上。
- 在编辑器里右键，选择 `Go to Implementation in Right Split`。
- 或者使用快捷键：

```text
Ctrl + Alt + B
```

如果你是在 macOS 上使用 Windows 键盘，这里的快捷键就是物理键盘上的 `Ctrl` 和 `Alt`。

## 文档语言

本仓库提供英文和简体中文两份文档：

- [English](README.md)
- [中文](README.zh-CN.md)

插件动作名称目前仍保持英文：

```text
Go to Implementation in Right Split
```

这样在 IntelliJ IDEA 的 `Find Action` 里搜索会更稳定。

## 行为说明

- 只有一个实现：直接在右侧分屏打开。
- 有多个实现：先弹出选择框，选中后在右侧分屏打开。
- 没有实现但能找到声明：在右侧分屏打开声明。
- 找不到目标：显示提示信息，不跳转。

## 构建

```bash
./gradlew test
./gradlew buildPlugin
```

插件 zip 会生成在：

```text
build/distributions/
```

## 安装

在 IntelliJ IDEA 中：

```text
Settings → Plugins → ⚙ → Install Plugin from Disk
```

选择：

```text
build/distributions/idea-go-to-implementation-split-0.1.0.zip
```

如果 IDEA 提示重启，按提示重启即可。

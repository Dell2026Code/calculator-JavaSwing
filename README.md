# 计算器（Java Swing）

一个基于 Java Swing 的桌面计算器，仿 Windows 计算器外观，支持**标准**与**科学**两种模式。表达式实时显示、即时预览计算结果，按 `=` 后把结果补全到等式末尾。

纯本地程序，无网络请求、无第三方依赖，使用 JDK 自带 Swing 即可运行。

- GitHub 仓库：https://github.com/Dell2026Code/calculator-JavaSwing

---

## 一、功能特性

### 1. 双模式切换

点击左上角的三条杠菜单，可在两种模式间切换，当前模式打勾：

- **标准**：竖向 4×6 键盘，窗口 360×560。
- **科学**：横向布局，左侧 5×5 函数区 + 右侧数字键盘，窗口 730×540。

切换模式不会清空当前表达式和结果。

### 2. 通用功能（两种模式均可用）

- 表达式实时显示：上行显示完整表达式（如 `7+8`、`9×6−3`），下行显示当前结果。
- 四则运算 `+ − × ÷`，支持运算优先级与括号。
- 百分号 `%`、`1/x`、`x²`、`√x`、正负号 `+/−`。
- 清除：`C` 全部清除、`CE` 清当前输入、`←` 退格。
- 存储：`MC`、`MR`、`M+`、`M-`、`MS`、`M▾`。
- 历史记录：点击右上角历史图标查看最近的等式。
- 键盘输入：数字键、运算符、`Enter` 等于、`Backspace` 退格、`Esc` 清除。

### 3. 科学模式专属函数

左侧函数区按钮排列：

```text
sin      cos      tan      cot      DEG
arcsin   arccos   arctan   arccot   RAD
ln       log      xʸ       n√x      π
e        n!       nPr      nCr      %
(        )        1/x      x²       √x
```

- `sin / cos / tan / cot`：按当前角度单位（DEG 角度 / RAD 弧度）计算。
- `arcsin / arccos / arctan / arccot`：输入比值，输出角度（DEG 输出度数，RAD 输出弧度）。
- `ln / log`：自然对数与常用对数。
- `xʸ`：幂运算；`n√x`：n 次根；`n!`：阶乘；`nPr / nCr`：排列组合。
- `π / e`：数学常量。
- `DEG / RAD`：角度单位切换，当前单位高亮。

除零、负数开平方、对数非正数、定义域错误等会显示错误提示，不会崩溃。

---

## 二、项目结构

```text
CalculatorSwing/
├── README.md                        本说明文档
├── run-tests.sh                     一键运行全部测试（41 项）
├── src/calculator/
│   ├── CalculatorApp.java           程序入口
│   ├── engine/                      计算引擎
│   │   ├── AngleMode.java           角度单位枚举（DEG / RAD）
│   │   ├── MathFunctions.java       三角、对数、阶乘、排列组合等数学函数
│   │   ├── ExpressionParser.java    表达式递归下降解析器
│   │   └── CalculatorEngine.java    状态管理、输入处理、存储功能
│   └── ui/                          界面
│       ├── Theme.java               颜色与字体常量
│       ├── RoundButton.java         圆角按钮
│       ├── IconButton.java          标题栏图标按钮
│       ├── AngleButton.java         角度单位按钮
│       └── CalculatorFrame.java     主窗口、布局与事件分发
└── test/                            回归测试
    ├── ScientificCalcTest.java      科学计算与标准模式（23 项）
    ├── InverseFuncTest.java         反三角函数（8 项）
    └── EqualsPlanATest.java         等号行为（10 项）
```

---

## 三、运行方法

### 方式一：IntelliJ IDEA

1. 用 IDEA 打开本项目目录（`CalculatorSwing`）。
2. 确认 JDK 已配置（JDK 8 / 11 / 17 / 21 均可，无需 Maven/Gradle）。
3. 打开 `src/calculator/CalculatorApp.java`。
4. 右键 → **Run 'CalculatorApp.main()'**（或点右上角绿色三角）。

### 方式二：命令行

在项目根目录执行：

```bash
javac -encoding UTF-8 -d out $(find src -name "*.java" | sort)
java -cp out calculator.CalculatorApp
```

---

## 四、运行测试

项目根目录执行（Git Bash）：

```bash
bash run-tests.sh
```

看到 `=== ALL TESTS PASSED ===` 即表示 41 项测试全部通过。脚本会编译源码与测试到 `out/test-classes/`，该目录已被 `.gitignore` 忽略。

---

## 五、环境要求

- JDK 8 及以上（推荐 JDK 17）。
- 无外部依赖、无需联网。
- 测试脚本需要 Bash 环境（Git Bash / Linux / macOS）。

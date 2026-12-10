# 控制台扫雷 Minesweeper

Echo Lab 2026 Java 招新项目 —— **选项一：控制台扫雷游戏**。

纯 Java 17 实现的命令行扫雷：动态布雷、首步安全、BFS 空白级联展开、行列对齐的棋盘渲染，
以及对各种非法输入的友好提示。项目不使用任何第三方依赖，仅用 JDK 自带的 `javac` / `java`
即可编译运行。

## 功能一览

- **网格与地雷模型**：9×9 棋盘、10 颗雷；每个格子有未翻开（#）、已翻开、插旗（F）三种状态，地雷以 * 显示。
- **首步安全**：玩家第一次翻开时才真正的布雷，且以首击格为中心的 3×3 区域内保证没有地雷。
- **指令**：
  - `o 行 列` / `open 行 列`（也可写 `打开`）：翻开格子
  - `f 行 列` / `flag 行 列`（也可写 `插旗`）：切换插旗
  - `h` / `help` / `?`：查看帮助；`q` / `quit` / `exit` / `退出`：退出
  - 列号支持数字或字母，例如 `o 3 D` 等价于 `o 3 4`（列号超过 26 时继续用 `AA`、`AB`、…、`AD` 表示）。
- **规则约束**：已翻开的格子不能再翻开或插旗；插旗的格子翻开时会被锁定并给出提示；
  数字格显示周围地雷数。
- **级联展开**：翻开的格子若周围没有雷，则以 BFS 自动展开周围 8 格，直到数字格边缘停止。
- **胜负结算**：踩雷后揭开全部地雷（踩中的那颗以 X 高亮），插旗保留；所有非雷格翻开即获胜。
- **健壮输入**：空回车、字母、负数、零、超大数、越界坐标、参数数量不对、未知指令等
  均给出明确提示并回到提示符，不会抛出运行时异常导致崩溃；输入流关闭（EOF）时正常退出。

## 系统架构与主要类职责

```
src/main/java/com/echolab/minesweeper/
├── App.java                  程序入口：组装依赖并启动游戏
├── model/                    领域模型，不含任何输入输出
│   ├── Position              不可变坐标 record（行列均从 1 开始），含 isInside 范围判断
│   ├── Cell                  单个格子：是否地雷、格子状态、周围雷数
│   ├── CellState             格子状态枚举：COVERED / REVEALED / FLAGGED
│   ├── Board                 二维格子矩阵：取格、放雷、统计周围雷数、判断空区
│   ├── Difficulty            难度参数（名称、行、列、雷数）
│   ├── BeginnerDifficulty    初级 9×9 / 10 雷
│   ├── IntermediateDifficulty 中级 16×16 / 40 雷
│   ├── AdvancedDifficulty    高级 16×30 / 99 雷
│   ├── DifficultyCatalog     难度预设集合
│   └── GameStatus            对局状态枚举：IN_PROGRESS / LOST / WON
├── service/                  业务逻辑
│   ├── GameService           扫雷核心规则：布雷、翻开、插旗、级联、胜负判定
│   ├── ActionResult          一次操作的结果枚举（成功、越界、踩雷、已翻……）
│   └── GameRunner            主循环：读指令 → 交给 GameService → 刷新棋盘
├── ui/                       控制台交互与展示
│   ├── Command               一条解析后的指令（类型、坐标、错误信息）
│   ├── CommandType           指令类型枚举：OPEN / FLAG / HELP / QUIT / INVALID
│   ├── Coordinate            用户输入的原始坐标
│   ├── BoardRenderer         把棋盘渲染成行列对齐的文本
│   └── ConsoleView           所有面向玩家的文字输出（欢迎、帮助、提示、结果）
└── util/                     通用工具
    ├── ConsoleIO             控制台读写封装（UTF-8 输出、EOF 返回 null）
    └── InputParser           字符串解析辅助（分词、正整数、列字母等），不抛异常
```

各层之间单向依赖：`App → ui → service → model`，`ui` / `service` 可借助 `util`。
`model` 不依赖任何其他包；`GameService` 不直接打印，`ConsoleView` 不参与规则判断，
避免了"万能类"。

| 类 | 职责 |
| --- | --- |
| `App` | 入口，创建 `ConsoleIO`、`ConsoleView`、`BoardRenderer`、难度与 `GameRunner` 并启动。 |
| `GameRunner` | 读取一行输入、解析为 `Command`、调用 `GameService`，再由 `ConsoleView` 展示结果；处理退出与 EOF。 |
| `GameService` | 唯一的规则中心：首次翻开时动态布雷（3×3 安全区）、翻开与插旗的合法性校验、BFS 级联、胜利/失败判定。 |
| `Board` / `Cell` / `Position` | 数据结构实体，只负责存取与简单的邻接计算。 |
| `Command` / `InputParser` | 把任意用户输入安全地翻译成指令，绝不抛出异常。 |
| `ConsoleView` / `BoardRenderer` | 负责界面文字；`BoardRenderer` 负责列宽对齐与符号映射。 |
| `ConsoleIO` | 屏蔽底层 I/O 细节，统一输出编码，必要时返回 `null` 表示输入结束。 |

## 编译与运行指南

环境要求：JDK 17 或以上（项目在 JDK 21 下开发，未使用任何第三方依赖）。

### 方式一：命令行

在项目根目录下执行（Windows CMD / PowerShell / Git Bash / Linux / macOS 均可）：

```bash
# 编译：所有源文件输出到 out/
javac --release 17 -encoding UTF-8 -d out $(find src/main/java -name "*.java")

# 运行
java -cp out com.echolab.minesweeper.App
```

Windows CMD 下 `find` 不可用时，用 `dir /s /b` 列出源文件再一起编译：

```bat
dir /s /b src\main\java\*.java > sources.txt
javac --release 17 -encoding UTF-8 -d out @sources.txt
java -cp out com.echolab.minesweeper.App
```

PowerShell 下可以写：

```powershell
javac --release 17 -encoding UTF-8 -d out (Get-ChildItem -Recurse src\main\java\*.java).FullName
java -cp out com.echolab.minesweeper.App
```

或者直接在 IDEA 中运行（见方式二）。

`out/` 目录已在 `.gitignore` 中忽略，不会被提交。
棋盘符号均为单宽字符（`#` 未翻开、`F` 插旗、`*` 地雷、`X` 踩中的地雷），所以任何终端下
行列都能对齐；若某个终端里 `#`、`*` 显示成双倍宽度，可以把 `BoardRenderer` 中的
`SYMBOL_WIDTH` 改为 `2` 重新编译。

### 方式二：IntelliJ IDEA

1. 用 IDEA `File → Open` 打开项目根目录，JDK 选择 17 或以上。
2. 等待索引完成后，直接运行 `com.echolab.minesweeper.App` 的 `main` 方法即可。

### 快速上手

```
> o 5 5
> f 1 1
> o 3 D
> h
> q
```

## 遇到的困难与解决体会

1. **首步安全与布雷时机**：最初在构造棋盘时就随机布雷，结果无法保证第一次点击不是雷。
   后来改为"延迟布雷"：第一次有效翻开时才生成地雷，先从全部格子中去掉首击周围的 3×3 区域，
   再用 Fisher–Yates 洗牌抽出所需数量的雷。这样既保证了首击安全，首击附近也一定是空白区，
   开局体验更好。体会是：把"何时生成数据"纳入设计，往往比事后修补更简单。

2. **行列对齐的显示**：中文终端里汉字的宽度、数字的宽度、序号位数（9 与 16 行）都不同，
   简单的 `printf` 对齐会错位。解决方法是把每列统一成固定显示宽度，表头字母和格子符号
   使用同一套宽度与偏移量计算，序号列宽度随最大行号动态变化；列号超过 26 时用 `AA`、
   `AB` 这样的两位字母表示，并重新计算内边距，保证表头与格子上下对齐。

3. **输入健壮性**：`Scanner.nextInt()` 遇到字母会抛 `InputMismatchException`，`Integer.parseInt`
   遇到超大数字会抛 `NumberFormatException`。最终把"解析"与"执行"分开：`InputParser` 先做
   预校验（只由数字组成的字符串才转整数），`Command.parse` 只返回合法的 `Command` 或携带
   错误信息的 `INVALID`，主循环永远不会因为输入而崩溃。同时支持了全角空格、字母列号、
   大小写指令等常见"手误"。

4. **级联展开与胜负判定**：一开始用递归展开空白区，在高级 16×30 的大棋盘上有栈溢出风险。
   改为用 `ArrayList` + 头指针实现的 BFS 队列，展开时跳过已翻开和已插旗的格子；胜利条件
   通过维护"已翻开的非雷格计数"，与 `总格数 - 雷数` 比较，避免每次遍历全盘。

5. **代码分层与个人习惯**：写的过程中曾把渲染逻辑混进 `GameService`，导致显示细节和游戏规则
   互相纠缠。拆分为 `GameService`（只返回 `ActionResult`）与 `ConsoleView` / `BoardRenderer`
   （只负责输出）之后，每一步改动都只需碰一个类，调试成本明显下降，也真正体会到
   "高内聚、低耦合"的价值。

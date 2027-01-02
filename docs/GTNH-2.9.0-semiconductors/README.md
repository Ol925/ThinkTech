# GTNH 2.9.0 半导体配方与六代光刻机分工

**建议采用方案 C。前两代单次曝光，第三代第一次让不同机器处理同一片晶圆，第四代起让套刻精度成为主升级项。** 功率 IC 与处理器、存储器分别规划。前者既要供能源仓和动力仓用的芯片，也要供聚变和储能用的整片晶圆。

[配方明细表（TSV）](recipes.tsv)可按主产物标识、配方表、EU/t、基准刻数和洁净标记筛选。本页的「建议」为候选设计，后面各配方表为 NH 现状。首代新增功率 IC 和后五代都还没有实现。

## 建议的机器分工

起始电压只决定何时值得建设平台。右侧每个产品还要分别校验衬底、制版、供电和投料。旧机可以继续量产成熟产品，后期新机负责需要它的曝光环节。表中对化学或束流产品的分工表示配套工序，成品仍经原设备处理。

| 平台与建议起点 | 主力产品 | 功率 IC 整片线 | 玩家新增操作 |
|---|---|---|---|
| 一代投影步进，IV | 现有普通 SMD 晶体管、二极管和混合版。可补逻辑 IC、简易 SoC | 增补 ULPIC、LPIC、PIC，PIC 可留整片供升级 | 固定掩模，逐场步进。新增产品独立选版 |
| 二代双台干式，LuV | ASMD 晶体管与二极管，RAM、NAND、NOR、CPU、SoC | 量产 PIC，配套 IV 化学 HPIC、LuV 化学 UHPIC | 测量与曝光重叠，两台共用一套扫描光路。每片只用一张版 |
| 三代浸没，ZPM | XSMD 光学贴片有源器件、ASoC、NanoCPU、QBit 量产线 | W4 制 NPIC，配套 PPIC。PPIC 切片仍到 UV | 普通款单曝，精选产品采用基础层＋关键层。引入浸没水路 |
| 四代磁悬浮精密扫描，UV | 晶体 CPU、晶体 SoC、原始高级晶体芯片、Raw Pico 的 ASoC 路线 | W5 制 QPIC，UHV 起配套 FPIC，芯片分别到 UHV 和 UEV | 加入关键层之间的精密套刻，保留晶体与化学前处理 |
| 五代 EUV，UHV | 先做高级晶体与成熟关键层。UEV 后接 W6、W7 光学芯片与生物晶圆工序 | W6 生物支线配套 APIC，UEV 成片，UIV 起切片 | 只把关键图形分给真空反射光路，保留培养、组装线与太空组装 |
| 六代高 NA EUV，UEV～UIV | 光学与 Nanochip 专用前道，沿用前代非关键层 | UIV 后配套 ZPIC，YPIC 保留 W8 和 MAX 固化条件。PlPIC 只预留 | 半视场与拼接套刻，保留 Beam Crafter、引力透镜及终局材料 |

### 为什么选三代开始分层

- **二代先把两种并发讲清楚。** 测量 B 片可以和曝光 A 片同时发生，只有一个曝光位。换台不增加同一片的曝光层数。不要让第二张工作台自动获得两倍单片产量。
- **三代先做可选的增产路线。** 推荐先拿 ASoC 试验。二代用基础版处理保留掺杂等级的 W3、W4 或 W5，输出一片「ASoC 基础层晶圆」。三代校验同产品的关键版、浸没供水和套刻能力，完成后产出 GT 原有 ASoC 晶圆。下游可切成每片 6 枚 ASoC，也可整片转做 Raw Pico。普通激光和原束线仍可工作。以此验证两种机器协作，不强制给每种 RAM 增加工序。
- **第二个试验选 NPIC。** W4 与 G3 水是常规起点。二代先做基础层，三代完成关键层，最后分流到 ZPM 切片或化学反应器。PPIC 消耗 NPIC 晶圆及其原有化学材料，保留 UV 切片。第四代再试 QPIC 与 FPIC。已有化学升级本身不另算一层曝光。
- **跨机只保留必要状态。** 在制晶圆记录产品、衬底、已完成的层和目标密度。中间一片进、一片出，只有最终合格层结算一次净产量。错版、跳层、重复加工和输出堵塞应在扣料前拦下。层数、曝光场数和版图密度互相独立。成品可直接流入 NH 机器，避免为每道工序增加一种永久库存。
- **保护旧资产。** 维持[现有五条 MV 预处理](../../src/main/java/com/OL925/ThinkTech/Recipe/MachineRecipePool.java)和旧 PWAFER 的普通 SMD 用途。五种基片在现有配方中都会产出同一物品，旧库存无法反推出掺杂等级。需要特定衬底的配方另设带等级的涂胶入口，或让新机直接接收原晶圆和胶。一级普通片不得充当 W4、W5 或光学衬底。保留现有[制版机](../../src/main/java/com/OL925/ThinkTech/Recipe/MaskWriterRecipes.java)，按产品和层发放制版资格，D1～D3 只决定同产品的密度。

## 读懂科技门槛

以下 W1～W8 是本文对 GT 的 `Circuit_Silicon_Wafer` 至 `Circuit_Silicon_Wafer8` 的简写。G1～G8 为不同等级的纯水。电压按单条配方的标称 EU/t 归档。多安供电、替代原料、多方块加成、任务解锁和整合包可选模组都能改变玩家实际取得时间。洁净标记只描述配方，单方块与多方块执行条件可能不同。

### 硅基片与晶棒

| 代号 | NH 主要制造路线 | 切片或最终工序 | 影响 |
|---|---|---|---|
| W1 普通 | 32 太阳能级硅粉＋小砷化镓晶体，MV 高炉 1784 K | LV 切 16 片 | 入门逻辑、CPU、RAM、低阶功率 |
| W2 掺磷 | 64 硅粉、2 小砷化镓晶体、8 磷粉，HV 2484 K | MV 洁净切 32 片 | PIC 和常规 NAND、NOR 的起点 |
| W3 掺硅岩 | 16 硅块、砷化镓晶体、Naquadah 锭，EV 4484 K。另有 IV 的 Naquadahine 路线 | HV 切 64 片，普通液体配方带洁净标记，也可用 G1/G2 | SoC、ASoC 的常规起点 |
| W4 掺铕 | 32 硅块、2 砷化镓晶体、2 铕锭，IV 6484 K | EV，100 L G3/G4，96 片 | 制棒能耗较低，但切片已需高级水处理 |
| W5 掺镅 | 64 硅块、4 砷化镓晶体、4 镅锭，LuV 9000 K | IV，100 L G5/G6，128 片 | 常规 QPIC 用它，不能只看切割机电压 |
| W6 光子预备 | 镅晶棒加 Magneto Resonatic、Fayalite、Quite Certain Crystal 三种透镜与 16000 L UU 物质，UEV 洁净激光 30 秒得到光学晶棒 | UEV，1000 L G7 得 16 片，G8 得 24 片 | ASoC、NPIC、QPIC、Raw Pico 高产线及活体生物晶圆 |
| W7 光子增强 | W6 加荧石纳米蜂群、太阳光分离器、1000 L 锡等离子体、4000 L Oganesson，缺该流体时用氡 | UEV 洁净激光 10 秒，返还 1000 L 熔融锡 | 需 Super Solar Panels。用于光学芯片和 W8 |
| W8 无限 | W7 加 4 Eternity 粉、4 Shirabon 粉及 576 L Infinity 等离子体 | UXV 高炉，22000 K，30 秒 | 转入 YPIC，制片本身仍要 MAX 固化 |

高炉表省略气体变体和电路选择，详见明细。ThinkTech 现有直拉炉另有 W1～W5 晶棒批量路线，单批 16 根。常规水处理链的 G1/G2、G3/G4、G5/G6、G7、G8 分别标 LuV、ZPM、UV、UHV、UEV。常规激光刻写 W3 的 100 L 蒸馏水可换 G1、G2 提速，W4 和 W5 分别以 G3、G5 起步，升一级水可减半工时。此处纯水是 NH 原配方用料，和新机器拟议的浸没循环水分开计算。

### 分立器件与后期元件

| 系列 | 晶体管与二极管的 NH 组装配方 | 推荐保留的材料与产线 |
|---|---|---|
| 普通引脚 | LV 就有硅板、锡细丝制晶体管和砷化镓、铜细丝制二极管等路线 | 保留开荒配方 |
| SMD | HV 电路 3。晶体管 8 秒出 16 或 32，二极管 30 秒出 64 | 镓箔、砷化镓、钽或铂细丝及聚乙烯是参照。现有一代已供 3 种版图、9 种曝光晶圆 |
| ASMD 高级贴片 | EV 电路 6。两者各 15 秒出 64 | 晶体管用钒镓箔和 HSS-G 细丝，二极管用磷化铟镓和铌钛细丝。各需钨钢螺栓与 576 L PBI。二代提供规模化路线 |
| XSMD 光学贴片 | ZPM 电路 9。晶体管 8 秒出 32，二极管 8 秒出 64 | 黑钚及强化钢合金箔、Tritanium 及 Lafium 箔分别用于两种器件。共需 ZPM 超导基材、LuV 超导线和 144 L Xenoxene。三代可做高产封装 |

三档都还有电阻、电容、电感。电阻依次有碳、石墨烯、Netherite 与 Pikyonium 合金路线，可独立规划薄膜电阻。ThinkTech 已有[薄膜电容](../../src/main/java/com/OL925/ThinkTech/Recipe/MachineRecipePool.java)和[旋淬磁芯电感](../../src/main/java/com/OL925/ThinkTech/Recipe/MeltSpinningRecipes.java)覆盖 SMD、ASMD、XSMD。建议只扩展有源器件光刻。高级混合版比例应按所选下游重算。例子是 PikoCircuitPolychrome 的 4 片 Pico Wafer、64 枚 PPIC 与晶体管、二极管、电阻、电容各 48 个 XSMD，其中两种有源器件恰好 1∶1。

## 功率 IC 是一条独立主线

下表前两道工序为常规配方，单片产量按**一张已经制好的功率 IC 晶圆**计算。仓室列指同档标准能源仓和动力仓的配方，各需 2 枚相应芯片，另有其他材料。它可以检验分代是否合理。激光透镜均保留。束线列为该产品可用的最低基片和一版所需片数，见下一节。

| 产品 | 常规成片路线与标称档 | 单片分离 | 仓室 | 束线 |
|---|---|---|---|---|
| ULPIC 超低功率 | 绿宝石透镜，W1 LV 出 2，W2 MV 出 8 | MV 切 6 枚 | MV | W1 × 200 |
| LPIC 低功率 | 黄榴石透镜，W1 MV 出 1，W2 HV 出 4 | HV 切 4 枚 | HV | W1 × 150 |
| PIC 功率 | 蓝宝石透镜，W2 HV 出 1，W3 EV 出 4 | EV 切 4 枚 | EV | W2 × 100 |
| HPIC 高功率 | PIC 晶圆＋2 磷化铟镓粉＋288 L 熔融钒镓，IV 化反 60 秒 | IV 切 2 枚 | IV | W2 × 80 |
| UHPIC 超高功率 | HPIC 晶圆＋8 磷化铟镓粉＋576 L 熔融硅岩，LuV 化反 60 秒 | LuV 切 2 枚 | LuV | W3 × 60 |
| NPIC Nano | 红宝石透镜，W4 LuV 出 1，W5 ZPM 出 4，W6 UV 出 32 | ZPM 切 2 枚 | ZPM | W4 × 70 |
| PPIC Piko | NPIC 晶圆＋64 磷化铟镓粉＋1440 L 熔融 Sunnarium，ZPM 化反 60 秒 | UV 切 2 枚 | UV | W4 × 50 |
| QPIC Quantum | 蓝宝石透镜，W5 UV 出 1，W6 UHV 出 16 | UHV 切 2 枚 | UHV | W5 × 50 |
| FPIC Femto | QPIC 晶圆＋64 碘粉＋576 L 熔融无尽催化剂，UHV 化反 60 秒 | UEV 切 2 枚 | UEV | W5 × 50 |
| APIC Atto | 活体生物晶圆＋2 Tartarite 粉＋1 Radox 聚合物＋1 TCetiE 海藻提取物＋1000 L DTR，UEV 大化反 60 秒 | UIV 洁净激光，起步出 1，升级出 2 | UIV | 未见 |
| ZPIC Zepto | APIC 晶圆＋1 时空粉＋Creon、Mellion 各 576 L，两路各 20 个引力子，UIV Beam Crafter 2 秒 | UMV 洁净激光出 2 | UMV | 未见 |
| YPIC Yocto | W8＋1500 L 夸克胶子等离子体，MAX 流体固化 5 秒 | UXV 洁净激光出 2 | UXV | 未见 |
| PlPIC Planck | 晶圆和芯片各有物品定义，本版本调查范围未找到生产配方 | 未见 | 未见 | 未见 |

**四处分叉直接影响自动化。**

1. ULPIC、LPIC、PIC 是不同的激光图案。常规化学升级只有 PIC → HPIC → UHPIC、NPIC → PPIC、QPIC → FPIC 这三组。不要把全部 13 种串成逐级消耗链。
2. APIC 从活体生物晶圆另起。初始切法消耗 1 个 Energised Tesseract，保留 Chromatic Lens，使用 30 L Dimensionally Shifted Superfluid，20 秒得 1 枚 APIC，另有 67% 概率得到 2 份海藻灰。Gravitational Lens 路线保留透镜，用 15 L 同种流体，5 秒得 2 枚。该引力透镜本身有 UMV 压缩配方。ZPIC 和 YPIC 的切法分别用 20 L、25 L，均保留引力透镜，耗时 5 秒。不能用普通切割机把这个门槛抹掉。
3. YPIC 另起于无限晶圆。特别留意成片标 MAX、分离标 UXV。芯片用途和最后一步的标称电压都不能证明玩家已能制备整张晶圆。Nanochip 工厂中，Pico、Quantum、Planck CPU 分别使用 **8 枚加工后的 APIC、ZPIC、YPIC**。对应封装为 UMV、UXV、MAX。Planck CPU 并没有用 PlPIC。
4. 产物需要两种出口。整片先进入可分流的库存，按需求切片或直接配送。紧凑型聚变电脑 Mk-I 至 Mk-V 依次要 16 HPIC、32 UHPIC、64 NPIC、64 PPIC、64 QPIC 整片。FusionTech Mk-IV、Mk-V 各要 64 片 FPIC、APIC。Energy Cluster 要两组各 64 片 HPIC。ASoC 也有类似需求，Energy Module 要两组各 64 片。建议给标准晶圆原物品输出，不把这些产品锁进专用裸片卷。

## 逻辑、存储和处理器

常规激光栏按「衬底、配方电压、所得晶圆数量」排列。同一张图升级衬底时产量可以变化。分离数按每张图案晶圆计算。表内常见透镜为代表，配方中的矿辞替代由游戏决定。

| 产品 | NH 主要路线 | 单张分离 | 下游例子 |
|---|---|---|---|
| ILC 逻辑 IC | 红宝石，W1 MV ×1、W2 HV ×4、W3 EV ×8 | MV ×8 | 基础电路 |
| RAM | 绿蓝宝石，W1 MV ×1、W2 HV ×4、W3 EV ×8、W4 IV ×16、W5 LuV ×32 | MV ×32 | 多代计算机、主机 |
| NAND | 末影珍珠，W2 HV ×1、W3 EV ×4、W4 IV ×8、W5 LuV ×16 | HV ×32 | 数据球、数据棒、晶体计算机 |
| NOR | 末影之眼，同 NAND 的常规衬底、档位和成片数 | HV ×16 | 纳米、量子、湿件计算机 |
| CPU | 钻石，衬底、档位和成片数同 RAM | MV ×8 | 微处理器、处理器、NanoCPU 前体 |
| Simple SoC | 黄玉，W1 MV ×1、W2 HV ×4、W3 EV ×16、W4 IV ×64 | MV ×6 | NAND 芯片阵列 |
| SoC | 黄榴石，W3 EV ×1、W4 IV ×4、W5 LuV ×8 | HV ×6 | 微处理器和处理器的简化组装 |
| ASoC（SoC2） | 绿宝石，W3 EV ×1、W4 IV ×2、W5 LuV ×4、W6 ZPM ×32 | EV ×6 | 纳米和量子处理器、储能、Raw Pico |
| NanoCPU | CPU 晶圆＋16 原始碳纤维＋576 L 熔融荧石，EV 化反 60 秒 | HV ×8 | 纳米处理器、晶体与生物电路 |
| QBit（QuantumCPU） | NanoCPU 晶圆＋1 磷化铟镓粉＋50 L 氡，EV 化反 60 秒。另可用 2 量子之眼＋288 L 熔融砷化镓，45 秒 | EV ×4 | 量子处理器、高能流电路 |

切割工时也会限制成品供给。多数常规图案晶圆用水或蒸馏水为 90 秒，润滑油 45 秒，10 L Dimensionally Shifted Superfluid 为 18 秒。FPIC 只有后两条。单块配方从 PIC 起的功率切片和多数高级逻辑切片有洁净标记。普通化反与大化反的重复条目要分别查看，后者不少配方移除了标记。

## 不能靠换版图替代的路线

| 支线 | 已核到的工艺与边界 | 建议的光刻介入点 |
|---|---|---|
| 晶体 | 原始晶体芯片与绿宝石或橄榄石板在 5000 K 高炉得到雕刻晶体芯片。LuV 洁净激光得晶体 CPU，ZPM 转晶体 SoC，再转原始高级晶体芯片。UV 另有完美 Ce:LuAG 宝石一次 16 枚的路线 | 四代可做晶体专版，保留晶体原料。原始高级晶体芯片还可用钻石透镜和 50 L 无菌生物培养基制活体晶体芯片 |
| 湿件与生物处理器 | 神经处理单元用湿件板、16 干细胞等，ZPM 装配线。生物处理单元用高级生物板、16 生物细胞等，UHV 档装配线，需扫描神经处理单元 | 供应板上芯片与 XSMD，不直接曝光整颗处理器 |
| 活体生物晶圆 | W6、1 Hypogen 粉、8000 L 无菌生物培养基，UHV 高压釜 15 秒。切割时用 8000 L UU 物质，UEV 15 秒得 16 活体生物芯片与 16 生物细胞 | 五代提供专用图形工序。整片可分流到 APIC。W6 的常规制备本身已经要求 UEV |
| 光学 | W7 经 UEV 锻造锤，100 L G7、10 秒得 8 枚原始曝光光学芯片，G8、5 秒得 12 枚。后续太空组装产出光学 CPU 或光学兼容存储器 | 五代处理关键层，保留光子基片、分离和太空组装。光学贴片 XSMD 早在 ZPM 就有独立配方 |
| Pico | ASoC 晶圆或 W6 用下界之星透镜激光 300 秒，分别在 UV 出 1、UHV 出 16 张 Raw Pico。大化反加神秘水晶粉、微量无尽催化剂作保留物、海藻提取物与熔融中子素得 Pico Wafer | 四代提供图案，保留 UHV 大化反。Pico Wafer、PPIC 和 Nanochip 中的 Pico CPU 是三种不同用途 |
| 航天 | W1、W2、W3 配强化玻璃透镜，分别对应 Basic、Advanced、Tier 3 Wafer，常规电压为 HV、HV、EV | 可选的低代兼容配方，无须承担后期主线 |

## 和 NH 已有束线比较收益

GTNH Lanthanides 的靶室已能靠光子束和掩模批量曝光。隔离客户端中 105 条以硅晶圆为输入、GT 图案晶圆为输出的靶室记录，逐条符合下表。整版产量等于每片倍率乘该掩模的使用次数，同时消耗同样数量的硅基片。并非所有产品都接受每种衬底。

| 基片 | W1 | W2 | W3 | W4 | W5 | W6 | W7 |
|---|---:|---:|---:|---:|---:|---:|---:|
| 靶室每片基片对应的图案晶圆 | 8 | 16 | 32 | 64 | 128 | 256 | 512 |

- **W4 做 NPIC。** 常规激光 1 片 W4 得 1 张 NPIC 晶圆，切得 2 枚。靶室一次用 1 张 NPIC 版和 70 片 W4，得到 4480 张 NPIC 晶圆，切得 8960 枚。折算每片基片 64 张、128 枚。对比时不要拿整版 4480 和单片 1 直接相除。
- **W3 做 ASoC。** 常规 EV 激光 1 片得 1 张，切得 6 枚。靶室以 120 片为一批得到 3840 张，折算每片 32 张、192 枚。W6 的 ZPM 标称激光配方也可单片出 32 张，但需要更晚才能获得的 W6。
- **束线已有化学制版。** HPIC、UHPIC、PPIC、FPIC 有专版。以 PPIC 为例，先用 NPIC 掩模与相应化学材料制备中间版，再经激光形成 PPIC 掩模。直接制成升级晶圆有 NH 先例，但要付制版、耗版和束流成本。T1～T3 空白掩模刻写另有 32000 L 分级纯水的配方。
- 明细中靶室写的 EV、1 刻是注册值。设备还要满足掩模、光子能量范围、束量和聚焦要求，不能由此推出每秒产量。束线的普通晶圆倍率也不适用于晶体靶材。

**平衡建议。** 保留 ThinkTech 一片起做、同版连片和版图复用的优势。第一轮先把同档束线每片净晶圆数作为对照点，按一次制版成本、每片材料、全线 EU、持续吞吐和换版损失比较。若直接提供 HPIC 等升级版，需要额外支付相应材料或使用有寿命的专版。高阶晶圆要保留完整材料门槛，特别是 APIC 的生物投入、ZPIC 的引力子与 YPIC 的等离子体。先试 ASoC 与 NPIC 两条线再定数值，避免把首代每条 512 枚的分立裸片倍率照搬到功率芯片。

## 证据范围与复查入口

[2.9.0 整合包清单](https://github.com/GTNewHorizons/DreamAssemblerXXL/blob/master/releases/manifests/2.9.0.json)与项目 [dependencies.gradle](../../dependencies.gradle) 均指定 GT5-Unofficial 5.09.54.265 和 NewHorizonsCoreMod 2.9.99。本文核对这两个版本的本地源码包，另以 74 模组的隔离开发客户端在加载完成后读取已注册的 GT 配方表。扫描到 111451 条带物品输入或输出的记录，含 NEI 展示项和无关行业配方。未在完整整合包存档实测解锁进度或产线吞吐。

[配方表](recipes.tsv)保留 754 条筛选、去除展示项并按显示字段去重后的记录，另列 4 条条件注册源码配方。条目总数包含不同水质、气体、透镜与机器变体。整合包清单有 Super Solar Panels 1.1.5 和 OpenComputers 1.12.68-GTNH，开发客户端缺相关组合，所以 W7 和三个光学兼容存储器配方标为源码核验。整合包额外脚本及未加载模组可能增删其他配方。

- 用表格软件打开 UTF-8 制表符文件。物品和流体按数量乘名称记录，竖线分隔堆叠，0 表示保留。相同物品分成多组时需要求和，例如 64＋32 片 W4。第 10 组来自源码，solderUEV 优先用熔融突变活体焊料，缺失时退回焊锡合金。
- 表中保留部分 GT 物品的枚举名以便源码检索。矿辞仅展示当前代表物，特殊物品 NBT、全部替代品、研究条件、束流元数据、全部下游装配线及纯流体配方不在明细范围内。下游的装配线需求另外对照源码。标为无洁净标记的记录仍可能有其他机器要求。
- 本次核对 8 种硅基片、24 个 GT 图案及特殊晶圆物品槽位，后者含 10 种逻辑、存储和处理器晶圆、1 种活体生物晶圆与 13 个功率 IC 槽位。PlPIC 只列为待查，既不虚构配方，也不据此断言所有附加模组均无法生产。

### 版本固定的源码

- 基片见 [GT BlastFurnaceRecipes L391–456](https://github.com/GTNewHorizons/GT5-Unofficial/blob/5.09.54.265/src/main/java/gregtech/loaders/postload/recipes/BlastFurnaceRecipes.java#L391-L456)、[GT CuttingRecipes L63–120](https://github.com/GTNewHorizons/GT5-Unofficial/blob/5.09.54.265/src/main/java/gregtech/loaders/postload/recipes/CuttingRecipes.java#L63-L120)、[GT PurifiedWaterRecipes L51–353](https://github.com/GTNewHorizons/GT5-Unofficial/blob/5.09.54.265/src/main/java/gregtech/loaders/postload/chains/PurifiedWaterRecipes.java#L51-L353)、[NH BlastFurnaceRecipes L779–787](https://github.com/GTNewHorizons/NewHorizonsCoreMod/blob/2.9.99/src/main/java/com/dreammaster/gthandler/recipes/BlastFurnaceRecipes.java#L779-L787)。
- 激光与切割见 [GT LaserEngraverRecipes L110–494](https://github.com/GTNewHorizons/GT5-Unofficial/blob/5.09.54.265/src/main/java/gregtech/loaders/postload/recipes/LaserEngraverRecipes.java#L110-L494)、[NH LaserEngraverRecipes L99–320](https://github.com/GTNewHorizons/NewHorizonsCoreMod/blob/2.9.99/src/main/java/com/dreammaster/gthandler/recipes/LaserEngraverRecipes.java#L99-L320)、[NH CuttingMachineRecipes L29–123](https://github.com/GTNewHorizons/NewHorizonsCoreMod/blob/2.9.99/src/main/java/com/dreammaster/gthandler/recipes/CuttingMachineRecipes.java#L29-L123)、[NH CuttingMachineRecipes L205–214](https://github.com/GTNewHorizons/NewHorizonsCoreMod/blob/2.9.99/src/main/java/com/dreammaster/gthandler/recipes/CuttingMachineRecipes.java#L205-L214)、[GT GTRecipeConstants L407–551](https://github.com/GTNewHorizons/GT5-Unofficial/blob/5.09.54.265/src/main/java/gregtech/api/util/GTRecipeConstants.java#L407-L551)。
- 功率与生物晶圆见 [NH ChemicalReactorRecipes L239–282](https://github.com/GTNewHorizons/NewHorizonsCoreMod/blob/2.9.99/src/main/java/com/dreammaster/gthandler/recipes/ChemicalReactorRecipes.java#L239-L282)、[NH ChemicalReactorRecipes L497–530](https://github.com/GTNewHorizons/NewHorizonsCoreMod/blob/2.9.99/src/main/java/com/dreammaster/gthandler/recipes/ChemicalReactorRecipes.java#L497-L530)、[NH AutoclaveRecipes L106–113](https://github.com/GTNewHorizons/NewHorizonsCoreMod/blob/2.9.99/src/main/java/com/dreammaster/gthandler/recipes/AutoclaveRecipes.java#L106-L113)、[NH BeamcraftingRecipes L27–38](https://github.com/GTNewHorizons/NewHorizonsCoreMod/blob/2.9.99/src/main/java/com/dreammaster/gthandler/recipes/BeamcraftingRecipes.java#L27-L38)、[NH FluidSolidifierRecipes L431–435](https://github.com/GTNewHorizons/NewHorizonsCoreMod/blob/2.9.99/src/main/java/com/dreammaster/gthandler/recipes/FluidSolidifierRecipes.java#L431-L435)。
- 贴片和光学元件见 [NH AssemblerRecipes L4134–4339](https://github.com/GTNewHorizons/NewHorizonsCoreMod/blob/2.9.99/src/main/java/com/dreammaster/gthandler/recipes/AssemblerRecipes.java#L4134-L4339)、[NH ForgeHammerRecipes L149–161](https://github.com/GTNewHorizons/NewHorizonsCoreMod/blob/2.9.99/src/main/java/com/dreammaster/gthandler/recipes/ForgeHammerRecipes.java#L149-L161)、[NH SpaceAssemblerRecipes L130–175](https://github.com/GTNewHorizons/NewHorizonsCoreMod/blob/2.9.99/src/main/java/com/dreammaster/gthandler/recipes/SpaceAssemblerRecipes.java#L130-L175)、[NH SpaceAssemblerRecipes L301–335](https://github.com/GTNewHorizons/NewHorizonsCoreMod/blob/2.9.99/src/main/java/com/dreammaster/gthandler/recipes/SpaceAssemblerRecipes.java#L301-L335)、[NH AssemblingLineRecipes L139–173](https://github.com/GTNewHorizons/NewHorizonsCoreMod/blob/2.9.99/src/main/java/com/dreammaster/gthandler/recipes/AssemblingLineRecipes.java#L139-L173)、[NH AssemblingLineRecipes L676–696](https://github.com/GTNewHorizons/NewHorizonsCoreMod/blob/2.9.99/src/main/java/com/dreammaster/gthandler/recipes/AssemblingLineRecipes.java#L676-L696)。
- 仓室与整片用途见 [NH AssemblerRecipes L1308–1357](https://github.com/GTNewHorizons/NewHorizonsCoreMod/blob/2.9.99/src/main/java/com/dreammaster/gthandler/recipes/AssemblerRecipes.java#L1308-L1357)、[GT AssemblerRecipes L1000–1156](https://github.com/GTNewHorizons/GT5-Unofficial/blob/5.09.54.265/src/main/java/gregtech/loaders/postload/recipes/AssemblerRecipes.java#L1000-L1156)、[GT AssemblyLineRecipes L563–706](https://github.com/GTNewHorizons/GT5-Unofficial/blob/5.09.54.265/src/main/java/gregtech/loaders/postload/recipes/AssemblyLineRecipes.java#L563-L706)、[GT ResearchStationAssemblyLine L185–416](https://github.com/GTNewHorizons/GT5-Unofficial/blob/5.09.54.265/src/main/java/tectech/loader/recipe/ResearchStationAssemblyLine.java#L185-L416)、[GT ResearchStationAssemblyLine L727–910](https://github.com/GTNewHorizons/GT5-Unofficial/blob/5.09.54.265/src/main/java/tectech/loader/recipe/ResearchStationAssemblyLine.java#L727-L910)、[GT RecipeLoader2 L1285–1421](https://github.com/GTNewHorizons/GT5-Unofficial/blob/5.09.54.265/src/main/java/goodgenerator/loader/RecipeLoader2.java#L1285-L1421)。
- 靶室与终局见 [GT MaskList L18–120](https://github.com/GTNewHorizons/GT5-Unofficial/blob/5.09.54.265/src/main/java/gtnhlanth/common/item/MaskList.java#L18-L120)、[GT BeamlineRecipeLoader L182–224](https://github.com/GTNewHorizons/GT5-Unofficial/blob/5.09.54.265/src/main/java/gtnhlanth/common/tileentity/recipe/beamline/BeamlineRecipeLoader.java#L182-L224)、[GT MetaGeneratedItem03 L1896–1960](https://github.com/GTNewHorizons/GT5-Unofficial/blob/5.09.54.265/src/main/java/gregtech/common/items/MetaGeneratedItem03.java#L1896-L1960)、[NH ScriptNanochipRecipes L727–752](https://github.com/GTNewHorizons/NewHorizonsCoreMod/blob/2.9.99/src/main/java/com/dreammaster/scripts/ScriptNanochipRecipes.java#L727-L752)、[NH ScriptNanochipRecipes L1051–1076](https://github.com/GTNewHorizons/NewHorizonsCoreMod/blob/2.9.99/src/main/java/com/dreammaster/scripts/ScriptNanochipRecipes.java#L1051-L1076)。

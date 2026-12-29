# 第一课：30 分钟做出一个你能看见的 Java Web 页面

> 这一课的目标不是"学完"，是**先让你看到东西跑起来**。
> 你写 Java，浏览器里能看到表格；数据现在是假的，下一课换成 MySQL。

---

## 你的环境（我已经在你电脑上确认过）

| 东西 | 状态 |
|---|---|
| Java | ✅ 21.0.8（含 javac，够了） |
| MySQL | ✅ 9.2.0 已装（目录 `E:\Mysql_files`） |
| MySQL 服务 | ⚠️ **当前是停的**，用到时再启动，见下面"第三课" |
| VSCode | ✅ 用来改 `index.html` |
| Maven / Tomcat / SpringBoot | ❌ 不需要，这一课完全不用 |

**关键点：这个项目不需要任何第三方 jar，JDK 自带的 `HttpServer` 就够。** 所以你现在不会因为"配环境"卡住。

---

## 第一步：跑起来（3 分钟）

打开 PowerShell，执行：

```powershell
cd "C:\Users\ASUS\Doubao\chats\2026-12-26\new-chat\java-web-demo"
java App.java
```

看到这行就成功了：

```
服务已启动 → http://localhost:8080
```

然后浏览器打开 **http://localhost:8080**。

你会看到：三张卡片（商品数、平均毛利率、主推款数量）+ 一张商品表，毛利、毛利率、保本 ROI、档位全是**程序算出来的**。

> ⚠️ 必须通过 `http://localhost:8080` 打开。
> **不要双击 index.html**——那样是 `file://` 打开，没有后端，页面上会显示接口报错。这是新手第一个坑。

---

## 第二步：看懂它是怎么连起来的（10 分钟）

打开 `App.java`，从上往下看，只有 6 块：

| 块 | 是什么 | 对应你学的 |
|---|---|---|
| 1 | `Product` 类：属性 + 毛利/毛利率/档位计算 | 面向对象、方法 |
| 2 | `List<Product> DB`：三条假数据 | **集合（你正在补的）** |
| 3 | `main`：启动服务，监听 8080 | — |
| 4 | `handleIndex`：把 index.html 读出来发给浏览器 | IO、**异常处理** |
| 5 | `handleProducts`：把 List 拼成 JSON 返回 | 循环、字符串 |
| 6 | `send`：统一返回，`try (OutputStream ...)` | **try-with-resources** |

再看 `index.html` 最后那段 `fetch`——**这就是前后端联调的全部秘密**：

1. 浏览器发 `GET /api/products`
2. Java 返回 JSON 字符串
3. JS 把 JSON 生成表格

**你之前听说的"接口""前后端分离""RESTful"，本质就是这个。** 没有魔法。

---

## 第三步：改代码，看变化（15 分钟，这步最重要）

改完按 `Ctrl + C` 停服务，重新 `java App.java`，刷新浏览器。

**练习 1（改数据）**
在 `DB` 那个 List 里加第 4 个商品，售价 88、代发 45、运费 6。刷新页面，看它自己算出的毛利率和档位对不对。

**练习 2（改规则）**
把 `level()` 里的 `0.45` 改成 `0.40`，重启，看哪个商品的档位变了。
——这一步你会真正理解"业务规则写在代码里"是什么意思。

**练习 3（加一个筛选）**
在 `handleProducts` 里加一行：如果 URL 带 `?level=主推`，只返回主推款。
提示：用 `ex.getRequestURI().getQuery()` 取参数。做不出来没关系，这一步属于第二课。

---

## 第四步（下一课）：把 List 换成 MySQL

这一步你会真正用上你那点 JDBC。分三小步：

**1. 启动 MySQL 服务**（需要用管理员身份的 PowerShell）：

```powershell
net start MySQL92
```

**2. 建表**（会问你要 root 密码）：

```powershell
cd "C:\Users\ASUS\Doubao\chats\2026-12-26\new-chat\java-web-demo"
mysql -u root -p < db.sql
```

**3. 下载驱动**：搜 `mysql-connector-j`，下 9.x 的 jar，放到项目下新建的 `lib` 文件夹里。

然后在 `App.java` 里做两件事：

- 删掉 `DB` 那个写死的 List，改成从数据库读
- 把 `main` 里的 `server.start()` 前面加一行 `loadFromDb();`

`loadFromDb()` 长这样（照抄，把密码换成你自己的）：

```java
static void loadFromDb() {
    String url = "jdbc:mysql://localhost:3306/shanhaixu?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai";
    String sql = "SELECT id, name, price, cost, freight FROM product";

    try (Connection conn = DriverManager.getConnection(url, "root", "你的密码");
         PreparedStatement ps = conn.prepareStatement(sql);
         ResultSet rs = ps.executeQuery()) {

        while (rs.next()) {
            DB.add(new Product(
                    rs.getInt("id"),
                    rs.getString("name"),
                    rs.getDouble("price"),
                    rs.getDouble("cost"),
                    rs.getDouble("freight")));
        }

    } catch (SQLException e) {
        e.printStackTrace();
    }
}
```

**注意这里的三件事，全是你补洞包里的内容**：

1. `try (...)` 里放三个资源，结束自动关——**这就是 try-with-resources**
2. `while (rs.next())` 一行行取出，塞进 `DB` 这个 List——**这就是集合的用处**
3. `catch (SQLException e)` 接住数据库异常，程序不崩——**这就是异常处理**

运行时要带驱动：

```powershell
java -cp ".;lib/mysql-connector-j-9.2.0.jar" App.java
```

（jar 的实际文件名按你下载的版本改。）

跑通之后，你去 MySQL 里改一条商品价格，刷新网页——页面上跟着变了。**到这一步，"数据库 → Java → 浏览器"整条链路你就打通了。**

---

## 常见错误对照表

| 现象 | 原因 | 解决 |
|---|---|---|
| 页面显示"接口请求失败" | 直接双击打开了 html | 改用 http://localhost:8080 |
| `Address already in use` | 8080 被占用（上一个 java 没关） | 关掉旧窗口，或把 `int port = 8080` 改成 8081 |
| 中文变成乱码 | 没指定编码 | 本项目已经全部指定 UTF-8，若出现请检查命令行编码 |
| `读不到 index.html` | 命令行不在项目目录 | 先 `cd` 到项目目录再 `java App.java` |
| 提示找不到驱动类 | 没加 `-cp` | 用上面带 `-cp` 的命令 |

---

## 为什么这条路最适合现在的你

- **看得见**：改一行代码，浏览器刷新就有变化，比看视频有反馈
- **零配置**：不用 Maven、不用 Tomcat，不会卡在环境上
- **顺手补洞**：集合、异常、IO 全在里面用到了，但你没在"学语法"，你在做东西
- **和你的生意有关**：算的是你自己商品的毛利和保本 ROI，不是"学生管理系统"这种假题
- **是通往 SpringBoot 的桥**：等这个跑熟了再换 SpringBoot，你会发现它只是把这个手写的东西自动化了

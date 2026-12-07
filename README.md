# MovieUS · 电影推荐系统

MovieUS 是一个数据库课程设计项目。观众可以按片名、导演或演员搜索影片，按分类浏览，观看视频、收听主题曲，并通过评分和收藏影响首页推荐。管理员通过独立后台管理电影、分类、主题曲、用户、评论和管理员账号。

MovieUS is a movie discovery application built for a database design course. Viewers can search by title, director or cast, browse by genre, play videos and soundtracks, and personalize the home page through ratings and favorites. A separate admin area manages the catalog, soundtracks, users, comments and admin accounts.

## 本地运行 · Run locally

**环境 / Requirements** — JDK 21、Maven 3.9 和 MySQL 8。以下命令从仓库根目录执行。
Use JDK 21, Maven 3.9 and MySQL 8. Run the commands below from the repository root.

**1. 初始化数据库 / Initialize the database**

首次安装时，用能创建数据库的 MySQL 账号打开客户端。在空的 `movieus` 库上按顺序运行脚本。`init.sql` 创建表、分类和演示账号，后两个可选脚本依赖预设的数字 ID，应按顺序各导入一次。已有数据库可以直接用于运行应用。

For a fresh installation, open the MySQL client with an account that can create databases. Run the scripts below in order against an empty `movieus` database. The first creates the schema, genres and demo accounts. The two optional seed files use fixed numeric IDs and are intended for a single import in this order. An existing MovieUS installation can use its current database directly.

```sh
mysql --default-character-set=utf8mb4 -u root -p
```

```sql
SOURCE init.sql
SOURCE seed-data.sql
SOURCE seed-data-oscar.sql
```

**2. 配置连接和上传目录 / Configure the connection and uploads**

应用默认连接本机 MySQL 的 `movieus` 库。下面是 PowerShell 示例，请替换数据库用户名和密码。`APP_UPLOAD_PATH` 指向应用进程可读写的持久化目录。已有部署请指向原来的上传目录。Bash 用户可用 `export NAME=value` 设置相同的变量。完整配置见 [application.yml](src/main/resources/application.yml)。

By default, the app connects to the local `movieus` database. Replace the example username and password below with your own. Set `APP_UPLOAD_PATH` to a persistent directory the app can read and write. For an existing deployment, use the directory containing your uploads. The example uses PowerShell. In Bash, use `export NAME=value` for the same variables. See [application.yml](src/main/resources/application.yml) for the defaults.

```powershell
$env:SPRING_DATASOURCE_URL = "jdbc:mysql://localhost:3306/movieus?useUnicode=true&characterEncoding=UTF-8&serverTimezone=Asia/Shanghai"
$env:SPRING_DATASOURCE_USERNAME = "your_mysql_user"
$env:SPRING_DATASOURCE_PASSWORD = "your_mysql_password"
$env:APP_UPLOAD_PATH = "$PWD/uploads"
```

**3. 构建并启动 / Build and start**

```sh
mvn clean package
java -jar target/movieus-1.0.0.jar
```

访问 [用户首页](http://localhost:8080/) 或 [管理后台](http://localhost:8080/admin/login)。首次初始化后可注册普通用户，或使用 `admin` / `admin123` 登录演示后台。影片详情在配置视频 URL 后显示播放器。后台电影编辑页支持上传封面和视频，主题曲表单接受音频 URL。

Open the [home page](http://localhost:8080/) or [admin sign-in](http://localhost:8080/admin/login). After initialization, register as a viewer or use `admin` / `admin123` for the demo admin account. The movie detail page shows a player when a video URL is available. The movie editor accepts cover and video uploads. The soundtrack form accepts an audio URL.

## 推荐逻辑 · Recommendations

| 场景 / Scenario | 行为 / Behavior |
| --- | --- |
| 游客或没有候选影片 / Guest or no personalized candidates | 按播放量和平均评分排序，最多返回 12 部。Rank up to 12 movies by view count and average rating. |
| 有收藏或高分记录 / Favorites or high ratings | 以收藏及评分 ≥ 4 的电影为样本。内容相似度由分类重合度（50%）、导演（30%）和地区（20%）组成。Use favorites and ratings of 4 or higher as examples. Compare genre overlap (50%), director (30%) and region (20%). |
| 至少评过 3 部电影 / At least 3 movies rated | 在共同评分的影片上计算用户余弦相似度，最多选 15 位邻居。两路结果分别归一化，协同过滤占 60%，内容推荐占 40%。Compute cosine similarity on co-rated movies and select up to 15 neighbors. Normalize each set of scores, then combine collaborative (60%) and content (40%) scores. |
| 电影详情 / Movie details | 根据当前影片的内容特征选出最多 6 部相似电影。Select up to 6 similar movies using the current movie’s features. |

## 代码与数据 · Code and data

| 位置 / Location | 内容 / Contents |
| --- | --- |
| [controller](src/main/java/com/movieus/controller) | 用户页面、互动操作及后台入口 / Public pages, viewer actions and admin routes |
| [service/recommend](src/main/java/com/movieus/service/recommend) | 协同过滤、内容推荐和结果合并 / Collaborative filtering, content matching and ranking |
| [mapper](src/main/java/com/movieus/mapper) | MyBatis-Plus 数据访问和 SQL / MyBatis-Plus data access and SQL |
| [templates](src/main/resources/templates) | Thymeleaf 页面、共享导航、表单和影片卡片 / Thymeleaf pages, shared navigation, forms and movie cards |
| [init.sql](init.sql) | 10 张表。电影和分类多对多，收藏与评分分别按用户和电影联合去重 / Ten tables. Movies and genres have a many-to-many relationship. Favorites and ratings each enforce one row per user–movie pair. |

`user_behavior` 保存行为记录。当前个性化推荐读取评分和收藏。
The `user_behavior` table stores activity records. The personalized recommender currently reads ratings and favorites.

运行 `mvn test` 可单独执行推荐算法回归测试，验证邻居评分预测和混合推荐排序。

Run `mvn test` to check neighbor-based rating predictions and blended ranking without starting MySQL.

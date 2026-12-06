import com.sun.net.httpserver.HttpServer; // HttpServer（Javaに付属するWebサーバー）を使えるようにします。
import com.sun.net.httpserver.HttpExchange; // ★依頼追跡 HttpExchange（1回分の通信）を、補助メソッドの引数で使えるようにします。
import java.net.InetSocketAddress; // InetSocketAddress（通信の待ち受け先を表すもの）を使えるようにします。
import java.net.URLDecoder; // URLDecoder（記号の並びを元の文字に戻す道具）を使えるようにします。
import java.util.List; // List（いくつもの値を順番に入れておける入れ物）を使えるようにします。
import java.util.ArrayList; // ArrayList（Listの具体的な作り方のひとつ）を使えるようにします。
import java.nio.charset.StandardCharsets; // StandardCharsets（UTF-8などの文字の表し方をまとめたもの）を使えるようにします。
import java.time.LocalDate; // ★追加 LocalDate（日付を扱う道具）を使えるようにします。「2026年12月2日」のような、時刻のない日付だけを表します。
import java.io.IOException; // ★追加 IOException（ファイルの読み書きで起きる問題）を使えるようにします。
import java.nio.file.Files; // ★追加 Files（ファイルを読み書きする道具）を使えるようにします。
import java.nio.file.Path; // ★追加 Path（ファイルの場所を表すもの）を使えるようにします。
import java.sql.Connection; // ★追加 Connection（データベースとつながっている線）を使えるようにします。
import java.sql.DriverManager; // ★追加 DriverManager（URLを見て、合うドライバーでデータベースにつないでくれる係）を使えるようにします。
import java.sql.PreparedStatement; // ★追加 PreparedStatement（?の場所にあとから値を入れられるSQL文）を使えるようにします。
import java.sql.ResultSet; // ★追加 ResultSet（SELECTで取り出した結果の表）を使えるようにします。
import java.sql.SQLException; // ★追加 SQLException（データベース操作で起きる問題）を使えるようにします。
import java.time.temporal.ChronoUnit; // ★追加 ChronoUnit（日・月・年などの「単位」をまとめたもの）を使えるようにします。2つの日付の間が何日あるかを数えるのに使います。
import java.net.URI; // ★秘書 URI（通信の宛先を表すもの）を使えるようにします。Ollamaの窓口の住所に使います。
import java.net.ConnectException; // ★秘書 ConnectException（相手につながらなかったときの問題）を使えるようにします。Ollamaが起動していないときに起きます。
import java.net.http.HttpClient; // ★秘書 HttpClient（Javaから別のサーバーに話しかける道具）を使えるようにします。Javaに付属しています。
import java.net.http.HttpRequest; // ★秘書 HttpRequest（送る中身をまとめたもの）を使えるようにします。
import java.net.http.HttpResponse; // ★秘書 HttpResponse（返ってきた答え）を使えるようにします。
import java.net.http.HttpTimeoutException; // ★秘書 HttpTimeoutException（待ちきれなかったときの問題）を使えるようにします。
import java.time.Duration; // ★秘書 Duration（「5秒」「3分」のような時間の長さ）を使えるようにします。
import java.time.LocalDateTime; // ★秘書 LocalDateTime（日付と時刻）を使えるようにします。受信箱を読んだ時刻を出すのに使います。
import java.time.format.DateTimeFormatter; // ★秘書 DateTimeFormatter（日時を「12/06 21:40」のような文字にする道具）を使えるようにします。
import java.util.Properties; // ★秘書 Properties（「名前=値」が並んだ設定ファイルを読む道具）を使えるようにします。
import java.util.concurrent.Callable; // ★秘書 Callable（あとで別の係に頼む、値を返す仕事）を使えるようにします。
import java.util.concurrent.ExecutorService; // ★秘書 ExecutorService（仕事を順番にこなす係）を使えるようにします。
import java.util.concurrent.Executors; // ★秘書 Executors（係を作る道具）を使えるようにします。
import java.util.concurrent.ScheduledExecutorService; // ★秘書 ScheduledExecutorService（決まった間隔で仕事をこなす係）を使えるようにします。
import java.util.concurrent.TimeUnit; // ★秘書 TimeUnit（分・秒などの単位）を使えるようにします。
class Todo { // ★変更 Todoクラス（Todo1件分の部品の設計図）です。publicは付けません。
    private final int id; // ★変更 何番のTodoか。finalは「一度決めたら変えない」という意味です。
    private final String title; // ★変更 やることの文字。これも一度決めたら変えません。
    private boolean done; // ★変更 終わったかどうか（true＝終わった、false＝まだ）。あとで書き換えるのでfinalは付けません。
    private LocalDate deletedOn; // ★追加 済フォルダに入れた日を覚えておく場所です。LocalDateは日付を扱う道具です。一覧にいるあいだは何も入っていない（null＝空っぽ）ままです。

    Todo(int id, String title) { // ★変更 コンストラクタ（newのときに値を受け取る部分）です。
        this.id = id; // ★変更 受け取った番号を、この部品のidに入れます。thisは「この部品自身」という意味です。
        this.title = title; // ★変更 受け取った文字を、この部品のtitleに入れます。
        this.done = false; // ★変更 作ったばかりのTodoは「まだ終わっていない」から始めます。
    } // ★変更

    int getId() { // ★変更 idを読み出すメソッド（部品に頼める動き）です。
        return id; // ★変更 idを返します。
    } // ★変更

    String getTitle() { // ★変更 titleを読み出すメソッドです。
        return title; // ★変更 titleを返します。
    } // ★変更

    boolean isDone() { // ★変更 doneを読み出すメソッドです。true/falseを返すものは「is〜」という名前にするのが習慣です。
        return done; // ★変更 doneを返します。
    } // ★変更

    void setDone(boolean done) { // ★変更 doneを書き換えるメソッドです。voidは「何も返さない」という意味です。
        this.done = done; // ★変更 受け取った値で、この部品のdoneを書き換えます。
    } // ★変更

    LocalDate getDeletedOn() { // ★追加 済フォルダに入れた日（deletedOn）を読み出すメソッド（部品に頼める動き）です。
        return deletedOn; // ★追加 deletedOnを返します。
    } // ★追加

    void setDeletedOn(LocalDate deletedOn) { // ★追加 済フォルダに入れた日を書き換えるメソッドです。
        this.deletedOn = deletedOn; // ★追加 受け取った日付で、この部品のdeletedOnを書き換えます。
    } // ★追加
} // ★変更 Todoクラスはここまでです。

class Request { // ★依頼追跡 依頼1件分の部品の設計図です。DBのrequests表の1行を入れておきます。
    final int id; // ★依頼追跡 依頼の番号（伝票番号のもと）です。
    final String body; // ★依頼追跡 依頼の中身です。
    final String ai; // ★依頼追跡 宛先AI（gemini／chatgpt／claude／muse）です。
    final String status; // ★依頼追跡 状態（受付／持参済み／受け取り済み）です。
    final String note; // ★依頼追跡 返事のメモやチャットのURLです。空のこともあります。

    Request(int id, String body, String ai, String status, String note) { // ★依頼追跡 newのときに5つの値を受け取ります。
        this.id = id; // ★依頼追跡 番号を入れます。
        this.body = body; // ★依頼追跡 中身を入れます。
        this.ai = ai; // ★依頼追跡 宛先AIを入れます。
        this.status = status; // ★依頼追跡 状態を入れます。
        this.note = note; // ★依頼追跡 メモを入れます。
    } // ★依頼追跡

    String ticket() { // ★依頼追跡 伝票番号（例：#0001）を作るメソッドです。
        return String.format("#%04d", id); // ★依頼追跡 idを4桁（足りない分は0で埋める）にして、先頭に#を付けます。
    } // ★依頼追跡
} // ★依頼追跡 Requestクラスはここまでです。

public class App { // Appクラス（処理をまとめるまとまり）です。ファイル名はApp.javaにします。
    static List<Todo> todos = new ArrayList<>(); // ★変更 Todoを貯める入れ物（List）です。中身をStringからTodoに変え、mainの外（クラス直下）に置きます。staticは「Appクラスにひとつだけある」という意味です。
    static int nextId = 1; // ★変更 次に追加するTodoに振る番号です。1から始めます。
    static List<Todo> trash = new ArrayList<>(); // ★追加 済フォルダ（削除したTodoをしばらく置いておく入れ物）です。todosとは別のListです。
    static final int KEEP_DAYS = 30; // ★追加 済フォルダに置いておく日数（30日）です。static finalは「Appクラスにひとつだけあって、一度決めたら変えない値」という意味で、定数（決まった値）と呼びます。定数の名前は、全部大文字で単語を_でつなぐのが習慣です。
    static final Path CSV_FILE = Path.of("todos.csv"); // ★変更 前の保存先（todos.csv）です。今は、初めての起動でDBへ移すときだけ読みます。
    static Path DB_FILE = Path.of("todos.db"); // ★依頼追跡で変更 SQLiteのデータベースファイルの場所です。ふだんはtodos.dbですが、起動時の引数で変えられるようにfinalを外しました。
    static Connection conn; // ★追加 データベースとつながっている線です。起動時に1本つないで、ずっと使い回します。

    static void openDb() throws IOException, SQLException { // ★追加 データベースにつなぎ、表（テーブル）を用意するメソッドです。
        boolean firstTime = !Files.exists(DB_FILE); // ★追加 つなぐ前に、todos.dbがまだ無い（＝初めての起動）かを覚えておきます。
        conn = DriverManager.getConnection("jdbc:sqlite:" + DB_FILE); // ★追加 「jdbc:sqlite:ファイル名」でSQLiteにつなぎます。ファイルが無ければこのとき作られます（中身は消しません）。
        try (PreparedStatement ps = conn.prepareStatement(
                "CREATE TABLE IF NOT EXISTS todos (id INTEGER PRIMARY KEY, done INTEGER NOT NULL, title TEXT NOT NULL)")) { // ★追加 todos表が無いときだけ作ります。IF NOT EXISTSなので、すでにあれば何もしません（データは消えません）。
            ps.executeUpdate(); // ★追加 上のSQLを実行します。
        } // ★追加 tryの( )に書いたものは、ここで自動で片付け（close）られます。
        try (PreparedStatement ps = conn.prepareStatement(
                "CREATE TABLE IF NOT EXISTS requests (id INTEGER PRIMARY KEY AUTOINCREMENT, body TEXT NOT NULL, ai TEXT NOT NULL, status TEXT NOT NULL, note TEXT NOT NULL DEFAULT '', created_at TEXT NOT NULL, updated_at TEXT NOT NULL)")) { // ★依頼追跡 requests表が無いときだけ作ります。AUTOINCREMENTで、消した番号を使い回しません。todos表には触りません。
            ps.executeUpdate(); // ★依頼追跡 上のSQLを実行します。
        } // ★依頼追跡
        try (PreparedStatement ps = conn.prepareStatement(
                "CREATE TABLE IF NOT EXISTS secretary_seen (mail_key TEXT PRIMARY KEY, subject TEXT NOT NULL, result TEXT NOT NULL, seen_at TEXT NOT NULL)")) { // ★秘書 秘書が読んだメールを覚えておく表です。同じメールを2回読まないためと、秘書の仕事を画面で見せるために使います。
            ps.executeUpdate(); // ★秘書 上のSQLを実行します。
        } // ★秘書
        if (firstTime && Files.exists(CSV_FILE)) { // ★追加 初めての起動で、しかもtodos.csvがあるときだけ、
            for (String line : Files.readAllLines(CSV_FILE, StandardCharsets.UTF_8)) { // ★追加 todos.csvをUTF-8で1行ずつ読みます（todos.csvは消しません）。
                String[] parts = line.split(",", 3); // ★追加 最初の2つのカンマだけで「id」「done」「title」に区切ります。
                Todo todo = new Todo(Integer.parseInt(parts[0]), parts[2]); // ★追加 1つ目をid、3つ目をtitleとしてTodoを作ります。
                todo.setDone(parts[1].equals("1")); // ★追加 2つ目が"1"なら完了にします。
                insertTodo(todo); // ★追加 そのTodoをデータベースに登録します。
            } // ★追加
            System.out.println("todos.csv の内容を todos.db に移しました"); // ★追加 移したことをターミナルに知らせます。
        } // ★追加
    } // ★追加

    static void load() throws SQLException { // ★変更 【取得】データベースから全件を読み込んで、todos（List）に戻すメソッドです。
        try (PreparedStatement ps = conn.prepareStatement("SELECT id, done, title FROM todos ORDER BY id"); // ★変更 全件を番号の小さい順に取り出すSQLです。
             ResultSet rs = ps.executeQuery()) { // ★変更 SQLを実行し、結果の表をrsに受け取ります。
            while (rs.next()) { // ★変更 rs.next()で1行ずつ進みます。行が残っているあいだくり返します。
                Todo todo = new Todo(rs.getInt("id"), rs.getString("title")); // ★変更 その行のidとtitleでTodoを作ります。
                todo.setDone(rs.getInt("done") == 1); // ★変更 doneが1なら完了にします。
                todos.add(todo); // ★変更 作ったTodoをtodosに戻します。
                if (todo.getId() >= nextId) { // ★変更 このidが今のnextId以上なら、
                    nextId = todo.getId() + 1; // ★変更 nextIdを「いちばん大きいidの次」にします。
                } // ★変更
            } // ★変更
        } // ★変更
    } // ★変更

    static void insertTodo(Todo todo) throws IOException { // ★追加 【登録】Todoを1件、データベースに入れるメソッドです。
        try (PreparedStatement ps = conn.prepareStatement("INSERT INTO todos (id, done, title) VALUES (?, ?, ?)")) { // ★追加 ?の場所にあとから値を入れます（入力された文字をそのままSQLに混ぜないので安全です）。
            ps.setInt(1, todo.getId()); // ★追加 1つ目の?にidを入れます。
            ps.setInt(2, todo.isDone() ? 1 : 0); // ★追加 2つ目の?に、完了なら1、まだなら0を入れます。
            ps.setString(3, todo.getTitle()); // ★追加 3つ目の?にtitleを入れます。
            ps.executeUpdate(); // ★追加 実行します。実行した時点でファイルに保存されます。
        } catch (SQLException e) { // ★追加 データベースで問題が起きたら、
            throw new IOException(e); // ★追加 IOExceptionに包んで伝えます（サーバーの処理の中ではIOExceptionしか伝えられないためです）。
        } // ★追加
    } // ★追加

    static void updateDone(Todo todo) throws IOException { // ★追加 【更新】Todoの完了・未完了を、データベースに書き込むメソッドです。
        try (PreparedStatement ps = conn.prepareStatement("UPDATE todos SET done = ? WHERE id = ?")) { // ★追加 指定した番号の行のdoneを書き換えるSQLです。
            ps.setInt(1, todo.isDone() ? 1 : 0); // ★追加 1つ目の?に、新しいdone（1か0）を入れます。
            ps.setInt(2, todo.getId()); // ★追加 2つ目の?に、書き換える行のidを入れます。
            ps.executeUpdate(); // ★追加 実行します。
        } catch (SQLException e) { // ★追加
            throw new IOException(e); // ★追加
        } // ★追加
    } // ★追加

    static void deleteTodo(int id) throws IOException { // ★追加 【削除】指定した番号のTodoを、データベースから消すメソッドです。
        try (PreparedStatement ps = conn.prepareStatement("DELETE FROM todos WHERE id = ?")) { // ★追加 指定した番号の行を消すSQLです。
            ps.setInt(1, id); // ★追加 ?に消す行のidを入れます。
            ps.executeUpdate(); // ★追加 実行します。
        } catch (SQLException e) { // ★追加
            throw new IOException(e); // ★追加
        } // ★追加
    } // ★追加

    static void deleteAll() throws IOException { // ★追加 【全部削除】「全部消す」ボタン用に、todos表の行を全部消すメソッドです（表そのものは残します）。
        try (PreparedStatement ps = conn.prepareStatement("DELETE FROM todos")) { // ★追加 WHEREを付けないので、全部の行が対象です。
            ps.executeUpdate(); // ★追加 実行します。
        } catch (SQLException e) { // ★追加
            throw new IOException(e); // ★追加
        } // ★追加
    } // ★追加

    static String escapeJson(String s) { // ★追加 文字列を、JSONの"〜"の中に入れても壊れない形に直す補助メソッドです。
        StringBuilder sb = new StringBuilder(); // ★追加 直した文字をためていく入れ物です（文字をたくさんつなぐときに速い道具です）。
        for (char c : s.toCharArray()) { // ★追加 文字列を1文字ずつ取り出して、cに入れます。
            if (c == '"') { // ★追加 ダブルクォート（"）なら、
                sb.append("\\\""); // ★追加 \" に直します（そのままだと文字列の終わりと間違われるためです）。
            } else if (c == '\\') { // ★追加 バックスラッシュ（\）なら、
                sb.append("\\\\"); // ★追加 \\ に直します。
            } else if (c == '\n') { // ★追加 改行なら、
                sb.append("\\n"); // ★追加 \n という2文字に直します。
            } else if (c == '\r') { // ★追加 復帰（CR）なら、
                sb.append("\\r"); // ★追加 \r という2文字に直します。
            } else if (c == '\t') { // ★追加 タブなら、
                sb.append("\\t"); // ★追加 \t という2文字に直します。
            } else if (c < 0x20) { // ★追加 それ以外の制御文字（U+0000〜U+001F、目に見えない特別な文字）なら、
                sb.append(String.format("\\u%04x", (int) c)); // ★追加 「バックスラッシュ＋u00XX」（16進4桁）の形に直します。コメントに\とuを続けて書くとJavaがエラーにするので、言葉で書いています。
            } else { // ★追加 ふつうの文字なら、
                sb.append(c); // ★追加 そのまま足します。
            } // ★追加
        } // ★追加
        return sb.toString(); // ★追加 直し終わった文字列を返します。
    } // ★追加

    // ===== ここから 依頼の追跡（/desk） =====
    // ----- 振り分けのルール（書き換えるときは、この囲みの中だけ直します） -----
    static final String[][] NAME_RULES = { // ★依頼追跡 宛名→AIの表です。依頼の先頭がこの宛名なら、そのAIにします。英字は大文字・小文字を区別しません。
        {"ジェミニ", "gemini"}, {"Gemini", "gemini"}, // ★依頼追跡 ジェミニ／Gemini → gemini
        {"クロード", "claude"}, {"Claude", "claude"}, // ★依頼追跡 クロード／Claude → claude
        {"チャットGPT", "chatgpt"}, {"ChatGPT", "chatgpt"}, {"GPT", "chatgpt"}, // ★依頼追跡 チャットGPT／ChatGPT／GPT → chatgpt
        {"ミューズ", "muse"}, {"Muse", "muse"}, // ★依頼追跡 ミューズ／Muse → muse
    }; // ★依頼追跡
    static final String[][] WORD_RULES = { // ★依頼追跡 言葉→AIの表です。宛名がないとき、上から順に調べ、最初に含まれていたもので決めます。
        {"直して", "claude"}, {"推敲", "claude"}, {"判断", "claude"}, {"コード", "claude"}, // ★依頼追跡 → claude
        {"調べて", "chatgpt"}, {"まとめて", "chatgpt"}, {"比べて", "chatgpt"}, // ★依頼追跡 → chatgpt
        {"探して", "muse"}, {"予約", "muse"}, {"買って", "muse"}, // ★依頼追跡 → muse
        {"入れて", "gemini"}, {"覚えて", "gemini"}, {"予定", "gemini"}, {"リマインド", "gemini"}, // ★依頼追跡 → gemini
    }; // ★依頼追跡
    static final String DEFAULT_AI = "gemini"; // ★依頼追跡 どのルールにも当たらないときの宛先です。
    // ----- 振り分けのルールはここまで -----

    static final String[] AIS = {"gemini", "chatgpt", "claude", "muse"}; // ★依頼追跡 宛先にできるAIの名前です。宛先を選ぶ欄もこの順に並べます。
    static final String STATUS_NEW = "受付"; // ★依頼追跡 出したばかりの状態です。
    static final String STATUS_SENT = "持参済み"; // ★依頼追跡 「速達」を押したあとの状態です。
    static final String STATUS_DONE = "受け取り済み"; // ★依頼追跡 「受け取った」を押したあとの状態です。

    static String[] route(String text) { // ★依頼追跡 依頼の文から宛先AIを決め、{宛先AI, 宛名を取り除いた中身} の2つを返すメソッドです。AIは使わず、上の表だけで決めます。
        for (String[] rule : NAME_RULES) { // ★依頼追跡 宛名の表を上から1つずつ見ます。
            String name = rule[0]; // ★依頼追跡 調べる宛名です。
            if (text.regionMatches(true, 0, name, 0, name.length())) { // ★依頼追跡 文の先頭が宛名と同じか調べます。trueは「大文字・小文字を区別しない」という意味です。
                int i = name.length(); // ★依頼追跡 宛名のすぐ後ろの位置です。
                while (i < text.length() && isSeparator(text.charAt(i))) { // ★依頼追跡 宛名の直後に「、」「,」「:」や空白が続くあいだは、
                    i++; // ★依頼追跡 1文字ずつ読み飛ばします。
                } // ★依頼追跡
                return new String[] {rule[1], text.substring(i)}; // ★依頼追跡 宛名で決めたAIと、宛名と区切りを取り除いた残りを返します。
            } // ★依頼追跡
        } // ★依頼追跡
        for (String[] rule : WORD_RULES) { // ★依頼追跡 宛名がなかったので、言葉の表を上から1つずつ見ます。
            if (text.contains(rule[0])) { // ★依頼追跡 その言葉が文に含まれていたら、
                return new String[] {rule[1], text}; // ★依頼追跡 そのAIにします。中身はそのままです。
            } // ★依頼追跡
        } // ★依頼追跡
        return new String[] {DEFAULT_AI, text}; // ★依頼追跡 どれにも当たらなければgeminiにします。
    } // ★依頼追跡

    static boolean isSeparator(char c) { // ★依頼追跡 宛名の直後で取り除く文字（「、」「,」「:」と空白）かどうかを調べるメソッドです。
        return c == '、' || c == ',' || c == ':' || Character.isWhitespace(c); // ★依頼追跡 Character.isWhitespaceは半角・全角の空白どちらにもtrueを返します。
    } // ★依頼追跡

    static void insertRequest(String body, String ai) throws IOException { // ★依頼追跡 【登録】依頼を1件、状態「受付」でrequests表に入れるメソッドです。番号はDBが自動で振ります。
        try (PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO requests (body, ai, status, note, created_at, updated_at) VALUES (?, ?, ?, '', datetime('now','localtime'), datetime('now','localtime'))")) { // ★依頼追跡 idは書かないので、AUTOINCREMENTで続きの番号になります。日時は今の時刻です。
            ps.setString(1, body); // ★依頼追跡 1つ目の?に中身を入れます。
            ps.setString(2, ai); // ★依頼追跡 2つ目の?に宛先AIを入れます。
            ps.setString(3, STATUS_NEW); // ★依頼追跡 3つ目の?に「受付」を入れます。
            ps.executeUpdate(); // ★依頼追跡 実行します。
        } catch (SQLException e) { // ★依頼追跡 DBで問題が起きたら、
            throw new IOException(e); // ★依頼追跡 IOExceptionに包んで伝えます（既存のinsertTodoと同じやり方です）。
        } // ★依頼追跡
    } // ★依頼追跡

    static void updateRequest(int id, String column, String value) throws IOException { // ★依頼追跡 【更新】指定した番号の依頼の、1つの列（ai／status／note）を書き換え、updated_atも今の時刻にするメソッドです。
        if (!column.equals("ai") && !column.equals("status") && !column.equals("note")) { // ★依頼追跡 列の名前はSQLに直接入るので、決まった3つ以外は受け付けません。
            throw new IllegalArgumentException(column); // ★依頼追跡 決まった3つ以外なら、プログラムの間違いとして止めます。
        } // ★依頼追跡
        try (PreparedStatement ps = conn.prepareStatement(
                "UPDATE requests SET " + column + " = ?, updated_at = datetime('now','localtime') WHERE id = ?")) { // ★依頼追跡 値は?で渡すので、入力された文字がSQLに混ざりません。
            ps.setString(1, value); // ★依頼追跡 1つ目の?に新しい値を入れます。
            ps.setInt(2, id); // ★依頼追跡 2つ目の?に書き換える依頼の番号を入れます。
            ps.executeUpdate(); // ★依頼追跡 実行します。
        } catch (SQLException e) { // ★依頼追跡
            throw new IOException(e); // ★依頼追跡
        } // ★依頼追跡
    } // ★依頼追跡

    static List<Request> loadRequests() throws IOException { // ★依頼追跡 【取得】依頼を新しい順（番号の大きい順）に全部読み出すメソッドです。
        List<Request> list = new ArrayList<>(); // ★依頼追跡 読み出した依頼をためる入れ物です。
        try (PreparedStatement ps = conn.prepareStatement("SELECT id, body, ai, status, note FROM requests ORDER BY id DESC"); // ★依頼追跡 DESCは「大きい順」です。
             ResultSet rs = ps.executeQuery()) { // ★依頼追跡 SQLを実行し、結果の表を受け取ります。
            while (rs.next()) { // ★依頼追跡 1行ずつ進みます。
                list.add(new Request(rs.getInt("id"), rs.getString("body"), rs.getString("ai"), rs.getString("status"), rs.getString("note"))); // ★依頼追跡 その行からRequestを作って足します。
            } // ★依頼追跡
        } catch (SQLException e) { // ★依頼追跡
            throw new IOException(e); // ★依頼追跡
        } // ★依頼追跡
        return list; // ★依頼追跡 読み出した一覧を返します。
    } // ★依頼追跡

    static String escapeHtml(String s) { // ★依頼追跡 利用者が入れた文字を、HTMLに入れても画面が崩れない形に直すメソッドです。
        return s.replace("&", "&amp;") // ★依頼追跡 &は最初に直します（あとで作る&lt;などの&を二重に直さないためです）。
                .replace("<", "&lt;") // ★依頼追跡 < を直します。
                .replace(">", "&gt;") // ★依頼追跡 > を直します。
                .replace("\"", "&quot;") // ★依頼追跡 " を直します。
                .replace("'", "&#39;"); // ★依頼追跡 ' を直します（このアプリはHTMLの属性を'で囲んでいるので大事です）。
    } // ★依頼追跡

    static String formValue(String form, String key) { // ★依頼追跡 フォームから送られてきた中身（例：id=3&ai=claude）から、keyの値を取り出すメソッドです。
        for (String pair : form.split("&")) { // ★依頼追跡 &で区切って、「名前=値」の組を1つずつ見ます。
            String[] kv = pair.split("=", 2); // ★依頼追跡 最初の=で名前と値に分けます。
            if (kv.length == 2 && kv[0].equals(key)) { // ★依頼追跡 名前が探しているkeyと同じなら、
                try { // ★依頼追跡 記号の並びを元の文字に戻すのは、壊れた入力だと失敗するので試します。
                    return URLDecoder.decode(kv[1], StandardCharsets.UTF_8); // ★依頼追跡 %E7…などを元の文字に戻して返します。
                } catch (IllegalArgumentException e) { // ★依頼追跡 戻せなかったら、
                    return ""; // ★依頼追跡 空として扱います。
                } // ★依頼追跡
            } // ★依頼追跡
        } // ★依頼追跡
        return ""; // ★依頼追跡 見つからなければ空を返します。
    } // ★依頼追跡

    static int parseId(String s) { // ★依頼追跡 文字の番号を数に変えるメソッドです。数でなければ0（どの依頼にも当たらない番号）を返します。
        try { // ★依頼追跡
            return Integer.parseInt(s); // ★依頼追跡 数に変えて返します。
        } catch (NumberFormatException e) { // ★依頼追跡 数字でなかったら、
            return 0; // ★依頼追跡 0を返します。
        } // ★依頼追跡
    } // ★依頼追跡

    static String requestText(Request r) { // ★依頼追跡 「速達」で表示する依頼文を作るメソッドです。
        return "【依頼 " + r.ticket() + "】\n" // ★依頼追跡 1行目：伝票番号入りの見出しです。
                + r.body + "\n" // ★依頼追跡 2行目：依頼の中身です。
                + "※分からないところは推測せず、質問してください。\n" // ★依頼追跡 3行目：決まり文句です。
                + "※返事の最初に " + r.ticket() + " と書いてください。"; // ★依頼追跡 4行目：返事に番号を書いてもらう決まり文句です。
    } // ★依頼追跡

    static String aiLink(String ai) { // ★依頼追跡 そのAIを開くリンクのHTMLを返すメソッドです。
        if (ai.equals("gemini")) { // ★依頼追跡 Geminiなら、
            return "<a href='https://gemini.google.com/app' target='_blank' rel='noopener'>Geminiを開く</a>"; // ★依頼追跡 Geminiのリンクです。
        } else if (ai.equals("chatgpt")) { // ★依頼追跡 ChatGPTなら、
            return "<a href='https://chatgpt.com/' target='_blank' rel='noopener'>ChatGPTを開く</a>"; // ★依頼追跡 ChatGPTのリンクです。
        } else if (ai.equals("claude")) { // ★依頼追跡 Claudeなら、
            return "<a href='https://claude.ai/new' target='_blank' rel='noopener'>Claudeを開く</a>"; // ★依頼追跡 Claudeのリンクです。
        } // ★依頼追跡
        return "Museのアプリを開いてください"; // ★依頼追跡 Museにはリンクがないので、文だけを返します。
    } // ★依頼追跡

    static void sendText(HttpExchange exchange, String contentType, String text) throws IOException { // ★依頼追跡 200（成功）で本文を送る補助メソッドです。
        byte[] bytes = text.getBytes(StandardCharsets.UTF_8); // ★依頼追跡 文字列をUTF-8のバイト列に変えます。
        exchange.getResponseHeaders().set("Content-Type", contentType); // ★依頼追跡 中身の種類を伝えます。
        exchange.sendResponseHeaders(200, bytes.length); // ★依頼追跡 200と本文の大きさを伝えます。
        exchange.getResponseBody().write(bytes); // ★依頼追跡 本文を送ります。
        exchange.getResponseBody().close(); // ★依頼追跡 送り終えたことを伝えます。
    } // ★依頼追跡

    static void redirect(HttpExchange exchange, String location) throws IOException { // ★依頼追跡 303で別のページへ移ってもらう補助メソッドです。
        exchange.getResponseHeaders().set("Location", location); // ★依頼追跡 移り先を伝えます。
        exchange.sendResponseHeaders(303, -1); // ★依頼追跡 303を返します。本文はなしです。
        exchange.close(); // ★依頼追跡 この通信を終わらせます。
    } // ★依頼追跡

    static String deskHtml(String query) throws IOException { // ★依頼追跡 /deskの画面（HTML）を組み立てるメソッドです。queryはURLの?より後ろです。
        List<Request> list = loadRequests(); // ★依頼追跡 依頼を新しい順に読み出します。
        String html = "<!DOCTYPE html><html lang='ja'><head><meta charset='UTF-8'>"; // ★依頼追跡 HTMLの書き始めです。
        html += "<meta name='viewport' content='width=device-width, initial-scale=1'><title>依頼の追跡</title>"; // ★依頼追跡 スマホ向けの設定と、タブの題名です。
        html += "<style>body{font-family:sans-serif;max-width:960px;margin:24px auto;padding:0 12px}table{border-collapse:collapse;width:100%}th,td{border:1px solid #ccc;padding:6px;vertical-align:top;text-align:left}td form{margin:2px 0}.msg{color:#c00}textarea{width:100%}</style>"; // ★依頼追跡 最低限の見た目です（表の罫線と余白など）。
        html += "</head><body><h1>依頼の追跡</h1><p><a href='/'>Todoへ戻る</a></p>"; // ★依頼追跡 見出しと、Todo画面へ戻るリンクです。
        html += "<form method='post' action='/desk/add'><input name='body' size='50' placeholder='例：ジェミニ、明日10時に面接' autocomplete='off'> <button>出す</button></form>"; // ★依頼追跡 依頼の入力欄と「出す」ボタンです。
        if ("msg=empty".equals(query)) { // ★依頼追跡 空の依頼を出そうとして戻ってきたときは、
            html += "<p class='msg'>中身が空です</p>"; // ★依頼追跡 「中身が空です」と表示します。
        } // ★依頼追跡
        if (query != null && query.startsWith("show=")) { // ★依頼追跡 「速達」を押したあと（?show=番号）なら、
            int showId = parseId(query.substring(5)); // ★依頼追跡 表示する依頼の番号を取り出します。
            for (Request r : list) { // ★依頼追跡 一覧からその番号の依頼を探します。
                if (r.id == showId) { // ★依頼追跡 見つかったら、
                    html += "<section><h2>速達：" + r.ticket() + "（" + r.ai + "）</h2>"; // ★依頼追跡 見出しを出します。
                    html += "<textarea rows='6' readonly onclick='this.select()'>" + escapeHtml(requestText(r)) + "</textarea>"; // ★依頼追跡 依頼文をtextareaに入れます。押すと全体が選ばれ、コピーしやすくなります。
                    html += "<p>" + aiLink(r.ai) + "</p></section>"; // ★依頼追跡 依頼文の下に、そのAIを開くリンク（Museは案内文）を置きます。
                } // ★依頼追跡
            } // ★依頼追跡
        } // ★依頼追跡
        html += "<table><tr><th>伝票番号</th><th>宛先AI</th><th>中身</th><th>状態</th><th>操作</th></tr>"; // ★依頼追跡 一覧の表の見出し行です。
        for (Request r : list) { // ★依頼追跡 依頼を1件ずつ、表の1行にします。
            html += "<tr><td>" + r.ticket() + "</td><td>" + escapeHtml(r.ai) + "</td><td>" + escapeHtml(r.body) + "</td><td>" + escapeHtml(r.status) + "</td><td>"; // ★依頼追跡 伝票番号・宛先AI・中身・状態を出します。利用者が入れた文字はエスケープします。
            html += "<form method='post' action='/desk/ai'><input type='hidden' name='id' value='" + r.id + "'><select name='ai'>"; // ★依頼追跡 宛先を変えるフォームと、選ぶ欄の始まりです。
            for (String ai : AIS) { // ★依頼追跡 4つのAIを選択肢にします。
                html += "<option value='" + ai + "'" + (ai.equals(r.ai) ? " selected" : "") + ">" + ai + "</option>"; // ★依頼追跡 いまの宛先を最初から選んでおきます。
            } // ★依頼追跡
            html += "</select> <button>宛先を変える</button></form>"; // ★依頼追跡 選ぶ欄とフォームを閉じます。
            html += "<form method='post' action='/desk/express'><input type='hidden' name='id' value='" + r.id + "'><button>速達</button></form>"; // ★依頼追跡 「速達」ボタンです。
            html += "<form method='post' action='/desk/receive'><input type='hidden' name='id' value='" + r.id + "'><input name='note' value='" + escapeHtml(r.note) + "' placeholder='返事のメモやURL'> <button>受け取った</button></form>"; // ★依頼追跡 noteの欄と「受け取った」ボタンです。いまのnoteを最初から入れておきます。
            html += "</td></tr>"; // ★依頼追跡 1行を閉じます。
        } // ★依頼追跡
        html += "</table></body></html>"; // ★依頼追跡 表とHTML全体を閉じます。
        return html; // ★依頼追跡 組み立てたHTMLを返します。
    } // ★依頼追跡

    static String requestsJson() throws IOException { // ★依頼追跡 /api/requestsで返すJSONを組み立てるメソッドです。
        String json = "["; // ★依頼追跡 配列の始まりです。
        List<Request> list = loadRequests(); // ★依頼追跡 依頼を新しい順に読み出します。
        for (int i = 0; i < list.size(); i++) { // ★依頼追跡 1件ずつ見ていきます。
            Request r = list.get(i); // ★依頼追跡 i番目の依頼です。
            if (i > 0) { // ★依頼追跡 2件目からは、
                json += ","; // ★依頼追跡 間にカンマを入れます。
            } // ★依頼追跡
            json += "{\"ticket\":\"" + r.ticket() + "\",\"ai\":\"" + escapeJson(r.ai) + "\",\"body\":\"" + escapeJson(r.body) + "\",\"status\":\"" + escapeJson(r.status) + "\",\"note\":\"" + escapeJson(r.note) + "\"}"; // ★依頼追跡 1件分を決められた形で足します。文字列は/api/todosと同じescapeJsonで直します。
        } // ★依頼追跡
        return json + "]"; // ★依頼追跡 配列を閉じて返します。
    } // ★依頼追跡
    // ===== 依頼の追跡（/desk）はここまで =====

    // ===== ここから 秘書（/secretary） =====
    static final String OLLAMA_URL = "http://localhost:11434/api/generate"; // ★秘書 Macの中で動いているOllamaの窓口です。localhost（このMac自身）なので、メールの中身はMacの外に出ません。
    static final String OLLAMA_MODEL = "gemma4:12b"; // ★秘書 使うモデルの名前です。名前にcloudの付かない、Macの中で動くモデルにします。
    static final String SECRETARY_MARK = "【秘書】"; // ★秘書 秘書が書き込んだTodoの頭に付ける印です。だれが書いたかを一覧で見分けるためです。
    static String secretaryMessage = ""; // ★秘書 最後に秘書がしたことを、画面に出すために覚えておく場所です。
    static String secretaryRaw = ""; // ★秘書 Ollamaが返した答えそのものを覚えておく場所です（うまく読めなかったときに、自分の目で確かめるためです）。

    static String secretaryPrompt(String received, String mail) { // ★秘書 Ollamaに渡す「頼み方の文」を作るメソッドです。
        return "次のメールから、期限のあるやることを1行だけ出してください。\n" // ★秘書 何をしてほしいかを最初に書きます。
                + "形式は「期限(YYYY-MM-DD) | やること | 金額」です。金額がなければ「-」と書いてください。\n" // ★秘書 答えの形を決めます。Javaで読み取りやすくするためです。
                + "やることには、だれに・何をするかが分かるように書いてください（例：〇〇航空の遅延補償（12/3 XX123便）を申し込む）。\n" // ★秘書 前の実験では「補償の申し込み」と短すぎたので、書き方を指定します。
                + "期限が「〇日以内」のように書かれていたら、受信日から計算してください。\n" // ★秘書 日付が書かれていないメールのためです。
                + "やることがなければ「なし」とだけ答えてください。説明は書かないでください。\n\n" // ★秘書 余計な文を書かせないためです。
                + "【受信日】" + received + "\n" // ★秘書 受信日を渡します。
                + "【メール】\n" + mail; // ★秘書 メールの中身を渡します。
    } // ★秘書

    static HttpResponse<String> postOllama(String json) throws IOException, InterruptedException { // ★秘書 OllamaにJSONを送って、答えを受け取るメソッドです。
        HttpClient client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build(); // ★秘書 話しかける道具を作ります。つながるまで5秒だけ待ちます。
        HttpRequest request = HttpRequest.newBuilder(URI.create(OLLAMA_URL)) // ★秘書 送り先をOllamaの窓口にします。
                .timeout(Duration.ofMinutes(3)) // ★秘書 答えが返るまで最大3分待ちます（初めの1回はモデルの読み込みで時間がかかるためです）。
                .header("Content-Type", "application/json") // ★秘書 中身がJSONだと伝えます。
                .POST(HttpRequest.BodyPublishers.ofString(json, StandardCharsets.UTF_8)) // ★秘書 POSTで、JSONをUTF-8で送ります。
                .build(); // ★秘書 組み立てます。
        return client.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8)); // ★秘書 送って、答えを文字列で受け取って返します。
    } // ★秘書

    static String askOllama(String prompt) throws IOException, InterruptedException { // ★秘書 Ollamaに頼んで、答えの文だけを受け取るメソッドです。
        String base = "{\"model\":\"" + OLLAMA_MODEL + "\",\"prompt\":\"" + escapeJson(prompt) + "\",\"stream\":false"; // ★秘書 送るJSONの共通部分です。streamをfalseにすると、答えが1回でまとめて返ります。
        HttpResponse<String> response = postOllama(base + ",\"think\":false}"); // ★秘書 まず「考える」を省く指定（think:false）を付けて送ります。答えが速くなります。
        if (response.statusCode() == 400 && response.body().contains("think")) { // ★秘書 モデルがthinkの指定に対応していないと断られたら、
            response = postOllama(base + "}"); // ★秘書 その指定を外して送り直します。
        } // ★秘書
        if (response.statusCode() != 200) { // ★秘書 200（成功）以外なら、
            throw new IOException("Ollamaがエラーを返しました（" + response.statusCode() + "）：" + response.body()); // ★秘書 番号と中身を添えて知らせます。
        } // ★秘書
        return jsonString(response.body(), "response"); // ★秘書 返ってきたJSONから、答えの文（responseの値）だけを取り出して返します。
    } // ★秘書

    static String jsonString(String json, String key) { // ★秘書 JSONの中から "key":"値" の値を取り出し、\nなどを元の文字に戻して返すメソッドです。見つからなければ空を返します。
        int start = json.indexOf("\"" + key + "\""); // ★秘書 "response" のような名前の位置を探します。
        if (start < 0) { // ★秘書 見つからなければ、
            return ""; // ★秘書 空を返します。
        } // ★秘書
        int i = json.indexOf('"', json.indexOf(':', start) + 1); // ★秘書 名前のあとの「:」の次にある「"」（値の始まり）の位置です。
        StringBuilder sb = new StringBuilder(); // ★秘書 取り出した文字をためていく入れ物です。
        for (i = i + 1; i < json.length(); i++) { // ★秘書 値の始まりの次から、1文字ずつ見ていきます。
            char c = json.charAt(i); // ★秘書 今見ている1文字です。
            if (c == '"') { // ★秘書 「"」が来たら、
                break; // ★秘書 値はここで終わりです。
            } else if (c == '\\' && i + 1 < json.length()) { // ★秘書 バックスラッシュ（\）が来たら、次の文字と合わせて1文字を表しているので、
                char n = json.charAt(++i); // ★秘書 次の文字を読みます。
                if (n == 'n') { // ★秘書 \n なら、
                    sb.append('\n'); // ★秘書 改行に戻します。
                } else if (n == 't') { // ★秘書 \t なら、
                    sb.append('\t'); // ★秘書 タブに戻します。
                } else if (n == 'r') { // ★秘書 \r なら、
                    sb.append('\r'); // ★秘書 復帰（CR）に戻します。
                } else if (n == 'u' && i + 4 < json.length()) { // ★秘書 u のあとに16進4桁が続くなら（日本語がこの形で来ることがあります）、
                    sb.append((char) Integer.parseInt(json.substring(i + 1, i + 5), 16)); // ★秘書 その4桁を数に変えて、1文字に戻します。
                    i += 4; // ★秘書 読んだ4桁の分だけ進めます。
                } else { // ★秘書 \" や \\ や \/ なら、
                    sb.append(n); // ★秘書 \を外した文字をそのまま足します。
                } // ★秘書
            } else { // ★秘書 ふつうの文字なら、
                sb.append(c); // ★秘書 そのまま足します。
            } // ★秘書
        } // ★秘書
        return sb.toString(); // ★秘書 取り出した値を返します。
    } // ★秘書

    static String[] parseSecretaryLine(String answer) { // ★秘書 答えから「期限 | やること | 金額」の行を探して、{期限, やること, 金額} に分けて返すメソッドです。見つからなければnullを返します。
        for (String line : answer.split("\n")) { // ★秘書 答えを1行ずつ見ます。
            String[] parts = line.strip().split("\\|"); // ★秘書 |で区切ります。|は特別な記号なので、\\を付けてふつうの文字として扱います。
            if (parts.length < 2) { // ★秘書 2つ以上に分かれなければ、
                continue; // ★秘書 この行は飛ばして、次の行へ進みます。
            } // ★秘書
            String due = parts[0].strip(); // ★秘書 1つ目が期限です。
            try { // ★秘書 「2027-01-02」のような正しい日付かどうかを試します。
                LocalDate.parse(due); // ★秘書 日付として読めなければ、ここで問題が起きます。
            } catch (java.time.format.DateTimeParseException e) { // ★秘書 日付として読めなかったら、
                continue; // ★秘書 この行は飛ばします。
            } // ★秘書
            String task = parts[1].strip(); // ★秘書 2つ目がやることです。
            String amount = parts.length >= 3 ? parts[2].strip() : "-"; // ★秘書 3つ目があれば金額、なければ「-」にします。
            if (task.isEmpty()) { // ★秘書 やることが空なら、
                continue; // ★秘書 この行は飛ばします。
            } // ★秘書
            return new String[] {due, task, amount}; // ★秘書 期限・やること・金額を返します。
        } // ★秘書
        return null; // ★秘書 合う行がなければnullを返します。
    } // ★秘書

    static String secretaryTitle(String[] item) { // ★秘書 {期限, やること, 金額} から、Todoの題名を作るメソッドです。
        String extra = item[2].isEmpty() || item[2].equals("-") ? "" : "・" + item[2]; // ★秘書 金額があるときだけ「・2,000円」を足します。
        return SECRETARY_MARK + item[1] + "（期限 " + item[0] + extra + "）"; // ★秘書 例：【秘書】〇〇航空の遅延補償（12/3 XX123便）を申し込む（期限 2027-01-02・2,000円）
    } // ★秘書

    static String addSecretaryTodo(String[] item) throws IOException { // ★秘書 秘書の印を付けたTodoを1件書き込み、その題名を返すメソッドです。貼ったときも、受信箱から拾ったときも、これを使います。
        Todo newTodo = new Todo(nextId, secretaryTitle(item)); // ★秘書 秘書の印を付けた題名でTodoを1件作ります。
        todos.add(newTodo); // ★秘書 一覧に足します。
        insertTodo(newTodo); // ★秘書 データベースにも登録します（ふつうの「追加」と同じやり方です）。
        nextId++; // ★秘書 次のTodoのために、番号を1増やします。
        return newTodo.getTitle(); // ★秘書 書き込んだ題名を返します。
    } // ★秘書

    // ----- ここから 受信箱を自分で読みに行く秘書 -----
    static final Path SECRETARY_CONFIG = Path.of("secretary.properties"); // ★秘書 秘書の設定ファイルです。メールアドレスなどを書きます。GitHubには上げません（.gitignoreに入れてあります）。
    static final String KEYCHAIN_SERVICE = "todo-secretary"; // ★秘書 Macのキーチェーン（パスワードの金庫）に、アプリパスワードをしまうときの名前です。
    static Properties secretaryConfig = new Properties(); // ★秘書 読み込んだ設定です。
    static final ExecutorService web = Executors.newSingleThreadExecutor(); // ★秘書 画面の処理をする係です。1人だけなので、Todoの一覧やデータベースを書き換えるのは、いつもこの係だけになります（2人が同時に書き換えて壊れるのを防ぎます）。
    static final ScheduledExecutorService mailJob = Executors.newSingleThreadScheduledExecutor(); // ★秘書 決まった間隔で受信箱を読む係です。時間のかかる仕事（メールの受け取りとOllama）はこちらでします。
    static volatile String mailStatus = "まだ受信箱を読んでいません"; // ★秘書 受信箱を読む係が、いま何をしているかです。volatileは「別の係が書き換えても、すぐに見えるようにする」という指定です。

    static void loadSecretaryConfig() throws IOException { // ★秘書 設定ファイルを読むメソッドです。なければ何もしません。
        if (Files.exists(SECRETARY_CONFIG)) { // ★秘書 設定ファイルがあれば、
            try (var reader = Files.newBufferedReader(SECRETARY_CONFIG, StandardCharsets.UTF_8)) { // ★秘書 UTF-8で開きます。
                secretaryConfig.load(reader); // ★秘書 「名前=値」を全部読み込みます。
            } // ★秘書
        } // ★秘書
    } // ★秘書

    static String config(String key, String fallback) { // ★秘書 設定を1つ取り出すメソッドです。書いていなければfallback（決まりの値）を返します。
        return secretaryConfig.getProperty(key, fallback).strip(); // ★秘書 前後の空白を取って返します。
    } // ★秘書

    static boolean mailConfigured() { // ★秘書 受信箱を読む設定（メールアドレス）があるかどうかを返すメソッドです。
        return !config("gmail.address", "").isEmpty(); // ★秘書 アドレスが書いてあればtrueです。
    } // ★秘書

    static String imapPassword(String address) { // ★秘書 Macのキーチェーンから、アプリパスワードを取り出すメソッドです。パスワードはファイルにもログにも書きません。
        try { // ★秘書 キーチェーンがないとき（Mac以外）もあるので試します。
            Process p = new ProcessBuilder("security", "find-generic-password", "-s", KEYCHAIN_SERVICE, "-a", address, "-w").redirectErrorStream(false).start(); // ★秘書 Mac付属のsecurityコマンドで、金庫からパスワードを出してもらいます。
            String out = new String(p.getInputStream().readAllBytes(), StandardCharsets.UTF_8).strip(); // ★秘書 出てきたパスワードを受け取ります。
            if (p.waitFor() == 0 && !out.isEmpty()) { // ★秘書 うまく出てきたら、
                return out.replace(" ", ""); // ★秘書 空白を取って返します（Googleのアプリパスワードは4文字ずつ空白で区切って表示されるためです）。
            } // ★秘書
        } catch (IOException e) { // ★秘書 securityコマンドがなければ、
            // ★秘書 下のテスト用の方法に進みます。
        } catch (InterruptedException e) { // ★秘書 止められたら、
            Thread.currentThread().interrupt(); // ★秘書 止められたことを覚えておきます。
        } // ★秘書
        return System.getenv("SECRETARY_IMAP_PASSWORD"); // ★秘書 テスト用：環境変数にあればそれを使います。ふだんは使いません（なければnullです）。
    } // ★秘書

    static <T> T onWeb(Callable<T> task) throws IOException { // ★秘書 受信箱を読む係から、画面の係に「この仕事をして」と頼み、終わるまで待つメソッドです。
        try { // ★秘書
            return web.submit(task).get(); // ★秘書 画面の係に頼んで、結果を受け取ります。
        } catch (InterruptedException e) { // ★秘書 待っている途中で止められたら、
            Thread.currentThread().interrupt(); // ★秘書 止められたことを覚えて、
            throw new IOException(e); // ★秘書 問題として知らせます。
        } catch (java.util.concurrent.ExecutionException e) { // ★秘書 頼んだ仕事の中で問題が起きたら、
            throw new IOException(e.getCause()); // ★秘書 その問題を知らせます。
        } // ★秘書
    } // ★秘書

    static boolean isSeen(String key) throws IOException { // ★秘書 そのメールを前に読んだかどうかを返すメソッドです（画面の係が実行します）。
        try (PreparedStatement ps = conn.prepareStatement("SELECT 1 FROM secretary_seen WHERE mail_key = ?")) { // ★秘書 同じ印の行があるか探すSQLです。
            ps.setString(1, key); // ★秘書 ?にメールの印を入れます。
            try (ResultSet rs = ps.executeQuery()) { // ★秘書 実行します。
                return rs.next(); // ★秘書 1行でもあればtrue（読んだことがある）です。
            } // ★秘書
        } catch (SQLException e) { // ★秘書
            throw new IOException(e); // ★秘書
        } // ★秘書
    } // ★秘書

    static void markSeen(String key, String subject, String result) throws IOException { // ★秘書 そのメールを読んだことと、その結果を記録するメソッドです（画面の係が実行します）。
        try (PreparedStatement ps = conn.prepareStatement("INSERT OR REPLACE INTO secretary_seen (mail_key, subject, result, seen_at) VALUES (?, ?, ?, datetime('now','localtime'))")) { // ★秘書 記録するSQLです。
            ps.setString(1, key); // ★秘書 メールの印です。
            ps.setString(2, subject); // ★秘書 件名です。
            ps.setString(3, result); // ★秘書 結果（書き込んだ／やることなし など）です。
            ps.executeUpdate(); // ★秘書 実行します。
        } catch (SQLException e) { // ★秘書
            throw new IOException(e); // ★秘書
        } // ★秘書
    } // ★秘書

    static List<String[]> loadSeen() throws IOException { // ★秘書 秘書が最近読んだメールを、新しい順に20通分返すメソッドです。
        List<String[]> list = new ArrayList<>(); // ★秘書 {読んだ時刻, 件名, 結果} をためる入れ物です。
        try (PreparedStatement ps = conn.prepareStatement("SELECT seen_at, subject, result FROM secretary_seen ORDER BY seen_at DESC LIMIT 20"); // ★秘書 新しい順に20行取り出すSQLです。
             ResultSet rs = ps.executeQuery()) { // ★秘書 実行します。
            while (rs.next()) { // ★秘書 1行ずつ、
                list.add(new String[] {rs.getString("seen_at"), rs.getString("subject"), rs.getString("result")}); // ★秘書 入れ物に足します。
            } // ★秘書
        } catch (SQLException e) { // ★秘書
            throw new IOException(e); // ★秘書
        } // ★秘書
        return list; // ★秘書 一覧を返します。
    } // ★秘書

    static String cut(String s, int max) { // ★秘書 長すぎる文字を、max文字までに切るメソッドです。Ollamaに渡す量を抑えて、速く答えてもらうためです。
        return s.length() <= max ? s : s.substring(0, max) + "…（以下略）"; // ★秘書 短ければそのまま、長ければ切って返します。
    } // ★秘書

    static void checkMailbox() { // ★秘書 受信箱を読んで、期限のあるやることをTodoに書き込むメソッドです。受信箱を読む係が実行します。
        try { // ★秘書 ここで問題が起きても、次の回が止まらないように、全部を試します。
            String address = config("gmail.address", ""); // ★秘書 Gmailのアドレスです。
            String password = imapPassword(address); // ★秘書 キーチェーンからアプリパスワードを出します。
            if (password == null || password.isEmpty()) { // ★秘書 出てこなければ、
                mailStatus = "キーチェーンにアプリパスワードがありません（名前：" + KEYCHAIN_SERVICE + "）"; // ★秘書 そう伝えて、
                return; // ★秘書 やめます。
            } // ★秘書
            String host = config("imap.host", "imap.gmail.com"); // ★秘書 メールサーバーの名前です。ふだんはGmailです。
            int port = Integer.parseInt(config("imap.port", "993")); // ★秘書 窓口の番号です。暗号化したIMAPは993です。
            boolean ssl = !config("imap.ssl", "true").equals("false"); // ★秘書 暗号化するかどうかです。falseはテスト用のサーバーだけで使います。
            int days = Integer.parseInt(config("lookback.days", "2")); // ★秘書 何日前のメールまで見るかです。
            int max = Integer.parseInt(config("max.per.run", "10")); // ★秘書 1回に新しく読むメールの数の上限です。1通に十数秒かかるためです。
            mailStatus = "受信箱を読んでいます…"; // ★秘書 いま読んでいることを、画面に出してもらいます。
            int read = 0; // ★秘書 今回新しく読んだ数です。
            int written = 0; // ★秘書 今回Todoに書き込んだ数です。
            try (Mailbox box = new Mailbox(host, port, ssl)) { // ★秘書 メールサーバーにつなぎます。tryの( )に書いたので、最後に自動でログアウトします。
                box.login(address, password); // ★秘書 ログインします。
                box.selectInbox(); // ★秘書 受信箱を開きます。
                for (long uid : box.searchRecent(host.equals("imap.gmail.com"), days)) { // ★秘書 最近のメールを古い順に1通ずつ見ます。
                    String key = "INBOX:" + uid; // ★秘書 そのメールの印です（受信箱の中の番号）。
                    if (read >= max) { // ★秘書 今回の上限に届いたら、
                        break; // ★秘書 残りは次の回にします。
                    } // ★秘書
                    if (onWeb(() -> isSeen(key))) { // ★秘書 前に読んだメールなら、
                        continue; // ★秘書 飛ばします（受け取りもしません）。
                    } // ★秘書
                    Mail mail = Mailbox.parse(box.fetch(uid)); // ★秘書 メールを受け取って、件名・本文などを取り出します。
                    String answer = askOllama(secretaryPrompt(mail.received.toString(), // ★秘書 Macの中のOllamaに、受信日と、
                            "件名：" + mail.subject + "\n差出人：" + mail.from + "\n\n" + cut(mail.text, 3000))); // ★秘書 件名・差出人・本文（3000文字まで）を渡して頼みます。
                    String[] item = parseSecretaryLine(answer); // ★秘書 答えから「期限 | やること | 金額」を読み取ります。
                    String result; // ★秘書 このメールの結果です。
                    if (item != null) { // ★秘書 読み取れたら、
                        result = "書き込んだ：" + onWeb(() -> addSecretaryTodo(item)); // ★秘書 画面の係にTodoを書き込んでもらいます。
                        written++; // ★秘書 書き込んだ数を1増やします。
                    } else if (answer.strip().startsWith("なし")) { // ★秘書 「なし」なら、
                        result = "やることなし"; // ★秘書 何も書きません。
                    } else { // ★秘書 読み取れなければ、
                        result = "読み取れず：" + cut(answer.strip(), 80); // ★秘書 推測では書かず、答えの頭だけ記録します。
                    } // ★秘書
                    onWeb(() -> { // ★秘書 画面の係に、
                        markSeen(key, mail.subject, result); // ★秘書 読んだことと結果を記録してもらいます。
                        return null; // ★秘書 返す値はありません。
                    }); // ★秘書
                    read++; // ★秘書 読んだ数を1増やします。
                } // ★秘書
            } // ★秘書
            String now = LocalDateTime.now().format(DateTimeFormatter.ofPattern("M/d HH:mm")); // ★秘書 今の時刻を「12/6 21:40」の形にします。
            mailStatus = now + " に受信箱を読みました。新しいメール " + read + " 通のうち、" + written + " 件をTodoに書き込みました"; // ★秘書 結果を画面に出してもらいます。
        } catch (ConnectException e) { // ★秘書 つながらなかったら（Ollamaかメールサーバー）、
            mailStatus = "つながりませんでした（Ollamaのアプリが起動しているか、ネットにつながっているか確かめてください）"; // ★秘書 そう伝えます。読んだ記録はしないので、次の回にもう一度読みます。
        } catch (Exception e) { // ★秘書 そのほかの問題が起きたら、
            mailStatus = "受信箱を読めませんでした：" + e.getMessage(); // ★秘書 中身を添えて伝えます。
        } // ★秘書
    } // ★秘書
    // ----- 受信箱を自分で読みに行く秘書はここまで -----

    static String secretaryHtml() throws IOException { // ★秘書 /secretaryの画面（HTML）を組み立てるメソッドです。
        String html = "<!DOCTYPE html><html lang='ja'><head><meta charset='UTF-8'>"; // ★秘書 HTMLの書き始めです。
        html += "<meta name='viewport' content='width=device-width, initial-scale=1'><title>秘書に頼む</title>"; // ★秘書 スマホ向けの設定と、タブの題名です。
        html += "<style>body{font-family:sans-serif;max-width:760px;margin:24px auto;padding:0 12px;line-height:1.6}textarea{width:100%;box-sizing:border-box;font-size:15px}"; // ★秘書 見た目の設定です（1）。
        html += "button{font-size:16px;padding:8px 16px}.msg{background:#fff4e8;border:1px solid #e07a1f;padding:8px 12px;border-radius:8px}pre{white-space:pre-wrap;background:#f3f4f7;padding:8px;border-radius:8px}</style>"; // ★秘書 見た目の設定です（2）。
        html += "</head><body><h1>秘書に頼む</h1><p><a href='/'>Todoへ戻る</a></p>"; // ★秘書 見出しと、Todo画面へ戻るリンクです。
        html += "<p>メールの中身を貼って「秘書に頼む」を押すと、Macの中のAI（" + OLLAMA_MODEL + "）が期限のあるやることを探して、Todoに書き込みます。メールはMacの外に出ません。</p>"; // ★秘書 使い方の説明です。
        if (!secretaryMessage.isEmpty()) { // ★秘書 前に頼んだ結果があれば、
            html += "<p class='msg'>" + escapeHtml(secretaryMessage) + "</p>"; // ★秘書 結果を目立つ枠で出します。
        } // ★秘書
        if (!secretaryRaw.isEmpty()) { // ★秘書 Ollamaの答えそのものがあれば、
            html += "<p>Ollamaの答え：</p><pre>" + escapeHtml(secretaryRaw) + "</pre>"; // ★秘書 確かめられるように、そのまま出します。
        } // ★秘書
        html += "<h2>受信箱から自分で拾う</h2>"; // ★秘書 受信箱を自分で読みに行く部分の見出しです。
        if (mailConfigured()) { // ★秘書 設定があれば、
            html += "<p>" + config("check.minutes", "30") + "分ごとに、Gmailの受信箱（宣伝・SNSを除く、" + config("lookback.days", "2") + "日以内）を読みに行きます。</p>"; // ★秘書 いつ・どこを読むかを伝えます。
            html += "<p class='msg'>" + escapeHtml(mailStatus) + "</p>"; // ★秘書 いまの様子を出します。
            html += "<form method='post' action='/secretary/check'><button>今すぐ受信箱を読む</button></form>"; // ★秘書 待たずに読んでもらうボタンです。
        } else { // ★秘書 設定がなければ、
            html += "<p>secretary.properties がないので、受信箱は読みません（README の「受信箱から自分で拾う」を見てください）。</p>"; // ★秘書 設定の仕方の場所を伝えます。
        } // ★秘書
        html += "<h2>メールを貼って頼む</h2>"; // ★秘書 貼って頼む部分の見出しです。
        html += "<form method='post' action='/secretary/ask' onsubmit=\"this.querySelector('button').textContent='秘書が読んでいます…（30秒ほどかかります）'\">"; // ★秘書 フォームの始まりです。押したあと、ボタンの文字を変えて待っていることを伝えます。
        html += "<p><label>受信日 <input type='date' name='received' value='" + LocalDate.now() + "'></label></p>"; // ★秘書 受信日の欄です。最初は今日の日付にしておきます。
        html += "<p><textarea name='mail' rows='12' placeholder='ここにメールの件名と本文を貼ってください'></textarea></p>"; // ★秘書 メールを貼る欄です。
        html += "<p><button>秘書に頼む</button></p></form>"; // ★秘書 ボタンとフォームの終わりです。
        html += "<h2>秘書が書き込んだTodo</h2><ul>"; // ★秘書 秘書が書いたものの一覧の見出しです。
        for (Todo todo : todos) { // ★秘書 Todoを1件ずつ見て、
            if (todo.getTitle().startsWith(SECRETARY_MARK)) { // ★秘書 秘書の印が付いているものだけ、
                html += "<li>" + escapeHtml(todo.getTitle()) + (todo.isDone() ? "（完了）" : "") + "</li>"; // ★秘書 一覧に出します。完了したものには（完了）と付けます。
            } // ★秘書
        } // ★秘書
        html += "</ul>"; // ★秘書 一覧を閉じます。
        html += "<h2>秘書が最近読んだメール</h2><table style='border-collapse:collapse;width:100%'>"; // ★秘書 秘書の仕事の記録（日報）の見出しと表です。
        for (String[] row : loadSeen()) { // ★秘書 読んだメールを新しい順に1行ずつ、
            html += "<tr><td style='border-bottom:1px solid #ddd;padding:4px;white-space:nowrap'>" + escapeHtml(row[0]) + "</td><td style='border-bottom:1px solid #ddd;padding:4px'>" + escapeHtml(row[1]) + "</td><td style='border-bottom:1px solid #ddd;padding:4px'>" + escapeHtml(row[2]) + "</td></tr>"; // ★秘書 時刻・件名・結果を出します。
        } // ★秘書
        html += "</table></body></html>"; // ★秘書 表とHTML全体を閉じます。
        return html; // ★秘書 組み立てたHTMLを返します。
    } // ★秘書
    // ===== 秘書（/secretary）はここまで =====

    static int lastDeletedId = 0; // ★追加 最後に削除したTodoの番号を覚えておく場所です。「元に戻す」ボタンで、どれを戻すかに使います。0は「まだ何も削除していない」という意味です。

    public static void main(String[] args) throws Exception { // main（実行の入口）です。throws Exceptionは例外（実行中の問題）を呼び出し元に伝える指定です。
        if (args.length > 0) { // ★依頼追跡 起動時に引数（例：java -cp ".:lib/*" App test.db）が付いていたら、
            DB_FILE = Path.of(args[0]); // ★依頼追跡 そのファイルをDBとして使います。付いていなければtodos.dbのままです。
        } // ★依頼追跡
        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0); // ポート（通信の窓口）8080で待ち受けるサーバーを用意します。
        openDb(); // ★変更 起動時にtodos.dbにつなぎます（無ければ作り、初回だけtodos.csvの内容を移します）。
        load(); // ★変更 データベースから全件を読み込みます。
        System.out.println("保存先: " + DB_FILE.toAbsolutePath()); // ★変更 todos.dbの場所（フルパス）をターミナルに1行表示します。
        server.createContext("/", exchange -> {
            
            System.out.println("ハンドラが動いた"); // ← ここに追加。アクセスが来るたびに、ターミナルにこの文字を表示します。

            // 「/」へのアクセスを受けたときの処理をここに直接書きます。exchangeは今回の通信を扱うものです。
            String path = exchange.getRequestURI().getPath(); // アクセスされたパス（URLの「/hello」のような部分）を取り出して、変数pathに入れます。
            String method = exchange.getRequestMethod(); // アクセスの種類（GET＝見るだけ、POST＝データを送る）を取り出して、変数methodに入れます。
            trash.removeIf(todo -> !LocalDate.now().isBefore(todo.getDeletedOn().plusDays(KEEP_DAYS))); // ★追加 アクセスのたびに、済フォルダに入って30日たったものを消します。LocalDate.now()は「今日の日付」です。todo.getDeletedOn().plusDays(KEEP_DAYS)は「済フォルダに入れた日に30日を足した日」（消去する日）です。isBeforeは「〜より前か」を調べ、前ならtrue（はい）を返します。つまり「今日が消去日より前」ならまだ残し、その前に付いた!（〜でない）で「今日が消去日より前ではない＝消去日当日かそれより後」になったものだけを、removeIf（条件に合うものを取り除く）で消します。
            String message; // 返す文字を入れる変数messageを先に用意します。中身は下の分岐で決めます。
            exchange.getResponseHeaders().set("Content-Type", "text/plain; charset=UTF-8"); // ヘッダー（返す内容の説明）で、普通の文章をUTF-8（日本語も扱える文字の表し方）で返すと伝えます。分岐より前に置き、/todosだけ後で上書きできるようにします。
            if (path.equals("/add") && method.equals("POST")) { // パスが「/add」で、かつ（&&）POSTで送られてきたときだけ、この中を実行します。
                String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8); // 送られてきた中身（例：todo=%E7%89%9B...）を全部読み取り、UTF-8の文字列にします。
                String value = body.substring(5); // 先頭の「todo=」の5文字を取り除いて、値の部分だけにします。
                String title = URLDecoder.decode(value, StandardCharsets.UTF_8); // ★変更 記号の並び（%E7など）を元の日本語に戻し、変数titleに入れます。
                if (!title.isEmpty()) { // ★変更 空っぽでない（!は「〜でない」）ときだけ、下の2行を実行します。
                    Todo newTodo = new Todo(nextId, title); // ★変更 今の番号とtitleでTodoを1件作り（doneはfalse）、変数newTodoに入れます。
                    todos.add(newTodo); // ★変更 Listに追加します。
                    insertTodo(newTodo); // ★変更 データベースにも登録します。
                    nextId++; // ★変更 次のTodoのために、番号を1増やします。
                } // ★変更
                exchange.getResponseHeaders().set("Location", "/"); // 戻り先（Location）を「/」にすると伝えます。
                exchange.sendResponseHeaders(303, -1); // 303（別のページへ移ってね、という番号）を返します。-1は「本文なし」という意味です。
                exchange.close(); // この通信を終わらせます。
                return; // ここで処理を抜けます。下の「200で本文を送る」処理には進みません。
                            } else if (path.equals("/done") && method.equals("GET")) {
                String query = exchange.getRequestURI().getQuery();
                if (query != null && query.startsWith("id=") && query.length() > 3) {
                    try {
                        int id = Integer.parseInt(query.substring(3));
                        for (Todo todo : todos) {
                            if (todo.getId() == id) {
                            todo.setDone(!todo.isDone());
                                updateDone(todo); // ★変更 完了を切り替えたあと、データベースのdoneも書き換えます。
                                break;
                            }
                        }
                    } catch (NumberFormatException e) {
                    }
                }
                exchange.getResponseHeaders().set("Location", "/");
                exchange.sendResponseHeaders(303, -1);
                exchange.close();
                return;
            } else if (path.equals("/delete") && method.equals("GET")) { // ★追加（作り直し） パスが「/delete」で、GET（リンクを押したとき）のときです。
                String query = exchange.getRequestURI().getQuery(); // ★追加（作り直し） URLの「?」より後ろ（例：id=2）を取り出します。付いていなければnull（空っぽ）です。
                if (query != null && query.startsWith("id=") && query.length() > 3) { // ★追加（作り直し） nullでなく、「id=」で始まり、その後ろに何か書いてあるときだけ中に入ります。
                    try { // ★追加（作り直し） try（失敗するかもしれない処理を試す）を始めます。
                        int id = Integer.parseInt(query.substring(3)); // ★追加（作り直し） 「id=」の3文字を取り除き、残りを数（int）に変えます。数字でないと失敗します。
                        for (Todo todo : todos) { // ★追加 一覧（todos）を1件ずつ見ていきます。
                            if (todo.getId() == id) { // ★追加 番号が一致したら、
                                todo.setDeletedOn(LocalDate.now()); // ★追加 済フォルダに入れた日として、今日の日付（LocalDate.now()）を書き込みます。
                                trash.add(todo); // ★追加 そのTodoを済フォルダ（trash）に入れます。
                                lastDeletedId = id; // ★追加 「元に戻す」ボタンで使うために、最後に削除した番号として覚えておきます。
                                break; // ★追加 見つかったので、くり返しを抜けます。
                            } // ★追加
                        } // ★追加
                        todos.removeIf(todo -> todo.getId() == id); // ★追加（作り直し） 番号が一致したTodoを一覧（todos）から取り除きます。済フォルダには入れたので、なくなりはしません。
                        deleteTodo(id); // ★変更 データベースからも、その番号の行を消します（済フォルダは今までどおりメモリ上に置きます）。
                    } catch (NumberFormatException e) { // ★追加（作り直し） 数字でなかったときはここに来ます。
                    } // ★追加（作り直し） 中は空にして、何もしません。
                } // ★追加（作り直し）
                exchange.getResponseHeaders().set("Location", "/?msg=trash"); // ★変更 戻り先を「/?msg=trash」にします。「?msg=trash」は、一覧の画面に「済フォルダに入れました」と表示してもらうための合図です。
                exchange.sendResponseHeaders(303, -1); // ★追加（作り直し） 303（別のページへ移ってね）を返します。本文はなし（-1）です。
                exchange.close(); // ★追加（作り直し） この通信を終わらせます。
                return; // ★追加（作り直し） ここで抜けます。
            } else if (path.equals("/restore") && method.equals("GET")) { // ★追加 パスが「/restore」（戻す）で、GETのときです。
                String query = exchange.getRequestURI().getQuery(); // ★追加 URLの「?」より後ろ（例：id=2）を取り出します。
                if (query != null && query.startsWith("id=") && query.length() > 3) { // ★追加 /deleteと同じ3つの条件を確かめます。
                    try { // ★追加 失敗するかもしれない処理を試します。
                        int id = Integer.parseInt(query.substring(3)); // ★追加 「id=」の後ろを数に変えます。
                        for (Todo todo : trash) { // ★追加 済フォルダ（trash）の中を1件ずつ見ていきます。
                            if (todo.getId() == id) { // ★追加 番号が一致したら、
                                todo.setDeletedOn(null); // ★追加 済フォルダから出すので、入れた日（deletedOn）をnull（空っぽ）に戻します。一覧にあるTodoは、入れた日を持たない決まりだからです。
                                todos.add(todo); // ★追加 そのTodoを一覧（todos）に戻します。このときは一覧の一番後ろに入ります。
                                insertTodo(todo); // ★変更 データベースにも、同じ番号でもう一度登録します。
                                break; // ★追加 見つかったので、くり返しを抜けます。
                            } // ★追加
                        } // ★追加
                        trash.removeIf(todo -> todo.getId() == id); // ★追加 戻したTodoを、済フォルダから取り除きます。
                        todos.sort((a, b) -> a.getId() - b.getId()); // ★追加 一覧を番号（id）の小さい順に並べ直し、戻したTodoを元の位置にします。sortは「並べ替える」命令です。(a, b) -> a.getId() - b.getId() はラムダ式（その場で書く小さな処理）で、2件aとbを比べるやり方を教えています。引き算の答えがマイナスならaが先、プラスならbが先、0なら同じ、と決まっているので、番号の小さい順になります。
                    } catch (NumberFormatException e) { // ★追加 数字でなかったときはここに来ます。
                    } // ★追加 中は空にして、何もしません。
                } // ★追加
                exchange.getResponseHeaders().set("Location", "/?msg=restored"); // ★追加 戻り先を「/?msg=restored」にします。一覧の画面に「元に戻しました。」と表示してもらうための合図です。
                exchange.sendResponseHeaders(303, -1); // ★追加 303を返します。本文はなし（-1）です。
                exchange.close(); // ★追加 この通信を終わらせます。
                return; // ★追加 ここで抜けます。
                        } else if (path.equals("/clear") && method.equals("POST")) { // 「全部消す」ボタンから送られてきたとき
                todos.clear(); // List の中身を全部消します。
                deleteAll(); // ★変更 データベースの行も全部消します。
                exchange.getResponseHeaders().set("Location", "/"); // 戻り先は "/" だと伝えます。
                exchange.sendResponseHeaders(303, -1); // 303 を返します。本文はなし（-1）です。
                exchange.close(); // この通信を終わらせます。
                return; // ここで抜けます。
            
            } else if (path.equals("/")) { // パスが「/」（トップページ）のときです。この行は元のままです。
                String html = "<!DOCTYPE html><html lang='ja'><head><meta charset='UTF-8'>"; // ★変更 HTMLの書き始めです。「これはHTMLの文書」「日本語のページ」「文字はUTF-8（日本語も扱える文字の表し方）」と宣言し、head（ページの設定を書く場所）を開きます。
                html += "<meta name='viewport' content='width=device-width, initial-scale=1'>"; // ★追加 スマホでも画面の幅に合わせて、ちょうどよい大きさで表示されるようにします。
                html += "<title>わたしのTodo</title>"; // ★追加 ブラウザのタブに出る題名を「わたしのTodo」にします。
                html += "<link rel='stylesheet' href='https://fonts.googleapis.com/css2?family=Klee+One:wght@400;600&display=swap'>"; // ★追加 Googleフォント（ネットから借りる文字の形）の「Klee One」という手書き風の文字を読み込みます。
                html += "<style>"; // ★追加 ここから見た目の決まり（CSS）を書き始めます。
                html += ":root{--ink:#1f3b66;--muted:#7a8fb0;--rule:#d6e6f8;--accent:#2f6fed;--danger:#d14343;--paper:#fffefa}"; // ★追加 よく使う色に名前を付けて、まとめて決めておきます（文字の紺色、うすい文字色、罫線の色、強調の青、危険の赤、紙のクリーム色）。
                html += "*{box-sizing:border-box}"; // ★追加 すべての部品で、幅や高さに内側の余白と枠線を含めて数えるようにし、大きさをそろえやすくします。
                html += "body{margin:0;min-height:100vh;color:var(--ink);font:17px/1.6 'Klee One','Hiragino Maru Gothic ProN','Hiragino Sans',sans-serif;background:linear-gradient(160deg,#f2f8ff 0%,#dcecff 45%,#bfdcff 100%) fixed}"; // ★追加 ページ全体の土台を整えます。外の余白をなくし、画面の高さいっぱいに広げ、文字の色・大きさ・行の高さ・書体を決め、背景を水色のグラデーション（色がなめらかに変わる塗り）にします。
                html += ".card{position:relative;max-width:580px;margin:64px auto;padding:40px 28px 28px 64px;background:var(--paper) linear-gradient(90deg,transparent 46px,rgba(232,110,110,.45) 46px 48px,transparent 48px);border-radius:6px 6px 16px 16px;box-shadow:0 24px 48px rgba(47,111,237,.18),0 3px 0 #e3ecfa}"; // ★追加 メモ帳の紙（card）を整えます。幅の上限を決めて真ん中に置き、内側に余白をとり、クリーム色の紙の左側に赤い縦線を1本引き、角を丸め、下に影を付けて浮いて見せます。
                html += ".card::before{content:'';position:absolute;top:-11px;left:28px;right:28px;height:22px;background:radial-gradient(circle at 11px 11px,#fff 0 4px,#8fb2e3 5px 7px,transparent 8px) 0 0/30px 22px space no-repeat}"; // ★追加 紙の上のふちに、リングノートの穴のような丸い模様を横一列に並べて描きます。
                html += "header{display:flex;align-items:baseline;justify-content:space-between;margin-bottom:18px}"; // ★追加 見出しの段（header）を整えます。題名と件数を横に並べ、左端と右端に分けて置き、下に余白をとります。
                html += "h1{margin:0;font-size:30px;font-weight:600;letter-spacing:.04em;background:linear-gradient(90deg,#1f3b66,#2f6fed);-webkit-background-clip:text;background-clip:text;color:transparent}"; // ★追加 題名（h1）を整えます。大きく少し太い文字にし、文字の間を少し空け、文字そのものを紺から青へのグラデーションで塗ります。
                html += ".count{font-size:13px;color:var(--accent);background:#eaf2ff;padding:2px 10px;border-radius:999px}"; // ★追加 件数の表示（count）を整えます。小さめの青い文字を、うす青の丸いラベルの中に入れます。
                html += ".add{display:flex;gap:8px;margin-bottom:12px}"; // ★追加 追加フォーム（add）を整えます。入力欄とボタンを横に並べ、間を空け、下に余白をとります。
                html += ".add input{flex:1;min-width:0;font:inherit;padding:8px 4px;border:0;border-bottom:2px dashed #b9d3f3;background:transparent;color:inherit;outline:0}"; // ★追加 入力欄を整えます。残りの幅いっぱいに広げ、枠をなくして下だけ点線にし、背景を透明にして紙に直接書くように見せます。
                html += ".add input:focus{border-bottom-color:var(--accent)}"; // ★追加 入力欄を選んでいる（focus）あいだは、下の点線を青くします。
                html += "button{font:inherit;cursor:pointer;border:0}"; // ★追加 すべてのボタンを整えます。まわりと同じ書体にし、マウスを乗せると指の形にし、枠線をなくします。
                html += ".add button{padding:8px 20px;border-radius:999px;color:#fff;background:linear-gradient(135deg,#6aa8ff,#2f6fed);box-shadow:0 6px 14px rgba(47,111,237,.3)}"; // ★追加 「追加」ボタンを整えます。丸い形にし、白い文字で青のグラデーションに塗り、下に影を付けます。
                html += ".add button:hover{filter:brightness(1.06)}"; // ★追加 「追加」ボタンにマウスを乗せた（hover）とき、少し明るくします。
                html += ".list{list-style:none;margin:0;padding:0 0 96px;background:repeating-linear-gradient(to bottom,transparent 0 47px,var(--rule) 47px 48px)}"; // ★追加 一覧（list）を整えます。行頭の黒丸を消し、下に余白をとり、48pxごとに罫線（ノートの横線）をくり返し引きます。
                html += ".list li{display:flex;align-items:center;gap:12px;height:48px}"; // ★追加 一覧の1行（li）を整えます。チェック・やること・削除を横に並べて上下の真ん中にそろえ、行の高さを罫線と同じ48pxにします。
                html += ".check{flex:none;width:22px;height:22px;border:2px solid #9fbbe0;border-radius:6px;display:grid;place-items:center;text-decoration:none;color:#fff;font-size:14px;font-weight:700;line-height:1;background:#fff}"; // ★追加 チェック欄（check）を整えます。22pxの角の丸い四角にして、中の印（✓）を真ん中に置き、リンクの下線を消します。
                html += ".check:hover{border-color:var(--accent)}.done .check{border-color:transparent;background:linear-gradient(135deg,#6aa8ff,#2f6fed)}"; // ★追加 チェック欄にマウスを乗せたら枠を青くします。完了（done）の行では、チェック欄を青のグラデーションで塗りつぶします。
                html += ".title{flex:1;min-width:0;white-space:nowrap;overflow:hidden;text-overflow:ellipsis}"; // ★追加 やることの文字（title）を整えます。残りの幅いっぱいに広げ、長すぎるときは1行に収めて、はみ出た分を「…」にします。
                html += ".done .title{color:var(--muted);text-decoration:line-through;text-decoration-color:#9fbbe0}"; // ★追加 完了（done）の行では、やることの文字をうすい色にして、取り消し線を引きます。
                html += ".del{flex:none;font-size:13px;text-decoration:none;color:var(--muted);padding:2px 10px;border-radius:999px}.del:hover{color:var(--danger);background:#fdecec}"; // ★追加 「削除」リンク（del）を整えます。小さめのうすい文字にして下線を消し、マウスを乗せると赤い文字とうす赤の丸い背景になります。
                html += ".empty{margin:0;height:144px;line-height:48px;padding-top:48px;text-align:center;color:var(--muted);background:repeating-linear-gradient(to bottom,transparent 0 47px,var(--rule) 47px 48px)}"; // ★追加 Todoが1件もないときの文（empty）を整えます。罫線の入った3行分の高さをとり、2行目の真ん中に、うすい文字で表示します。
                html += ".clear{margin-top:16px;text-align:right}.clear button{background:transparent;color:var(--muted);font-size:13px;padding:4px 10px;border-radius:999px}.clear button:hover{color:var(--danger);background:#fdecec}"; // ★追加 「全部消す」（clear）を整えます。右下に小さく目立たない形で置き、マウスを乗せると赤くします（うっかり押さないように控えめにしています）。
                html += ".notice{display:flex;align-items:center;justify-content:space-between;gap:12px;margin:0 0 14px;padding:10px 14px;border-radius:10px;background:#eaf2ff;color:var(--accent);font-size:14px}.notice a{flex:none;color:#fff;text-decoration:none;font-size:13px;padding:4px 14px;border-radius:999px;background:linear-gradient(135deg,#6aa8ff,#2f6fed)}"; // ★追加 お知らせの帯（notice）を整えます。文と「元に戻す」ボタンを横に並べて左右に分け、うす青の角の丸い帯にします。「元に戻す」ボタンは白い文字で青のグラデーション（色がなめらかに変わる塗り）の丸い形にします。
                html += ".trash{margin-top:22px;padding-top:14px;border-top:2px dashed #d6e6f8}.trash h2{margin:0 0 6px;font-size:16px;color:var(--muted)}.trash ul{list-style:none;margin:0;padding:0}.trash li{display:flex;align-items:center;gap:10px;height:40px;color:var(--muted);font-size:15px}.trash .t{flex:1;min-width:0;white-space:nowrap;overflow:hidden;text-overflow:ellipsis;text-decoration:line-through;text-decoration-color:#c9d8ec}.trash .left{flex:none;font-size:12px}.trash a{flex:none;font-size:13px;text-decoration:none;color:var(--accent);padding:2px 10px;border:1px solid #cfe0f7;border-radius:999px}.trash a:hover{background:#eaf2ff}"; // ★追加 済フォルダ（trash）を整えます。上に点線で区切りを入れ、見出しを小さくうすい色にし、各行は文字・残り日数・「戻す」を横に並べます。文字には取り消し線を引き、残り日数は小さく、「戻す」は青い枠の丸いボタンにします。
                html += "@media (max-width:600px){.card{margin:28px 12px;padding:36px 16px 20px 52px;background:var(--paper) linear-gradient(90deg,transparent 36px,rgba(232,110,110,.45) 36px 38px,transparent 38px)}}"; // ★追加 画面の幅が600px以下（スマホなど）のときだけ、紙のまわりと内側の余白を小さくし、赤い縦線も左に寄せます。
                html += "</style></head><body><main class='card'>"; // ★追加 見た目の決まり（CSS）とhead（設定の場所）をここで閉じ、body（画面に出る中身）を開きます。そして紙（card）の部分を始めます。
                int doneCount = 0; // ★追加 完了したTodoの数を数える入れ物です。0から始めます。
                for (Todo todo : todos) { // ★追加 一覧（todos）を1件ずつ見ていきます。済フォルダ（trash）は別のListなので数えません。
                    if (todo.isDone()) { // ★追加 完了していたら、
                        doneCount++; // ★追加 完了の数を1増やします。
                    } // ★追加
                } // ★追加
                html += "<header><h1>わたしのTodo</h1><span class='count'>" + todos.size() + "件中" + doneCount + "件 完了</span></header>"; // ★変更 題名「わたしのTodo」と「N件中M件 完了」を出します。todos.size()は一覧の全件数、doneCountはそのうち完了した数です。0件のときは「0件中0件 完了」になります。
                String msg = exchange.getRequestURI().getQuery(); // ★追加 URLの「?」より後ろ（例：msg=trash）を取り出して、変数msgに入れます。ふつうに「/」を開いたときは何も付いていないので、null（空っぽ）になります。
                if ("msg=trash".equals(msg)) { // ★追加 msgが「msg=trash」と同じなら、削除したあとに来たということです。equalsは「中身の文字が同じか」を調べます。文字列"msg=trash"を左に置くのは、msgがnull（空っぽ）でも止まらないようにするためです。msg.equals("msg=trash")と書くと、msgがnullのときに「空っぽのものに頼みごとをした」というエラー（NullPointerException）で止まってしまいます。左の"msg=trash"は決して空っぽにならないので安全です。
                    html += "<p class='notice'><span>済フォルダに入れました。30日後に自動で消去されます。</span><a href='/restore?id=" + lastDeletedId + "'>元に戻す</a></p>"; // ★追加 お知らせの帯を出し、右に「元に戻す」ボタンを付けます。ボタンの行き先には、最後に削除した番号（lastDeletedId）を書き込むので、押すといま消したものが戻ります。
                } else if ("msg=restored".equals(msg)) { // ★追加 msgが「msg=restored」と同じなら、戻したあとに来たということです。ここも同じ理由で文字列を左に置いています。
                    html += "<p class='notice'><span>元に戻しました。</span></p>"; // ★追加 お知らせの帯に「元に戻しました。」とだけ出します。
                } // ★追加 どちらでもない（ふつうに開いた）ときは、お知らせは出しません。
                html += "<form class='add' method='post' action='/add'><input name='todo' placeholder='やることを入力' autocomplete='off'><button>追加</button></form>"; // ★追加 追加フォーム（入力欄と追加ボタン）を出します。空のときは入力欄に「やることを入力」とうすく表示し、ブラウザが過去の入力を候補に出さないようにします。送り先は元と同じ/addです。
                if (todos.isEmpty()) { // ★追加 todos.isEmpty()は、Listが空っぽ（Todoが0件）かどうかを調べて、空ならtrue（はい）、1件でもあればfalse（いいえ）を返します。空のときだけ、すぐ下の1行を実行します。
                    html += "<p class='empty'>やることは、いまゼロです</p>"; // ★追加 Todoが0件のときは、一覧のかわりに「やることは、いまゼロです」と表示します。
                } else { // ★追加 そうでない（1件以上ある）ときは、下の一覧を作ります。
                    html += "<ul class='list'>"; // ★追加 一覧（箇条書き）の始まり「<ul>」を足します。list（ノートの罫線）の見た目を使います。
                    for (Todo todo : todos) { // ★追加 for（くり返し）で、todosの中身を1件ずつ取り出してtodoに入れ、下の1行をくり返します。
                        html += "<li class='" + (todo.isDone() ? "done" : "") + "'><a class='check' href='/done?id=" + todo.getId() + "' aria-label='完了を切り替え'>" + (todo.isDone() ? "✓" : "") + "</a><span class='title'>" + todo.getTitle() + "</span><a class='del' href='/delete?id=" + todo.getId() + "'>削除</a></li>"; // ★変更 1件分の行を足します。(todo.isDone() ? "done" : "")は条件演算子（if / elseを1行で書く方法）で、「?」の前の条件がtrueなら「:」の左の"done"、falseなら右の""（空っぽ）になります。if (todo.isDone()) { "done" } else { "" } と同じ意味です。これで完了した行だけclass='done'が付き、取り消し線などの見た目になります。チェック欄の中の印も同じしくみで、完了なら「✓」、まだなら空っぽにしています。チェック欄を押すと/done、「削除」を押すと/deleteへ、そのTodoの番号（id）を付けて移動します。
                    } // ★追加 くり返しはここまでです。
                    html += "</ul>"; // ★追加 一覧の終わり「</ul>」を足して閉じます。
                } // ★追加 空かどうかの分かれ道はここまでです。
                html += "<form class='clear' method='post' action='/clear'><button>全部消す</button></form>"; // ★変更 一番下に「全部消す」ボタンを出します。clearの見た目（右寄せで控えめ）を付けました。送り先は元と同じ/clearです。
                if (!trash.isEmpty()) { // ★追加 済フォルダが空っぽでない（!は「〜でない」）ときだけ、済フォルダを表示します。
                    html += "<section class='trash'><h2>済フォルダ（" + trash.size() + "件）</h2><ul>"; // ★追加 済フォルダのまとまり（section）を始め、見出しに件数を出し、箇条書きを始めます。trash.size()は済フォルダの件数です。
                    for (Todo todo : trash) { // ★追加 済フォルダの中を1件ずつ取り出して、下の2行をくり返します。
                        long left = ChronoUnit.DAYS.between(LocalDate.now(), todo.getDeletedOn().plusDays(KEEP_DAYS)); // ★追加 消去されるまで、あと何日かを数えて変数leftに入れます。ChronoUnit.DAYS.between(A, B)は「日付Aから日付Bまで何日あるか」を数えます。Aは今日（LocalDate.now()）、Bは消去する日（入れた日にplusDays(KEEP_DAYS)で30日を足した日）です。longは、intより大きな数まで入る数の入れ物で、betweenがこの形で答えを返すので合わせています。
                        html += "<li><span class='t'>" + todo.getTitle() + "</span><span class='left'>あと" + left + "日で消去</span><a href='/restore?id=" + todo.getId() + "'>戻す</a></li>"; // ★追加 1件分の行を足します。やることの文字、「あと◯日で消去」、そのTodoの番号を書き込んだ「戻す」ボタンを並べます。
                    } // ★追加 くり返しはここまでです。
                    html += "</ul></section>"; // ★追加 箇条書きと済フォルダのまとまりを閉じます。
                } // ★追加
                html += "<p><a href='/desk'>依頼の追跡（/desk）へ</a></p>"; // ★依頼追跡 /deskへのリンクを1行だけ足します。
                html += "<p><a href='/secretary'>秘書に頼む（/secretary）へ</a></p>"; // ★秘書 /secretaryへのリンクを1行だけ足します。
                html += "</main></body></html>"; // ★追加 紙（card）、body（中身）、HTML全体を順に閉じて、書き終わりにします。
                message = html; // 組み立てたHTMLを、返す中身にします。この行は元のままです。
                exchange.getResponseHeaders().set("Content-Type", "text/html; charset=UTF-8"); // 「/」のときだけ、HTMLとしてUTF-8で返すと伝えます（上で決めたtext/plainを上書きします）。この行は元のままです。
            } else { // どのパスにも当てはまらなかったときの受け皿です。
                message = "ページが見つかりません";
            }
            byte[] body = message.getBytes("UTF-8"); // 文字列をUTF-8のバイト列（送信用の数値の並び）に変えます。
            exchange.sendResponseHeaders(200, body.length); // 200（成功を表す番号）と、送るデータのバイト数（大きさ）を伝えます。
            exchange.getResponseBody().write(body); // ブラウザに本文のデータを送ります。
            exchange.getResponseBody().close(); // 本文を送り終えたことを伝えます。
        }); // アクセスを受けたときの処理はここまでです。
        server.createContext("/api/todos", exchange -> { // ★追加 「/api/todos」へのアクセスを受けたときの処理です。「/」より長く一致するので、こちらが選ばれます。
            if (!exchange.getRequestMethod().equals("GET")) { // ★追加 GET以外（POSTなど）で来たときは、
                exchange.sendResponseHeaders(405, -1); // ★追加 405（そのやり方は受け付けていません）を返します。本文はなし（-1）です。
                exchange.close(); // ★追加 この通信を終わらせます。
                return; // ★追加 ここで抜けます。
            } // ★追加
            String json = "["; // ★追加 JSONの配列（[ ]で囲んだ並び）の始まりです。
            for (int i = 0; i < todos.size(); i++) { // ★追加 todosを0番目から1件ずつ見ていきます。
                Todo todo = todos.get(i); // ★追加 i番目のTodoを取り出します。
                if (i > 0) { // ★追加 2件目からは、
                    json += ","; // ★追加 前の1件との間にカンマを入れます。
                } // ★追加
                json += "{\"title\":\"" + escapeJson(todo.getTitle()) + "\",\"done\":" + (todo.isDone() ? "true" : "false") + "}"; // ★追加 1件分を {"title":"…","done":true/false} の形で足します。titleはエスケープし、doneはtrue/falseの文字にします。
            } // ★追加
            json += "]"; // ★追加 配列を閉じます。
            byte[] body = json.getBytes(StandardCharsets.UTF_8); // ★追加 JSONの文字列をUTF-8のバイト列に変えます。
            exchange.getResponseHeaders().set("Content-Type", "application/json"); // ★追加 中身がJSONだと伝えます（charsetは付けません）。
            exchange.sendResponseHeaders(200, body.length); // ★追加 200（成功）と、本文のバイト数を伝えます。
            exchange.getResponseBody().write(body); // ★追加 本文を送ります。
            exchange.getResponseBody().close(); // ★追加 送り終えたことを伝えます。
        }); // ★追加 /api/todosの処理はここまでです。
        server.createContext("/desk", exchange -> { // ★依頼追跡 「/desk」と「/desk/〜」へのアクセスを受けたときの処理です。
            String path = exchange.getRequestURI().getPath(); // ★依頼追跡 アクセスされたパスです。
            String method = exchange.getRequestMethod(); // ★依頼追跡 GETかPOSTかです。
            if (method.equals("POST")) { // ★依頼追跡 フォームのボタンが押されたときは、
                String form = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8); // ★依頼追跡 送られてきた中身を全部読みます。
                int id = parseId(formValue(form, "id")); // ★依頼追跡 どの依頼についての操作か（番号）を取り出します。出すときは0になります。
                String location = "/desk"; // ★依頼追跡 処理のあとに戻る先です。ふだんは/deskです。
                if (path.equals("/desk/add")) { // ★依頼追跡 「出す」なら、
                    String[] routed = route(formValue(form, "body").strip()); // ★依頼追跡 前後の空白を取ってから、宛先と中身に振り分けます。
                    String body = routed[1].strip(); // ★依頼追跡 宛名を取り除いた中身です。
                    if (body.isEmpty()) { // ★依頼追跡 中身が空（宛名だけのときも含む）なら、
                        location = "/desk?msg=empty"; // ★依頼追跡 受け付けず、「中身が空です」を出してもらいます。
                    } else { // ★依頼追跡 中身があれば、
                        insertRequest(body, routed[0]); // ★依頼追跡 DBに登録します。
                    } // ★依頼追跡
                } else if (path.equals("/desk/ai")) { // ★依頼追跡 「宛先を変える」なら、
                    String ai = formValue(form, "ai"); // ★依頼追跡 選ばれたAIです。
                    if (List.of(AIS).contains(ai)) { // ★依頼追跡 4つのどれかのときだけ、
                        updateRequest(id, "ai", ai); // ★依頼追跡 宛先を書き換えます。
                    } // ★依頼追跡
                } else if (path.equals("/desk/express")) { // ★依頼追跡 「速達」なら、
                    updateRequest(id, "status", STATUS_SENT); // ★依頼追跡 状態を「持参済み」にします。
                    location = "/desk?show=" + id; // ★依頼追跡 戻った画面で、この依頼の依頼文を表示してもらいます。
                } else if (path.equals("/desk/receive")) { // ★依頼追跡 「受け取った」なら、
                    updateRequest(id, "note", formValue(form, "note")); // ★依頼追跡 noteを書き込みます。
                    updateRequest(id, "status", STATUS_DONE); // ★依頼追跡 状態を「受け取り済み」にします。
                } // ★依頼追跡
                redirect(exchange, location); // ★依頼追跡 303で戻り先へ移ってもらいます（再読み込みで二重に出さないためです）。
            } else if (path.equals("/desk") && method.equals("GET")) { // ★依頼追跡 /deskを開いたときは、
                sendText(exchange, "text/html; charset=UTF-8", deskHtml(exchange.getRequestURI().getQuery())); // ★依頼追跡 一覧の画面を返します。
            } else { // ★依頼追跡 それ以外は、
                exchange.sendResponseHeaders(404, -1); // ★依頼追跡 404（見つかりません）を返します。
                exchange.close(); // ★依頼追跡 この通信を終わらせます。
            } // ★依頼追跡
        }); // ★依頼追跡 /deskの処理はここまでです。
        server.createContext("/api/requests", exchange -> { // ★依頼追跡 「/api/requests」へのアクセスを受けたときの処理です。
            if (!exchange.getRequestMethod().equals("GET")) { // ★依頼追跡 GET以外は、/api/todosと同じく、
                exchange.sendResponseHeaders(405, -1); // ★依頼追跡 405を返します。
                exchange.close(); // ★依頼追跡 この通信を終わらせます。
                return; // ★依頼追跡 ここで抜けます。
            } // ★依頼追跡
            sendText(exchange, "application/json", requestsJson()); // ★依頼追跡 JSONを、charsetを付けずにapplication/jsonで返します。
        }); // ★依頼追跡 /api/requestsの処理はここまでです。
        server.createContext("/secretary", exchange -> { // ★秘書 「/secretary」と「/secretary/〜」へのアクセスを受けたときの処理です。
            String path = exchange.getRequestURI().getPath(); // ★秘書 アクセスされたパスです。
            String method = exchange.getRequestMethod(); // ★秘書 GETかPOSTかです。
            if (path.equals("/secretary/ask") && method.equals("POST")) { // ★秘書 「秘書に頼む」が押されたら、
                String form = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8); // ★秘書 送られてきた中身を全部読みます。
                String mail = formValue(form, "mail").strip(); // ★秘書 貼られたメールです。前後の空白は取ります。
                String received = formValue(form, "received").strip(); // ★秘書 受信日です。
                if (received.isEmpty()) { // ★秘書 受信日が空なら、
                    received = LocalDate.now().toString(); // ★秘書 今日の日付にします。
                } // ★秘書
                secretaryRaw = ""; // ★秘書 前の答えを消しておきます。
                if (mail.isEmpty()) { // ★秘書 メールが空なら、
                    secretaryMessage = "メールの中身が空です"; // ★秘書 Ollamaには頼まず、そう伝えます。
                } else { // ★秘書 メールがあれば、
                    try { // ★秘書 Ollamaとのやりとりは失敗することがあるので試します。
                        String answer = askOllama(secretaryPrompt(received, mail)); // ★秘書 Ollamaに頼んで、答えを受け取ります。
                        secretaryRaw = answer.strip(); // ★秘書 答えそのものを覚えておきます。
                        String[] item = parseSecretaryLine(answer); // ★秘書 答えから「期限 | やること | 金額」を読み取ります。
                        if (item != null) { // ★秘書 読み取れたら、
                            secretaryMessage = "Todoに書き込みました：" + addSecretaryTodo(item); // ★秘書 秘書の印を付けてTodoに書き込み、何を書いたかを伝えます。
                        } else if (secretaryRaw.startsWith("なし")) { // ★秘書 「なし」と答えたら、
                            secretaryMessage = "期限のあるやることは見つかりませんでした"; // ★秘書 そう伝えます。Todoには何も書きません。
                        } else { // ★秘書 どちらでもなければ、
                            secretaryMessage = "答えを読み取れませんでした。下の「Ollamaの答え」を見てください"; // ★秘書 推測で書き込まず、答えを見てもらいます。
                        } // ★秘書
                    } catch (ConnectException e) { // ★秘書 Ollamaにつながらなかったら、
                        secretaryMessage = "Ollamaにつながりません。Ollamaのアプリが起動しているか確かめてください"; // ★秘書 いちばん多い原因を伝えます。
                    } catch (HttpTimeoutException e) { // ★秘書 3分待っても答えが来なかったら、
                        secretaryMessage = "3分待っても答えが返りませんでした。もう一度押してみてください"; // ★秘書 そう伝えます。
                    } catch (IOException e) { // ★秘書 そのほかの問題が起きたら、
                        secretaryMessage = "Ollamaとのやりとりで問題が起きました：" + e.getMessage(); // ★秘書 中身を添えて伝えます。
                    } catch (InterruptedException e) { // ★秘書 待っている途中で止められたら、
                        Thread.currentThread().interrupt(); // ★秘書 止められたことを覚えておきます（Javaの決まった書き方です）。
                        secretaryMessage = "途中で止まりました"; // ★秘書 そう伝えます。
                    } // ★秘書
                } // ★秘書
                redirect(exchange, "/secretary"); // ★秘書 303で/secretaryに戻ってもらいます（再読み込みで二重に頼まないためです）。
            } else if (path.equals("/secretary/check") && method.equals("POST")) { // ★秘書 「今すぐ受信箱を読む」が押されたら、
                if (mailConfigured()) { // ★秘書 設定があれば、
                    mailStatus = "受信箱を読んでいます…"; // ★秘書 読み始めたことを画面に出し、
                    mailJob.submit(App::checkMailbox); // ★秘書 受信箱を読む係に頼みます。終わるのを待たずに画面へ戻ります。
                } // ★秘書
                redirect(exchange, "/secretary"); // ★秘書 /secretaryに戻ってもらいます。
            } else if (path.equals("/secretary") && method.equals("GET")) { // ★秘書 /secretaryを開いたときは、
                sendText(exchange, "text/html; charset=UTF-8", secretaryHtml()); // ★秘書 画面を返します。
            } else { // ★秘書 それ以外は、
                exchange.sendResponseHeaders(404, -1); // ★秘書 404（見つかりません）を返します。
                exchange.close(); // ★秘書 この通信を終わらせます。
            } // ★秘書
        }); // ★秘書 /secretaryの処理はここまでです。
        server.setExecutor(web); // ★秘書 画面の処理を、画面の係（1人）にまかせます。
        loadSecretaryConfig(); // ★秘書 秘書の設定ファイルを読みます。
        if (mailConfigured()) { // ★秘書 設定があれば、
            int minutes = Integer.parseInt(config("check.minutes", "30")); // ★秘書 何分ごとに読むかです。
            mailJob.scheduleWithFixedDelay(App::checkMailbox, 1, minutes, TimeUnit.MINUTES); // ★秘書 起動の1分後から、minutes分ごとに受信箱を読みます。前の回が終わってから数えるので、重なりません。
            System.out.println("秘書：" + minutes + "分ごとに受信箱を読みます"); // ★秘書 ターミナルに知らせます。
        } else { // ★秘書 設定がなければ、
            System.out.println("秘書：secretary.properties がないので、受信箱は読みません"); // ★秘書 そう知らせます。
        } // ★秘書
        server.start(); // サーバーを起動して、アクセスを待ち始めます。
        System.out.println("サーバー起動: http://localhost:8080 （止めるときは Ctrl+C）"); // ターミナル（コマンドを入力する画面）に起動メッセージを表示します。
    } // mainはここまでです。サーバーは待ち受けを続けます。
} // Appクラスはここまでです。

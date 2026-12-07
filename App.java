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
import java.util.Locale; // ★画面 Locale（日本語の曜日「（土）」を出すための言語の指定）を使えるようにします。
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
    private String source = ""; // ★済フォルダ どこから来たか。メールから書き込んだものは "mail"、自分で入力したものは空です。
    private String due = ""; // ★済フォルダ 期限（例：2027-01-02）。なければ空です。
    private String amount = ""; // ★済フォルダ 金額（例：2,000円）。なければ空です。
    private String doneAt = ""; // ★済フォルダ 完了にした日時（例：2026-12-06T21:40:12）。まだなら空です。済フォルダの30日は、この日から数えます。
    private String trashedAt = ""; // ★済フォルダ 「削除」を押した日時。押していなければ空です。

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

    String getSource() { return source; } // ★済フォルダ sourceを読み出します。
    void setSource(String source) { this.source = source; } // ★済フォルダ sourceを書き換えます。
    String getDue() { return due; } // ★済フォルダ 期限を読み出します。
    void setDue(String due) { this.due = due; } // ★済フォルダ 期限を書き換えます。
    String getAmount() { return amount; } // ★済フォルダ 金額を読み出します。
    void setAmount(String amount) { this.amount = amount; } // ★済フォルダ 金額を書き換えます。
    String getDoneAt() { return doneAt; } // ★済フォルダ 完了にした日時を読み出します。
    void setDoneAt(String doneAt) { this.doneAt = doneAt; } // ★済フォルダ 完了にした日時を書き換えます。
    String getTrashedAt() { return trashedAt; } // ★済フォルダ 「削除」を押した日時を読み出します。
    void setTrashedAt(String trashedAt) { this.trashedAt = trashedAt; } // ★済フォルダ 「削除」を押した日時を書き換えます。
    boolean isTrashed() { return !trashedAt.isEmpty(); } // ★済フォルダ 「削除」を押したものならtrueです。
    boolean fromMail() { return source.equals("mail"); } // ★済フォルダ メールから書き込んだものならtrueです。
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
        for (String column : new String[] {"source", "due", "amount", "done_at", "trashed_at"}) { // ★済フォルダ todos表に足す5つの列です。
            try (PreparedStatement ps = conn.prepareStatement("ALTER TABLE todos ADD COLUMN " + column + " TEXT NOT NULL DEFAULT ''")) { // ★済フォルダ 列を足すSQLです。前の版で作ったtodos.dbにも、あとから列を足せます。
                ps.executeUpdate(); // ★済フォルダ 実行します。
            } catch (SQLException e) { // ★済フォルダ もう列があるときは「重なっています」と断られるので、
                // ★済フォルダ 何もしません（2回目からの起動ではいつもここに来ます）。
            } // ★済フォルダ
        } // ★済フォルダ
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
        try (PreparedStatement ps = conn.prepareStatement("SELECT id, done, title, source, due, amount, done_at, trashed_at FROM todos ORDER BY id"); // ★変更 全件を番号の小さい順に取り出すSQLです。
             ResultSet rs = ps.executeQuery()) { // ★変更 SQLを実行し、結果の表をrsに受け取ります。
            while (rs.next()) { // ★変更 rs.next()で1行ずつ進みます。行が残っているあいだくり返します。
                Todo todo = new Todo(rs.getInt("id"), rs.getString("title")); // ★変更 その行のidとtitleでTodoを作ります。
                todo.setDone(rs.getInt("done") == 1); // ★変更 doneが1なら完了にします。
                todo.setSource(rs.getString("source")); // ★済フォルダ どこから来たかを入れます。
                todo.setDue(rs.getString("due")); // ★済フォルダ 期限を入れます。
                todo.setAmount(rs.getString("amount")); // ★済フォルダ 金額を入れます。
                todo.setDoneAt(rs.getString("done_at")); // ★済フォルダ 完了にした日時を入れます。
                todo.setTrashedAt(rs.getString("trashed_at")); // ★済フォルダ 「削除」を押した日時を入れます。
                todo = migrateOldMailTitle(todo); // ★済フォルダ 前の版で「【秘書】〜（期限 〜）」と題名に書いていたものを、列に分け直します。
                todos.add(todo); // ★変更 作ったTodoをtodosに戻します。
                if (todo.getId() >= nextId) { // ★変更 このidが今のnextId以上なら、
                    nextId = todo.getId() + 1; // ★変更 nextIdを「いちばん大きいidの次」にします。
                } // ★変更
            } // ★変更
        } // ★変更
    } // ★変更

    static void insertTodo(Todo todo) throws IOException { // ★追加 【登録】Todoを1件、データベースに入れるメソッドです。
        try (PreparedStatement ps = conn.prepareStatement("INSERT INTO todos (id, done, title, source, due, amount, done_at, trashed_at) VALUES (?, ?, ?, ?, ?, ?, ?, ?)")) { // ★追加 ?の場所にあとから値を入れます（入力された文字をそのままSQLに混ぜないので安全です）。
            ps.setInt(1, todo.getId()); // ★追加 1つ目の?にidを入れます。
            ps.setInt(2, todo.isDone() ? 1 : 0); // ★追加 2つ目の?に、完了なら1、まだなら0を入れます。
            ps.setString(3, todo.getTitle()); // ★追加 3つ目の?にtitleを入れます。
            ps.setString(4, todo.getSource()); // ★済フォルダ 4つ目の?に、どこから来たかを入れます。
            ps.setString(5, todo.getDue()); // ★済フォルダ 5つ目の?に期限を入れます。
            ps.setString(6, todo.getAmount()); // ★済フォルダ 6つ目の?に金額を入れます。
            ps.setString(7, todo.getDoneAt()); // ★済フォルダ 7つ目の?に、完了にした日時を入れます。
            ps.setString(8, todo.getTrashedAt()); // ★済フォルダ 8つ目の?に、「削除」を押した日時を入れます。
            ps.executeUpdate(); // ★追加 実行します。実行した時点でファイルに保存されます。
        } catch (SQLException e) { // ★追加 データベースで問題が起きたら、
            throw new IOException(e); // ★追加 IOExceptionに包んで伝えます（サーバーの処理の中ではIOExceptionしか伝えられないためです）。
        } // ★追加
    } // ★追加

    static void updateTodo(Todo todo) throws IOException { // ★済フォルダで変更 【更新】Todoの完了・未完了と、完了の日時・削除の日時などを、まとめてデータベースに書き込むメソッドです。
        try (PreparedStatement ps = conn.prepareStatement("UPDATE todos SET done = ?, title = ?, source = ?, due = ?, amount = ?, done_at = ?, trashed_at = ? WHERE id = ?")) { // ★追加 指定した番号の行のdoneを書き換えるSQLです。
            ps.setInt(1, todo.isDone() ? 1 : 0); // ★追加 1つ目の?に、新しいdone（1か0）を入れます。
            ps.setString(2, todo.getTitle()); // ★済フォルダ 題名です。
            ps.setString(3, todo.getSource()); // ★済フォルダ どこから来たかです。
            ps.setString(4, todo.getDue()); // ★済フォルダ 期限です。
            ps.setString(5, todo.getAmount()); // ★済フォルダ 金額です。
            ps.setString(6, todo.getDoneAt()); // ★済フォルダ 完了にした日時です。
            ps.setString(7, todo.getTrashedAt()); // ★済フォルダ 「削除」を押した日時です。
            ps.setInt(8, todo.getId()); // ★済フォルダで変更 8つ目の?に、書き換える行のidを入れます。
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

    // ===== ここから 済フォルダ（完了の6件目から先と、削除したものを30日しまっておく場所） =====
    static final int SHOW_DONE = 5; // ★済フォルダ 一覧に残す完了の数です。新しい順に5件までは、取り消し線を引いて一覧に出します。

    static Todo migrateOldMailTitle(Todo todo) throws SQLException { // ★済フォルダ 前の版の「【秘書】やること（期限 2027-01-02・2,000円）」という題名を、題名・期限・金額の列に分け直すメソッドです。
        java.util.regex.Matcher m = java.util.regex.Pattern.compile("^【秘書】(.*)（期限 (\\d{4}-\\d{2}-\\d{2})(?:・(.*))?）$").matcher(todo.getTitle()); // ★済フォルダ 前の版の題名の形かどうかを調べます。
        if (!m.matches()) { // ★済フォルダ その形でなければ、
            return todo; // ★済フォルダ そのまま返します。
        } // ★済フォルダ
        Todo fixed = new Todo(todo.getId(), m.group(1)); // ★済フォルダ 【秘書】と（期限〜）を外した題名で作り直します（titleはfinalなので作り直します）。
        fixed.setDone(todo.isDone()); // ★済フォルダ 完了かどうかを引き継ぎます。
        fixed.setSource("mail"); // ★済フォルダ メールから来たものにします。
        fixed.setDue(m.group(2)); // ★済フォルダ 期限を列に入れます。
        fixed.setAmount(m.group(3) == null ? "" : m.group(3)); // ★済フォルダ 金額があれば列に入れます。
        fixed.setDoneAt(todo.getDoneAt()); // ★済フォルダ 完了の日時を引き継ぎます。
        fixed.setTrashedAt(todo.getTrashedAt()); // ★済フォルダ 削除の日時を引き継ぎます。
        try { // ★済フォルダ
            updateTodo(fixed); // ★済フォルダ データベースも書き直します。次からはこの変換は起きません。
        } catch (IOException e) { // ★済フォルダ
            throw new SQLException(e); // ★済フォルダ load()はSQLExceptionを伝えるので、それに包み直します。
        } // ★済フォルダ
        return fixed; // ★済フォルダ 作り直したTodoを返します。
    } // ★済フォルダ

    static List<Todo> activeTodos() { // ★済フォルダ まだ終わっていない（削除もしていない）Todoを、番号の順に返すメソッドです。
        List<Todo> list = new ArrayList<>(); // ★済フォルダ 入れ物です。
        for (Todo todo : todos) { // ★済フォルダ 1件ずつ見て、
            if (!todo.isDone() && !todo.isTrashed()) { // ★済フォルダ 未完了で、削除もしていなければ、
                list.add(todo); // ★済フォルダ 足します。
            } // ★済フォルダ
        } // ★済フォルダ
        return list; // ★済フォルダ 返します。
    } // ★済フォルダ

    static List<Todo> recentDone() { // ★済フォルダ 完了したTodoのうち、新しい順に5件までを返すメソッドです。これが一覧に取り消し線つきで残ります。
        List<Todo> list = new ArrayList<>(); // ★済フォルダ 入れ物です。
        for (Todo todo : todos) { // ★済フォルダ 1件ずつ見て、
            if (todo.isDone() && !todo.isTrashed()) { // ★済フォルダ 完了していて、削除していなければ、
                list.add(todo); // ★済フォルダ 足します。
            } // ★済フォルダ
        } // ★済フォルダ
        list.sort((a, b) -> b.getDoneAt().compareTo(a.getDoneAt())); // ★済フォルダ 完了にした日時の新しい順に並べます。日時は「2026-12-06T21:40」の形なので、文字の大小で比べられます。
        return list.size() > SHOW_DONE ? new ArrayList<>(list.subList(0, SHOW_DONE)) : list; // ★済フォルダ 5件より多ければ、先頭の5件だけを返します。
    } // ★済フォルダ

    static List<Todo> visibleTodos() { // ★済フォルダ 一覧に見えるTodo（未完了と、新しい完了5件）を返すメソッドです。件数の表示と /api/todos もこれを使います。
        List<Todo> list = activeTodos(); // ★済フォルダ まず未完了を入れて、
        list.addAll(recentDone()); // ★済フォルダ 後ろに新しい完了5件を足します。
        return list; // ★済フォルダ 返します。
    } // ★済フォルダ

    static int folderCount() { // ★済フォルダ 済フォルダに入っている数を返すメソッドです。見えていないものは、全部済フォルダの中です。
        return todos.size() - visibleTodos().size(); // ★済フォルダ 全体から、見えている数を引きます。
    } // ★済フォルダ

    static void sweepFolder() throws IOException { // ★済フォルダ 済フォルダの中で、30日たったものを完全に消すメソッドです。画面を開くたびに呼びます。
        List<Todo> visible = visibleTodos(); // ★済フォルダ 見えているものです（これは消しません）。
        LocalDate today = LocalDate.now(); // ★済フォルダ 今日の日付です。
        List<Todo> expired = new ArrayList<>(); // ★済フォルダ 消すものをためる入れ物です。
        for (Todo todo : todos) { // ★済フォルダ 1件ずつ見て、
            if (visible.contains(todo)) { // ★済フォルダ 見えているものは、
                continue; // ★済フォルダ 飛ばします。
            } // ★済フォルダ
            String base = todo.isDone() ? todo.getDoneAt() : todo.getTrashedAt(); // ★済フォルダ 30日を数え始める日時です。完了したものは完了の日、完了せずに削除したものは削除の日から数えます。
            if (base.length() >= 10 && !today.isBefore(LocalDate.parse(base.substring(0, 10)).plusDays(KEEP_DAYS))) { // ★済フォルダ その日から30日たっていたら、
                expired.add(todo); // ★済フォルダ 消すものに入れます。
            } // ★済フォルダ
        } // ★済フォルダ
        for (Todo todo : expired) { // ★済フォルダ 消すものを1件ずつ、
            todos.remove(todo); // ★済フォルダ 一覧から取り除き、
            deleteTodo(todo.getId()); // ★済フォルダ データベースからも完全に消します。
        } // ★済フォルダ
    } // ★済フォルダ
    // ===== 済フォルダはここまで =====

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
    static final String OLLAMA_MODEL = System.getenv().getOrDefault("TODO_AI_MODEL", "gemma4:12b"); // ★秘書 使うモデルの名前です。ふだんはgemma4:12b（メモリ16GB向け）。メモリが8GBのMacでは、起動するときに TODO_AI_MODEL=qwen3.5:4b のように指定すると、小さいモデルに切り替わります。名前にcloudの付かない、Macの中で動くモデルを使います。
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
        return item[1] + "（期限 " + item[0] + extra + "）"; // ★秘書 例：【秘書】〇〇航空の遅延補償（12/3 XX123便）を申し込む（期限 2027-01-02・2,000円）
    } // ★秘書

    static String addSecretaryTodo(String[] item) throws IOException { // ★秘書 秘書の印を付けたTodoを1件書き込み、その題名を返すメソッドです。貼ったときも、受信箱から拾ったときも、これを使います。
        Todo newTodo = new Todo(nextId, item[1]); // ★秘書 やることを題名にしてTodoを1件作ります。
        newTodo.setSource("mail"); // ★済フォルダ メールから来た印を付けます（画面では「メール」の札になります）。
        newTodo.setDue(item[0]); // ★済フォルダ 期限を入れます。
        newTodo.setAmount(item[2].equals("-") ? "" : item[2]); // ★済フォルダ 金額があれば入れます。
        todos.add(newTodo); // ★秘書 一覧に足します。
        insertTodo(newTodo); // ★秘書 データベースにも登録します（ふつうの「追加」と同じやり方です）。
        nextId++; // ★秘書 次のTodoのために、番号を1増やします。
        return secretaryTitle(item); // ★秘書 書き込んだ内容（やること・期限・金額）を文にして返します。
    } // ★秘書

    // ----- ここから 受信箱を自分で読みに行く秘書 -----
    static final Path SECRETARY_CONFIG = Path.of("secretary.properties"); // ★秘書 秘書の設定ファイルです。メールアドレスなどを書きます。GitHubには上げません（.gitignoreに入れてあります）。
    static final String KEYCHAIN_SERVICE = "todo-secretary"; // ★秘書 Macのキーチェーン（パスワードの金庫）に、アプリパスワードをしまうときの名前です。
    static Properties secretaryConfig = new Properties(); // ★秘書 読み込んだ設定です。
    static final ExecutorService web = Executors.newSingleThreadExecutor(); // ★秘書 画面の処理をする係です。1人だけなので、Todoの一覧やデータベースを書き換えるのは、いつもこの係だけになります（2人が同時に書き換えて壊れるのを防ぎます）。
    static final ScheduledExecutorService mailJob = Executors.newSingleThreadScheduledExecutor(); // ★秘書 決まった間隔で受信箱を読む係です。時間のかかる仕事（メールの受け取りとOllama）はこちらでします。
    static volatile String mailStatus = ""; // ★秘書 受信箱を読む係が、いま何をしているかです。volatileは「別の係が書き換えても、すぐに見えるようにする」という指定です。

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
            LocalDateTime now = LocalDateTime.now(); // ★秘書 今の日時です。
            lastRunAt = hhmm(now); // ★画面 読んだ時刻を覚えます（画面の「前回」に出ます）。
            lastRunRead = read; // ★画面 読んだ数を覚えます。
            lastRunWritten = written; // ★画面 書き込んだ数を覚えます。
            nextRunAt = hhmm(now.plusMinutes(Integer.parseInt(config("check.minutes", "30")))); // ★画面 次に読む時刻を覚えます。
            mailStatus = "新しいメール " + read + " 通を読んで、" + written + " 件をTodoに書き込みました"; // ★秘書 結果を画面に出してもらいます。
        } catch (ConnectException e) { // ★秘書 つながらなかったら（Ollamaかメールサーバー）、
            mailStatus = "つながりませんでした（Ollamaのアプリが起動しているか、ネットにつながっているか確かめてください）"; // ★秘書 そう伝えます。読んだ記録はしないので、次の回にもう一度読みます。
        } catch (Exception e) { // ★秘書 そのほかの問題が起きたら、
            mailStatus = "受信箱を読めませんでした：" + e.getMessage(); // ★秘書 中身を添えて伝えます。
        } // ★秘書
    } // ★秘書
    // ----- 受信箱を自分で読みに行く秘書はここまで -----

    // ===== ここから 画面（スマホとタブレットの両方に合わせる） =====
    static final String CSS = """
        :root{--ink:#1F2A44;--navy:#1F3B7A;--muted:#5A6680;--blue:#2F5FD0;--blue-soft:#E6EEFC;--paper:#FFFDF8;--rule:#DCE5F5;--mail:#9A3412;--mail-soft:#FFEDD5;--urgent:#C2410C}
        *{box-sizing:border-box}
        html{background:#D3E0F6}
        body{margin:0;min-height:100vh;color:var(--ink);font:15px/1.6 'Noto Sans JP','Hiragino Sans',sans-serif;background:linear-gradient(160deg,#E8EFFB,#D3E0F6) fixed}
        a{color:var(--blue)}
        button,input,textarea{font:inherit;color:inherit}
        h2{font-size:15px;margin:0 0 6px}
        /* ---- スマホ（基本の形） ---- */
        .topbar{display:none}
        .wrap{padding:18px 12px 100px}
        .aside{display:none}
        /* ノート（リングの穴と、赤い余白線） */
        .note{position:relative;background:var(--paper);border-radius:18px;box-shadow:0 8px 24px rgba(31,42,68,.10);padding:30px 16px 18px 30px}
        .note::before{content:'';position:absolute;top:-9px;left:22px;right:22px;height:18px;background:radial-gradient(circle at 9px 9px,#E8EFFB 0 4px,#9DB4E2 5px 7px,transparent 8px) 0 0/34px 18px space no-repeat}
        .note::after{content:'';position:absolute;top:0;bottom:0;left:18px;width:2px;background:#F0B8B8}
        .head{display:flex;align-items:flex-end;justify-content:space-between;gap:8px;margin-bottom:12px}
        .date{font-size:12px;color:var(--muted)}
        .title{font-family:'Zen Maru Gothic',sans-serif;font-size:26px;font-weight:700;color:var(--navy);margin:2px 0 0}
        .pill{font-size:12px;font-weight:700;color:var(--blue);background:var(--blue-soft);border-radius:999px;padding:5px 10px;white-space:nowrap}
        .banner{display:flex;gap:8px;align-items:center;background:#FFF4E8;border:1px solid #F2C9A0;border-radius:12px;padding:10px 12px;font-size:13px;line-height:1.45;color:#7A3A0C;margin-bottom:12px}
        .notice{display:flex;justify-content:space-between;align-items:center;gap:10px;background:var(--blue-soft);color:var(--navy);border-radius:12px;padding:8px 8px 8px 12px;font-size:14px;margin-bottom:12px}
        .notice a{flex:none;display:inline-flex;align-items:center;min-height:40px;background:var(--blue);color:#fff;text-decoration:none;border-radius:999px;padding:0 16px;font-weight:700}
        .add{display:flex;gap:8px;align-items:center;margin-bottom:4px}
        .add input{flex:1;min-width:0;height:46px;border:0;border-bottom:2px dashed #B9C9EA;background:transparent;font-size:16px;padding:0 4px;outline:0}
        .add input:focus{border-bottom-color:var(--blue)}
        .btn{min-height:46px;padding:0 18px;border:0;border-radius:999px;background:var(--blue);color:#fff;font-weight:700;cursor:pointer}
        .btn.wide{width:100%;border-radius:12px}
        .btn.line{background:#fff;color:var(--blue);border:1px solid #B9C9EA;border-radius:10px;min-height:44px}
        /* 一覧の1行 */
        .list{list-style:none;margin:0;padding:0}
        .item{display:flex;align-items:flex-start;gap:12px;padding:12px 0;border-bottom:1px solid var(--rule)}
        .check{flex:none;width:24px;height:24px;margin-top:1px;border:2px solid #9DB4E2;border-radius:6px;background:#fff;display:grid;place-items:center}
        .done .check{background:var(--blue);border-color:var(--blue)}
        .body{flex:1;min-width:0}
        .t{font-weight:500;overflow-wrap:anywhere}
        .done .t{color:#8A94A8;font-weight:400;text-decoration:line-through}
        .chips{display:flex;flex-wrap:wrap;gap:6px;margin-top:6px}
        .chip{font-size:11px;font-weight:700;border-radius:6px;padding:2px 7px;background:#EEF0F4;white-space:nowrap}
        .chip.mail{color:var(--mail);background:var(--mail-soft)}
        .chip.due{color:var(--navy);background:var(--blue-soft)}
        .chip.urgent{color:#fff;background:var(--urgent)}
        .done .chip{opacity:.6}
        .del{flex:none;display:inline-flex;align-items:center;min-height:32px;font-size:12px;color:var(--muted);text-decoration:none;padding:0 8px;border-radius:999px}
        .del:hover{color:#B91C1C;background:#FDECEC}
        .empty{color:var(--muted);text-align:center;padding:28px 0;margin:0}
        .folder{display:flex;gap:10px;align-items:center;margin-top:12px;background:#F6F8FC;border:1px solid #E1E7F2;border-radius:12px;padding:12px 14px}
        .folder b{font-size:14px}.folder b span{font-weight:500;color:var(--muted)}
        .folder small{display:block;font-size:11px;line-height:1.5;color:var(--muted)}
        .clear{text-align:right;margin:8px 0 0}
        .clear button{background:none;border:0;color:var(--muted);font-size:12px;cursor:pointer;min-height:36px;padding:0 10px;border-radius:999px}
        .clear button:hover{color:#B91C1C;background:#FDECEC}
        /* Secretary のカード */
        .card{background:#fff;border-radius:16px;padding:14px;box-shadow:0 6px 18px rgba(31,42,68,.08);margin-bottom:12px}
        .sec-head{display:flex;align-items:center;gap:10px}
        .sec-head div{flex:1;min-width:0}
        .sec-head b{display:block;font-size:15px}
        .sec-head small{display:block;font-size:12px;color:var(--muted)}
        .icon{flex:none;width:40px;height:40px;border-radius:12px;background:var(--mail-soft);display:grid;place-items:center}
        .badge{flex:none;font-size:11px;font-weight:700;border-radius:999px;padding:3px 9px}
        .badge.on{color:#166534;background:#DCFCE7}.badge.off{color:var(--muted);background:#EEF0F4}
        .stats{display:grid;grid-template-columns:repeat(3,minmax(0,1fr));gap:8px;text-align:center;margin:12px 0}
        .stats div{background:#F4F7FC;border-radius:10px;padding:8px 4px}
        .stats small{display:block;font-size:11px;color:var(--muted)}.stats b{font-size:16px}
        .stats .w{background:#FFF4E8}.stats .w small,.stats .w b{color:var(--mail)}
        .status{font-size:12px;color:var(--muted);text-align:center;margin:8px 0 0}
        .log{list-style:none;margin:0;padding:0}
        .log li{display:flex;gap:10px;padding:8px 0;border-bottom:1px solid #E6ECF6;font-size:13px;line-height:1.45}
        .log li:last-child{border-bottom:0}
        .log time{flex:none;width:44px;font-size:12px;color:var(--muted)}
        .log .r{display:block;font-size:12px;color:var(--muted)}.log .r.w{font-weight:700;color:var(--mail)}
        details summary{cursor:pointer;font-weight:700;min-height:44px;display:flex;align-items:center}
        textarea{width:100%;border:1px solid #C9D3E6;border-radius:10px;padding:8px 10px;font-size:14px}
        label.small{font-size:13px;color:var(--muted)}
        .msg{background:#FFF4E8;border:1px solid #F2C9A0;border-radius:10px;padding:8px 12px;font-size:13px}
        pre{white-space:pre-wrap;background:#F3F4F7;padding:8px;border-radius:8px;font-size:12px}
        .privacy{font-size:11px;line-height:1.5;color:var(--muted);margin:4px 4px 0}
        .page-head{margin:0 4px 12px}.page-head p{margin:2px 0 0;font-size:12px;color:var(--muted)}
        /* 下の切り替えボタン（スマホだけ） */
        .tabs{position:fixed;left:0;right:0;bottom:0;display:grid;grid-template-columns:repeat(3,minmax(0,1fr));background:#fff;border-top:1px solid var(--rule);padding:6px 8px calc(10px + env(safe-area-inset-bottom))}
        .tabs a{position:relative;display:flex;flex-direction:column;align-items:center;justify-content:center;gap:2px;min-height:48px;font-size:11px;color:var(--muted);text-decoration:none}
        .tabs a[aria-current]{color:var(--blue);font-weight:700}
        .tabs .n{position:absolute;top:2px;left:calc(50% + 6px);min-width:16px;height:16px;border-radius:8px;background:var(--urgent);color:#fff;font-size:10px;display:grid;place-items:center;padding:0 4px}
        /* ---- タブレットより広い画面（幅900px以上） ---- */
        @media (min-width:900px){
          .topbar{display:flex;align-items:center;justify-content:space-between;gap:16px;max-width:1240px;margin:0 auto;padding:20px 28px 0}
          .brand{font-family:'Zen Maru Gothic',sans-serif;font-size:22px;font-weight:700;color:var(--navy)}
          .brand span{margin-left:12px;font-family:'Noto Sans JP',sans-serif;font-size:13px;font-weight:400;color:var(--muted)}
          .seg{display:flex;gap:4px;background:rgba(255,255,255,.7);border-radius:999px;padding:4px}
          .seg a{display:flex;align-items:center;min-height:40px;padding:0 18px;border-radius:999px;text-decoration:none;color:var(--navy);font-size:14px}
          .seg a[aria-current]{background:var(--blue);color:#fff;font-weight:700}
          .wrap{max-width:1240px;margin:0 auto;padding:22px 28px 32px;display:flex;gap:22px;align-items:flex-start}
          .main{flex:1;min-width:0}
          .aside{display:block;flex:none;width:380px}
          .tabs{display:none}
          .note{padding:34px 30px 22px 54px}
          .note::before{left:40px;right:40px}
          .note::after{left:34px}
          .title{font-size:32px}
          .item{align-items:center}
          .body{display:flex;align-items:center;gap:12px}
          .t{flex:1;min-width:0}
          .chips{margin:0;flex-wrap:nowrap}
          .page-head .title{display:none}
        }
        """; // ★画面 見た目の決まり（CSS）です。Javaの「テキストブロック（3つの"で囲む書き方）」で、何行もの文字をそのまま書いています。幅900px未満はスマホの形、900px以上はタブレットの形（左にノート、右にSecretary）になります。

    static final String ICON_MAIL = "<svg width='22' height='22' viewBox='0 0 24 24' fill='none' stroke='currentColor' stroke-width='2' stroke-linecap='round' stroke-linejoin='round' aria-hidden='true'><rect x='3' y='5' width='18' height='14' rx='2'/><path d='M3 7l9 6 9-6'/></svg>"; // ★画面 封筒の絵（メール）です。
    static final String ICON_LIST = "<svg width='22' height='22' viewBox='0 0 24 24' fill='none' stroke='currentColor' stroke-width='2' stroke-linecap='round' stroke-linejoin='round' aria-hidden='true'><path d='M9 6h11M9 12h11M9 18h11'/><path d='M4 6l1 1 2-2M4 12l1 1 2-2M4 18l1 1 2-2'/></svg>"; // ★画面 チェックつきの一覧の絵（Todo）です。
    static final String ICON_DESK = "<svg width='22' height='22' viewBox='0 0 24 24' fill='none' stroke='currentColor' stroke-width='2' stroke-linecap='round' stroke-linejoin='round' aria-hidden='true'><path d='M4 4h16v16H4z'/><path d='M8 9h8M8 13h5'/></svg>"; // ★画面 伝票の絵（依頼）です。
    static final String ICON_FOLDER = "<svg width='22' height='22' viewBox='0 0 24 24' fill='none' stroke='#5A6680' stroke-width='2' stroke-linecap='round' stroke-linejoin='round' aria-hidden='true'><path d='M3 7h18v13H3z'/><path d='M3 7l2-3h14l2 3'/><path d='M9 12h6'/></svg>"; // ★画面 箱の絵（済フォルダ）です。
    static final String ICON_CHECK = "<svg width='14' height='14' viewBox='0 0 24 24' fill='none' stroke='#fff' stroke-width='3.5' stroke-linecap='round' stroke-linejoin='round' aria-hidden='true'><path d='M5 12l5 5 9-10'/></svg>"; // ★画面 チェックの印です。

    static volatile String lastRunAt = ""; // ★画面 受信箱を最後に読んだ時刻（例：21:40）です。
    static volatile int lastRunRead = 0; // ★画面 最後に読んだとき、新しく読んだメールの数です。
    static volatile int lastRunWritten = 0; // ★画面 最後に読んだとき、Todoに書き込んだ数です。
    static volatile String nextRunAt = ""; // ★画面 次に読む時刻（例：22:10）です。

    static String hhmm(LocalDateTime t) { // ★画面 日時を「21:40」の形にするメソッドです。
        return t.format(DateTimeFormatter.ofPattern("HH:mm")); // ★画面 時と分だけにして返します。
    } // ★画面

    static String layout(String title, String tab, String main, String aside) { // ★画面 どの画面にも共通の外枠（上の帯・下の切り替えボタン）を付けて、HTML全体を組み立てるメソッドです。
        String html = "<!DOCTYPE html><html lang='ja'><head><meta charset='UTF-8'>"; // ★画面 HTMLの書き始めです。
        html += "<meta name='viewport' content='width=device-width, initial-scale=1, viewport-fit=cover'><title>" + escapeHtml(title) + "</title>"; // ★画面 スマホの幅に合わせる設定と、タブの題名です。
        html += "<link rel='stylesheet' href='https://fonts.googleapis.com/css2?family=Noto+Sans+JP:wght@400;500;700&family=Zen+Maru+Gothic:wght@500;700&display=swap'>"; // ★画面 文字の形（Noto Sans JPと、丸みのあるZen Maru Gothic）を読み込みます。
        html += "<style>" + CSS + "</style></head><body>"; // ★画面 見た目の決まりを入れて、中身を始めます。
        String date = LocalDate.now().format(DateTimeFormatter.ofPattern("M月d日（E）", Locale.JAPANESE)); // ★画面 今日の日付を「12月6日（日）」の形にします。
        html += "<header class='topbar'><div class='brand'>わたしのTodo<span>" + date + "</span></div><nav class='seg' aria-label='画面の切り替え'>"; // ★画面 タブレットで見える上の帯です。
        html += navLink("/", "Todo", tab.equals("todo")) + navLink("/secretary", "Secretary", tab.equals("secretary")) + navLink("/desk", "依頼の追跡", false); // ★画面 3つの画面へのリンクです。
        html += "</nav></header><div class='wrap'><div class='main'>" + main + "</div>"; // ★画面 帯を閉じて、左（スマホでは全部）の中身を入れます。
        if (!aside.isEmpty()) { // ★画面 右の欄の中身があれば、
            html += "<aside class='aside' aria-label='Secretary'>" + aside + "</aside>"; // ★画面 右の欄に入れます（スマホでは見えません）。
        } // ★画面
        html += "</div><nav class='tabs' aria-label='画面の切り替え'>"; // ★画面 スマホで見える、下の切り替えボタンです。
        html += tabLink("/", "Todo", ICON_LIST, tab.equals("todo"), 0); // ★画面 Todoのボタンです。
        html += tabLink("/secretary", "Secretary", ICON_MAIL, tab.equals("secretary"), tab.equals("secretary") ? 0 : lastRunWritten); // ★画面 Secretaryのボタンです。最後に書き込んだ数を、赤い丸で知らせます。
        html += tabLink("/desk", "依頼", ICON_DESK, false, 0); // ★画面 依頼の追跡のボタンです。
        html += "</nav></body></html>"; // ★画面 HTML全体を閉じます。
        return html; // ★画面 組み立てたHTMLを返します。
    } // ★画面

    static String navLink(String href, String label, boolean current) { // ★画面 上の帯のリンクを1つ作るメソッドです。
        return "<a href='" + href + "'" + (current ? " aria-current='page'" : "") + ">" + label + "</a>"; // ★画面 いまの画面ならaria-currentを付けます（色が変わり、読み上げでも分かります）。
    } // ★画面

    static String tabLink(String href, String label, String icon, boolean current, int badge) { // ★画面 下の切り替えボタンを1つ作るメソッドです。
        String n = badge > 0 ? "<span class='n' aria-label='新着" + badge + "件'>" + badge + "</span>" : ""; // ★画面 数があれば赤い丸を付けます。
        return "<a href='" + href + "'" + (current ? " aria-current='page'" : "") + ">" + icon + label + n + "</a>"; // ★画面 絵と文字を縦に並べたボタンです。
    } // ★画面

    static String dueText(Todo todo) { // ★画面 期限の札の文字を作るメソッドです。近いときは「あと2日」も付けます。
        LocalDate due = LocalDate.parse(todo.getDue()); // ★画面 期限を日付にします。
        String text = "期限 " + due.format(DateTimeFormatter.ofPattern("M/d（E）", Locale.JAPANESE)); // ★画面 「期限 1/2（土）」の形です。
        long left = ChronoUnit.DAYS.between(LocalDate.now(), due); // ★画面 今日から期限まで、あと何日かです。
        if (todo.isDone()) { // ★画面 完了していれば、
            return text; // ★画面 日付だけにします。
        } else if (left < 0) { // ★画面 過ぎていたら、
            return text + " 期限切れ"; // ★画面 「期限切れ」と付けます。
        } else if (left == 0) { // ★画面 今日なら、
            return text + " 今日まで"; // ★画面 「今日まで」と付けます。
        } else if (left <= 3) { // ★画面 3日以内なら、
            return text + " あと" + left + "日"; // ★画面 「あと2日」と付けます。
        } // ★画面
        return text; // ★画面 まだ先なら、日付だけです。
    } // ★画面

    static String todoRow(Todo todo) { // ★画面 一覧の1行を作るメソッドです。
        String chips = ""; // ★画面 小さな札を並べる文字です。
        if (todo.fromMail()) { // ★画面 メールから来たものなら、
            chips += "<span class='chip mail'>メール</span>"; // ★画面 「メール」の札を付けます。
        } // ★画面
        if (!todo.getDue().isEmpty()) { // ★画面 期限があれば、
            boolean urgent = !todo.isDone() && ChronoUnit.DAYS.between(LocalDate.now(), LocalDate.parse(todo.getDue())) <= 3; // ★画面 完了しておらず、3日以内（過ぎたものも）なら目立たせます。
            chips += "<span class='chip " + (urgent ? "urgent" : "due") + "'>" + dueText(todo) + "</span>"; // ★画面 期限の札です。
        } // ★画面
        if (!todo.getAmount().isEmpty() && !todo.getAmount().equals("-")) { // ★画面 金額があれば、
            chips += "<span class='chip'>" + escapeHtml(todo.getAmount()) + "</span>"; // ★画面 金額の札です。
        } // ★画面
        String html = "<li class='item" + (todo.isDone() ? " done" : "") + "'>"; // ★画面 1行の始まりです。完了ならdoneを付けて、取り消し線を引きます。
        html += "<a class='check' href='/done?id=" + todo.getId() + "' aria-label='" + (todo.isDone() ? "完了を外す" : "完了にする") + "'>" + (todo.isDone() ? ICON_CHECK : "") + "</a>"; // ★画面 チェック欄です。押すと完了・未完了が切り替わります。
        html += "<div class='body'><div class='t'>" + escapeHtml(todo.getTitle()) + "</div>"; // ★画面 やることの文字です（記号は安全な形に直してから出します）。
        html += chips.isEmpty() ? "" : "<div class='chips'>" + chips + "</div>"; // ★画面 札があれば並べます。
        html += "</div><a class='del' href='/delete?id=" + todo.getId() + "'>削除</a></li>"; // ★画面 「削除」と、1行の終わりです。
        return html; // ★画面 返します。
    } // ★画面

    static String todoMain(String query) throws IOException { // ★画面 Todoの画面（ノートの部分）を組み立てるメソッドです。
        sweepFolder(); // ★画面 開くたびに、済フォルダで30日たったものを消します。
        List<Todo> active = activeTodos(); // ★画面 まだ終わっていないものです。
        List<Todo> done = recentDone(); // ★画面 新しい完了5件です。
        String date = LocalDate.now().format(DateTimeFormatter.ofPattern("M月d日（E）", Locale.JAPANESE)); // ★画面 今日の日付です。
        String html = "<main class='note'><div class='head'><div><div class='date'>" + date + "</div><h1 class='title'>わたしのTodo</h1></div>"; // ★画面 ノートと見出しの始まりです。
        html += "<span class='pill'>" + (active.size() + done.size()) + "件中" + done.size() + "件 完了</span></div>"; // ★画面 「N件中M件 完了」です。一覧に見えている分だけを数えます（済フォルダの分は数えません）。
        if (lastRunWritten > 0) { // ★画面 最後に受信箱を読んだとき、書き込んだものがあれば、
            html += "<div class='banner'>" + ICON_MAIL.replace("currentColor", "#B4530F") + "<div><b>メールから" + lastRunWritten + "件書き込みました</b><br>" + lastRunAt + " に受信箱を読みました</div></div>"; // ★画面 オレンジのお知らせを出します。
        } // ★画面
        if ("msg=trash".equals(query)) { // ★画面 削除したあとなら、
            html += "<p class='notice'><span>済フォルダに入れました</span><a href='/undo'>元に戻す</a></p>"; // ★画面 お知らせと「元に戻す」ボタンです。
        } else if ("msg=cleared".equals(query)) { // ★画面 全部消したあとなら、
            html += "<p class='notice'><span>" + lastDeletedIds.size() + "件を済フォルダに入れました</span><a href='/undo'>元に戻す</a></p>"; // ★画面 件数と「元に戻す」ボタンです。
        } else if ("msg=restored".equals(query)) { // ★画面 元に戻したあとなら、
            html += "<p class='notice'><span>元に戻しました</span></p>"; // ★画面 そう伝えます。
        } // ★画面
        html += "<form class='add' method='post' action='/add'><label for='todo' style='position:absolute;left:-9999px'>やることを入力</label><input id='todo' name='todo' placeholder='やることを入力' autocomplete='off'><button class='btn'>追加</button></form>"; // ★画面 追加の欄です。
        if (active.isEmpty() && done.isEmpty()) { // ★画面 何もなければ、
            html += "<p class='empty'>やることは、いまゼロです</p>"; // ★画面 そう出します。
        } else { // ★画面 あれば、
            html += "<ul class='list'>"; // ★画面 一覧の始まりです。
            for (Todo todo : active) { // ★画面 未完了を先に、
                html += todoRow(todo); // ★画面 1行ずつ足します。
            } // ★画面
            for (Todo todo : done) { // ★画面 新しい完了5件をその下に、
                html += todoRow(todo); // ★画面 取り消し線つきで足します。
            } // ★画面
            html += "</ul>"; // ★画面 一覧を閉じます。
        } // ★画面
        int folder = folderCount(); // ★画面 済フォルダに入っている数です。
        html += "<div class='folder'>" + ICON_FOLDER + "<div><b>済フォルダ <span>" + folder + "件</span></b><small>完了の6件目より古いものと、削除したものを保管しています。完了（削除）から30日たつと、完全に消えます</small></div></div>"; // ★画面 済フォルダは件数だけを出します（中身は見せません）。
        html += "<form class='clear' method='post' action='/clear'><button>全部消す（済フォルダへ）</button></form></main>"; // ★画面 「全部消す」は、見えているものを済フォルダに入れます。元に戻せます。
        return html; // ★画面 返します。
    } // ★画面

    static String secretaryCards(boolean aside, String back) throws IOException { // ★画面 Secretaryのカード（見張りの様子・日報・メールを貼る欄）を組み立てるメソッドです。asideがtrueなら、タブレットの右の欄用に少し短くします。
        boolean on = mailConfigured(); // ★画面 受信箱を読む設定があるかどうかです。
        String html = "<section class='card'><div class='sec-head'><span class='icon' style='color:#B4530F'>" + ICON_MAIL + "</span><div>"; // ★画面 1枚目のカードの始まりです。
        html += aside ? "<h2 style='margin:0;font-family:\"Zen Maru Gothic\",sans-serif;font-size:20px;color:#1F3B7A'>Secretary</h2>" : "<b>受信箱を見張っています</b>"; // ★画面 右の欄では「Secretary」を見出しにします。
        html += "<small>" + (on ? "受信箱を" + config("check.minutes", "30") + "分ごとに読みます・宣伝とSNSは読みません" : "受信箱を読む設定がありません") + "</small></div>"; // ★画面 いつ・どこを読むかです。
        html += "<span class='badge " + (on ? "on'>動作中" : "off'>未設定") + "</span></div>"; // ★画面 動いているかどうかの札です。
        html += "<div class='stats'><div><small>前回</small><b>" + (lastRunAt.isEmpty() ? "－" : lastRunAt) + "</b></div><div><small>読んだメール</small><b>" + lastRunRead + "通</b></div><div class='w'><small>書き込み</small><b>" + lastRunWritten + "件</b></div></div>"; // ★画面 前回の時刻・読んだ数・書き込んだ数です。
        if (on) { // ★画面 設定があれば、
            html += "<form method='post' action='/secretary/check'><input type='hidden' name='back' value='" + back + "'><button class='btn wide'>今すぐ受信箱を読む</button></form>"; // ★画面 待たずに読んでもらうボタンです。
            String next = nextRunAt.isEmpty() ? "" : "次は " + nextRunAt + " に読みます"; // ★画面 次に読む時刻の文です。
            html += "<p class='status'>" + escapeHtml(mailStatus.isEmpty() ? next : mailStatus + (next.isEmpty() ? "" : "（" + next + "）")) + "</p>"; // ★画面 いまの様子と、次に読む時刻です。
        } else { // ★画面 設定がなければ、
            html += "<p class='status'>README の「受信箱から自分で拾う」を見て、secretary.properties を作ってください</p>"; // ★画面 設定の仕方の場所を伝えます。
        } // ★画面
        html += "</section><section class='card'><h2>日報（読んだメール）</h2><ul class='log'>"; // ★画面 2枚目のカード（日報）の始まりです。
        List<String[]> seen = loadSeen(); // ★画面 秘書が最近読んだメールです。
        int limit = aside ? 6 : 20; // ★画面 右の欄では6件、Secretaryの画面では20件まで出します。
        for (int i = 0; i < seen.size() && i < limit; i++) { // ★画面 新しい順に、
            String[] row = seen.get(i); // ★画面 {読んだ時刻, 件名, 結果} です。
            boolean wrote = row[2].startsWith("書き込んだ"); // ★画面 書き込んだかどうかです。
            html += "<li><time>" + escapeHtml(row[0].length() >= 16 ? row[0].substring(11, 16) : row[0]) + "</time><div>" + escapeHtml(row[1]) + "<span class='r" + (wrote ? " w" : "") + "'>" + escapeHtml(row[2]) + "</span></div></li>"; // ★画面 時刻・件名・結果を1行にします。
        } // ★画面
        if (seen.isEmpty()) { // ★画面 まだ1通も読んでいなければ、
            html += "<li>まだ読んだメールはありません</li>"; // ★画面 そう出します。
        } // ★画面
        html += "</ul></section>"; // ★画面 日報を閉じます。
        boolean open = aside || !secretaryMessage.isEmpty(); // ★画面 貼る欄は、タブレットの右の欄では開いておき、スマホのSecretaryの画面では、結果があるときだけ開いておきます。
        html += "<section class='card'><details" + (open ? " open" : "") + "><summary>メールを貼って読んでもらう</summary>"; // ★画面 3枚目のカード（メールを貼る欄）です。detailsは押すと開いたり閉じたりする部品です。
        if (!secretaryMessage.isEmpty()) { // ★画面 前に頼んだ結果があれば、
            html += "<p class='msg'>" + escapeHtml(secretaryMessage) + "</p>"; // ★画面 結果を出します。
        } // ★画面
        if (!secretaryRaw.isEmpty() && !aside) { // ★画面 AIの答えそのものがあれば（Secretaryの画面だけ）、
            html += "<pre>" + escapeHtml(secretaryRaw) + "</pre>"; // ★画面 確かめられるように出します。
        } // ★画面
        html += "<form method='post' action='/secretary/ask' onsubmit=\"this.querySelector('button').textContent='読んでいます…（30秒ほど）'\"><input type='hidden' name='back' value='" + back + "'>"; // ★画面 フォームの始まりです。押したら、ボタンの文字を変えて待っていることを伝えます。
        html += "<p><label class='small'>受信日 <input type='date' name='received' value='" + LocalDate.now() + "'></label></p>"; // ★画面 受信日の欄です。
        html += "<textarea name='mail' rows='" + (aside ? 3 : 8) + "' aria-label='メールの件名と本文' placeholder='Gmail以外のメールは、ここに件名と本文を貼ってください'></textarea>"; // ★画面 メールを貼る欄です。
        html += "<p style='text-align:right;margin:8px 0 0'><button class='btn line'>読んでもらう</button></p></form></details></section>"; // ★画面 ボタンと、カードの終わりです。
        html += "<p class='privacy'>メールを読むAIは、このMacの中（Ollama の " + OLLAMA_MODEL + "）だけで動きます。メールの中身は外に出ません。</p>"; // ★画面 安全の決まりを一言だけ出します。
        return html; // ★画面 返します。
    } // ★画面

    static String secretaryPage() throws IOException { // ★画面 Secretaryの画面（/secretary）の中身を組み立てるメソッドです。
        String html = "<div class='page-head'><h1 class='title'>Secretary</h1><p>メールを読んで、期限のあるやることを「わたしのTodo」に書き込みます</p></div>"; // ★画面 見出しです。
        html += secretaryCards(false, "/secretary"); // ★画面 カードを並べます。
        html += "<section class='card'><h2>メールから書き込んだTodo</h2><ul class='list'>"; // ★画面 メールから来たTodoの一覧です。
        int count = 0; // ★画面 出した数です。
        for (Todo todo : visibleTodos()) { // ★画面 一覧に見えているものから、
            if (todo.fromMail()) { // ★画面 メールから来たものだけを、
                html += todoRow(todo); // ★画面 Todoの画面と同じ形で出します。
                count++; // ★画面 数えます。
            } // ★画面
        } // ★画面
        html += count == 0 ? "<li class='empty'>まだありません</li>" : ""; // ★画面 1件もなければ、そう出します。
        html += "</ul></section>"; // ★画面 閉じます。
        return html; // ★画面 返します。
    } // ★画面
    // ===== 画面はここまで =====
    // ===== 秘書（/secretary）はここまで =====

    static List<Integer> lastDeletedIds = new ArrayList<>(); // ★済フォルダ 最後に削除した（全部消したときは全部の）番号です。「元に戻す」で使います。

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
                                todo.setDoneAt(todo.isDone() ? LocalDateTime.now().toString() : ""); // ★済フォルダ 完了にしたら、その日時を覚えます（新しい完了5件を選ぶのと、30日を数えるのに使います）。外したら空に戻します。
                                updateTodo(todo); // ★済フォルダで変更 完了を切り替えたあと、データベースも書き換えます。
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
            } else if (path.equals("/delete") && method.equals("GET")) { // ★済フォルダで作り直し 「削除」が押されたら、
                int id = parseId(formValue(exchange.getRequestURI().getQuery() == null ? "" : exchange.getRequestURI().getQuery(), "id")); // ★済フォルダ URLの「?id=3」から番号を取り出します。
                for (Todo todo : todos) { // ★済フォルダ 1件ずつ見て、
                    if (todo.getId() == id && !todo.isTrashed()) { // ★済フォルダ 番号が一致したら、
                        todo.setTrashedAt(LocalDateTime.now().toString()); // ★済フォルダ 削除した日時を書き込みます。これで済フォルダに入ります（消えるわけではありません）。
                        updateTodo(todo); // ★済フォルダ データベースにも書き込みます。
                        lastDeletedIds = new ArrayList<>(List.of(id)); // ★済フォルダ 「元に戻す」のために、削除した番号を覚えます。
                        break; // ★済フォルダ 見つかったので抜けます。
                    } // ★済フォルダ
                } // ★済フォルダ
                redirect(exchange, "/?msg=trash"); // ★済フォルダ 一覧に戻って、「済フォルダに入れました」と「元に戻す」を出してもらいます。
                return; // ★済フォルダ ここで抜けます。
            } else if ((path.equals("/undo") || path.equals("/restore")) && method.equals("GET")) { // ★済フォルダ 「元に戻す」が押されたら（/restore?id=〜 は前の版のリンクのためです）、
                String q = exchange.getRequestURI().getQuery(); // ★済フォルダ URLの「?」より後ろです。
                List<Integer> ids = path.equals("/restore") ? List.of(parseId(formValue(q == null ? "" : q, "id"))) : lastDeletedIds; // ★済フォルダ 戻す番号です。/undoなら、最後に削除したもの全部です。
                for (Todo todo : todos) { // ★済フォルダ 1件ずつ見て、
                    if (ids.contains(todo.getId()) && todo.isTrashed()) { // ★済フォルダ 戻す番号で、削除されていたら、
                        todo.setTrashedAt(""); // ★済フォルダ 削除の日時を空に戻します。これで一覧に戻ります。
                        updateTodo(todo); // ★済フォルダ データベースにも書き込みます。
                    } // ★済フォルダ
                } // ★済フォルダ
                lastDeletedIds = new ArrayList<>(); // ★済フォルダ 2回戻さないように、覚えていた番号を空にします。
                redirect(exchange, "/?msg=restored"); // ★済フォルダ 一覧に戻って、「元に戻しました」を出してもらいます。
                return; // ★済フォルダ ここで抜けます。
            } else if (path.equals("/clear") && method.equals("POST")) { // ★済フォルダで作り直し 「全部消す」が押されたら、
                lastDeletedIds = new ArrayList<>(); // ★済フォルダ 「元に戻す」のための番号を、空から集め直します。
                String now = LocalDateTime.now().toString(); // ★済フォルダ 今の日時です。
                for (Todo todo : visibleTodos()) { // ★済フォルダ 一覧に見えているものを1件ずつ、
                    todo.setTrashedAt(now); // ★済フォルダ 済フォルダに入れて、
                    updateTodo(todo); // ★済フォルダ データベースにも書き込み、
                    lastDeletedIds.add(todo.getId()); // ★済フォルダ 番号を覚えます。
                } // ★済フォルダ
                redirect(exchange, "/?msg=cleared"); // ★済フォルダ 一覧に戻って、件数と「元に戻す」を出してもらいます。
                return; // ★済フォルダ ここで抜けます。
            } else if (path.equals("/")) { // パスが「/」（トップページ）のときです。この行は元のままです。
                message = layout("わたしのTodo", "todo", todoMain(exchange.getRequestURI().getQuery()), secretaryCards(true, "/")); // ★画面で作り直し 左にTodoのノート、右（タブレットだけ）にSecretaryを並べた画面を組み立てます。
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
            List<Todo> visible = visibleTodos(); // ★済フォルダ 一覧に見えているもの（済フォルダの分を除く）です。
            for (int i = 0; i < visible.size(); i++) { // ★済フォルダで変更 見えているものを0番目から1件ずつ見ていきます。
                Todo todo = visible.get(i); // ★済フォルダで変更 i番目のTodoを取り出します。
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
                redirect(exchange, "/".equals(formValue(form, "back")) ? "/" : "/secretary"); // ★画面で変更 押した画面（Todoの画面か、Secretaryの画面）に303で戻ってもらいます（再読み込みで二重に頼まないためです）。
            } else if (path.equals("/secretary/check") && method.equals("POST")) { // ★秘書 「今すぐ受信箱を読む」が押されたら、
                String form = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8); // ★画面 送られてきた中身（戻り先）を読みます。
                if (mailConfigured()) { // ★秘書 設定があれば、
                    mailStatus = "受信箱を読んでいます…"; // ★秘書 読み始めたことを画面に出し、
                    mailJob.submit(App::checkMailbox); // ★秘書 受信箱を読む係に頼みます。終わるのを待たずに画面へ戻ります。
                } // ★秘書
                redirect(exchange, "/".equals(formValue(form, "back")) ? "/" : "/secretary"); // ★画面で変更 押した画面に戻ってもらいます。
            } else if (path.equals("/secretary") && method.equals("GET")) { // ★秘書 /secretaryを開いたときは、
                sendText(exchange, "text/html; charset=UTF-8", layout("Secretary", "secretary", secretaryPage(), "")); // ★画面で変更 Secretaryの画面を、共通の外枠に入れて返します。
            } else { // ★秘書 それ以外は、
                exchange.sendResponseHeaders(404, -1); // ★秘書 404（見つかりません）を返します。
                exchange.close(); // ★秘書 この通信を終わらせます。
            } // ★秘書
        }); // ★秘書 /secretaryの処理はここまでです。
        server.setExecutor(web); // ★秘書 画面の処理を、画面の係（1人）にまかせます。
        loadSecretaryConfig(); // ★秘書 秘書の設定ファイルを読みます。
        List<String[]> seenBefore = loadSeen(); // ★画面 前に読んだメールの記録です。
        if (!seenBefore.isEmpty() && seenBefore.get(0)[0].length() >= 16) { // ★画面 記録があれば、
            lastRunAt = seenBefore.get(0)[0].substring(11, 16); // ★画面 いちばん新しい記録の時刻を「前回」にします（アプリを起動し直しても「－」にならないようにするためです）。
        } // ★画面
        if (mailConfigured()) { // ★秘書 設定があれば、
            int minutes = Integer.parseInt(config("check.minutes", "30")); // ★秘書 何分ごとに読むかです。
            mailJob.scheduleWithFixedDelay(App::checkMailbox, 1, minutes, TimeUnit.MINUTES); // ★秘書 起動の1分後から、minutes分ごとに受信箱を読みます。前の回が終わってから数えるので、重なりません。
            nextRunAt = hhmm(LocalDateTime.now().plusMinutes(1)); // ★画面 最初に読む時刻（1分後）を覚えます。
            System.out.println("秘書：" + minutes + "分ごとに受信箱を読みます"); // ★秘書 ターミナルに知らせます。
        } else { // ★秘書 設定がなければ、
            System.out.println("秘書：secretary.properties がないので、受信箱は読みません"); // ★秘書 そう知らせます。
        } // ★秘書
        server.start(); // サーバーを起動して、アクセスを待ち始めます。
        System.out.println("サーバー起動: http://localhost:8080 （止めるときは Ctrl+C）"); // ターミナル（コマンドを入力する画面）に起動メッセージを表示します。
    } // mainはここまでです。サーバーは待ち受けを続けます。
} // Appクラスはここまでです。

import com.sun.net.httpserver.HttpServer; // HttpServer（Javaに付属するWebサーバー）を使えるようにします。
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

public class App { // Appクラス（処理をまとめるまとまり）です。ファイル名はApp.javaにします。
    static List<Todo> todos = new ArrayList<>(); // ★変更 Todoを貯める入れ物（List）です。中身をStringからTodoに変え、mainの外（クラス直下）に置きます。staticは「Appクラスにひとつだけある」という意味です。
    static int nextId = 1; // ★変更 次に追加するTodoに振る番号です。1から始めます。
    static List<Todo> trash = new ArrayList<>(); // ★追加 済フォルダ（削除したTodoをしばらく置いておく入れ物）です。todosとは別のListです。
    static final int KEEP_DAYS = 30; // ★追加 済フォルダに置いておく日数（30日）です。static finalは「Appクラスにひとつだけあって、一度決めたら変えない値」という意味で、定数（決まった値）と呼びます。定数の名前は、全部大文字で単語を_でつなぐのが習慣です。
    static final Path CSV_FILE = Path.of("todos.csv"); // ★変更 前の保存先（todos.csv）です。今は、初めての起動でDBへ移すときだけ読みます。
    static final Path DB_FILE = Path.of("todos.db"); // ★追加 SQLiteのデータベースファイル（todos.db）の場所です。起動したフォルダの中に作られます。
    static Connection conn; // ★追加 データベースとつながっている線です。起動時に1本つないで、ずっと使い回します。

    static void openDb() throws IOException, SQLException { // ★追加 データベースにつなぎ、表（テーブル）を用意するメソッドです。
        boolean firstTime = !Files.exists(DB_FILE); // ★追加 つなぐ前に、todos.dbがまだ無い（＝初めての起動）かを覚えておきます。
        conn = DriverManager.getConnection("jdbc:sqlite:" + DB_FILE); // ★追加 「jdbc:sqlite:ファイル名」でSQLiteにつなぎます。ファイルが無ければこのとき作られます（中身は消しません）。
        try (PreparedStatement ps = conn.prepareStatement(
                "CREATE TABLE IF NOT EXISTS todos (id INTEGER PRIMARY KEY, done INTEGER NOT NULL, title TEXT NOT NULL)")) { // ★追加 todos表が無いときだけ作ります。IF NOT EXISTSなので、すでにあれば何もしません（データは消えません）。
            ps.executeUpdate(); // ★追加 上のSQLを実行します。
        } // ★追加 tryの( )に書いたものは、ここで自動で片付け（close）られます。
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

    static int lastDeletedId = 0; // ★追加 最後に削除したTodoの番号を覚えておく場所です。「元に戻す」ボタンで、どれを戻すかに使います。0は「まだ何も削除していない」という意味です。

    public static void main(String[] args) throws Exception { // main（実行の入口）です。throws Exceptionは例外（実行中の問題）を呼び出し元に伝える指定です。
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
        server.start(); // サーバーを起動して、アクセスを待ち始めます。
        System.out.println("サーバー起動: http://localhost:8080 （止めるときは Ctrl+C）"); // ターミナル（コマンドを入力する画面）に起動メッセージを表示します。
    } // mainはここまでです。サーバーは待ち受けを続けます。
} // Appクラスはここまでです。

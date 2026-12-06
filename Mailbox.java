import java.io.BufferedInputStream; // ★秘書 BufferedInputStream（受け取ったデータをまとめて読む道具）を使えるようにします。
import java.io.ByteArrayOutputStream; // ★秘書 ByteArrayOutputStream（バイトをためていく入れ物）を使えるようにします。
import java.io.EOFException; // ★秘書 EOFException（相手が途中で切ったときの問題）を使えるようにします。
import java.io.IOException; // ★秘書 IOException（通信や読み書きで起きる問題）を使えるようにします。
import java.io.InputStream; // ★秘書 InputStream（受け取る側の通り道）を使えるようにします。
import java.io.OutputStream; // ★秘書 OutputStream（送る側の通り道）を使えるようにします。
import java.net.Socket; // ★秘書 Socket（相手のサーバーとつながる線）を使えるようにします。
import java.nio.charset.Charset; // ★秘書 Charset（UTF-8やISO-2022-JPなど、文字の表し方）を使えるようにします。
import java.nio.charset.StandardCharsets; // ★秘書 よく使う文字の表し方をまとめたものを使えるようにします。
import java.time.LocalDate; // ★秘書 LocalDate（日付）を使えるようにします。
import java.time.ZoneId; // ★秘書 ZoneId（日本時間などの時間帯）を使えるようにします。
import java.time.ZonedDateTime; // ★秘書 ZonedDateTime（時間帯つきの日時）を使えるようにします。
import java.time.format.DateTimeFormatter; // ★秘書 DateTimeFormatter（日付を文字にしたり、文字から読んだりする道具）を使えるようにします。
import java.util.ArrayList; // ★秘書 ArrayList（Listの作り方のひとつ）を使えるようにします。
import java.util.Base64; // ★秘書 Base64（メールでよく使われる、文字を英数字に置きかえる方式）を戻す道具を使えるようにします。
import java.util.HashMap; // ★秘書 HashMap（名前と値の組をしまう入れ物）を使えるようにします。
import java.util.List; // ★秘書 List（順番つきの入れ物）を使えるようにします。
import java.util.Locale; // ★秘書 Locale（英語の月名などを使うための言語の指定）を使えるようにします。
import java.util.Map; // ★秘書 Map（名前と値の組の入れ物）を使えるようにします。
import java.util.regex.Matcher; // ★秘書 Matcher（決まった形の文字を探した結果）を使えるようにします。
import java.util.regex.Pattern; // ★秘書 Pattern（探したい文字の形）を使えるようにします。
import javax.net.ssl.SSLSocketFactory; // ★秘書 SSLSocketFactory（暗号化した線を作る道具）を使えるようにします。Gmailとは必ず暗号化してつなぎます。

class Mail { // ★秘書 メール1通分の部品の設計図です。
    final String subject; // ★秘書 件名です。
    final String from; // ★秘書 差出人です。
    final LocalDate received; // ★秘書 受け取った日です。
    final String text; // ★秘書 本文（文字だけにしたもの）です。

    Mail(String subject, String from, LocalDate received, String text) { // ★秘書 newのときに4つの値を受け取ります。
        this.subject = subject; // ★秘書 件名を入れます。
        this.from = from; // ★秘書 差出人を入れます。
        this.received = received; // ★秘書 受け取った日を入れます。
        this.text = text; // ★秘書 本文を入れます。
    } // ★秘書
} // ★秘書 Mailクラスはここまでです。

class Mailbox implements AutoCloseable { // ★秘書 IMAP（メールを読むための決まり）でメールサーバーと話す部品です。ライブラリを使わず、素のJavaで書いています。AutoCloseableを付けると、try( )で使い終わったときに自動でcloseが呼ばれます。
    private final Socket socket; // ★秘書 サーバーとつながっている線です。
    private final InputStream in; // ★秘書 サーバーから受け取る通り道です。
    private final OutputStream out; // ★秘書 サーバーへ送る通り道です。
    private int tagNo = 0; // ★秘書 命令に付ける番号（A1、A2…）のもとです。IMAPでは、どの命令への返事かを番号で見分けます。

    Mailbox(String host, int port, boolean ssl) throws IOException { // ★秘書 サーバーにつなぐコンストラクタです。
        socket = ssl ? SSLSocketFactory.getDefault().createSocket(host, port) : new Socket(host, port); // ★秘書 sslがtrueなら暗号化した線で、falseなら（テスト用）ふつうの線でつなぎます。
        socket.setSoTimeout(30000); // ★秘書 返事を30秒待っても来なければ、問題として止めます。
        in = new BufferedInputStream(socket.getInputStream()); // ★秘書 受け取る通り道を用意します。
        out = socket.getOutputStream(); // ★秘書 送る通り道を用意します。
        readLine(); // ★秘書 つないだ直後のあいさつ（* OK …）を読み捨てます。
    } // ★秘書

    private String readLine() throws IOException { // ★秘書 サーバーからの返事を1行読むメソッドです。バイトを1つずつそのまま文字にします（ISO-8859-1）。
        ByteArrayOutputStream buf = new ByteArrayOutputStream(); // ★秘書 1行分のバイトをためる入れ物です。
        int b; // ★秘書 読んだ1バイトを入れる変数です。
        while ((b = in.read()) != -1) { // ★秘書 1バイトずつ読みます。-1は「もう何もない（切れた）」という意味です。
            if (b == '\n') { // ★秘書 改行が来たら、
                break; // ★秘書 1行はここまでです。
            } // ★秘書
            if (b != '\r') { // ★秘書 復帰（CR）以外なら、
                buf.write(b); // ★秘書 入れ物にためます。
            } // ★秘書
        } // ★秘書
        if (b == -1 && buf.size() == 0) { // ★秘書 何も読めないまま切れたら、
            throw new EOFException("メールサーバーとの接続が切れました"); // ★秘書 問題として知らせます。
        } // ★秘書
        return buf.toString(StandardCharsets.ISO_8859_1); // ★秘書 ためたバイトを、1バイト＝1文字のまま文字列にして返します。
    } // ★秘書

    private List<String> command(String cmd) throws IOException { // ★秘書 命令を1つ送り、返事の行を全部受け取って返すメソッドです。断られたら問題として知らせます。
        String tag = "A" + (++tagNo); // ★秘書 この命令の番号（例：A3）です。
        out.write((tag + " " + cmd + "\r\n").getBytes(StandardCharsets.UTF_8)); // ★秘書 「番号 命令」を送ります。IMAPの行の終わりは\r\nです。
        out.flush(); // ★秘書 ためずに、すぐ送ります。
        List<String> lines = new ArrayList<>(); // ★秘書 返事の行をためる入れ物です。
        while (true) { // ★秘書 自分の番号の返事が来るまでくり返します。
            String line = readLine(); // ★秘書 1行読みます。
            if (line.startsWith(tag + " ")) { // ★秘書 自分の番号で始まる行は、命令の結果です。
                if (!line.startsWith(tag + " OK")) { // ★秘書 OKでなければ（NOやBADなら）、
                    String name = cmd.split(" ")[0]; // ★秘書 命令の名前だけを取り出します（LOGINのときにパスワードを画面に出さないためです）。
                    throw new IOException(name + " が断られました：" + line.substring(tag.length()).strip()); // ★秘書 問題として知らせます。
                } // ★秘書
                return lines; // ★秘書 OKなら、ためた返事を返します。
            } // ★秘書
            lines.add(line); // ★秘書 自分の番号でない行（* で始まる途中の返事）はためておきます。
        } // ★秘書
    } // ★秘書

    private static String quote(String s) { // ★秘書 文字を "〜" で囲むメソッドです。中の " と \ には \ を付けます。
        return "\"" + s.replace("\\", "\\\\").replace("\"", "\\\"") + "\""; // ★秘書 囲んだ文字を返します。
    } // ★秘書

    void login(String user, String password) throws IOException { // ★秘書 ログインするメソッドです。パスワードはどこにも記録しません。
        command("LOGIN " + quote(user) + " " + quote(password)); // ★秘書 LOGIN命令を送ります。
    } // ★秘書

    void selectInbox() throws IOException { // ★秘書 受信箱を開くメソッドです。
        command("SELECT INBOX"); // ★秘書 SELECT命令で受信箱を選びます。
    } // ★秘書

    List<Long> searchRecent(boolean gmail, int days) throws IOException { // ★秘書 最近のメールの番号（UID）を探して返すメソッドです。
        String cmd; // ★秘書 送る命令です。
        if (gmail) { // ★秘書 相手がGmailなら、
            cmd = "UID SEARCH X-GM-RAW " + quote("newer_than:" + days + "d -category:promotions -category:social"); // ★秘書 Gmailの検索の書き方で、宣伝とSNSのタブを除いて探します。
        } else { // ★秘書 Gmail以外（テスト用のサーバーなど）なら、
            String since = LocalDate.now().minusDays(days).format(DateTimeFormatter.ofPattern("d-MMM-yyyy", Locale.ENGLISH)); // ★秘書 「3-Dec-2026」の形の日付を作ります。
            cmd = "UID SEARCH SINCE " + since; // ★秘書 その日以降のメールを探す、ふつうのIMAPの命令です。
        } // ★秘書
        List<Long> uids = new ArrayList<>(); // ★秘書 見つかった番号をためる入れ物です。
        for (String line : command(cmd)) { // ★秘書 返事を1行ずつ見ます。
            if (line.startsWith("* SEARCH")) { // ★秘書 「* SEARCH 12 15 20」のような行に番号が並んでいます。
                for (String part : line.substring(8).trim().split("\\s+")) { // ★秘書 空白で区切って1つずつ見ます。
                    if (!part.isEmpty()) { // ★秘書 空でなければ、
                        uids.add(Long.parseLong(part)); // ★秘書 数にして足します。
                    } // ★秘書
                } // ★秘書
            } // ★秘書
        } // ★秘書
        return uids; // ★秘書 見つかった番号を返します（古い順です）。
    } // ★秘書

    byte[] fetch(long uid) throws IOException { // ★秘書 番号（UID）のメールを1通まるごと受け取るメソッドです。BODY.PEEKなので、メールは「既読」になりません。
        String tag = "A" + (++tagNo); // ★秘書 この命令の番号です。
        out.write((tag + " UID FETCH " + uid + " (BODY.PEEK[])\r\n").getBytes(StandardCharsets.US_ASCII)); // ★秘書 FETCH命令を送ります。
        out.flush(); // ★秘書 すぐ送ります。
        byte[] message = null; // ★秘書 受け取ったメールを入れる場所です。
        Pattern literal = Pattern.compile("\\{(\\d+)\\}$"); // ★秘書 「{1234}」で終わる行は、次に1234バイトのデータが来るという合図です。
        while (true) { // ★秘書 自分の番号の返事が来るまでくり返します。
            String line = readLine(); // ★秘書 1行読みます。
            Matcher m = literal.matcher(line); // ★秘書 合図の形かどうか調べます。
            if (m.find()) { // ★秘書 合図なら、
                message = in.readNBytes(Integer.parseInt(m.group(1))); // ★秘書 書かれたバイト数だけ、ちょうど読みます。これがメール1通分です。
            } else if (line.startsWith(tag + " ")) { // ★秘書 自分の番号の行（結果）なら、
                if (!line.startsWith(tag + " OK") || message == null) { // ★秘書 OKでないか、メールが来ていなければ、
                    throw new IOException("メールを受け取れませんでした（UID " + uid + "）"); // ★秘書 問題として知らせます。
                } // ★秘書
                return message; // ★秘書 受け取ったメールを返します。
            } // ★秘書
        } // ★秘書
    } // ★秘書

    @Override // ★秘書 AutoCloseableのcloseを、ここで決めます。
    public void close() { // ★秘書 ログアウトして線を切るメソッドです。
        try { // ★秘書 切るときの問題は気にしないので試すだけにします。
            command("LOGOUT"); // ★秘書 LOGOUT命令を送ります。
        } catch (IOException e) { // ★秘書 失敗しても、
            // ★秘書 何もしません（どのみち線を切るためです）。
        } // ★秘書
        try { // ★秘書
            socket.close(); // ★秘書 線を切ります。
        } catch (IOException e) { // ★秘書
            // ★秘書 何もしません。
        } // ★秘書
    } // ★秘書

    // ===== ここから メールの中身を読み解く部分（MIME） =====

    static Mail parse(byte[] raw) { // ★秘書 受け取ったメール1通（バイトの並び）から、件名・差出人・日付・本文を取り出すメソッドです。
        String s = new String(raw, StandardCharsets.ISO_8859_1).replace("\r\n", "\n"); // ★秘書 1バイト＝1文字のまま文字列にして、改行を\nにそろえます。
        String[] hb = splitHeader(s); // ★秘書 見出し（ヘッダー）と本文に分けます。
        Map<String, String> h = headers(hb[0]); // ★秘書 見出しを「名前→値」の組にします。
        String subject = decodeWords(h.getOrDefault("subject", "")); // ★秘書 件名を、読める日本語に戻します。
        String from = decodeWords(h.getOrDefault("from", "")); // ★秘書 差出人を、読める日本語に戻します。
        LocalDate received = parseDate(h.getOrDefault("date", "")); // ★秘書 日付を読みます。
        String text = bodyText(h, hb[1]); // ★秘書 本文を、文字だけにして取り出します。
        return new Mail(subject, from, received, text); // ★秘書 1通分の部品にして返します。
    } // ★秘書

    static String[] splitHeader(String s) { // ★秘書 最初の空行で、見出しと本文の2つに分けるメソッドです。
        int i = s.indexOf("\n\n"); // ★秘書 最初の空行の位置です。
        if (i < 0) { // ★秘書 空行がなければ、
            return new String[] {s, ""}; // ★秘書 全部を見出しとします。
        } // ★秘書
        return new String[] {s.substring(0, i), s.substring(i + 2)}; // ★秘書 空行の前が見出し、後ろが本文です。
    } // ★秘書

    static Map<String, String> headers(String head) { // ★秘書 見出しを「名前（小文字）→値」の組にするメソッドです。
        Map<String, String> map = new HashMap<>(); // ★秘書 組をしまう入れ物です。
        String unfolded = head.replaceAll("\n[ \t]+", " "); // ★秘書 長い見出しは、行頭の空白で次の行に続いているので、1行につなげます。
        for (String line : unfolded.split("\n")) { // ★秘書 1行ずつ見ます。
            int colon = line.indexOf(':'); // ★秘書 「名前: 値」の「:」の位置です。
            if (colon > 0) { // ★秘書 「:」があれば、
                String name = line.substring(0, colon).trim().toLowerCase(Locale.ROOT); // ★秘書 名前を小文字にします。
                map.putIfAbsent(name, line.substring(colon + 1).trim()); // ★秘書 同じ名前が2回出てきたら、最初のものを使います。
            } // ★秘書
        } // ★秘書
        return map; // ★秘書 組を返します。
    } // ★秘書

    static String param(String value, String name) { // ★秘書 「text/plain; charset=UTF-8」のような値から、charsetなどの中身を取り出すメソッドです。
        Matcher m = Pattern.compile(name + "\\s*=\\s*\"?([^\";]+)\"?", Pattern.CASE_INSENSITIVE).matcher(value); // ★秘書 「名前=値」の形を探します。大文字・小文字は区別しません。
        return m.find() ? m.group(1).trim() : ""; // ★秘書 見つかれば値を、なければ空を返します。
    } // ★秘書

    static Charset charset(String name) { // ★秘書 文字の表し方の名前から、Charsetを作るメソッドです。知らない名前ならUTF-8にします。
        try { // ★秘書
            return name.isEmpty() ? StandardCharsets.UTF_8 : Charset.forName(name); // ★秘書 名前が空ならUTF-8、あればその表し方です。
        } catch (RuntimeException e) { // ★秘書 知らない名前なら、
            return StandardCharsets.UTF_8; // ★秘書 UTF-8にします。
        } // ★秘書
    } // ★秘書

    static String decodeWords(String value) { // ★秘書 「=?ISO-2022-JP?B?…?=」の形で書かれた見出しを、読める日本語に戻すメソッドです。
        value = value.replaceAll("\\?=\\s+=\\?", "?==?"); // ★秘書 続けて並んだ部品の間の空白は、取り除く決まりです。
        Matcher m = Pattern.compile("=\\?([^?]+)\\?([BbQq])\\?([^?]*)\\?=").matcher(value); // ★秘書 「=?表し方?B か Q?中身?=」の形を探します。
        StringBuilder sb = new StringBuilder(); // ★秘書 戻した文字をためる入れ物です。
        int last = 0; // ★秘書 前に読み終えた位置です。
        while (m.find()) { // ★秘書 形が見つかるたびに、
            sb.append(raw8bit(value.substring(last, m.start()))); // ★秘書 形の前のふつうの部分を足します。
            byte[] bytes = m.group(2).equalsIgnoreCase("B") // ★秘書 Bなら
                    ? Base64.getMimeDecoder().decode(m.group(3)) // ★秘書 Base64を戻し、
                    : quotedPrintable(m.group(3).replace('_', ' '), true); // ★秘書 Qなら「=E3」の形を戻します（Qでは_が空白です）。
            sb.append(new String(bytes, charset(m.group(1)))); // ★秘書 書かれた表し方で文字に戻して足します。
            last = m.end(); // ★秘書 読み終えた位置を進めます。
        } // ★秘書
        sb.append(raw8bit(value.substring(last))); // ★秘書 残りのふつうの部分を足します。
        return sb.toString().strip(); // ★秘書 前後の空白を取って返します。
    } // ★秘書

    static String raw8bit(String s) { // ★秘書 見出しにUTF-8がそのまま書かれていたときのために、1バイト＝1文字の文字列をUTF-8として読み直すメソッドです。
        return new String(s.getBytes(StandardCharsets.ISO_8859_1), StandardCharsets.UTF_8); // ★秘書 バイトに戻してから、UTF-8として文字にします。
    } // ★秘書

    static byte[] quotedPrintable(String s, boolean header) { // ★秘書 「=E3=81=82」の形（quoted-printable）を、元のバイトに戻すメソッドです。
        ByteArrayOutputStream out = new ByteArrayOutputStream(); // ★秘書 戻したバイトをためる入れ物です。
        for (int i = 0; i < s.length(); i++) { // ★秘書 1文字ずつ見ます。
            char c = s.charAt(i); // ★秘書 今見ている文字です。
            if (c == '=' && i + 1 < s.length() && s.charAt(i + 1) == '\n' && !header) { // ★秘書 行末の「=」は、次の行に続くという印なので、
                i++; // ★秘書 改行ごと読み飛ばします。
            } else if (c == '=' && i + 2 < s.length() && isHex(s.charAt(i + 1)) && isHex(s.charAt(i + 2))) { // ★秘書 「=」のあとに16進2桁が続いたら、
                out.write(Integer.parseInt(s.substring(i + 1, i + 3), 16)); // ★秘書 その2桁を1バイトに戻します。
                i += 2; // ★秘書 2桁分進めます。
            } else { // ★秘書 ふつうの文字なら、
                out.write((byte) c); // ★秘書 そのまま1バイトとして足します。
            } // ★秘書
        } // ★秘書
        return out.toByteArray(); // ★秘書 戻したバイトを返します。
    } // ★秘書

    static boolean isHex(char c) { // ★秘書 16進の数字（0〜9、A〜F）かどうかを調べるメソッドです。
        return Character.digit(c, 16) >= 0; // ★秘書 16進として読めればtrueです。
    } // ★秘書

    static LocalDate parseDate(String value) { // ★秘書 「Thu, 3 Dec 2026 20:31:16 +0900」の形の日付を、日本時間の日付にするメソッドです。
        try { // ★秘書 読めないこともあるので試します。
            String cleaned = value.replaceAll("\\s*\\(.*\\)\\s*$", "").trim(); // ★秘書 最後の「(JST)」のような飾りを取り除きます。
            return ZonedDateTime.parse(cleaned, DateTimeFormatter.RFC_1123_DATE_TIME).withZoneSameInstant(ZoneId.systemDefault()).toLocalDate(); // ★秘書 日時として読み、Macの時間帯（日本時間）の日付にします。
        } catch (RuntimeException e) { // ★秘書 読めなかったら、
            return LocalDate.now(); // ★秘書 今日の日付にします。
        } // ★秘書
    } // ★秘書

    static String bodyText(Map<String, String> h, String body) { // ★秘書 本文を、文字だけにして取り出すメソッドです。いくつかの部品に分かれたメールにも対応します。
        String type = h.getOrDefault("content-type", "text/plain").toLowerCase(Locale.ROOT); // ★秘書 本文の種類です（書いていなければtext/plainです）。
        if (type.startsWith("multipart/")) { // ★秘書 いくつかの部品に分かれたメールなら、
            String boundary = param(h.getOrDefault("content-type", ""), "boundary"); // ★秘書 部品の区切りの印を取り出します。
            String plain = null; // ★秘書 見つかった文字だけの部品です。
            String html = null; // ★秘書 見つかったHTMLの部品です。
            for (String part : ("\n" + body).split("\n--" + Pattern.quote(boundary))) { // ★秘書 区切りの印（行頭の「--印」）で部品に分けます。先頭に改行を足すのは、本文がいきなり印で始まるときにも分けられるようにするためです。
                if (part.startsWith("--")) { // ★秘書 「--」で始まるのは最後の印（--印--）の残りなので、
                    continue; // ★秘書 飛ばします。
                } // ★秘書
                String[] hb = splitHeader(part.replaceFirst("^[ \t]*\n", "")); // ★秘書 印の行の残りの改行を取ってから、部品の見出しと中身に分けます。
                Map<String, String> ph = headers(hb[0]); // ★秘書 部品の見出しです。
                String ptype = ph.getOrDefault("content-type", "text/plain").toLowerCase(Locale.ROOT); // ★秘書 部品の種類です。
                if (ph.isEmpty()) { // ★秘書 見出しのない部品（区切りの前の前置き）は、
                    continue; // ★秘書 飛ばします。
                } // ★秘書
                String text = bodyText(ph, hb[1]); // ★秘書 部品の中身を、同じやり方で文字にします（部品の中にさらに部品があっても読めます）。
                if (ptype.startsWith("text/plain") && plain == null) { // ★秘書 最初の文字だけの部品を、
                    plain = text; // ★秘書 覚えておきます。
                } else if (html == null && !text.isEmpty()) { // ★秘書 それ以外で中身があるものを、
                    html = text; // ★秘書 覚えておきます。
                } // ★秘書
            } // ★秘書
            return plain != null ? plain : (html != null ? html : ""); // ★秘書 文字だけの部品があればそれを、なければHTMLを文字にしたものを返します。
        } // ★秘書
        if (!type.startsWith("text/")) { // ★秘書 文字でない部品（画像や添付ファイル）は、
            return ""; // ★秘書 読みません。
        } // ★秘書
        String encoding = h.getOrDefault("content-transfer-encoding", "").toLowerCase(Locale.ROOT); // ★秘書 中身の包み方（base64など）です。
        byte[] bytes; // ★秘書 包みをほどいたバイトです。
        if (encoding.contains("base64")) { // ★秘書 base64なら、
            bytes = Base64.getMimeDecoder().decode(body.replaceAll("[^A-Za-z0-9+/=]", "")); // ★秘書 余計な文字を除いて戻します。
        } else if (encoding.contains("quoted-printable")) { // ★秘書 quoted-printableなら、
            bytes = quotedPrintable(body, false); // ★秘書 「=E3」の形を戻します。
        } else { // ★秘書 包んでいなければ、
            bytes = body.getBytes(StandardCharsets.ISO_8859_1); // ★秘書 そのままバイトに戻します。
        } // ★秘書
        String text = new String(bytes, charset(param(h.getOrDefault("content-type", ""), "charset"))); // ★秘書 書かれた表し方（ISO-2022-JPなど）で文字にします。
        if (type.startsWith("text/html")) { // ★秘書 HTMLなら、
            text = stripHtml(text); // ★秘書 タグを取り除いて文字だけにします。
        } // ★秘書
        return text.replaceAll("\n{3,}", "\n\n").strip(); // ★秘書 3つ以上続く空行を1つにまとめて返します。
    } // ★秘書

    static String stripHtml(String html) { // ★秘書 HTMLからタグを取り除いて、文字だけにするメソッドです。
        return html.replaceAll("(?is)<(style|script)[^>]*>.*?</\\1>", "") // ★秘書 見た目の設定やプログラムの部分は、中身ごと消します。
                .replaceAll("(?i)<br\\s*/?>|</p>|</div>|</tr>|</li>", "\n") // ★秘書 改行や段落の終わりは、改行にします。
                .replaceAll("<[^>]+>", "") // ★秘書 残りのタグを消します。
                .replace("&nbsp;", " ").replace("&lt;", "<").replace("&gt;", ">").replace("&quot;", "\"").replace("&#39;", "'").replace("&amp;", "&") // ★秘書 よく出る記号の書き方を元に戻します（&amp;は最後に戻します）。
                .replaceAll("[ \t]+\n", "\n"); // ★秘書 行末の空白を消します。
    } // ★秘書
} // ★秘書 Mailboxクラスはここまでです。

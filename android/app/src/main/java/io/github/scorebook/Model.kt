package io.github.scorebook

import android.content.Context
import android.util.Base64
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.coroutines.CancellableContinuation
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import org.json.JSONObject
import org.json.JSONTokener
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.util.Locale
import java.util.UUID

const val APP_VERSION = "1.4.0-dev.12"
const val UPDATE_REPO = "katiusu/scorebook"
val TYPES = listOf("模考", "月考", "期中", "期末", "周测", "小测", "其他")
val COLORS = listOf("#e8873a", "#4f7cff", "#9b6bff", "#0ea5a4", "#ef5b7a", "#1faa6b", "#d97706", "#0891b2", "#db2777", "#64748b")
val ACCENTS = listOf("purple", "blue", "green", "orange", "pink")

data class Subject(
    val id: String,
    val name: String,
    val full: Double = 100.0,
    val color: String = "#4f7cff",
    val scaled: Boolean = false,
    val counted: Boolean = true,
    val updatedAt: Long = 0
)

data class Exam(
    val id: String,
    val date: String,
    val name: String,
    val type: String,
    val mode: String = "full",
    val partial: Boolean = false,
    val scores: Map<String, Double> = emptyMap(),
    val ranks: Map<String, Int> = emptyMap(),
    val subjectRanks: Map<String, Map<String, Int>> = emptyMap(),
    val note: String = "",
    val createdAt: Long = 0,
    val updatedAt: Long = 0
)

data class Settings(
    var targetTotal: Double? = null,
    var targets: Map<String, Double> = emptyMap(),
    var theme: String = "auto",
    var updatedAt: Long = 0
)

data class AppState(
    var version: Int = 1,
    var subjects: List<Subject> = defaultSubjects(),
    var exams: List<Exam> = emptyList(),
    var settings: Settings = Settings(),
    var tombstones: Map<String, Long> = emptyMap(),
    var updatedAt: Long = 0
)

fun defaultSubjects(): List<Subject> = listOf(
    Subject("cn", "语文", 150.0, "#e8873a"),
    Subject("ma", "数学", 150.0, "#4f7cff"),
    Subject("en", "英语", 150.0, "#9b6bff"),
    Subject("ph", "物理", 100.0, "#0ea5a4"),
    Subject("ch", "化学", 100.0, "#ef5b7a"),
    Subject("ge", "地理", 100.0, "#1faa6b")
)

fun uid(prefix: String): String = prefix + "_" + UUID.randomUUID().toString().replace("-", "").take(10)
fun today(): String = java.text.SimpleDateFormat("yyyyMMdd", Locale.US).format(java.util.Date())
fun normalizeDate(raw: String): String {
    val s = raw.trim()
    if (Regex("^\\d{8}$").matches(s)) return s
    val m = Regex("^(\\d{4})[-/.](\\d{1,2})[-/.](\\d{1,2})$").find(s)
    if (m != null) {
        val y = m.groupValues[1]
        val mo = m.groupValues[2].padStart(2, '0')
        val d = m.groupValues[3].padStart(2, '0')
        return y + mo + d
    }
    val digits = s.filter { it.isDigit() }
    return if (digits.length == 8) digits else s
}
fun fmtNum(v: Double): String = if (v == Math.floor(v)) v.toInt().toString() else String.format(Locale.US, "%.1f", v)

fun Subject.toJson(): JSONObject = JSONObject()
    .put("id", id).put("name", name).put("full", full).put("color", color)
    .put("scaled", scaled).put("counted", counted).put("updatedAt", updatedAt)

fun Exam.toJson(): JSONObject = JSONObject()
    .put("id", id).put("date", date).put("name", name).put("type", type)
    .put("mode", mode).put("partial", partial)
    .put("scores", JSONObject().apply { for ((k, v) in scores) put(k, v) })
    .put("ranks", JSONObject().apply { for ((k, v) in ranks) put(k, v) })
    .put("subjectRanks", JSONObject().apply {
        for ((sid, m) in subjectRanks) put(sid, JSONObject().apply { for ((k, v) in m) put(k, v) })
    })
    .put("note", note).put("createdAt", createdAt).put("updatedAt", updatedAt)

fun Settings.toJson(): JSONObject = JSONObject()
    .put("targetTotal", targetTotal ?: JSONObject.NULL)
    .put("targets", JSONObject().apply { for ((k, v) in targets) put(k, v) })
    .put("theme", theme).put("updatedAt", updatedAt)

fun AppState.toJson(): String = JSONObject()
    .put("version", version)
    .put("subjects", org.json.JSONArray().apply { for (s in subjects) put(s.toJson()) })
    .put("exams", org.json.JSONArray().apply { for (e in exams) put(e.toJson()) })
    .put("settings", settings.toJson())
    .put("tombstones", JSONObject().apply { for ((k, v) in tombstones) put(k, v) })
    .put("updatedAt", updatedAt)
    .toString(1)

private fun parseSubject(o: JSONObject?): Subject? {
    if (o == null) return null
    val id = o.optString("id", "").ifEmpty { uid("s") }
    val full = o.optDouble("full", 100.0).let { if (it.isNaN() || it <= 0.0) 100.0 else it }
    return Subject(
        id = id,
        name = o.optString("name", "").ifEmpty { "科目" },
        full = full,
        color = o.optString("color", "#4f7cff").ifEmpty { "#4f7cff" },
        scaled = o.optBoolean("scaled", false),
        counted = o.optBoolean("counted", true),
        updatedAt = o.optLong("updatedAt", 0L)
    )
}

private fun parseExam(o: JSONObject?): Exam? {
    if (o == null) return null
    val id = o.optString("id", "")
    if (id.isEmpty()) return null
    val scores = mutableMapOf<String, Double>()
    o.optJSONObject("scores")?.let { s ->
        for (k in s.keys()) {
            val v = s.optDouble(k, Double.NaN)
            if (!v.isNaN()) scores[k] = v
        }
    }
    val ranks = mutableMapOf<String, Int>()
    o.optJSONObject("ranks")?.let { r ->
        for (k in r.keys()) {
            val v = r.optInt(k, -1)
            if (v > 0) ranks[k] = v
        }
    }
    val subjectRanks = mutableMapOf<String, Map<String, Int>>()
    val srObj = o.optJSONObject("subjectRanks")
    if (srObj != null) {
        for (sid in srObj.keys()) {
            val inner = srObj.optJSONObject(sid)
            if (inner == null) continue
            val m = mutableMapOf<String, Int>()
            for (k in inner.keys()) {
                val v = inner.optInt(k, -1)
                if (v > 0) m[k] = v
            }
            if (m.isNotEmpty()) subjectRanks[sid] = m
        }
    }
    return Exam(
        id = id,
        date = normalizeDate(o.optString("date", today())),
        name = o.optString("name", "考试"),
        type = o.optString("type", "模考"),
        mode = o.optString("mode", "full"),
        partial = o.optBoolean("partial", o.optString("mode", "full") == "single"),
        scores = scores,
        ranks = ranks,
        subjectRanks = subjectRanks,
        note = o.optString("note", ""),
        createdAt = o.optLong("createdAt", 0L),
        updatedAt = o.optLong("updatedAt", 0L)
    )
}

data class ExamDraft(
    val name: String = "",
    val date: String = today(),
    val type: String = "模考",
    val mode: String = "full",
    val note: String = "",
    val ranks: Map<String, Int> = emptyMap(),
    val scores: Map<String, Double> = emptyMap(),
    val subjectRanks: Map<String, Map<String, Int>> = emptyMap()
)

// 解析剪贴板中的 AI 代填 JSON：成功返回 (草稿, null)，失败返回 (null, 中文错误信息)。
// scores / subjectRanks 的键按科目 id 或 name（trim、忽略大小写）解析，结果统一用科目 id 作键。
fun parseExamDraft(text: String, subjects: List<Subject>): Pair<ExamDraft?, String?> {
    var raw = text.trim()
    if (raw.isEmpty()) return null to "剪贴板内容为空"
    // 容忍 AI 输出里的 Markdown 代码围栏或前后解释：只取第一个 { 到最后一个 } 之间的部分。
    val braceStart = raw.indexOf('{')
    val braceEnd = raw.lastIndexOf('}')
    if (braceStart >= 0 && braceEnd > braceStart) raw = raw.substring(braceStart, braceEnd + 1)
    val any = try {
        JSONTokener(raw).nextValue()
    } catch (e: Exception) {
        return null to "内容不是有效的 JSON"
    }
    if (any !is JSONObject) return null to "JSON 顶层必须是对象"
    val o = any

    val byKey = mutableMapOf<String, String>()
    for (s in subjects) {
        val nameKey = s.name.trim().lowercase(Locale.ROOT)
        if (nameKey.isNotEmpty()) byKey[nameKey] = s.id
        val idKey = s.id.trim().lowercase(Locale.ROOT)
        if (idKey.isNotEmpty()) byKey[idKey] = s.id
    }
    fun resolve(key: String): String? {
        val k = key.trim().lowercase(Locale.ROOT)
        return if (k.isEmpty()) null else byKey[k]
    }
    fun unknownMsg(key: String): String = if (key.trim().isEmpty()) "科目名不能为空" else "未知科目：" + key.trim()

    // 读取 {class, grade}：非数字报错，非正数或非整数的值忽略。
    fun readRanks(obj: JSONObject): Pair<Map<String, Int>?, String?> {
        val out = mutableMapOf<String, Int>()
        for (k in obj.keys()) {
            if (k != "class" && k != "grade") continue
            val v = obj.opt(k)
            if (v !is Number) return null to "排名必须是数字"
            val d = v.toDouble()
            if (d > 0.0 && d == Math.floor(d) && d <= Int.MAX_VALUE.toDouble()) out[k] = d.toInt()
        }
        return out to null
    }

    val scores = mutableMapOf<String, Double>()
    val scoresObj = o.opt("scores")
    if (scoresObj != null && scoresObj != JSONObject.NULL) {
        if (scoresObj !is JSONObject) return null to "scores 必须是对象"
        for (k in scoresObj.keys()) {
            val v = scoresObj.opt(k)
            if (v !is Number) return null to "分数必须是数字"
            val id = resolve(k) ?: return null to unknownMsg(k)
            scores[id] = v.toDouble()
        }
    }
    if (scores.isEmpty()) return null to "没有可识别的成绩"

    val ranks = mutableMapOf<String, Int>()
    val ranksObj = o.opt("ranks")
    if (ranksObj != null && ranksObj != JSONObject.NULL) {
        if (ranksObj !is JSONObject) return null to "ranks 必须是对象"
        val (r, err) = readRanks(ranksObj)
        if (err != null || r == null) return null to (err ?: "排名格式不正确")
        ranks.putAll(r)
    }

    val subjectRanks = mutableMapOf<String, Map<String, Int>>()
    val srObj = o.opt("subjectRanks")
    if (srObj != null && srObj != JSONObject.NULL) {
        if (srObj !is JSONObject) return null to "subjectRanks 必须是对象"
        for (k in srObj.keys()) {
            val id = resolve(k) ?: return null to unknownMsg(k)
            val inner = srObj.opt(k)
            if (inner !is JSONObject) return null to "科目排名必须是对象"
            val (r, err) = readRanks(inner)
            if (err != null || r == null) return null to (err ?: "排名格式不正确")
            if (r.isNotEmpty()) subjectRanks[id] = r
        }
    }

    val rawDate = o.optString("date", "").trim()
    val typeRaw = o.optString("type", "").trim()
    val modeRaw = o.optString("mode", "full").trim().lowercase(Locale.ROOT)
    val mode = if (modeRaw == "single") "single" else "full"
    if (mode == "single") {
        if (ranks.isNotEmpty()) return null to "单科模式只需填写单科排名（subjectRanks），请让 AI 按最新标准重新生成"
        if (scores.size > 1 || subjectRanks.size > 1) return null to "单科模式只能包含一个科目，请让 AI 按最新标准重新生成"
        if (subjectRanks.isNotEmpty() && !subjectRanks.containsKey(scores.keys.first())) {
            return null to "单科模式的分数与排名必须是同一科目，请让 AI 按最新标准重新生成"
        }
    }
    return ExamDraft(
        name = o.optString("name", "").trim().ifEmpty { "考试" },
        date = if (rawDate.isEmpty()) today() else normalizeDate(rawDate),
        type = if (typeRaw in TYPES) typeRaw else "模考",
        mode = mode,
        note = o.optString("note", ""),
        ranks = ranks,
        scores = scores,
        subjectRanks = subjectRanks
    ) to null
}

private fun parseSettings(o: JSONObject?): Settings {
    if (o == null) return Settings()
    val targetTotal = if (o.isNull("targetTotal")) null else o.optDouble("targetTotal", Double.NaN).let { if (it.isNaN() || it <= 0.0) null else it }
    val targets = mutableMapOf<String, Double>()
    o.optJSONObject("targets")?.let { t ->
        for (k in t.keys()) {
            val v = t.optDouble(k, Double.NaN)
            if (!v.isNaN() && v > 0.0) targets[k] = v
        }
    }
    return Settings(targetTotal, targets, o.optString("theme", "auto").ifEmpty { "auto" }, o.optLong("updatedAt", 0L))
}

fun parseState(text: String?): AppState? {
    if (text.isNullOrBlank()) return null
    val o = try { JSONObject(text.trim()) } catch (e: Exception) { return null }
    if (!o.has("subjects") && !o.has("exams") && !o.has("settings")) return null
    val subjects = mutableListOf<Subject>()
    o.optJSONArray("subjects")?.let { arr ->
        for (i in 0 until arr.length()) {
            parseSubject(arr.optJSONObject(i))?.let { subjects.add(it) }
        }
    }
    val exams = mutableListOf<Exam>()
    o.optJSONArray("exams")?.let { arr ->
        for (i in 0 until arr.length()) {
            parseExam(arr.optJSONObject(i))?.let { exams.add(it) }
        }
    }
    val tombstones = mutableMapOf<String, Long>()
    o.optJSONObject("tombstones")?.let { t ->
        for (k in t.keys()) tombstones[k] = t.optLong(k, 0L)
    }
    return AppState(
        version = 1,
        subjects = if (subjects.isEmpty()) defaultSubjects() else subjects,
        exams = exams.sortedWith(compareBy<Exam> { it.date }.thenBy { it.createdAt }),
        settings = parseSettings(o.optJSONObject("settings")),
        tombstones = tombstones,
        updatedAt = o.optLong("updatedAt", 0L)
    )
}

fun upsertExam(state: AppState, exam: Exam, now: Long): AppState {
    val list = state.exams.filter { it.id != exam.id } + exam.copy(updatedAt = now)
    val tomb = state.tombstones.toMutableMap().also { it.remove(exam.id) }
    return state.copy(
        exams = list.sortedWith(compareBy<Exam> { it.date }.thenBy { it.createdAt }),
        tombstones = tomb,
        updatedAt = maxOf(state.updatedAt, now)
    )
}

fun markDeleted(state: AppState, id: String, now: Long): AppState = state.copy(
    exams = state.exams.filter { it.id != id },
    tombstones = state.tombstones + (id to now),
    updatedAt = maxOf(state.updatedAt, now)
)

fun hasUserData(s: AppState): Boolean =
    s.exams.isNotEmpty() || s.settings.targetTotal != null || s.settings.targets.isNotEmpty()

fun stampImported(s: AppState, now: Long): AppState = s.copy(
    subjects = s.subjects.map { if (it.updatedAt > 0) it else it.copy(updatedAt = now) },
    exams = s.exams.map { if (it.updatedAt > 0) it else it.copy(updatedAt = if (it.createdAt > 0) it.createdAt else now, createdAt = if (it.createdAt > 0) it.createdAt else now) },
    settings = if (s.settings.updatedAt > 0) s.settings else s.settings.copy(updatedAt = now),
    updatedAt = maxOf(s.updatedAt, now)
)

data class MergeResult(val state: AppState?, val conflicts: List<String>)

fun mergeStates(local: AppState, remote: AppState): MergeResult {
    val conflicts = mutableListOf<String>()
    val exams = local.exams.associateBy { it.id }.toMutableMap()
    for ((id, r) in remote.exams.associateBy { it.id }) {
        val l = exams[id]
        if (l == null) {
            exams[id] = r
            continue
        }
        when {
            r.updatedAt > l.updatedAt -> exams[id] = r
            l.updatedAt > r.updatedAt -> {}
            r != l -> conflicts.add("考试「" + l.name + "」本地与云端内容不同且更新时间相同")
        }
    }
    val tombstones = local.tombstones.toMutableMap()
    for ((id, t) in remote.tombstones) tombstones[id] = maxOf(tombstones[id] ?: 0L, t)
    val live = exams.values.filter { e -> val t = tombstones[e.id]; t == null || e.updatedAt > t }
        .sortedWith(compareBy<Exam> { it.date }.thenBy { it.createdAt })

    val subjectsById = local.subjects.associateBy { it.id }.toMutableMap()
    for (s in remote.subjects) {
        val l = subjectsById[s.id]
        if (l == null) {
            subjectsById[s.id] = s
            continue
        }
        when {
            s.updatedAt > l.updatedAt -> subjectsById[s.id] = s
            l.updatedAt > s.updatedAt -> {}
            s != l -> conflicts.add("科目「" + l.name + "」本地与云端内容不同且更新时间相同")
        }
    }
    val order = (local.subjects.map { it.id } + remote.subjects.map { it.id }).distinct()
    val subjects = order.mapNotNull { subjectsById[it] }

    val ls = local.settings
    val rs = remote.settings
    val othersChanged = ls.targetTotal != rs.targetTotal || ls.targets != rs.targets || ls.theme != rs.theme
    val settings = when {
        rs.updatedAt > ls.updatedAt -> rs
        ls.updatedAt > rs.updatedAt -> ls
        !othersChanged -> ls
        else -> {
            conflicts.add("目标或外观设置在本地与云端不同且更新时间相同")
            ls
        }
    }
    if (conflicts.isNotEmpty()) return MergeResult(null, conflicts)
    return MergeResult(
        AppState(
            version = 1,
            subjects = if (subjects.isEmpty()) defaultSubjects() else subjects,
            exams = live,
            settings = settings,
            tombstones = tombstones,
            updatedAt = maxOf(local.updatedAt, remote.updatedAt)
        ),
        emptyList()
    )
}

fun resolveChoice(local: AppState, remote: AppState, choice: String): AppState = if (choice == "cloud") remote else local

// ---------- GitHub sync / update ----------

data class SyncCfg(
    var repo: String = "",
    var branch: String = "main",
    var path: String = "data/scorebook.json",
    var token: String = "",
    var autoPull: Boolean = false,
    var lastSyncAt: Long = 0L,
    var lastError: String = ""
)

data class RemoteFile(val exists: Boolean, val sha: String?, val state: AppState?)
data class UpdateInfo(val available: Boolean, val kind: String, val version: String, val shortCommit: String, val url: String, val title: String, val notes: String = "")

class SyncException(val code: String, override val message: String) : Exception(message)

fun parseRepo(text: String): String? {
    val t = text.trim().removeSuffix(".git").trimEnd('/')
    val m = Regex("github\\.com/([^/\\s]+)/([^/\\s]+)").find(t)
    if (m != null) return m.groupValues[1] + "/" + m.groupValues[2]
    if (Regex("^[A-Za-z0-9_.-]+/[A-Za-z0-9_.-]+$").matches(t)) return t
    return null
}

private fun enc(s: String): String = URLEncoder.encode(s, "UTF-8").replace("+", "%20")

private fun req(method: String, url: String, token: String? = null, body: String? = null, accept: String = "application/vnd.github+json"): Pair<Int, String> {
    var c: HttpURLConnection? = null
    try {
        c = URL(url).openConnection() as HttpURLConnection
        c.requestMethod = method
        c.connectTimeout = 15000
        c.readTimeout = 20000
        c.instanceFollowRedirects = true
        c.setRequestProperty("Accept", accept)
        c.setRequestProperty("User-Agent", "scorebook-android")
        c.setRequestProperty("X-GitHub-Api-Version", "2022-11-28")
        if (!token.isNullOrEmpty()) c.setRequestProperty("Authorization", "Bearer " + token)
        if (body != null) {
            c.doOutput = true
            c.setRequestProperty("Content-Type", "application/json; charset=utf-8")
            c.outputStream.use { it.write(body.toByteArray(Charsets.UTF_8)) }
        }
        val code = c.responseCode
        val stream = if (code in 200..299) c.inputStream else c.errorStream
        val text = try { stream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() } ?: "" } catch (e: Exception) { "" }
        return code to text
    } catch (e: Exception) {
        throw SyncException("NETWORK", e.message ?: "network error")
    } finally {
        c?.disconnect()
    }
}

fun getRemote(repoText: String, branch: String, path: String, token: String): RemoteFile {
    val repo = parseRepo(repoText) ?: throw SyncException("INVALID_REPO", "仓库格式应为 owner/repo")
    val p = path.trim().trimStart('/').ifEmpty { "data/scorebook.json" }
    val url = "https://api.github.com/repos/" + repo + "/contents/" + p.split("/").joinToString("/") { enc(it) } + "?ref=" + enc(branch.ifBlank { "main" })
    val (code, text) = req("GET", url, token)
    if (code == 404) return RemoteFile(false, null, null)
    if (code !in 200..299) throw SyncException("HTTP_" + code, "HTTP " + code)
    val o = try { JSONObject(text) } catch (e: Exception) { throw SyncException("INVALID_REMOTE", "云端响应无法解析") }
    if (o.optString("type") == "dir") throw SyncException("INVALID_REMOTE", "路径指向的是目录")
    val content = o.optString("content", "")
    val b64 = content.replace("\n", "").replace("\r", "").replace(" ", "")
    val decoded = try { String(Base64.decode(b64, Base64.DEFAULT), Charsets.UTF_8) } catch (e: Exception) { throw SyncException("INVALID_REMOTE", "云端内容无法解码") }
    val state = parseState(decoded) ?: throw SyncException("INVALID_REMOTE", "云端文件不是有效的备份")
    return RemoteFile(true, o.optString("sha", "").ifEmpty { null }, state)
}

fun putRemote(repoText: String, branch: String, path: String, token: String, stateText: String, sha: String?, message: String): String {
    val repo = parseRepo(repoText) ?: throw SyncException("INVALID_REPO", "仓库格式应为 owner/repo")
    val p = path.trim().trimStart('/').ifEmpty { "data/scorebook.json" }
    val url = "https://api.github.com/repos/" + repo + "/contents/" + p.split("/").joinToString("/") { enc(it) }
    val payload = JSONObject()
        .put("message", message)
        .put("content", Base64.encodeToString(stateText.toByteArray(Charsets.UTF_8), Base64.NO_WRAP))
        .put("branch", branch.ifBlank { "main" })
        .apply { if (!sha.isNullOrEmpty()) put("sha", sha) }
    val (code, text) = req("PUT", url, token, payload.toString())
    if (code !in 200..299) throw SyncException("HTTP_" + code, "HTTP " + code)
    return try { JSONObject(text).optJSONObject("content")?.optString("sha", "") ?: "" } catch (e: Exception) { "" }
}

fun semverCompare(a: String, b: String): Int {
    fun parts(s: String): Pair<List<Int>, List<String>> {
        val core = s.trim().removePrefix("v").removePrefix("V")
        val main = core.substringBefore("-").substringBefore("+")
        val pre = if (core.contains("-")) core.substringAfter("-").substringBefore("+") else ""
        val nums = main.split(".").map { it.toIntOrNull() ?: 0 }
        val ids = if (pre.isEmpty()) emptyList() else pre.split(".")
        return nums to ids
    }
    val (an, ap) = parts(a)
    val (bn, bp) = parts(b)
    for (i in 0 until maxOf(an.size, bn.size)) {
        val x = an.getOrElse(i) { 0 }
        val y = bn.getOrElse(i) { 0 }
        if (x != y) return x.compareTo(y)
    }
    if (ap.isEmpty() && bp.isEmpty()) return 0
    if (ap.isEmpty()) return 1
    if (bp.isEmpty()) return -1
    for (i in 0 until minOf(ap.size, bp.size)) {
        val x = ap[i]
        val y = bp[i]
        if (x == y) continue
        val xn = x.toIntOrNull()
        val yn = y.toIntOrNull()
        if (xn != null && yn != null) return xn.compareTo(yn)
        if (xn != null) return -1
        if (yn != null) return 1
        return x.compareTo(y)
    }
    return ap.size.compareTo(bp.size)
}

private fun xmlUnescape(s: String): String = s
    .replace("&lt;", "<").replace("&gt;", ">").replace("&quot;", "\"").replace("&apos;", "'")
    .replace("&#39;", "'").replace("&amp;", "&")

private fun firstAtomEntry(xml: String): String? =
    Regex("<entry>(.*?)</entry>", RegexOption.DOT_MATCHES_ALL).find(xml)?.groupValues?.getOrNull(1)

private fun atomLink(entry: String): String =
    Regex("<link[^>]*href=\"([^\"]+)\"[^>]*>").find(entry)?.groupValues?.getOrNull(1)?.let { xmlUnescape(it) } ?: ""

private fun atomTitle(entry: String): String {
    val raw = Regex("<title[^>]*>(.*?)</title>", RegexOption.DOT_MATCHES_ALL).find(entry)?.groupValues?.getOrNull(1) ?: ""
    return xmlUnescape(raw.trim())
}

private fun atomContent(entry: String): String =
    Regex("<content[^>]*>(.*?)</content>", RegexOption.DOT_MATCHES_ALL).find(entry)?.groupValues?.getOrNull(1) ?: ""

private fun htmlToText(html: String): String {
    val raw = xmlUnescape(html)
    val s1 = raw
        .replace(Regex("(?i)<br\\s*/?>"), "\n")
        .replace(Regex("(?i)</(p|div|li|h[1-6]|tr|pre|blockquote)>"), "\n")
        .replace(Regex("(?i)<li[^>]*>"), "• ")
        .replace(Regex("<[^>]+>"), "")
    val s2 = xmlUnescape(s1).replace("\r", "")
    return s2.lines().map { it.trim() }.filter { it.isNotEmpty() }.joinToString("\n").trim()
}

private fun atomEntries(xml: String): List<String> =
    Regex("<entry>(.*?)</entry>", RegexOption.DOT_MATCHES_ALL).findAll(xml).map { it.groupValues[1] }.toList()

// 优先读取 GitHub Atom 源（无需 token，不受匿名 API 每小时 60 次限流），失败时回退 GitHub API。
fun checkForUpdate(currentVersion: String, buildCommit: String): UpdateInfo {
    var apiError: Exception? = null
    val releasesUrl = "https://github.com/" + UPDATE_REPO + "/releases.atom"
    val commitsUrl = "https://github.com/" + UPDATE_REPO + "/commits/main.atom"

    // 1) 最新 Release（含开发版预发布）：先查版本号，若比当前新则提示新版本。
    var checkedRelease = false
    try {
        val (code, text) = req("GET", releasesUrl, accept = "application/atom+xml")
        if (code == 200) {
            checkedRelease = true
            val entry = firstAtomEntry(text)
            if (entry != null) {
                val href = atomLink(entry)
                val tag = if (href.contains("/releases/tag/")) href.substringAfterLast("/releases/tag/").substringBefore("?") else ""
                val v = tag.removePrefix("v").removePrefix("V")
                if (v.isNotEmpty() && semverCompare(v, currentVersion) > 0) {
                    val title = atomTitle(entry).ifEmpty { tag }
                    val notes = htmlToText(atomContent(entry))
                    return UpdateInfo(true, "release", v, "", href, title, notes)
                }
            }
        }
    } catch (e: Exception) {
        apiError = e
    }
    if (!checkedRelease) {
        try {
            val (code, text) = req("GET", "https://api.github.com/repos/" + UPDATE_REPO + "/releases/latest")
            if (code == 200) {
                val o = JSONObject(text)
                val tag = o.optString("tag_name", "").trim()
                val v = tag.removePrefix("v").removePrefix("V")
                val url = o.optString("html_url", "")
                val title = o.optString("name", "").ifEmpty { tag }
                if (v.isNotEmpty() && semverCompare(v, currentVersion) > 0) {
                    val notes = htmlToText(o.optString("body", ""))
                    return UpdateInfo(true, "release", v, "", url, title, notes)
                }
            } else if (code != 404) {
                throw SyncException("HTTP_" + code, "HTTP " + code)
            }
        } catch (e: Exception) {
            apiError = e
        }
    }

    // 2) 没有更新的 Release：比较 main 最新提交与安装包的构建提交（开发版更新检测）。
    try {
        val (c, t) = req("GET", commitsUrl, accept = "application/atom+xml")
        if (c == 200) {
            val entries = atomEntries(t)
            val entry = entries.firstOrNull()
            val sha = entry?.let { Regex("Grit::Commit/([0-9a-fA-F]{7,40})").find(it)?.groupValues?.getOrNull(1) } ?: ""
            if (sha.isNotEmpty()) {
                val short = sha.take(7)
                val href = entry?.let { atomLink(it) } ?: ""
                val url = href.ifEmpty { "https://github.com/" + UPDATE_REPO + "/commit/" + sha }
                val msg = entry?.let { atomTitle(it) } ?: ""
                val cur = buildCommit.trim().take(7)
                val available = cur.isNotEmpty() && !sha.startsWith(cur) && !cur.startsWith(short)
                val titles = entries.mapNotNull { e ->
                    val eSha = Regex("Grit::Commit/([0-9a-fA-F]{7,40})").find(e)?.groupValues?.getOrNull(1) ?: ""
                    val m = atomTitle(e)
                    if (m.isEmpty()) null else (eSha to m)
                }.take(20)
                var notes = ""
                if (available && titles.isNotEmpty()) {
                    if (cur.isEmpty()) {
                        notes = ""
                    } else {
                        val idx = titles.indexOfFirst { (eSha, _) ->
                            eSha.isNotEmpty() && (eSha.startsWith(cur) || cur.startsWith(eSha.take(7)))
                        }
                        val newer = if (idx >= 0) titles.subList(0, idx) else titles
                        if (newer.size > 1) notes = newer.drop(1).joinToString("\n") { "• " + it.second }
                    }
                }
                return UpdateInfo(available, "commit", "", short, url, msg, notes)
            }
        }
    } catch (e: Exception) {
        apiError = e
    }
    try {
        val (c2, t2) = req("GET", "https://api.github.com/repos/" + UPDATE_REPO + "/commits/main")
        if (c2 != 200) throw SyncException("HTTP_" + c2, "HTTP " + c2)
        val o = JSONObject(t2)
        val sha = o.optString("sha", "")
        val short = sha.take(7)
        val url = o.optString("html_url", "")
        val commit = o.optJSONObject("commit")
        val msg = (commit?.optString("message", "") ?: "").lineSequence().firstOrNull() ?: ""
        val cur = buildCommit.trim().take(7)
        val available = cur.isNotEmpty() && short.isNotEmpty() && !sha.startsWith(cur) && !cur.startsWith(short)
        val full = commit?.optString("message", "") ?: ""
        val extra = full.lineSequence().drop(1).map { it.trim() }.filter { it.isNotEmpty() && it.length < 200 }
            .take(16).joinToString("\n") { "• " + it }
        return UpdateInfo(available, "commit", "", short, url, msg, if (available) extra else "")
    } catch (e: Exception) {
        throw (apiError ?: e)
    }
}

// ---------- app repository ----------

data class UpdateUi(val checking: Boolean = false, val info: UpdateInfo? = null, val error: String? = null)
data class ConflictInfo(val message: String, val cont: CancellableContinuation<String?>)

class Repo(val ctx: Context) {
    private val prefs = ctx.getSharedPreferences("scorebook.prefs", Context.MODE_PRIVATE)
    private val syncSp = ctx.getSharedPreferences("scorebook.sync", Context.MODE_PRIVATE)

    var state by mutableStateOf(loadState()); private set
    var lang by mutableStateOf(prefs.getString("lang", "zh") ?: "zh"); private set
    var accent by mutableStateOf(prefs.getString("accent", "purple") ?: "purple"); private set
    var theme by mutableStateOf(prefs.getString("theme", "auto") ?: "auto"); private set
    var autoCheck by mutableStateOf(prefs.getBoolean("autoCheck", true)); private set
    var sync by mutableStateOf(loadSync()); private set
    var update by mutableStateOf<UpdateUi?>(null)
    var busy by mutableStateOf(false)
    var conflict by mutableStateOf<ConflictInfo?>(null)
    var tab by mutableStateOf("home")
    var stack by mutableStateOf<List<String>>(emptyList())
    val sub: String? get() = stack.lastOrNull()
    var aiOpen by mutableStateOf(false)
    var editingId by mutableStateOf<String?>(null)
    var detailId by mutableStateOf<String?>(null)
    var updateCheckedOnce = false

    fun openSub(route: String) { stack = stack + route }
    fun rootSub(route: String) { stack = listOf(route); aiOpen = false }
    fun backSub() {
        if (stack.lastOrNull() == "entry") aiOpen = false
        stack = stack.dropLast(1)
    }
    fun closeSubs() { stack = emptyList(); aiOpen = false }

    fun t(zh: String, en: String): String = if (lang == "en") en else zh

    private fun loadState(): AppState = parseState(prefs.getString("scorebook.state.v1", null)) ?: AppState()

    private fun loadSync(): SyncCfg = SyncCfg(
        repo = syncSp.getString("repo", "") ?: "",
        branch = syncSp.getString("branch", "main") ?: "main",
        path = syncSp.getString("path", "data/scorebook.json") ?: "data/scorebook.json",
        token = syncSp.getString("token", "") ?: "",
        autoPull = syncSp.getBoolean("autoPull", false),
        lastSyncAt = syncSp.getLong("lastSyncAt", 0L),
        lastError = syncSp.getString("lastError", "") ?: ""
    )

    private fun persist() {
        prefs.edit().putString("scorebook.state.v1", state.toJson()).apply()
    }

    private fun persistSync() {
        syncSp.edit()
            .putString("repo", sync.repo).putString("branch", sync.branch).putString("path", sync.path)
            .putString("token", sync.token).putBoolean("autoPull", sync.autoPull)
            .putLong("lastSyncAt", sync.lastSyncAt).putString("lastError", sync.lastError)
            .apply()
    }

    fun toast(msg: String) { android.widget.Toast.makeText(ctx, msg, android.widget.Toast.LENGTH_SHORT).show() }

    fun applyLang(v: String) { lang = v; prefs.edit().putString("lang", v).apply() }
    fun applyAccent(v: String) { accent = v; prefs.edit().putString("accent", v).apply() }
    fun applyTheme(v: String) { theme = v; prefs.edit().putString("theme", v).apply(); state = state.copy(settings = state.settings.copy(theme = v, updatedAt = System.currentTimeMillis())); persist() }
    fun applyAutoCheck(v: Boolean) {
        autoCheck = v
        if (v) updateCheckedOnce = false
        prefs.edit().putBoolean("autoCheck", v).apply()
    }

    fun replaceState(s: AppState) { state = s; persist() }

    fun saveExam(exam: Exam) {
        val now = System.currentTimeMillis()
        state = upsertExam(state, exam, now)
        persist()
    }

    fun deleteExam(id: String) {
        state = markDeleted(state, id, System.currentTimeMillis())
        persist()
    }

    fun onGlobalChange() {
        state = state.copy(settings = state.settings.copy(updatedAt = System.currentTimeMillis()), updatedAt = System.currentTimeMillis())
        persist()
    }

    fun addSubject(s: Subject) {
        val now = System.currentTimeMillis()
        state = state.copy(subjects = state.subjects + s.copy(updatedAt = now), updatedAt = now)
        persist()
    }

    fun updateSubject(s: Subject) {
        val now = System.currentTimeMillis()
        state = state.copy(subjects = state.subjects.map { if (it.id == s.id) s.copy(updatedAt = now) else it }, updatedAt = now)
        persist()
    }

    fun deleteSubject(id: String) {
        val now = System.currentTimeMillis()
        val exams = state.exams.mapNotNull { e ->
            if (!e.scores.containsKey(id) && !e.ranks.containsKey(id) && !e.subjectRanks.containsKey(id)) e
            else {
                val ne = e.copy(scores = e.scores - id, ranks = e.ranks - id, subjectRanks = e.subjectRanks - id, updatedAt = now)
                if (ne.scores.isEmpty() && ne.partial) null else ne
            }
        }
        val tomb = state.tombstones.toMutableMap()
        for (old in state.exams) {
            if (exams.none { it.id == old.id } && (old.scores.containsKey(id) || old.subjectRanks.containsKey(id))) tomb[old.id] = now
        }
        val targets = state.settings.targets - id
        state = state.copy(
            subjects = state.subjects.filter { it.id != id },
            exams = exams.sortedWith(compareBy<Exam> { it.date }.thenBy { it.createdAt }),
            tombstones = tomb,
            settings = state.settings.copy(targets = targets, updatedAt = if (targets != state.settings.targets) now else state.settings.updatedAt),
            updatedAt = now
        )
        persist()
    }

    fun importText(text: String): Boolean {
        val parsed = parseState(text) ?: return false
        val now = System.currentTimeMillis()
        state = stampImported(parsed, now)
        persist()
        return true
    }

    fun clearAll() {
        val now = System.currentTimeMillis()
        val old = state
        val tomb = old.tombstones.toMutableMap()
        for (e in old.exams) tomb[e.id] = now
        for (s in old.subjects) tomb["subject:" + s.id] = now
        val subjects = defaultSubjects().map { it.copy(updatedAt = now) }
        state = AppState(subjects = subjects, exams = emptyList(), settings = Settings(theme = old.settings.theme, updatedAt = now), tombstones = tomb, updatedAt = now)
        persist()
    }

    fun errText(e: Exception): String {
        if (e is SyncException) {
            return when (e.code) {
                "HTTP_401" -> t("Token 无效或已过期（401）", "Invalid or expired token (401)")
                "HTTP_403" -> t("没有访问权限或 API 请求过于频繁（403）", "No access or API rate limit exceeded (403)")
                "HTTP_429" -> t("API 请求过于频繁，请稍后再试（429）", "API rate limit exceeded, try again later (429)")
                "HTTP_404" -> t("仓库或分支不存在（404）", "Repository or branch not found (404)")
                "HTTP_409" -> t("云端文件已变化，请重试（409）", "Remote file changed, retry (409)")
                "HTTP_422" -> t("提交被拒绝（422）", "Commit rejected (422)")
                "INVALID_REPO" -> t("仓库格式不正确，应为 owner/repo", "Repository must look like owner/repo")
                "INVALID_REMOTE" -> t("云端文件不是有效的备份", "Remote file is not a valid backup")
                "NETWORK" -> t("网络连接失败", "Network error")
                else -> t("请求失败（" + e.code + "）", "Request failed (" + e.code + ")")
            }
        }
        return e.message ?: t("未知错误", "Unknown error")
    }

    fun syncReady(silent: Boolean): Boolean {
        if (parseRepo(sync.repo) == null) {
            if (!silent) toast(t("请先填写仓库（owner/repo）", "Enter a repository (owner/repo) first"))
            return false
        }
        if (sync.token.isBlank()) {
            if (!silent) toast(t("请先填写 GitHub Token", "Enter a GitHub token first"))
            return false
        }
        return true
    }

    private suspend fun askConflict(message: String): String? = suspendCancellableCoroutine { cont ->
        conflict = ConflictInfo(message, cont)
        cont.invokeOnCancellation { if (conflict?.cont === cont) conflict = null }
    }

    fun resolveConflict(choice: String?) {
        val c = conflict
        conflict = null
        if (c != null && c.cont.isActive) c.cont.resumeWith(Result.success(choice))
    }

    private fun mark(ok: Boolean, msg: String) {
        val now = System.currentTimeMillis()
        sync = sync.copy(lastSyncAt = if (ok) now else sync.lastSyncAt, lastError = if (ok) "" else msg)
        persistSync()
    }

    private fun fail(e: Exception, silent: Boolean) {
        val m = errText(e)
        mark(false, m)
        if (!silent) toast(m)
    }

    private suspend fun pushState(sha: String?, silent: Boolean): Boolean {
        val cfg = sync
        val res = runCatching { withContext(Dispatchers.IO) { putRemote(cfg.repo, cfg.branch, cfg.path, cfg.token, state.toJson(), sha, "scorebook: sync " + today()) } }
        return if (res.isSuccess) {
            mark(true, "")
            true
        } else {
            fail(res.exceptionOrNull() as Exception, silent)
            false
        }
    }

    private suspend fun applyRemote(remote: AppState, remoteSha: String?, pushAfter: Boolean, silent: Boolean) {
        val result = mergeStates(state, remote)
        if (result.state != null) {
            replaceState(result.state!!)
            if (pushAfter) {
                if (!pushState(remoteSha, silent)) return
                if (!silent) toast(t("同步完成", "Sync complete"))
            } else {
                mark(true, "")
                if (!silent) toast(t("已从云端拉取并合并", "Pulled and merged from cloud"))
            }
        } else {
            val choice = askConflict(result.conflicts.joinToString("\n"))
            if (choice == null) return
            if (choice == "cloud") {
                replaceState(resolveChoice(state, remote, "cloud"))
                mark(true, "")
                if (!silent) toast(t("已采用云端数据", "Using cloud data"))
            } else {
                if (pushAfter) {
                    if (!pushState(remoteSha, silent)) return
                    if (!silent) toast(t("已保留本地并推送", "Kept local data and pushed"))
                } else {
                    mark(true, "")
                    if (!silent) toast(t("已保留本地数据", "Kept local data"))
                }
            }
        }
    }

    suspend fun doPull(silent: Boolean = false) {
        if (!syncReady(silent)) return
        if (busy) return
        busy = true
        try {
            val cfg = sync
            val remote = withContext(Dispatchers.IO) { getRemote(cfg.repo, cfg.branch, cfg.path, cfg.token) }
            if (!remote.exists || remote.state == null) {
                if (!silent) toast(t("云端还没有备份文件", "No backup file in the cloud yet"))
                return
            }
            applyRemote(remote.state!!, remote.sha, false, silent)
        } catch (e: Exception) {
            fail(e, silent)
        } finally {
            busy = false
        }
    }

    suspend fun doPush(silent: Boolean = false) {
        if (!syncReady(silent)) return
        if (busy) return
        busy = true
        try {
            val cfg = sync
            val remote = withContext(Dispatchers.IO) { getRemote(cfg.repo, cfg.branch, cfg.path, cfg.token) }
            val ok = pushState(remote.sha, silent)
            if (ok && !silent) toast(t("已推送到云端", "Pushed to cloud"))
        } catch (e: Exception) {
            fail(e, silent)
        } finally {
            busy = false
        }
    }

    suspend fun doSync(silent: Boolean = false) {
        if (!syncReady(silent)) return
        if (busy) return
        busy = true
        try {
            val cfg = sync
            val remote = withContext(Dispatchers.IO) { getRemote(cfg.repo, cfg.branch, cfg.path, cfg.token) }
            if (!remote.exists || remote.state == null) {
                if (pushState(remote.sha, silent) && !silent) toast(t("同步完成", "Sync complete"))
            } else {
                applyRemote(remote.state!!, remote.sha, true, silent)
            }
        } catch (e: Exception) {
            fail(e, silent)
        } finally {
            busy = false
        }
    }

    fun saveSync(cfg: SyncCfg) {
        sync = cfg.copy(lastSyncAt = sync.lastSyncAt, lastError = sync.lastError)
        persistSync()
    }

    suspend fun checkUpdate(silent: Boolean = false) {
        if (update?.checking == true) return
        update = UpdateUi(checking = true)
        updateCheckedOnce = true
        try {
            val info = withContext(Dispatchers.IO) { checkForUpdate(APP_VERSION, BuildConfig.GIT_COMMIT) }
            update = UpdateUi(info = info)
            if (silent && info.available) {
                val v = if (info.kind == "release") "v" + info.version else info.shortCommit
                toast(t("发现新版本 " + v, "New version available: " + v))
            }
        } catch (e: CancellationException) {
            update = null
            throw e
        } catch (e: Exception) {
            update = UpdateUi(error = errText(e))
        }
    }
}

package app.unseen.data

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import app.unseen.learn.Answer
import app.unseen.learn.Attempt
import app.unseen.learn.Goal
import app.unseen.learn.Knowledge
import app.unseen.learn.Recall
import app.unseen.learn.Snapshot
import app.unseen.learn.Solved
import org.json.JSONArray
import org.json.JSONObject

class Submission(val id: Long, val problem: String, val at: Long, val verdict: String, val ms: Double, val code: String)
class Note(val target: String, val text: String, val at: Long)
class Round(val id: Long, val at: Long, val mode: String, val right: Int, val total: Int, val seconds: Int, val detail: String)

/** All learner data, in one local SQLite file. Schema changes are additive steps in [MIGRATIONS]. */
class Store(context: Context, name: String? = "unseen.db") : SQLiteOpenHelper(context, name, null, MIGRATIONS.size) {

    init { setWriteAheadLoggingEnabled(name != null) }

    override fun onCreate(db: SQLiteDatabase) = onUpgrade(db, 0, MIGRATIONS.size)
    override fun onUpgrade(db: SQLiteDatabase, from: Int, to: Int) { for (v in from until to) MIGRATIONS[v].split(";").filter { it.isNotBlank() }.forEach(db::execSQL) }

    private fun <T> all(sql: String, vararg args: String, f: (Cursor) -> T): List<T> =
        readableDatabase.rawQuery(sql, args).use { c -> ArrayList<T>(c.count).apply { while (c.moveToNext()) add(f(c)) } }
    private fun put(table: String, vararg v: Pair<String, Any?>): Long = writableDatabase.insertWithOnConflict(table, null, ContentValues().apply {
        v.forEach { (k, x) -> when (x) { null -> putNull(k); is String -> put(k, x); is Int -> put(k, x); is Long -> put(k, x); is Double -> put(k, x); is Boolean -> put(k, if (x) 1 else 0); else -> error(k) } }
    }, SQLiteDatabase.CONFLICT_REPLACE)

    // ---- settings
    fun setting(key: String): String? = all("SELECT v FROM setting WHERE k=?", key) { it.getString(0) }.firstOrNull()
    fun set(key: String, value: String) { put("setting", "k" to key, "v" to value) }

    // ---- learner model
    fun snapshot(goal: Goal) = Snapshot(
        knowledge = all("SELECT id,done,placed,good,bad,unaided,at FROM knowledge") {
            it.getString(0) to Knowledge(it.getInt(1) == 1, it.getInt(2) == 1, it.getDouble(3), it.getDouble(4), it.getInt(5), it.getLong(6)) }.toMap(),
        recall = all("SELECT id,stability,difficulty,last,due,reps,lapses FROM recall") {
            it.getString(0) to Recall(it.getDouble(1), it.getDouble(2), it.getDouble(3), it.getDouble(4), it.getInt(5), it.getInt(6)) }.toMap(),
        attempts = all("SELECT problem,at,verdict,seconds,hints,saw,habit,tag FROM (SELECT * FROM attempt ORDER BY at DESC LIMIT 400) ORDER BY at") {
            Attempt(it.getString(0), it.getLong(1), it.getString(2), it.getInt(3), it.getInt(4), it.getInt(5) == 1, it.getString(6), it.getString(7)) },
        solved = all("SELECT problem,at,hints,saw,seconds,tries FROM solved") {
            it.getString(0) to Solved(it.getLong(1), it.getInt(2), it.getInt(3) == 1, it.getInt(4), it.getInt(5)) }.toMap(),
        goal = goal,
        answers = all("SELECT concept,ok,sure,at FROM answer ORDER BY at DESC LIMIT 600") { Answer(it.getString(0), it.getInt(1) == 1, it.getInt(2), it.getLong(3)) },
    )

    fun save(id: String, k: Knowledge) { put("knowledge", "id" to id, "done" to k.done, "placed" to k.placed, "good" to k.good, "bad" to k.bad, "unaided" to k.unaided, "at" to k.at) }
    fun save(card: String, r: Recall) { put("recall", "id" to card, "stability" to r.stability, "difficulty" to r.difficulty, "last" to r.last, "due" to r.due, "reps" to r.reps, "lapses" to r.lapses) }
    fun answer(a: Answer) { put("answer", "concept" to a.concept, "ok" to a.ok, "sure" to a.sure, "at" to a.at) }
    fun attempt(a: Attempt, code: String, ms: Double) { put("attempt", "problem" to a.problem, "at" to a.at, "verdict" to a.verdict, "seconds" to a.seconds, "hints" to a.hints, "saw" to a.sawSolution, "habit" to a.habit, "tag" to a.tag, "code" to code, "ms" to ms) }
    fun solved(problem: String, s: Solved) { put("solved", "problem" to problem, "at" to s.at, "hints" to s.hints, "saw" to s.sawSolution, "seconds" to s.seconds, "tries" to s.attempts) }
    fun submissions(problem: String? = null): List<Submission> = all("SELECT rowid,problem,at,verdict,ms,code FROM attempt WHERE (?='' OR problem=?) AND code<>'' ORDER BY at DESC LIMIT 200", problem ?: "", problem ?: "") {
        Submission(it.getLong(0), it.getString(1), it.getLong(2), it.getString(3), it.getDouble(4), it.getString(5)) }

    // ---- workspace: drafts, thinking, time and hints per problem; also playground files
    fun work(problem: String): JSONObject = all("SELECT data FROM work WHERE id=?", problem) { JSONObject(it.getString(0)) }.firstOrNull() ?: JSONObject()
    fun work(problem: String, data: JSONObject) { put("work", "id" to problem, "data" to data.toString(), "at" to System.currentTimeMillis()) }
    fun openWork(): List<String> = all("SELECT id FROM work WHERE id NOT LIKE '%:%' ORDER BY at DESC LIMIT 60") { it.getString(0) }

    fun projects(): List<String> = all("SELECT project, MAX(at) m FROM file GROUP BY project ORDER BY m DESC") { it.getString(0) }
    fun files(project: String): Map<String, String> = all("SELECT name,text FROM file WHERE project=? ORDER BY name<>'main.py', name", project) { it.getString(0) to it.getString(1) }.toMap(LinkedHashMap())
    fun file(project: String, name: String, text: String) { put("file", "project" to project, "name" to name, "text" to text, "at" to System.currentTimeMillis()) }
    fun deleteFile(project: String, name: String? = null) { writableDatabase.delete("file", if (name == null) "project=?" else "project=? AND name=?", if (name == null) arrayOf(project) else arrayOf(project, name)) }

    // ---- notes and bookmarks. Targets look like "concept:heaps" or "problem:calm-stretch".
    fun note(target: String): String = all("SELECT text FROM note WHERE target=?", target) { it.getString(0) }.firstOrNull() ?: ""
    fun note(target: String, text: String) { if (text.isBlank()) writableDatabase.delete("note", "target=?", arrayOf(target)) else put("note", "target" to target, "text" to text, "at" to System.currentTimeMillis()) }
    fun notes(): List<Note> = all("SELECT target,text,at FROM note ORDER BY at DESC") { Note(it.getString(0), it.getString(1), it.getLong(2)) }
    fun bookmarks(): List<String> = all("SELECT target FROM bookmark ORDER BY at DESC") { it.getString(0) }
    fun bookmark(target: String, on: Boolean) { if (on) put("bookmark", "target" to target, "at" to System.currentTimeMillis()) else writableDatabase.delete("bookmark", "target=?", arrayOf(target)) }

    // ---- interview rounds
    fun round(r: Round) { put("round", "at" to r.at, "mode" to r.mode, "ok" to r.right, "total" to r.total, "seconds" to r.seconds, "detail" to r.detail) }
    fun rounds(): List<Round> = all("SELECT rowid,at,mode,ok,total,seconds,detail FROM round ORDER BY at DESC LIMIT 200") {
        Round(it.getLong(0), it.getLong(1), it.getString(2), it.getInt(3), it.getInt(4), it.getInt(5), it.getString(6)) }

    // ---- backup: every table as plain JSON, readable without the app
    fun export(): String {
        val root = JSONObject().put("app", "unseen").put("version", MIGRATIONS.size).put("at", System.currentTimeMillis())
        for (t in TABLES) root.put(t, JSONArray().also { rows ->
            readableDatabase.rawQuery("SELECT * FROM $t", null).use { c ->
                while (c.moveToNext()) rows.put(JSONObject().also { o ->
                    for (i in 0 until c.columnCount) when (c.getType(i)) {
                        Cursor.FIELD_TYPE_INTEGER -> o.put(c.getColumnName(i), c.getLong(i))
                        Cursor.FIELD_TYPE_FLOAT -> o.put(c.getColumnName(i), c.getDouble(i))
                        Cursor.FIELD_TYPE_NULL -> o.put(c.getColumnName(i), JSONObject.NULL)
                        else -> o.put(c.getColumnName(i), c.getString(i))
                    }
                })
            }
        })
        return root.toString()
    }

    /** Replaces everything, or changes nothing if the file is not a valid backup. */
    fun import(text: String) {
        val root = JSONObject(text)
        require(root.optString("app") == "unseen") { "This is not an Unseen backup." }
        require(root.optInt("version") <= MIGRATIONS.size) { "This backup comes from a newer version of Unseen." }
        val db = writableDatabase
        db.beginTransaction()
        try {
            for (t in TABLES) {
                val known = db.rawQuery("SELECT * FROM $t LIMIT 0", null).use { it.columnNames.toSet() }
                db.delete(t, null, null)
                root.optJSONArray(t)?.objects { o ->
                    val v = ContentValues()
                    for (k in o.keys()) if (k in known) when (val x = o.get(k)) { is Int -> v.put(k, x); is Long -> v.put(k, x); is Double -> v.put(k, x); JSONObject.NULL -> v.putNull(k); else -> v.put(k, x.toString()) }
                    db.insertOrThrow(t, null, v)
                }
            }
            db.setTransactionSuccessful()
        } finally { db.endTransaction() }
    }

    fun erase() { val db = writableDatabase; db.beginTransaction(); try { TABLES.forEach { db.delete(it, null, null) }; db.setTransactionSuccessful() } finally { db.endTransaction() } }

    companion object {
        val TABLES = listOf("setting", "knowledge", "recall", "answer", "attempt", "solved", "work", "file", "note", "bookmark", "round")
        val MIGRATIONS = listOf(
            """CREATE TABLE setting(k TEXT PRIMARY KEY, v TEXT NOT NULL);
               CREATE TABLE knowledge(id TEXT PRIMARY KEY, done INT, placed INT, good REAL, bad REAL, unaided INT, at INT);
               CREATE TABLE recall(id TEXT PRIMARY KEY, stability REAL, difficulty REAL, last REAL, due REAL, reps INT, lapses INT);
               CREATE TABLE answer(concept TEXT, ok INT, sure INT, at INT);
               CREATE TABLE attempt(problem TEXT, at INT, verdict TEXT, seconds INT, hints INT, saw INT, habit TEXT, tag TEXT, code TEXT, ms REAL);
               CREATE INDEX attempt_at ON attempt(at);
               CREATE TABLE solved(problem TEXT PRIMARY KEY, at INT, hints INT, saw INT, seconds INT, tries INT);
               CREATE TABLE work(id TEXT PRIMARY KEY, data TEXT, at INT);
               CREATE TABLE file(project TEXT, name TEXT, text TEXT, at INT, PRIMARY KEY(project, name));
               CREATE TABLE note(target TEXT PRIMARY KEY, text TEXT, at INT);
               CREATE TABLE bookmark(target TEXT PRIMARY KEY, at INT)""",
            """CREATE TABLE round(at INT, mode TEXT, ok INT, total INT, seconds INT, detail TEXT);
               CREATE INDEX attempt_problem ON attempt(problem)""",
        )
    }
}

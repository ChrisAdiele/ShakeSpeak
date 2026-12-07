package com.griffith.shakespeak.data

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

// Phrase and HistoryItem hold one row of data from the database, because the screens need plain Kotlin objects.
data class Phrase(val id: Long, val text: String)

data class HistoryItem(val phrase: String, val time: Long)

// DatabaseManager is the only file that talks to the database, because the screens should not know SQL.
class DatabaseManager(context: Context) : SQLiteOpenHelper(context, "shakespeak.db", null, 1) {

    // onCreate runs only once, the first time the database is made, so it builds the two tables and adds the first phrase.
    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("CREATE TABLE phrases (id INTEGER PRIMARY KEY AUTOINCREMENT, text TEXT NOT NULL)")
        db.execSQL("CREATE TABLE history (id INTEGER PRIMARY KEY AUTOINCREMENT, phrase TEXT NOT NULL, time INTEGER NOT NULL)")

        val values = ContentValues()
        values.put("text", "I need help")
        db.insert("phrases", null, values)
    }

    // onUpgrade runs when the version number goes up, and it drops the old tables and recreates them, because this is the simplest way to change the layout.
    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS phrases")
        db.execSQL("DROP TABLE IF EXISTS history")
        onCreate(db)
    }

    // ContentValues and "id = ?" keep the user's text out of the SQL, because gluing text into SQL allows injection, where bad text becomes a command.
    fun addPhrase(text: String) {
        val values = ContentValues()
        values.put("text", text)
        writableDatabase.insert("phrases", null, values)
    }

    // Read every row with a cursor, and close the cursor at the end, because an open cursor wastes memory.
    fun getAllPhrases(): List<Phrase> {
        val list = mutableListOf<Phrase>()
        val cursor = readableDatabase.query(
            "phrases", arrayOf("id", "text"), null, null, null, null, "id ASC"
        )
        while (cursor.moveToNext()) {
            list.add(Phrase(cursor.getLong(0), cursor.getString(1)))
        }
        cursor.close()
        return list
    }

    fun updatePhrase(id: Long, text: String) {
        val values = ContentValues()
        values.put("text", text)
        writableDatabase.update("phrases", values, "id = ?", arrayOf(id.toString()))
    }

    fun deletePhrase(id: Long) {
        writableDatabase.delete("phrases", "id = ?", arrayOf(id.toString()))
    }

    fun addHistory(phrase: String) {
        val values = ContentValues()
        values.put("phrase", phrase)
        values.put("time", System.currentTimeMillis())
        writableDatabase.insert("history", null, values)
    }

    // getLastHistory returns the newest 10 rows, because "id DESC" puts the newest first and the limit cuts the list.
    fun getLastHistory(): List<HistoryItem> {
        val list = mutableListOf<HistoryItem>()
        val cursor = readableDatabase.query(
            "history", arrayOf("phrase", "time"), null, null, null, null, "id DESC", "10"
        )
        while (cursor.moveToNext()) {
            list.add(HistoryItem(cursor.getString(0), cursor.getLong(1)))
        }
        cursor.close()
        return list
    }

    // clearHistory deletes every history row, because the user has the right to erase their own data.
    fun clearHistory() {
        writableDatabase.delete("history", null, null)
    }
}
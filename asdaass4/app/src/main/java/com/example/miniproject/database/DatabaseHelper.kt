package com.example.miniproject.database

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.example.miniproject.model.Post

class DatabaseHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "MiniProject.db"
        private const val DATABASE_VERSION = 1
        private const val TABLE_POSTS = "posts"
        private const val KEY_ID = "id"
        private const val KEY_USER_ID = "userId"
        private const val KEY_TITLE = "title"
        private const val KEY_BODY = "body"
    }

    override fun onCreate(db: SQLiteDatabase) {
        val createTable = ("CREATE TABLE " + TABLE_POSTS + "("
                + KEY_ID + " INTEGER PRIMARY KEY," + KEY_USER_ID + " INTEGER,"
                + KEY_TITLE + " TEXT," + KEY_BODY + " TEXT" + ")")
        db.execSQL(createTable)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_POSTS")
        onCreate(db)
    }

    fun insertPost(post: Post) {
        val db = this.writableDatabase
        val values = ContentValues()
        values.put(KEY_ID, post.id)
        values.put(KEY_USER_ID, post.userId)
        values.put(KEY_TITLE, post.title)
        values.put(KEY_BODY, post.body)

        db.insertWithOnConflict(TABLE_POSTS, null, values, SQLiteDatabase.CONFLICT_REPLACE)
        db.close()
    }

    fun getAllPosts(): List<Post> {
        val postList = ArrayList<Post>()
        val selectQuery = "SELECT  * FROM $TABLE_POSTS"
        val db = this.readableDatabase
        val cursor = db.rawQuery(selectQuery, null)

        if (cursor.moveToFirst()) {
            do {
                val post = Post(
                    id = cursor.getInt(cursor.getColumnIndexOrThrow(KEY_ID)),
                    userId = cursor.getInt(cursor.getColumnIndexOrThrow(KEY_USER_ID)),
                    title = cursor.getString(cursor.getColumnIndexOrThrow(KEY_TITLE)),
                    body = cursor.getString(cursor.getColumnIndexOrThrow(KEY_BODY))
                )
                postList.add(post)
            } while (cursor.moveToNext())
        }
        cursor.close()
        return postList
    }

    fun updatePost(post: Post) {
        val db = this.writableDatabase
        val values = ContentValues()
        values.put(KEY_TITLE, post.title)
        values.put(KEY_BODY, post.body)
        db.update(TABLE_POSTS, values, "$KEY_ID = ?", arrayOf(post.id.toString()))
        db.close()
    }

    fun deletePost(id: Int) {
        val db = this.writableDatabase
        db.delete(TABLE_POSTS, "$KEY_ID = ?", arrayOf(id.toString()))
        db.close()
    }
}

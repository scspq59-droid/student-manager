package pl.edu.studentmanager.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import java.util.ArrayList;
import java.util.List;
import pl.edu.studentmanager.model.Student;

/** Singleton zapewniający jeden punkt dostępu do lokalnej bazy SQLite. */
public final class DatabaseHelper extends SQLiteOpenHelper {
    private static final String DB_NAME = "students.db";
    private static final int DB_VERSION = 1;
    private static DatabaseHelper instance;

    public static synchronized DatabaseHelper getInstance(Context context) {
        if (instance == null) instance = new DatabaseHelper(context.getApplicationContext());
        return instance;
    }

    private DatabaseHelper(Context context) { super(context, DB_NAME, null, DB_VERSION); }

    @Override public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE students (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, first_name TEXT NOT NULL, " +
                "last_name TEXT NOT NULL, email TEXT NOT NULL, course TEXT NOT NULL, " +
                "is_deleted INTEGER NOT NULL DEFAULT 0)");
        db.execSQL("CREATE TABLE student_items (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, student_id INTEGER NOT NULL, " +
                "item_name TEXT NOT NULL, FOREIGN KEY(student_id) REFERENCES students(id) ON DELETE CASCADE)");
    }

    @Override public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS student_items");
        db.execSQL("DROP TABLE IF EXISTS students");
        onCreate(db);
    }

    public long insertStudent(String first, String last, String email, String course) {
        ContentValues v = values(first, last, email, course);
        return getWritableDatabase().insert("students", null, v);
    }

    public int updateStudent(long id, String first, String last, String email, String course) {
        return getWritableDatabase().update("students", values(first, last, email, course),
                "id=?", new String[]{String.valueOf(id)});
    }

    private ContentValues values(String first, String last, String email, String course) {
        ContentValues v = new ContentValues();
        v.put("first_name", first.trim()); v.put("last_name", last.trim());
        v.put("email", email.trim()); v.put("course", course.trim());
        return v;
    }

    public List<Student> getStudents(boolean includeDeleted, String search) {
        List<Student> result = new ArrayList<>();
        String where = includeDeleted ? "is_deleted=1" : "is_deleted=0";
        String term = search == null ? "" : search.trim();
        if (!term.isEmpty()) where += " AND (first_name LIKE ? OR last_name LIKE ? OR email LIKE ?)";
        String[] args = term.isEmpty() ? null : new String[]{"%" + term + "%", "%" + term + "%", "%" + term + "%"};
        try (Cursor c = getReadableDatabase().query("students",
                new String[]{"id","first_name","last_name","email","course","is_deleted"},
                where, args, null, null, "last_name ASC, first_name ASC")) {
            while (c.moveToNext()) result.add(new Student(c.getLong(0), c.getString(1), c.getString(2),
                    c.getString(3), c.getString(4), c.getInt(5) == 1));
        }
        return result;
    }

    public int softDelete(long id) {
        ContentValues v = new ContentValues(); v.put("is_deleted", 1);
        return getWritableDatabase().update("students", v, "id=?", new String[]{String.valueOf(id)});
    }

    public int restore(long id) {
        ContentValues v = new ContentValues(); v.put("is_deleted", 0);
        return getWritableDatabase().update("students", v, "id=?", new String[]{String.valueOf(id)});
    }

    public int hardDelete(long id) {
        return getWritableDatabase().delete("students", "id=?", new String[]{String.valueOf(id)});
    }
}

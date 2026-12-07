package pl.edu.studentmanager.data;

import android.content.Context;
import java.util.List;
import pl.edu.studentmanager.model.Student;

/** Warstwa repozytorium oddziela widok od źródła danych. */
public class StudentRepository {
    private final DatabaseHelper database;
    public StudentRepository(Context context) { database = DatabaseHelper.getInstance(context); }
    public List<Student> getActive(String query) { return database.getStudents(false, query); }
    public List<Student> getDeleted() { return database.getStudents(true, ""); }
    public long add(String f, String l, String e, String c) { return database.insertStudent(f,l,e,c); }
    public int update(long id, String f, String l, String e, String c) { return database.updateStudent(id,f,l,e,c); }
    public int archive(long id) { return database.softDelete(id); }
    public int restore(long id) { return database.restore(id); }
    public int removePermanently(long id) { return database.hardDelete(id); }
}

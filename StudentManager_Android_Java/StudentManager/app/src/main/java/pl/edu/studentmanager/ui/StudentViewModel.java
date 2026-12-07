package pl.edu.studentmanager.ui;

import android.content.Context;
import java.util.List;
import pl.edu.studentmanager.data.StudentRepository;
import pl.edu.studentmanager.model.Student;

/** Prosty ViewModel bez dodatkowych bibliotek: przechowuje logikę prezentacji. */
public class StudentViewModel {
    private final StudentRepository repository;
    public StudentViewModel(Context context) { repository = new StudentRepository(context); }
    public List<Student> students(String query) { return repository.getActive(query); }
    public List<Student> deletedStudents() { return repository.getDeleted(); }
    public boolean add(String f, String l, String e, String c) {
        if (!Student.isValid(f,l,e,c)) return false;
        return repository.add(f,l,e,c) > 0;
    }
    public boolean update(long id, String f, String l, String e, String c) {
        if (!Student.isValid(f,l,e,c)) return false;
        return repository.update(id,f,l,e,c) > 0;
    }
    public void archive(long id) { repository.archive(id); }
    public void restore(long id) { repository.restore(id); }
    public void deleteForever(long id) { repository.removePermanently(id); }
}

package pl.edu.studentmanager;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import java.util.List;
import pl.edu.studentmanager.model.Student;
import pl.edu.studentmanager.ui.StudentViewModel;

public class MainActivity extends Activity {
    private StudentViewModel viewModel;
    private LinearLayout list;
    private EditText search;
    private boolean trashMode = false;
    private final int navy = Color.rgb(27, 45, 75);
    private final int teal = Color.rgb(0, 137, 123);

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        viewModel = new StudentViewModel(this);
        buildScreen();
        refresh();
    }

    private GradientDrawable shape(int color, int radius) {
        GradientDrawable d = new GradientDrawable(); d.setColor(color); d.setCornerRadius(radius); return d;
    }

    private TextView text(String value, int size, int color) {
        TextView t = new TextView(this); t.setText(value); t.setTextSize(size); t.setTextColor(color); return t;
    }

    private void buildScreen() {
        LinearLayout root = new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(20, 28, 20, 12); root.setBackgroundColor(Color.rgb(246,248,251));
        TextView title = text("Student Manager", 27, navy); title.setTypeface(null, Typeface.BOLD);
        root.addView(title);
        TextView subtitle = text("Prosty system zarządzania studentami", 14, Color.DKGRAY);
        root.addView(subtitle);
        search = new EditText(this); search.setSingleLine(true); search.setHint("Szukaj studenta...");
        root.addView(search);
        LinearLayout actions = new LinearLayout(this); actions.setOrientation(LinearLayout.HORIZONTAL);
        Button add = button("+ Dodaj studenta"); add.setOnClickListener(v -> showForm(null));
        Button trash = button("Kosz"); trash.setOnClickListener(v -> { trashMode = !trashMode; trash.setText(trashMode ? "Lista studentów" : "Kosz"); refresh(); });
        actions.addView(add, new LinearLayout.LayoutParams(0, -2, 1));
        actions.addView(trash, new LinearLayout.LayoutParams(0, -2, 1));
        root.addView(actions);
        ScrollView scroll = new ScrollView(this);
        list = new LinearLayout(this); list.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(list); root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));
        setContentView(root);
        search.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s,int st,int c,int a) {}
            public void onTextChanged(CharSequence s,int st,int before,int count) { if (!trashMode) refresh(); }
            public void afterTextChanged(Editable e) {}
        });
    }

    private Button button(String label) {
        Button b = new Button(this); b.setText(label); b.setTextColor(Color.WHITE);
        b.setBackground(shape(teal, 18)); b.setAllCaps(false); return b;
    }

    private void refresh() {
        list.removeAllViews();
        List<Student> students = trashMode ? viewModel.deletedStudents() : viewModel.students(search.getText().toString());
        if (students.isEmpty()) {
            TextView empty = text(trashMode ? "Kosz jest pusty." : "Brak studentów. Dodaj pierwszą osobę!", 16, Color.GRAY);
            empty.setGravity(Gravity.CENTER); empty.setPadding(8,40,8,40); list.addView(empty); return;
        }
        for (Student s : students) {
            LinearLayout card = new LinearLayout(this); card.setOrientation(LinearLayout.VERTICAL);
            card.setPadding(16,12,16,12); card.setBackground(shape(Color.WHITE, 18));
            LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(-1,-2); cp.setMargins(0,12,0,0); card.setLayoutParams(cp);
            TextView name = text(s.getDisplayName(), 18, navy); name.setTypeface(null,Typeface.BOLD);
            card.addView(name); card.addView(text(s.getCourse() + "  •  " + s.getEmail(), 13, Color.DKGRAY));
            LinearLayout row = new LinearLayout(this); row.setOrientation(LinearLayout.HORIZONTAL);
            if (trashMode) {
                Button restore = smallButton("Przywróć"); restore.setOnClickListener(v -> { viewModel.restore(s.getId()); refresh(); });
                Button delete = smallButton("Usuń na stałe"); delete.setOnClickListener(v -> confirmDelete(s));
                row.addView(restore, new LinearLayout.LayoutParams(0,-2,1));
                row.addView(delete, new LinearLayout.LayoutParams(0,-2,1));
            } else {
                Button edit = smallButton("Edytuj"); edit.setOnClickListener(v -> showForm(s));
                Button archive = smallButton("Do kosza"); archive.setOnClickListener(v -> { viewModel.archive(s.getId()); refresh(); });
                row.addView(edit, new LinearLayout.LayoutParams(0,-2,1));
                row.addView(archive, new LinearLayout.LayoutParams(0,-2,1));
            }
            card.addView(row); list.addView(card);
        }
    }

    private Button smallButton(String label) {
        Button b = new Button(this); b.setText(label); b.setTextSize(12); b.setAllCaps(false);
        b.setBackground(shape(Color.rgb(231,239,244), 14)); b.setTextColor(navy); return b;
    }

    private void showForm(Student student) {
        LinearLayout form = new LinearLayout(this); form.setPadding(8,4,8,4); form.setOrientation(LinearLayout.VERTICAL);
        EditText first = field("Imię", student == null ? "" : student.getFirstName());
        EditText last = field("Nazwisko", student == null ? "" : student.getLastName());
        EditText email = field("Adres e-mail", student == null ? "" : student.getEmail());
        EditText course = field("Kierunek studiów", student == null ? "" : student.getCourse());
        form.addView(first); form.addView(last); form.addView(email); form.addView(course);
        new AlertDialog.Builder(this).setTitle(student == null ? "Nowy student" : "Edytuj studenta")
            .setView(form).setNegativeButton("Anuluj", null)
            .setPositiveButton("Zapisz", (d,w) -> {
                boolean ok = student == null
                    ? viewModel.add(first.getText().toString(),last.getText().toString(),email.getText().toString(),course.getText().toString())
                    : viewModel.update(student.getId(),first.getText().toString(),last.getText().toString(),email.getText().toString(),course.getText().toString());
                if (!ok) Toast.makeText(this,"Uzupełnij pola i podaj poprawny e-mail.",Toast.LENGTH_LONG).show();
                refresh();
            }).show();
    }

    private EditText field(String hint, String value) {
        EditText e = new EditText(this); e.setHint(hint); e.setText(value); e.setSingleLine(true); return e;
    }

    private void confirmDelete(Student student) {
        new AlertDialog.Builder(this).setTitle("Usunąć studenta?")
            .setMessage("Tej operacji nie można cofnąć.")
            .setNegativeButton("Anuluj",null)
            .setPositiveButton("Usuń", (d,w) -> { viewModel.deleteForever(student.getId()); refresh(); }).show();
    }

    @Override protected void onResume() { super.onResume(); if (viewModel != null && list != null) refresh(); }
}

/*
 * School Timetable Management System
 * Java + Swing. Run from the folder that contains the "data" folder:
 *     javac Main.java
 *     java Main
 */

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;

// ===== Main: starts the program =====
public class Main {

    public static void main(String[] args) {
        Timetable timetable = new Timetable();
        FileHandler fileHandler = new FileHandler("data/timetable.txt");

        // load the saved classes (returns how many had to be skipped because of clashes)
        int skipped = fileHandler.load(timetable);

        SwingUtilities.invokeLater(() -> {
            TimetableGUI gui = new TimetableGUI(timetable, fileHandler);
            gui.setVisible(true);
            if (skipped > 0) {
                JOptionPane.showMessageDialog(gui,
                        skipped + " saved class(es) were skipped because they clashed with others.");
            }
        });
    }
}

// ===== Course: a subject being taught =====
class Course {
    private String code;
    private String title;

    public Course(String code, String title) {
        this.code = code;
        this.title = title;
    }

    public String getCode() {
        return code;
    }

    public String getTitle() {
        return title;
    }
}

// ===== Lecturer =====
class Lecturer {
    private String name;

    public Lecturer(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }
}

// ===== Venue: a room, hall or lab =====
class Venue {
    private String name;

    public Venue(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }
}

// ===== StudentGroup: e.g. "300L CS - Grp A" =====
class StudentGroup {
    private String name;

    public StudentGroup(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }
}

// ===== TimetableEntry: one scheduled class =====
// It is made up of a Course, Lecturer, Venue and StudentGroup, plus the day and time.
// Hours use the 24-hour clock (13 = 1pm).
class TimetableEntry {
    private Course course;
    private Lecturer lecturer;
    private Venue venue;
    private StudentGroup group;
    private String day;
    private int startHour;
    private int endHour;

    public TimetableEntry(Course course, Lecturer lecturer, Venue venue,
                          StudentGroup group, String day, int startHour, int endHour) {
        this.course = course;
        this.lecturer = lecturer;
        this.venue = venue;
        this.group = group;
        this.day = day;
        this.startHour = startHour;
        this.endHour = endHour;
    }

    public Course getCourse() {
        return course;
    }

    public Lecturer getLecturer() {
        return lecturer;
    }

    public Venue getVenue() {
        return venue;
    }

    public StudentGroup getGroup() {
        return group;
    }

    public String getDay() {
        return day;
    }

    public int getStartHour() {
        return startHour;
    }

    public int getEndHour() {
        return endHour;
    }

    public String getTimeText() {
        return startHour + ":00 - " + endHour + ":00";
    }

    public String toString() {
        return course.getCode() + " (" + group.getName() + ") on " + day + " " + getTimeText();
    }
}

// ===== ConflictChecker: looks for clashes =====
class ConflictChecker {

    // Returns a message describing the clash, or null if there is no clash.
    // "skip" is the old version of an entry being edited, so it doesn't clash with itself.
    public String check(TimetableEntry newEntry, ArrayList<TimetableEntry> entries, TimetableEntry skip) {
        for (TimetableEntry old : entries) {
            if (old == skip) {
                continue;
            }
            if (!overlaps(newEntry, old)) {
                continue;
            }
            if (newEntry.getLecturer().getName().equalsIgnoreCase(old.getLecturer().getName())) {
                return newEntry.getLecturer().getName() + " is already teaching " + old;
            }
            if (newEntry.getVenue().getName().equalsIgnoreCase(old.getVenue().getName())) {
                return newEntry.getVenue().getName() + " is already booked for " + old;
            }
            if (newEntry.getGroup().getName().equalsIgnoreCase(old.getGroup().getName())) {
                return newEntry.getGroup().getName() + " already has " + old;
            }
        }
        return null;
    }

    // Two classes overlap if they are on the same day and their hours cross over.
    private boolean overlaps(TimetableEntry a, TimetableEntry b) {
        return a.getDay().equals(b.getDay())
                && a.getStartHour() < b.getEndHour()
                && b.getStartHour() < a.getEndHour();
    }
}

// ===== Timetable: keeps the list of all classes =====
class Timetable {
    public static final String[] DAYS = {"Monday", "Tuesday", "Wednesday", "Thursday", "Friday"};

    private ArrayList<TimetableEntry> entries = new ArrayList<>();
    private ConflictChecker checker = new ConflictChecker();

    // Adds a class. Returns null if it worked, or the clash message if it didn't.
    public String addEntry(TimetableEntry entry) {
        String problem = checker.check(entry, entries, null);
        if (problem == null) {
            entries.add(entry);
        }
        return problem;
    }

    // Replaces an old entry with an edited one. Same return rule as addEntry.
    public String editEntry(TimetableEntry oldEntry, TimetableEntry newEntry) {
        String problem = checker.check(newEntry, entries, oldEntry);
        if (problem == null) {
            int position = entries.indexOf(oldEntry);
            entries.set(position, newEntry);
        }
        return problem;
    }

    public void removeEntry(TimetableEntry entry) {
        entries.remove(entry);
    }

    public int getCount() {
        return entries.size();
    }

    // Finds classes matching the keyword (course, lecturer, venue or group) on the chosen day.
    // Use "" for no keyword and "All Days" for every day. Results are sorted by day and time.
    public ArrayList<TimetableEntry> search(String keyword, String day) {
        keyword = keyword.trim().toLowerCase();
        ArrayList<TimetableEntry> results = new ArrayList<>();

        for (TimetableEntry e : entries) {
            boolean dayMatches = day.equals("All Days") || e.getDay().equals(day);
            boolean textMatches = keyword.equals("")
                    || e.getCourse().getCode().toLowerCase().contains(keyword)
                    || e.getCourse().getTitle().toLowerCase().contains(keyword)
                    || e.getLecturer().getName().toLowerCase().contains(keyword)
                    || e.getVenue().getName().toLowerCase().contains(keyword)
                    || e.getGroup().getName().toLowerCase().contains(keyword);
            if (dayMatches && textMatches) {
                results.add(e);
            }
        }

        results.sort((a, b) -> {
            int dayDifference = dayNumber(a.getDay()) - dayNumber(b.getDay());
            if (dayDifference != 0) {
                return dayDifference;
            }
            return a.getStartHour() - b.getStartHour();
        });
        return results;
    }

    public ArrayList<TimetableEntry> getAll() {
        return search("", "All Days");
    }

    private int dayNumber(String day) {
        for (int i = 0; i < DAYS.length; i++) {
            if (DAYS[i].equals(day)) {
                return i;
            }
        }
        return DAYS.length;
    }
}

// ===== FileHandler: saves and loads the classes in a text file =====
// Each line looks like:  day|startHour|endHour|code|title|group|lecturer|venue
class FileHandler {
    private String filePath;

    public FileHandler(String filePath) {
        this.filePath = filePath;
    }

    public void save(ArrayList<TimetableEntry> entries) {
        new File(filePath).getParentFile().mkdirs();   // make the data folder if it's missing
        try (PrintWriter writer = new PrintWriter(new FileWriter(filePath))) {
            for (TimetableEntry e : entries) {
                writer.println(e.getDay() + "|" + e.getStartHour() + "|" + e.getEndHour() + "|"
                        + clean(e.getCourse().getCode()) + "|" + clean(e.getCourse().getTitle()) + "|"
                        + clean(e.getGroup().getName()) + "|" + clean(e.getLecturer().getName()) + "|"
                        + clean(e.getVenue().getName()));
            }
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(null, "Could not save the timetable: " + ex.getMessage());
        }
    }

    // Loads the file into the timetable. Returns how many lines were skipped.
    public int load(Timetable timetable) {
        int skipped = 0;
        File file = new File(filePath);
        if (!file.exists()) {
            return 0;     // no file yet, so start with an empty timetable
        }
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().equals("")) {
                    continue;
                }
                String[] parts = line.split("\\|");
                if (parts.length < 8) {
                    skipped++;
                    continue;
                }
                try {
                    int start = Integer.parseInt(parts[1]);
                    int end = Integer.parseInt(parts[2]);
                    TimetableEntry entry = new TimetableEntry(
                            new Course(parts[3], parts[4]), new Lecturer(parts[6]),
                            new Venue(parts[7]), new StudentGroup(parts[5]),
                            parts[0], start, end);
                    if (timetable.addEntry(entry) != null) {
                        skipped++;      // clashes with a class that was already loaded
                    }
                } catch (NumberFormatException ex) {
                    skipped++;
                }
            }
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(null, "Could not read the timetable file: " + ex.getMessage());
        }
        return skipped;
    }

    // The "|" character separates the fields, so it can't be used inside a value.
    private String clean(String text) {
        return text.replace("|", "/");
    }
}

// ===== TimetableGUI: the main window =====
class TimetableGUI extends JFrame {
    private Timetable timetable;
    private FileHandler fileHandler;
    private ArrayList<TimetableEntry> shownEntries = new ArrayList<>();   // what the table is showing

    private DefaultTableModel tableModel;
    private JTable table;
    private JTextField searchField;
    private JComboBox<String> dayFilter;
    private JLabel statusLabel;

    public TimetableGUI(Timetable timetable, FileHandler fileHandler) {
        this.timetable = timetable;
        this.fileHandler = fileHandler;

        setTitle("School Timetable Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1100, 650);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // --- title bar ---
        JLabel titleLabel = new JLabel("School Timetable Management System");
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 22));
        titleLabel.setForeground(Color.WHITE);
        JLabel subtitleLabel = new JLabel("School of Computing  |  2026/2027 First Semester");
        subtitleLabel.setForeground(Color.WHITE);

        JPanel titlePanel = new JPanel(new BorderLayout());
        titlePanel.setBackground(new Color(25, 55, 109));
        titlePanel.setBorder(BorderFactory.createEmptyBorder(12, 18, 12, 18));
        titlePanel.add(titleLabel, BorderLayout.CENTER);
        titlePanel.add(subtitleLabel, BorderLayout.SOUTH);

        // --- search bar ---
        searchField = new JTextField(20);
        JButton searchButton = new JButton("Search");
        JButton clearButton = new JButton("Clear");

        String[] dayOptions = new String[Timetable.DAYS.length + 1];
        dayOptions[0] = "All Days";
        for (int i = 0; i < Timetable.DAYS.length; i++) {
            dayOptions[i + 1] = Timetable.DAYS[i];
        }
        dayFilter = new JComboBox<>(dayOptions);

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 10));
        searchPanel.add(new JLabel("Search (course, lecturer, venue, group):"));
        searchPanel.add(searchField);
        searchPanel.add(searchButton);
        searchPanel.add(clearButton);
        searchPanel.add(new JLabel("   Day:"));
        searchPanel.add(dayFilter);

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(titlePanel, BorderLayout.NORTH);
        topPanel.add(searchPanel, BorderLayout.SOUTH);
        add(topPanel, BorderLayout.NORTH);

        // --- timetable table ---
        String[] columns = {"Day", "Time", "Course Code", "Course Title", "Group", "Lecturer", "Venue"};
        tableModel = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int row, int column) {
                return false;      // the table is read-only; editing is done with the Edit button
            }
        };
        table = new JTable(tableModel);
        table.setRowHeight(26);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        add(new JScrollPane(table), BorderLayout.CENTER);

        // --- buttons at the bottom ---
        JButton addButton = new JButton("Add Entry");
        JButton editButton = new JButton("Edit Entry");
        JButton deleteButton = new JButton("Delete Entry");
        statusLabel = new JLabel();

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        buttonPanel.add(addButton);
        buttonPanel.add(editButton);
        buttonPanel.add(deleteButton);

        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.add(buttonPanel, BorderLayout.WEST);
        bottomPanel.add(statusLabel, BorderLayout.EAST);
        add(bottomPanel, BorderLayout.SOUTH);

        // --- what each control does ---
        searchButton.addActionListener(e -> refreshTable());
        searchField.addActionListener(e -> refreshTable());      // pressing Enter also searches
        dayFilter.addActionListener(e -> refreshTable());
        clearButton.addActionListener(e -> {
            searchField.setText("");
            dayFilter.setSelectedIndex(0);
            refreshTable();
        });
        addButton.addActionListener(e -> addEntry());
        editButton.addActionListener(e -> editEntry());
        deleteButton.addActionListener(e -> deleteEntry());

        refreshTable();
    }

    // Fills the table with the classes that match the search box and day filter.
    private void refreshTable() {
        shownEntries = timetable.search(searchField.getText(), (String) dayFilter.getSelectedItem());

        tableModel.setRowCount(0);      // remove the old rows
        for (TimetableEntry e : shownEntries) {
            tableModel.addRow(new Object[]{
                    e.getDay(), e.getTimeText(), e.getCourse().getCode(), e.getCourse().getTitle(),
                    e.getGroup().getName(), e.getLecturer().getName(), e.getVenue().getName()});
        }
        statusLabel.setText("Showing " + shownEntries.size() + " of " + timetable.getCount() + " classes   ");
    }

    private void addEntry() {
        TimetableEntry entry = showForm("Add Timetable Entry", null);
        if (entry == null) {
            return;     // the user pressed Cancel
        }
        String problem = timetable.addEntry(entry);
        if (problem != null) {
            JOptionPane.showMessageDialog(this, problem, "Scheduling conflict", JOptionPane.ERROR_MESSAGE);
            return;
        }
        searchField.setText("");        // clear the filters so the new class shows up
        dayFilter.setSelectedIndex(0);
        fileHandler.save(timetable.getAll());
        refreshTable();
    }

    private void editEntry() {
        TimetableEntry selected = getSelectedEntry();
        if (selected == null) {
            return;
        }
        TimetableEntry updated = showForm("Edit Timetable Entry", selected);
        if (updated == null) {
            return;
        }
        String problem = timetable.editEntry(selected, updated);
        if (problem != null) {
            JOptionPane.showMessageDialog(this, problem, "Scheduling conflict", JOptionPane.ERROR_MESSAGE);
            return;
        }
        fileHandler.save(timetable.getAll());
        refreshTable();
    }

    private void deleteEntry() {
        TimetableEntry selected = getSelectedEntry();
        if (selected == null) {
            return;
        }
        int answer = JOptionPane.showConfirmDialog(this, "Delete this class?\n" + selected,
                "Confirm delete", JOptionPane.YES_NO_OPTION);
        if (answer == JOptionPane.YES_OPTION) {
            timetable.removeEntry(selected);
            fileHandler.save(timetable.getAll());
            refreshTable();
        }
    }

    // Returns the entry for the selected row, or null (with a message) if nothing is selected.
    private TimetableEntry getSelectedEntry() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a row in the table first.");
            return null;
        }
        return shownEntries.get(row);
    }

    // Shows the form for adding/editing a class. "old" is the entry being edited (null when adding).
    // Returns the new entry, or null if the user cancels.
    private TimetableEntry showForm(String title, TimetableEntry old) {
        JTextField codeField = new JTextField(20);
        JTextField titleField = new JTextField(20);
        JTextField groupField = new JTextField(20);
        JTextField lecturerField = new JTextField(20);
        JTextField venueField = new JTextField(20);
        JComboBox<String> dayBox = new JComboBox<>(Timetable.DAYS);

        Integer[] startHours = new Integer[11];     // 7 to 17
        for (int i = 0; i < startHours.length; i++) {
            startHours[i] = 7 + i;
        }
        Integer[] endHours = new Integer[11];       // 8 to 18
        for (int i = 0; i < endHours.length; i++) {
            endHours[i] = 8 + i;
        }
        JComboBox<Integer> startBox = new JComboBox<>(startHours);
        JComboBox<Integer> endBox = new JComboBox<>(endHours);
        endBox.setSelectedIndex(1);                 // default to a 2-hour class

        if (old != null) {      // editing: fill the form with the current details
            codeField.setText(old.getCourse().getCode());
            titleField.setText(old.getCourse().getTitle());
            groupField.setText(old.getGroup().getName());
            lecturerField.setText(old.getLecturer().getName());
            venueField.setText(old.getVenue().getName());
            dayBox.setSelectedItem(old.getDay());
            startBox.setSelectedItem(old.getStartHour());
            endBox.setSelectedItem(old.getEndHour());
        }

        JPanel panel = new JPanel(new GridLayout(0, 2, 8, 8));
        panel.add(new JLabel("Course code:"));
        panel.add(codeField);
        panel.add(new JLabel("Course title:"));
        panel.add(titleField);
        panel.add(new JLabel("Student group:"));
        panel.add(groupField);
        panel.add(new JLabel("Lecturer:"));
        panel.add(lecturerField);
        panel.add(new JLabel("Venue:"));
        panel.add(venueField);
        panel.add(new JLabel("Day:"));
        panel.add(dayBox);
        panel.add(new JLabel("Start hour (24-hour, 13 = 1pm):"));
        panel.add(startBox);
        panel.add(new JLabel("End hour (24-hour):"));
        panel.add(endBox);

        while (true) {      // keep showing the form until it is filled in properly or cancelled
            int choice = JOptionPane.showConfirmDialog(this, panel, title,
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (choice != JOptionPane.OK_OPTION) {
                return null;
            }

            String code = codeField.getText().trim();
            String courseTitle = titleField.getText().trim();
            String group = groupField.getText().trim();
            String lecturer = lecturerField.getText().trim();
            String venue = venueField.getText().trim();
            int start = (Integer) startBox.getSelectedItem();
            int end = (Integer) endBox.getSelectedItem();

            if (code.equals("") || courseTitle.equals("") || group.equals("")
                    || lecturer.equals("") || venue.equals("")) {
                JOptionPane.showMessageDialog(this, "Please fill in every field.");
            } else if (end <= start) {
                JOptionPane.showMessageDialog(this, "The end hour must be after the start hour.");
            } else {
                return new TimetableEntry(new Course(code, courseTitle), new Lecturer(lecturer),
                        new Venue(venue), new StudentGroup(group), (String) dayBox.getSelectedItem(),
                        start, end);
            }
        }
    }
}

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

// all tests passed 12/10/2026
public class CollegeEmployeeSystemTests {
    private CollegeEmployeeSystem sys;
    private FacultyMember noah;   //  max 9
    private FacultyMember mina;   //  max 18 hours
    private Employee zoe;         // manager, not faculty
    private Course sn1;
    private Course pr2;
    private Course db1;

    // runs before every test so each one gets a fresh system, searched @BeforeEach up.
    @BeforeEach
    public void setUp() {
        sys = new CollegeEmployeeSystem();
        sys.addEmployee(new DepartmentManager("E002", "John", 5000, "IT", 500));
        sys.addEmployee(new FullTimeFaculty("E003", "Doe", 4000, "Programming", 500));
        sys.addEmployee(new PartTimeFaculty("E001", "Lee", 1500, "Mathematics", 300));
        noah = (FacultyMember) sys.getEmployeeById("E001");
        mina = (FacultyMember) sys.getEmployeeById("E003");
        zoe = sys.getEmployeeById("E002");

        sn1 = new LectureCourse("420-SN1-RE", "Programming in Science", "CST", 6, 30);
        pr2 = new LabCourse("420-PR2-RE", "Programming Lab", "CST", 6, 24);
        db1 = new LectureCourse("420-DB1-RE", "Databases", "CST", 6, 30);
        sys.addCourse(sn1);
        sys.addCourse(pr2);
        sys.addCourse(db1);
    }

    // Part A: courses

    @Test
    public void addNewCourse() {
        assertTrue(sys.addCourse(new LabCourse("420-NEW-RE", "New", "CST", 3, 20)));
    }

    @Test
    public void duplicateCodeRejectedEvenWithDifferentCase() {
        assertFalse(sys.addCourse(new LabCourse("420-sn1-re", "copy", "CST", 3, 20)));
    }

    @Test
    public void findCourseIgnoresCaseAndSpaces() {
        assertNotNull(sys.findCourseByCode(" 420-sn1-re "));
    }

    @Test
    public void findMissingCourseReturnsNull() {
        assertNull(sys.findCourseByCode("000-XXX-00"));
    }

    @Test
    public void courseTypes() {
        assertEquals("Lecture", sn1.getCourseType());
        assertEquals("Lab", pr2.getCourseType());
    }

    @Test
    public void blankTitleThrows() {
        assertThrows(InvalidCourseException.class,
                () -> new LectureCourse("420-ABC-RE", "", "CST", 3, 30));
    }

    @Test
    public void zeroHoursThrows() {
        assertThrows(InvalidCourseException.class,
                () -> new LabCourse("420-ABC-RE", "Title", "CST", 0, 30));
    }

    @Test
    public void negativeCapacityThrows() {
        assertThrows(InvalidCourseException.class,
                () -> new LabCourse("420-ABC-RE", "Title", "CST", 3, -1));
    }

    // Part B: assignments

    @Test
    public void validAssignment() {
        assertTrue(sys.assignFaculty(noah, sn1, 4, "Fall 2026"));
        assertEquals(4, sys.getAssignedHours(noah, "Fall 2026"));
    }

    @Test
    public void duplicateAssignmentThrows() {
        sys.assignFaculty(noah, sn1, 3, "Fall 2026");
        assertThrows(InvalidTeachingAssignmentException.class,
                () -> sys.assignFaculty(noah, sn1, 3, "Fall 2026"));
    }

    @Test
    public void duplicateAssignmentIgnoresSemesterCase() {
        sys.assignFaculty(noah, sn1, 3, "Fall 2026");
        assertThrows(InvalidTeachingAssignmentException.class,
                () -> sys.assignFaculty(noah, sn1, 3, "fall 2026"));
    }

    @Test
    public void hoursAboveCourseHoursThrows() {
        assertThrows(InvalidTeachingAssignmentException.class,
                () -> sys.assignFaculty(mina, sn1, 7, "Fall 2026"));
    }

    @Test
    public void zeroHoursAssignmentThrows() {
        assertThrows(InvalidTeachingAssignmentException.class,
                () -> sys.assignFaculty(mina, sn1, 0, "Fall 2026"));
    }

    @Test
    public void blankSemesterThrows() {
        assertThrows(InvalidTeachingAssignmentException.class,
                () -> sys.assignFaculty(mina, sn1, 3, "  "));
    }

    @Test
    public void nonFacultyCantBeAssigned() {
        assertThrows(InvalidTeachingAssignmentException.class,
                () -> sys.assignFaculty(zoe, sn1, 3, "Fall 2026"));
    }

    @Test
    public void unregisteredCourseThrows() {
        Course notAdded = new LabCourse("999-ZZZ-RE", "Not added", "CST", 3, 10);
        assertThrows(InvalidTeachingAssignmentException.class,
                () -> sys.assignFaculty(noah, notAdded, 2, "Fall 2026"));
    }

    @Test
    public void failedAssignmentChangesNothing() {
        sys.assignFaculty(noah, sn1, 4, "Fall 2026");
        assertThrows(InvalidTeachingAssignmentException.class,
                () -> sys.assignFaculty(noah, pr2, 6, "Fall 2026"));   // 10 > 9
        assertEquals(4, sys.getAssignedHours(noah, "Fall 2026"));
        assertEquals(1, sys.getTeachingAssignments().size());
    }

    // workload limits, through the TeachingEligible interface

    @Test
    public void maximumHoursComeFromTheInterface() {
        TeachingEligible partTime = noah;
        TeachingEligible fullTime = mina;
        assertEquals(9, partTime.getMaximumTeachingHours());
        assertEquals(18, fullTime.getMaximumTeachingHours());
    }

    @Test
    public void partTimeOverNineThrows() {
        sys.assignFaculty(noah, sn1, 6, "Fall 2026");
        assertThrows(InvalidTeachingAssignmentException.class,
                () -> sys.assignFaculty(noah, pr2, 4, "Fall 2026"));
    }

    @Test
    public void partTimeExactlyNineWorks() {
        sys.assignFaculty(noah, sn1, 6, "Fall 2026");
        assertTrue(sys.assignFaculty(noah, pr2, 3, "Fall 2026"));
        assertEquals(9, sys.getAssignedHours(noah, "Fall 2026"));
    }

    @Test
    public void limitIsPerSemester() {
        sys.assignFaculty(noah, sn1, 6, "Fall 2026");
        sys.assignFaculty(noah, pr2, 3, "Fall 2026");
        assertTrue(sys.assignFaculty(noah, db1, 6, "Winter 2027"));
    }

    @Test
    public void fullTimeEighteenWorksNineteenDoesnt() {
        Course extra = new LectureCourse("420-EXT-RE", "Extra", "CST", 6, 30);
        sys.addCourse(extra);
        sys.assignFaculty(mina, sn1, 6, "Fall 2026");
        sys.assignFaculty(mina, pr2, 6, "Fall 2026");
        sys.assignFaculty(mina, db1, 6, "Fall 2026");
        assertEquals(18, sys.getAssignedHours(mina, "Fall 2026"));
        assertThrows(InvalidTeachingAssignmentException.class,
                () -> sys.assignFaculty(mina, extra, 1, "Fall 2026"));
    }

    // removals

    @Test
    public void courseWithAssignmentCantBeRemoved() {
        sys.assignFaculty(mina, sn1, 3, "Fall 2026");
        assertThrows(InvalidCourseException.class, () -> sys.removeCourse("420-SN1-RE"));
        assertNotNull(sys.findCourseByCode("420-SN1-RE"));
    }

    @Test
    public void facultyWithAssignmentCantBeRemoved() {
        sys.assignFaculty(mina, sn1, 3, "Fall 2026");
        assertThrows(InvalidEmployeeException.class, () -> sys.removeEmployee("E003"));
    }

    @Test
    public void removeAssignmentTwice() {
        sys.assignFaculty(mina, sn1, 3, "Fall 2026");
        assertTrue(sys.removeAssignment(mina, sn1, "Fall 2026"));
        assertFalse(sys.removeAssignment(mina, sn1, "Fall 2026"));
        assertEquals(0, sys.getAssignedHours(mina, "Fall 2026"));
    }

    @Test
    public void courseCanBeRemovedAfterAssignmentIsGone() {
        sys.assignFaculty(mina, sn1, 3, "Fall 2026");
        sys.removeAssignment(mina, sn1, "Fall 2026");
        assertTrue(sys.removeCourse("420-SN1-RE"));
        assertNull(sys.findCourseByCode("420-SN1-RE"));
        assertTrue(sys.addCourse(new LabCourse("420-SN1-RE", "Reused code", "CST", 2, 10)));
    }

    @Test
    public void removeMissingCourseIsFalse() {
        assertFalse(sys.removeCourse("000-XXX-00"));
    }

    // Part C: reports (only checking the important words, not the exact format)

    @Test
    public void facultyReportShowsNameIdAndCourse() {
        sys.assignFaculty(noah, sn1, 6, "Fall 2026");
        String report = sys.facultyWorkloadReport("Fall 2026");
        assertTrue(report.contains(noah.getName()));
        assertTrue(report.contains("E001"));
        assertTrue(report.contains("420-SN1-RE"));
    }

    @Test
    public void facultyReportIgnoresSemesterCase() {
        sys.assignFaculty(noah, sn1, 6, "Fall 2026");
        assertTrue(sys.facultyWorkloadReport("fall 2026").contains("420-SN1-RE"));
    }

    @Test
    public void facultyReportOtherSemesterHasNoCourses() {
        sys.assignFaculty(noah, sn1, 6, "Fall 2026");
        assertFalse(sys.facultyWorkloadReport("Winter 2027").contains("420-SN1-RE"));
    }

    @Test
    public void courseReportShowsCodeTypeAndFaculty() {
        sys.assignFaculty(noah, sn1, 6, "Fall 2026");
        String report = sys.courseAssignmentReport("Fall 2026");
        assertTrue(report.contains("420-SN1-RE"));
        assertTrue(report.contains("Lecture"));
        assertTrue(report.contains(noah.getName()));
    }

    @Test
    public void departmentSummaryShowsDepartment() {
        sys.assignFaculty(noah, sn1, 6, "Fall 2026");
        assertTrue(sys.departmentSummary("Fall 2026").contains("CST"));
    }

    @Test
    public void recursiveDisplayListsEveryCourse() {
        String text = sys.getCoursesRecursive();
        assertTrue(text.contains("420-SN1-RE"));
        assertTrue(text.contains("420-PR2-RE"));
        assertTrue(text.contains("420-DB1-RE"));
        assertEquals(3, text.split("\n").length);   // one line per course
    }

    @Test
    public void recursiveDisplayOfNoCoursesGivesMessage() {
        assertTrue(new CollegeEmployeeSystem().getCoursesRecursive().contains("No courses"));
    }

    @Test
    public void assignByIdUsesTheStoredObjects() {
        assertTrue(sys.assignFaculty("E001", "420-sn1-re", 4, "Fall 2026"));
        assertEquals(4, sys.getAssignedHours(noah, "Fall 2026"));
    }

    // added all the bonus mark method tests below:
    @Test
    public void historyRecordsAddsAndRemoves() {
        sys.assignFaculty(noah, sn1, 3, "Fall 2026");
        sys.removeAssignment(noah, sn1, "Fall 2026");
        assertEquals(2, sys.getHistoryCount());
        assertTrue(sys.getAssignmentHistory().contains("added"));
        assertTrue(sys.getAssignmentHistory().contains("removed"));
    }

    @Test
    public void failedAssignmentIsNotInHistory() {
        assertThrows(InvalidTeachingAssignmentException.class,
                () -> sys.assignFaculty(noah, sn1, 7, "Fall 2026"));
        assertEquals(0, sys.getHistoryCount());
    }

    @Test
    public void suggestionsListFacultyWhoFitFirst() {
        String text = sys.suggestFaculty("420-SN1-RE", 4, "Fall 2026");
        assertTrue(text.indexOf("E003") < text.indexOf("E001"));
        assertFalse(text.contains("E002"));
    }

    @Test
    public void suggestionsSkipFullAndAlreadyAssignedFaculty() {
        sys.assignFaculty(noah, sn1, 6, "Fall 2026");
        sys.assignFaculty(noah, pr2, 3, "Fall 2026");                // Lee now at 9 / 9
        assertFalse(sys.suggestFaculty("420-DB1-RE", 1, "Fall 2026").contains("E001"));
        sys.assignFaculty(mina, db1, 3, "Fall 2026");
        assertFalse(sys.suggestFaculty("420-DB1-RE", 3, "Fall 2026").contains("E003"));
    }

    @Test
    public void suggestionHoursAboveCourseHoursThrow() {
        assertThrows(InvalidTeachingAssignmentException.class, () -> sys.suggestFaculty("420-SN1-RE", 7, "Fall 2026"));
    }

    @Test
    public void facultyMembersListExcludesManagers() {
        assertEquals(2, sys.getFacultyMembers().size());
    }
}
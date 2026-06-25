# EduGraph – Adaptive Learning Platform

**A comprehensive Java console application demonstrating Data Structures and Algorithms in action.**

## 📋 Project Overview

EduGraph is an adaptive learning platform that recommends courses based on student profiles, assessment performance, completed courses, and interests. This project showcases practical implementation of 15+ DSA algorithms in a real-world educational system.

## 🎯 Features

### Home Screen
1. **Register Student** — Dynamic registration with persistent storage
2. **Student Login** — Secure authentication
3. **Admin Login** — Administrative dashboard
4. **Exit**

### Student Dashboard (15 Features)
1. **Take Assessment** — 5 MCQ questions (Random Shuffle Algorithm)
2. **AI Course Recommendation** — Weighted scoring with prerequisite checking
3. **Search Course** — BST-based search with linear scan
4. **Student Profile** — Complete academic profile display
5. **Search Student** — B-Tree indexed search
6. **Student Ranking** — AVL Tree + Merge Sort
7. **Learning Path** — LIS (Longest Increasing Subsequence) + Activity Selection
8. **Course Completion Order** — Topological Sort (Kahn's Algorithm)
9. **Learning Route Planner** — Dijkstra's Algorithm + Bellman-Ford
10. **Credit Optimization** — 0/1 Knapsack (Dynamic Programming)
11. **Curriculum Analysis** — DFS + Floyd-Warshall
12. **Assessment Performance** — B+ Tree sorted display
13. **Academic Statistics** — Fenwick Tree + Segment Tree
14. **Top Performers** — Quick Sort (descending CGPA)
15. **Course Popularity** — Heap Sort by enrollment count

### Admin Dashboard
- View all registered students
- Search student by name or ID
- Delete student
- View summary statistics (average CGPA, attendance, etc.)

## 🛠️ Technologies & Algorithms Implemented

### Trees
- **BST (Binary Search Tree)** — Course/student indexing
- **AVL Tree** — Self-balancing student rankings
- **B-Tree** — Multi-level course indexing
- **B+ Tree** — Course catalogue with range queries
- **Fenwick Tree (BIT)** — Prefix-sum score aggregation
- **Segment Tree** — Range-max queries on assessment scores

### Graphs
- **BFS (Breadth-First Search)** — Learning path exploration
- **DFS (Depth-First Search)** — Curriculum dependency analysis
- **Topological Sort** — Course prerequisite ordering
- **Dijkstra's Algorithm** — Shortest learning path
- **Bellman-Ford Algorithm** — Handles negative weights (alternative paths)
- **Floyd-Warshall Algorithm** — All-pairs shortest paths

### Sorting
- **Merge Sort** — Student ranking (descending CGPA)
- **Heap Sort** — Course popularity sorting
- **Quick Sort** — Top performer ranking

### Dynamic Programming
- **Knapsack (0/1)** — Credit budget optimization
- **Longest Increasing Subsequence (LIS)** — Progressive learning path

### Greedy Algorithms
- **Activity Selection** — Non-overlapping study schedule

## 📦 Project Structure

```
EduGraph/
├── src/
│   └── com/
│       └── edugraph/
│           ├── main/
│           │   ├── EduGraphApp.java          (Entry point)
│           │   ├── StudentDashboard.java     (Student UI controller)
│           │   ├── AdminDashboard.java       (Admin UI controller)
│           │   └── RegistrationService.java  (Registration handler)
│           ├── model/
│           │   ├── Student.java              (Student entity)
│           │   ├── Course.java               (Course entity)
│           │   └── Question.java             (Assessment question)
│           ├── database/
│           │   ├── StudentDatabase.java      (Persistent storage)
│           │   └── CourseDatabase.java       (In-memory course catalogue)
│           ├── algorithms/
│           │   ├── GraphAlgorithms.java      (BFS, DFS, Dijkstra, etc.)
│           │   ├── SortingAlgorithms.java    (Merge, Heap, Quick Sort)
│           │   ├── DPAlgorithms.java         (Knapsack, LIS)
│           │   └── GreedyAlgorithms.java     (Activity Selection)
│           ├── tree/
│           │   ├── BST.java                  (Binary Search Tree)
│           │   ├── AVLTree.java              (Self-balancing tree)
│           │   ├── BTree.java                (B-Tree)
│           │   ├── BPlusTree.java            (B+ Tree)
│           │   ├── FenwickTree.java          (Binary Indexed Tree)
│           │   └── SegmentTree.java          (Range query tree)
│           ├── graph/
│           │   └── CourseGraph.java          (Directed weighted graph)
│           ├── service/
│           │   ├── RecommendationEngine.java (AI recommendation logic)
│           │   ├── AssessmentService.java    (Assessment handler)
│           │   ├── CourseService.java        (Course operations)
│           │   ├── StudentService.java       (Student analytics)
│           │   └── LearningPathService.java  (Path planning)
│           └── util/
│               └── ConsoleUtils.java         (UI formatting utilities)
├── bin/                                      (Compiled .class files)
├── students.txt                              (Persistent student data)
├── .project                                  (Eclipse project config)
├── .classpath                                (Eclipse classpath)
└── README.md                                 (This file)
```

## 🚀 How to Run

### Using Eclipse IDE

1. **Import Project:**
   - Open Eclipse
   - File → Import → General → Existing Projects into Workspace
   - Select Root Directory: `c:\DSAT3Endproj`
   - Click Finish

2. **Run Application:**
   - Right-click on `EduGraphApp.java`
   - Select "Run As" → "Java Application"

### Using Command Line

```cmd
# Navigate to project directory
cd c:\DSAT3Endproj

# Compile all Java files
javac -d bin -sourcepath src src\com\edugraph\main\EduGraphApp.java

# Run the application
java -cp bin com.edugraph.main.EduGraphApp
```

## 📚 Sample Usage

### 1. Register a New Student
- Choose option **[1] Register Student**
- Enter: Student ID, Name, Password, Department, Semester, CGPA, Attendance, Credits
- Data is saved to `students.txt`

### 2. Login as Student
- Choose option **[2] Student Login**
- Enter credentials: ID and Password
- Access all 15 student features

### 3. Take Assessment
- From Student Dashboard, choose **[1] Take Assessment**
- Answer 5 MCQ questions (each worth 20 marks)
- Score is saved to student profile

### 4. Get Course Recommendations
- Choose **[2] AI Course Recommendation**
- System analyzes: CGPA, attendance, assessment score, interests, prerequisites
- Displays top 5 recommended courses with confidence levels

### 5. View Analytics
- **Student Ranking** — AVL Tree sorted by CGPA
- **Academic Statistics** — Fenwick + Segment Tree analysis
- **Top Performers** — Quick Sort ranking
- **Course Popularity** — Heap Sort by enrollment

### 6. Admin Panel
- Login with: **admin / admin123**
- View all students
- Search or delete students
- View aggregate statistics

## 🎨 Console UI Features

- Professional loading screen with system initialization
- Color-coded output (ANSI colors):
  - **Cyan** — Headers & borders
  - **Green** — Success messages
  - **Yellow** — Warnings & sections
  - **Red** — Errors
  - **Purple** — Algorithm info boxes
- Progress bars for learning completion
- Algorithm info display: name, execution time, time complexity
- Formatted tables and structured output

## 💾 Data Persistence

**File:** `students.txt`

**Format (pipe-delimited):**
```
id|name|password|dept|semester|cgpa|attendance|credits|assessmentScore|courses|interests
```

**Example:**
```
STU001|Alice Johnson|pass123|CS|4|8.5|85.0|60|80|CS101,CS102,CS201|ai,web,database
```

- Automatically loaded on application startup
- Saved after each registration, update, or deletion
- Supports unlimited student records

## 🔒 Security

- Password authentication for students
- Admin credentials: **admin / admin123** (hardcoded for demo)
- Input validation for all user inputs
- Error handling for file I/O operations

## 📊 Included Sample Data

**20+ Courses Pre-seeded:**
- Computer Science: CS101–CS601 (12 courses)
- Mathematics: MATH101–MATH401 (4 courses)
- Electronics: EC101–EC401 (4 courses)

**Course Attributes:**
- ID, Name, Department, Credits, Semester, Difficulty (1.0–5.0)
- Prerequisites, Tags (for recommendations), Enrollment count

## 🧪 Testing Checklist

- ✅ Student registration and persistence
- ✅ Student login authentication
- ✅ Assessment scoring and storage
- ✅ Course search (BST-based)
- ✅ Student ranking (AVL + Merge Sort)
- ✅ Learning path (BFS)
- ✅ Course completion order (Topological Sort)
- ✅ Route planner (Dijkstra, Bellman-Ford)
- ✅ Credit optimization (Knapsack)
- ✅ Curriculum analysis (DFS, Floyd-Warshall)
- ✅ Assessment performance (B+ Tree)
- ✅ Academic statistics (Fenwick, Segment Tree)
- ✅ Top performers (Quick Sort)
- ✅ Course popularity (Heap Sort)
- ✅ Activity selection (Greedy)
- ✅ Admin CRUD operations

## 🎓 Educational Value

This project demonstrates:
- **Real-world DSA application** in educational domain
- **Clean code architecture** with proper package structure
- **OOP principles** — encapsulation, separation of concerns
- **Service layer pattern** — business logic separation
- **File-based persistence** without database dependency
- **Algorithm complexity analysis** — each feature displays O-notation
- **Professional UI/UX** in console environment

## 👥 Default Users

**Admin:**
- Username: `admin`
- Password: `admin123`

**Sample Students:** (register new students to test)

## 📝 Notes

- No external dependencies required — pure Java
- Tested with Java 8+ (compatible with Java 17)
- Cross-platform (Windows, macOS, Linux)
- All algorithms implemented from scratch
- No third-party libraries used
- Professional-grade code documentation

## 🏆 Key Highlights

✨ **15+ DSA algorithms** in a single cohesive application  
✨ **6 Tree types** — BST, AVL, B-Tree, B+Tree, Fenwick, Segment  
✨ **6 Graph algorithms** — BFS, DFS, Topological, Dijkstra, Bellman-Ford, Floyd-Warshall  
✨ **3 Sorting algorithms** — Merge, Heap, Quick  
✨ **2 DP algorithms** — Knapsack, LIS  
✨ **1 Greedy algorithm** — Activity Selection  
✨ **Persistent storage** — File-based student database  
✨ **Professional console UI** — Loading screens, colors, progress bars  
✨ **Complete CRUD** — Create, Read, Update, Delete students  
✨ **AI-style recommendations** — Weighted scoring engine  

## 📄 License

This project is created for educational purposes as a final-year DSA demonstration project.

---

**Built with ❤️ using Java, Data Structures, and Algorithms**

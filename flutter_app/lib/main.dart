
import 'package:material_ui/material_ui.dart';
import 'models/task.dart';
import 'screens/home_screen.dart';

void main() {
  runApp(const StudyStatsApp());
}

class StudyStatsApp extends StatelessWidget {
  const StudyStatsApp({super.key});

  @override
  Widget build(BuildContext context) {
    // Temporary sample data for testing.
    // Android integration will supply real tasks later.
    final List<Task> sampleTasks = [
      const Task(
        id: 1,
        title: 'Revise Algorithms',
        subject: 'Algorithms',
        isDone: true,
      ),
      const Task(
        id: 2,
        title: 'Study Sorting',
        subject: 'Algorithms',
        isDone: false,
      ),
      const Task(
        id: 3,
        title: 'Database Assignment',
        subject: 'Database',
        isDone: true,
      ),
      const Task(
        id: 4,
        title: 'Study SQL',
        subject: 'Database',
        isDone: false,
      ),
      const Task(
        id: 5,
        title: 'Network Revision',
        subject: 'Networking',
        isDone: true,
      ),
    ];

    return MaterialApp(
      debugShowCheckedModeBanner: false,
      title: 'Study Stats',
      theme: ThemeData(
        colorScheme: ColorScheme.fromSeed(
          seedColor: Colors.blue,
        ),
        useMaterial3: true,
      ),
      home: HomeScreen(tasks: sampleTasks),
    );
  }
}

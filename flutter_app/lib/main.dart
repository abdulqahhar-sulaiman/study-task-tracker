import 'package:material_ui/material_ui.dart';
import 'bridge.dart';
import 'models/task.dart';
import 'screens/home_screen.dart';

void main() {
  runApp(const StudyStatsApp());
}

class StudyStatsApp extends StatefulWidget {
  const StudyStatsApp({super.key});

  @override
  State<StudyStatsApp> createState() => _StudyStatsAppState();
}

class _StudyStatsAppState extends State<StudyStatsApp> {
  // Loaded once: tasks from the Android app, or sample data.
  final Future<List<Task>> _tasks = loadTasks();

  @override
  Widget build(BuildContext context) {
    return MaterialApp(
      debugShowCheckedModeBanner: false,
      title: 'Study Stats',
      theme: ThemeData(
        colorScheme: ColorScheme.fromSeed(seedColor: Colors.blue),
        useMaterial3: true,
      ),
      home: FutureBuilder<List<Task>>(
        future: _tasks,
        builder: (context, snapshot) {
          if (!snapshot.hasData) {
            return const Scaffold(
              body: Center(child: CircularProgressIndicator()),
            );
          }
          return HomeScreen(tasks: snapshot.data!);
        },
      ),
    );
  }
}
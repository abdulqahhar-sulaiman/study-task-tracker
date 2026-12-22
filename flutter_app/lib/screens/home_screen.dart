import 'package:material_ui/material_ui.dart';
import '../bridge.dart';
import '../models/task.dart';

class HomeScreen extends StatefulWidget {
  final List<Task> tasks;

  const HomeScreen({super.key, required this.tasks});

  @override
  State<HomeScreen> createState() => _HomeScreenState();
}

class _HomeScreenState extends State<HomeScreen> {
  late List<Task> tasks;

  @override
  void initState() {
    super.initState();
    tasks = List.from(widget.tasks);
  }

  void updateTask(Task updatedTask) {
    setState(() {
      tasks = tasks.map((task) =>
      task.id == updatedTask.id ? updatedTask : task).toList();
    });
  }

  @override
  Widget build(BuildContext context) {
    final completed = tasks.where((t) => t.isDone).length;
    final pending = tasks.length - completed;
    final subjects = tasks.map((t) => t.subject).toSet().toList();

    // The phone's Back button must also send the changes to Android.
    return PopScope(
      canPop: false,
      onPopInvokedWithResult: (didPop, result) {
        if (!didPop) returnToAndroid(tasks);
      },
      child: Scaffold(
      appBar: AppBar(title: const Text('Study Stats')),
      bottomNavigationBar: SafeArea(
        child: Padding(
          padding: const EdgeInsets.all(16),
          child: ElevatedButton(
            onPressed: () => returnToAndroid(tasks),
            child: const Text('Back to Tasks'),
          ),
        ),
      ),
      body: ListView(
        padding: const EdgeInsets.all(16),
        children: [
          const Text('Your Study Overview',
              style: TextStyle(fontSize: 23, fontWeight: FontWeight.bold)),
          const SizedBox(height: 8),
          const Text('Track your learning progress and stay productive.'),
          const SizedBox(height: 20),
          Row(
            children: [
              _SummaryCard(title: 'Total Tasks', count: tasks.length,
                  icon: Icons.assignment, color: Colors.blue),
              _SummaryCard(title: 'Completed', count: completed,
                  icon: Icons.check_circle, color: Colors.green),
              _SummaryCard(title: 'Pending', count: pending,
                  icon: Icons.pending_actions, color: Colors.orange),
            ],
          ),
          const SizedBox(height: 28),
          const Text('Subject Progress',
              style: TextStyle(fontSize: 20, fontWeight: FontWeight.bold)),
          const SizedBox(height: 12),
          ...subjects.map((subject) {
            final subjectTasks =
            tasks.where((t) => t.subject == subject).toList();
            final done = subjectTasks.where((t) => t.isDone).length;
            final progress = done / subjectTasks.length;

            return Card(
              margin: const EdgeInsets.only(bottom: 12),
              child: ListTile(
                title: Text(subject,
                    style: const TextStyle(fontWeight: FontWeight.bold)),
                subtitle: Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    const SizedBox(height: 8),
                    LinearProgressIndicator(value: progress),
                    const SizedBox(height: 6),
                    Text('$done of ${subjectTasks.length} tasks completed'),
                  ],
                ),
                trailing: const Icon(Icons.arrow_forward_ios, size: 16),
                onTap: () {
                  Navigator.push(
                    context,
                    MaterialPageRoute(
                      builder: (_) => SubjectDetailScreen(
                        subject: subject,
                        tasks: subjectTasks,
                        onTaskChanged: updateTask,
                      ),
                    ),
                  );
                },
              ),
            );
          }),
        ],
      ),
      ),
    );
  }
}

class SubjectDetailScreen extends StatefulWidget {
  final String subject;
  final List<Task> tasks;
  final Function(Task) onTaskChanged;

  const SubjectDetailScreen({
    super.key,
    required this.subject,
    required this.tasks,
    required this.onTaskChanged,
  });

  @override
  State<SubjectDetailScreen> createState() => _SubjectDetailScreenState();
}

class _SubjectDetailScreenState extends State<SubjectDetailScreen> {
  String searchText = '';
  late List<Task> subjectTasks;

  @override
  void initState() {
    super.initState();
    subjectTasks = List.from(widget.tasks);
  }
  @override
  Widget build(BuildContext context) {
    final filteredTasks = subjectTasks.where((task) =>
        task.title.toLowerCase().contains(searchText.toLowerCase())).toList();

    return Scaffold(
      appBar: AppBar(
        title: Text(widget.subject),
        leading: IconButton(
          icon: const Icon(Icons.arrow_back),
          onPressed: () => Navigator.pop(context),
        ),
      ),
      body: Padding(
        padding: const EdgeInsets.all(16),
        child: Column(
          children: [
            TextField(
              decoration: const InputDecoration(
                labelText: 'Filter tasks',
                hintText: 'Search tasks...',
                prefixIcon: Icon(Icons.search),
                border: OutlineInputBorder(),
              ),
              onChanged: (value) {
                setState(() => searchText = value);
              },
            ),
            const SizedBox(height: 16),
            Expanded(
              child: filteredTasks.isEmpty
                  ? const Center(child: Text('No matching tasks found.'))
                  : ListView(
                children: filteredTasks.map((task) {
                  return CheckboxListTile(
                    title: Text(task.title),
                    subtitle: Text(
                        task.isDone ? 'Completed' : 'Pending'),
                    value: task.isDone,
                    onChanged: (value) {
                      final updated = Task(
                        id: task.id,
                        title: task.title,
                        subject: task.subject,
                        isDone: value ?? false,
                      );

                      setState(() {
                        subjectTasks = subjectTasks.map((item) =>
                        item.id == updated.id ? updated : item).toList();
                      });

                      widget.onTaskChanged(updated);
                    },
                  );
                }).toList(),
              ),
            ),
            SizedBox(
              width: double.infinity,
              child: ElevatedButton(
                onPressed: () => Navigator.pop(context),
                child: const Text('Back to Stats'),
              ),
            ),
          ],
        ),
      ),
    );
  }
}

class _SummaryCard extends StatelessWidget {
  final String title;
  final int count;
  final IconData icon;
  final Color color;

  const _SummaryCard({
    required this.title,
    required this.count,
    required this.icon,
    required this.color,
  });

  @override
  Widget build(BuildContext context) {
    return Expanded(
      child: Card(
        child: Padding(
          padding: const EdgeInsets.symmetric(vertical: 16, horizontal: 4),
          child: Column(
            children: [
              Icon(icon, color: color, size: 26),
              const SizedBox(height: 8),
              Text('$count',
                  style: const TextStyle(
                      fontSize: 22, fontWeight: FontWeight.bold)),
              const SizedBox(height: 4),
              Text(title, textAlign: TextAlign.center,
                  style: const TextStyle(fontSize: 11)),
            ],
          ),
        ),
      ),
    );
  }
}
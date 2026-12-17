
import 'package:material_ui/material_ui.dart';
import '../models/task.dart';

class HomeScreen extends StatelessWidget {
  final List<Task> tasks;

  const HomeScreen({
    super.key,
    required this.tasks,
  });

  @override
  Widget build(BuildContext context) {
    final int totalTasks = tasks.length;
    final int completedTasks =
        tasks.where((task) => task.isDone).length;
    final int pendingTasks = totalTasks - completedTasks;

    // Group tasks by subject.
    final Map<String, List<Task>> subjectGroups = {};

    for (final task in tasks) {
      subjectGroups.putIfAbsent(task.subject, () => []);
      subjectGroups[task.subject]!.add(task);
    }

    return Scaffold(
      appBar: AppBar(
        title: const Text(
          'Study Stats',
          style: TextStyle(fontWeight: FontWeight.bold),
        ),
        centerTitle: false,
      ),
      body: SingleChildScrollView(
        padding: const EdgeInsets.all(16),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            const Text(
              'Your Study Overview',
              style: TextStyle(
                fontSize: 23,
                fontWeight: FontWeight.bold,
              ),
            ),

            const SizedBox(height: 8),

            Text(
              'Track your learning progress and stay productive.',
              style: TextStyle(
                color: Colors.grey.shade600,
                fontSize: 14,
              ),
            ),

            const SizedBox(height: 20),

            // Task summary cards.
            Row(
              children: [
                Expanded(
                  child: _SummaryCard(
                    title: 'Total Tasks',
                    count: totalTasks,
                    icon: Icons.assignment,
                    color: Colors.blue,
                  ),
                ),
                const SizedBox(width: 12),
                Expanded(
                  child: _SummaryCard(
                    title: 'Completed',
                    count: completedTasks,
                    icon: Icons.check_circle,
                    color: Colors.green,
                  ),
                ),
                const SizedBox(width: 12),
                Expanded(
                  child: _SummaryCard(
                    title: 'Pending',
                    count: pendingTasks,
                    icon: Icons.pending_actions,
                    color: Colors.orange,
                  ),
                ),
              ],
            ),

            const SizedBox(height: 28),

            const Text(
              'Subject Progress',
              style: TextStyle(
                fontSize: 20,
                fontWeight: FontWeight.bold,
              ),
            ),

            const SizedBox(height: 16),

            if (subjectGroups.isEmpty)
              const Center(
                child: Padding(
                  padding: EdgeInsets.all(30),
                  child: Text(
                    'No tasks available yet.',
                    style: TextStyle(fontSize: 16),
                  ),
                ),
              )
            else
              ...subjectGroups.entries.map((entry) {
                final subjectTasks = entry.value;

                final int subjectTotal = subjectTasks.length;

                final int subjectCompleted = subjectTasks
                    .where((task) => task.isDone)
                    .length;

                final double progress = subjectTotal == 0
                    ? 0
                    : subjectCompleted / subjectTotal;

                return Card(
                  margin: const EdgeInsets.only(bottom: 14),
                  elevation: 2,
                  child: Padding(
                    padding: const EdgeInsets.all(16),
                    child: Column(
                      crossAxisAlignment:
                          CrossAxisAlignment.start,
                      children: [
                        Row(
                          mainAxisAlignment:
                              MainAxisAlignment.spaceBetween,
                          children: [
                            Expanded(
                              child: Text(
                                entry.key,
                                style: const TextStyle(
                                  fontSize: 17,
                                  fontWeight: FontWeight.bold,
                                ),
                              ),
                            ),
                            Text(
                              '${(progress * 100).round()}%',
                              style: const TextStyle(
                                fontWeight: FontWeight.bold,
                                color: Colors.blue,
                              ),
                            ),
                          ],
                        ),

                        const SizedBox(height: 12),

                        LinearProgressIndicator(
                          value: progress,
                          minHeight: 8,
                          borderRadius: BorderRadius.circular(10),
                          backgroundColor: Colors.grey.shade200,
                        ),

                        const SizedBox(height: 10),

                        Text(
                          '$subjectCompleted of $subjectTotal tasks completed',
                          style: TextStyle(
                            color: Colors.grey.shade600,
                            fontSize: 13,
                          ),
                        ),
                      ],
                    ),
                  ),
                );
              }),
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
    return Card(
      elevation: 2,
      child: Padding(
        padding: const EdgeInsets.symmetric(
          vertical: 16,
          horizontal: 8,
        ),
        child: Column(
          children: [
            Icon(icon, color: color, size: 28),
            const SizedBox(height: 10),
            Text(
              '$count',
              style: const TextStyle(
                fontSize: 23,
                fontWeight: FontWeight.bold,
              ),
            ),
            const SizedBox(height: 5),
            Text(
              title,
              textAlign: TextAlign.center,
              style: const TextStyle(fontSize: 11),
            ),
          ],
        ),
      ),
    );
  }
}

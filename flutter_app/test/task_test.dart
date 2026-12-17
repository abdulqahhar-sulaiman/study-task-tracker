
import 'package:flutter_test/flutter_test.dart';
import 'package:flutter_app/models/task.dart';

void main() {
  group('Task JSON parsing', () {
    test('converts JSON into a Task', () {
      const json = {
        'id': 1,
        'title': 'Revise Algorithms',
        'subject': 'Algorithms',
        'isDone': true,
      };

      final task = Task.fromJson(json);

      expect(task.id, 1);
      expect(task.title, 'Revise Algorithms');
      expect(task.subject, 'Algorithms');
      expect(task.isDone, true);
    });

    test('converts a JSON list into Tasks', () {
      const jsonString = '''
      [
        {
          "id": 1,
          "title": "Revise Algorithms",
          "subject": "Algorithms",
          "isDone": true
        },
        {
          "id": 2,
          "title": "Study Database",
          "subject": "Database",
          "isDone": false
        }
      ]
      ''';

      final tasks = Task.fromJsonList(jsonString);

      expect(tasks.length, 2);
      expect(tasks[0].subject, 'Algorithms');
      expect(tasks[1].subject, 'Database');
    });

    test('converts Tasks back into JSON', () {
      const tasks = [
        Task(
          id: 1,
          title: 'Revise Algorithms',
          subject: 'Algorithms',
          isDone: true,
        ),
      ];

      final jsonString = Task.toJsonList(tasks);

      expect(jsonString, contains('Revise Algorithms'));
      expect(jsonString, contains('Algorithms'));
    });
  });
}

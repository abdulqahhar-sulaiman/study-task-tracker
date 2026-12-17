
import 'dart:convert';

class Task {
  final int id;
  final String title;
  final String subject;
  final bool isDone;

  const Task({
    required this.id,
    required this.title,
    required this.subject,
    required this.isDone,
  });

  // Convert one JSON object into a Task.
  factory Task.fromJson(Map<String, dynamic> json) {
    return Task(
      id: (json['id'] as num?)?.toInt() ?? 0,
      title: json['title'] as String? ?? '',
      subject: json['subject'] as String? ?? '',
      isDone: json['isDone'] as bool? ?? false,
    );
  }

  // Convert a Task into a JSON object.
  Map<String, dynamic> toJson() {
    return {
      'id': id,
      'title': title,
      'subject': subject,
      'isDone': isDone,
    };
  }

  // Parse a JSON string containing a list of tasks.
  static List<Task> fromJsonList(String jsonString) {
    final List<dynamic> decoded = jsonDecode(jsonString);

    return decoded.map((item) {
      return Task.fromJson(
        Map<String, dynamic>.from(item as Map),
      );
    }).toList();
  }

  // Convert a list of Tasks into a JSON string.
  static String toJsonList(List<Task> tasks) {
    return jsonEncode(
      tasks.map((task) => task.toJson()).toList(),
    );
  }
}

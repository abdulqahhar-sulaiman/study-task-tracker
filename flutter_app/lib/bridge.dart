import 'dart:convert';

import 'package:flutter/services.dart';

import 'models/task.dart';

// Owned by Abdul-Qahhar. The connection to the Android app (brief section 4.7).
// Everyone else only calls loadTasks() and returnToAndroid().

const MethodChannel _channel = MethodChannel('com.fni421.studystats/intent');

// Done state of each task when it arrived, used to find what changed.
final Map<int, bool> _originalDone = {};

final List<Task> sampleTasks = [
  Task(id: 1, title: 'Revise sorting', subject: 'Algorithms', isDone: true),
  Task(id: 2, title: 'Practice recursion', subject: 'Algorithms', isDone: false),
  Task(id: 3, title: 'Read chapter 4', subject: 'Mobile Computing', isDone: false),
];

/// Tasks sent by the Android app, or sample data when none were sent.
Future<List<Task>> loadTasks() async {
  try {
    final String? json = await _channel.invokeMethod<String>('getTasksJson');
    if (json == null || json.isEmpty) {
      return _remember(sampleTasks);
    }
    final List<dynamic> list = jsonDecode(json) as List<dynamic>;
    return _remember(
      list.map((e) => Task.fromJson(e as Map<String, dynamic>)).toList(),
    );
  } catch (_) {
    return _remember(sampleTasks);
  }
}

List<Task> _remember(List<Task> tasks) {
  _originalDone
    ..clear()
    ..addEntries(tasks.map((t) => MapEntry(t.id, t.isDone)));
  return tasks;
}

/// Sends the tasks whose done state changed back to the Android app and closes this app.
Future<void> returnToAndroid(List<Task> tasks) async {
  final changes = tasks
      .where((t) => _originalDone[t.id] != null && _originalDone[t.id] != t.isDone)
      .map((t) => {'id': t.id, 'isDone': t.isDone})
      .toList();
  try {
    await _channel.invokeMethod('finishWithResult', jsonEncode(changes));
  } catch (_) {
    SystemNavigator.pop();
  }
}
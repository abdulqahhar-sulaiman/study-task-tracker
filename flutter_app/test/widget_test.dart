
import 'package:flutter_test/flutter_test.dart';
import 'package:flutter_app/main.dart';

void main() {
  testWidgets('Study Stats home screen displays task overview',
      (WidgetTester tester) async {
    await tester.pumpWidget(const StudyStatsApp());

    expect(find.text('Study Stats'), findsOneWidget);
    expect(find.text('Your Study Overview'), findsOneWidget);
    expect(find.text('Subject Progress'), findsOneWidget);
    expect(find.text('Algorithms'), findsOneWidget);
    expect(find.text('Database'), findsOneWidget);
  });
}

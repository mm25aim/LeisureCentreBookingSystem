Furzefield Leisure Centre Booking System (7COM1025)

How to run (no external DB, self-contained):

1) Run the executable JAR:
   java -jar leisure-centre-booking.jar

2) Or compile and run from source:
   javac -d build/classes src/main/java/leisure/*.java
   jar cfm leisure-centre-booking.jar build/manifest.mf -C build/classes .
   java -jar leisure-centre-booking.jar

Project structure:
- src/main/java/leisure : main program
- src/test/java/leisure : JUnit 5 tests (source only; run in your IDE)

Notes:
- Timetable: 8 weekends (48 lessons), split across Month 5 and Month 6 (4 weekends each).
- Capacity: 4 per lesson.
- Booking rules: no duplicate booking, no time-conflict for same weekend+day+slot, change/cancel before attending.
- Attendance records review + rating (1-5).
- Reports:
  - Monthly lesson report: attended count + average rating per lesson for the month (24 lessons).
  - Monthly champion exercise report: total income per exercise type (attended only) + champion.

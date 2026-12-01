Assignment 1 - Explanation (what I used and why)

How to run:
  javac --release 21 *.java
  java Q1_Students   (then Q2, Q3, Q4, Q5 the same way)

Functional interfaces (Q2)
- Predicate: takes one value, returns true or false. I used it to keep only
  students with marks >= 50. It goes into filter().
- Function: takes one value, returns another value. I used it to turn a Student
  into the display line I want to show. It goes into map().
- Consumer: takes one value, returns nothing, it just does something. I used it
  to print each line. It goes into forEach().

Stream operations (Q2 and Q3)
- filter() and map() and mapToInt() are intermediate. They are lazy, they only
  build the pipeline and do nothing until a terminal operation runs.
- count(), forEach(), max(), average() are terminal. They actually start the work.
- mapToInt() changes students into ints so max() and average() are easy to get.
- findFirst() gives the first match and I put it inside an Optional.

Optional (Q4)
Instead of returning null from the search, I return Optional. Then ifPresent()
runs code only when something is found, orElse() gives a safe fallback, and
orElseThrow() fails fast when the value must exist. This way I avoid
NullPointerException.

Java 9-21 extras
- record (Q1): Student is a small immutable data class with almost no boilerplate.
- switch expression (Q5): maps marks to a grade and returns the value directly.
- text block (Q5): builds the multi-line report without messy \n and quotes.

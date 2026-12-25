## Example of Task Response

```json
{
  "id": "6af958945887b66d33fdde2c",
  "title": "Java Interview Preparation Plan",
  "description": {
    "detailedDescription": "Create a comprehensive study plan for a Java developer interview.",
    "acceptanceCriteria": [
      "Review core Java concepts including collections and generics",
      "Study multithreading and concurrency",
      "Practice Java coding problems"
    ],
    "implementationSteps": [
      "Identify knowledge gaps",
      "Schedule daily study sessions",
      "Solve 20 coding problems"
    ],
    "estimatedEffort": "2 weeks",
    "assumptions": [
      "User has foundational Java knowledge",
      "Target role is Java backend developer"
    ]
  },
  "status": "TODO",
  "priority": "HIGH",
  "dueDate": "2026-11-20T15:00:00Z",
  "notificationEnabled": true,
  "createdAt": "2026-11-15T07:00:36.359534600Z",
  "updatedAt": "2026-11-15T07:00:36.359534600Z"
}
```

## Example for Feedback Res 
```JSON

{
    "questions": [
        {
            "questionId": "Q1",
            "question": "Which specific core Java concepts, such as collections or generics, required the most review time during your study plan?"
        },
        {
            "questionId": "Q2",
            "question": "What challenges did you face when tackling the multithreading and concurrency modules, and how did you resolve them?"
        },
        {
            "questionId": "Q3",
            "question": "What approach or platform did you use to successfully complete the target of solving 20 Java coding problems?"
        },
        {
            "questionId": "Q4",
            "question": "Did you achieve your expected outcome in bridging your identified knowledge gaps within the 2-week timeframe?"
        },
        {
            "questionId": "Q5",
            "question": "How would you improve this preparation plan if you were tailoring it specifically for senior Java backend developer roles?"
        }
    ]
}

```
```
/*
 * Example: request.questions()
 *
 * [
 *   {
 *     questionId: "Q1",
 *     question: "How did you implement JWT authentication?"
 *   },
 *   {
 *     questionId: "Q2",
 *     question: "What challenges did you face?"
 *   },
 *   {
 *     questionId: "Q3",
 *     question: "How did you test the implementation?"
 *   }
 * ]
 *
 * After stream().map().collect(Collectors.joining("\n")),
 * the questions String becomes:
 *
 * Q1: How did you implement JWT authentication?
 * Q2: What challenges did you face?
 * Q3: How did you test the implementation?
 */
String questions = request.questions().stream()
        .map(q -> q.questionId() + ": " + q.question())
        .collect(Collectors.joining("\n"));
```

```aiignore

/*
 * Example: request.answers()
 *
 * [
 *   {
 *     questionId: "Q1",
 *     answer: "I used Spring Security and a JWT authentication filter."
 *   },
 *   {
 *     questionId: "Q2",
 *     answer: "I faced token expiration issues and handled them using validation."
 *   },
 *   {
 *     questionId: "Q3",
 *     answer: "I tested the APIs using Postman with valid and invalid tokens."
 *   }
 * ]
 *
 * After stream().map().collect(Collectors.joining("\n")),
 * the answers String becomes:
 *
 * Q1: I used Spring Security and a JWT authentication filter.
 * Q2: I faced token expiration issues and handled them using validation.
 * Q3: I tested the APIs using Postman with valid and invalid tokens.
 */
String answers = request.answers().stream()
        .map(a -> a.questionId() + ": " + a.answer())
        .collect(Collectors.joining("\n"));
```
## sample req for Feedback Evalvation

```aiignore
{
  "questions": [
    {
      "questionId": "Q1",
      "question": "How did you structure the daily study sessions to effectively cover advanced topics like multithreading and concurrency within the two-week timeframe?"
    },
    {
      "questionId": "Q2",
      "question": "What specific challenges did you face when addressing your identified knowledge gaps in Java collections and generics?"
    },
    {
      "questionId": "Q3",
      "question": "Which techniques or platforms did you use to select and solve the 20 coding problems for backend interview readiness?"
    },
    {
      "questionId": "Q4",
      "question": "Did the study plan successfully prepare you to meet all the outlined acceptance criteria for a Java backend developer role?"
    }
  ],
  "answers": [
    {
      "questionId": "Q1",
      "answer": "I divided the two weeks into focused daily study sessions. I spent the first few days revising Core Java fundamentals, followed by collections, generics, exception handling and Java 8 features. I dedicated separate sessions to multithreading and concurrency, focusing on thread lifecycle, synchronization, locks, executors and concurrent collections. I also practiced coding examples to understand the concepts practically."
    },
    {
      "questionId": "Q2",
      "answer": "My main challenge was understanding how generics work internally, especially bounded types, wildcards and type safety. In collections, I initially struggled to understand the differences between HashMap, ConcurrentHashMap and TreeMap, including their internal implementations and performance characteristics. I addressed these gaps by revisiting the concepts, writing small Java programs and comparing their behavior through practical examples."
    },
    {
      "questionId": "Q3",
      "answer": "I used LeetCode to identify coding problems relevant to backend interviews. I selected problems covering arrays, strings, hash maps, linked lists, stacks, queues, sorting and searching. I initially attempted each problem independently, then analyzed optimized solutions and their time and space complexity. I maintained a list of solved problems and revisited difficult questions to strengthen my problem-solving skills."
    },
    {
      "questionId": "Q4",
      "answer": "Yes, the study plan helped me achieve most of my preparation goals within the two-week timeframe. I improved my understanding of Core Java, collections, generics and multithreading, and completed all 20 targeted coding problems. I also became more confident explaining Java concepts and solving programming questions. However, I still need more practical experience with advanced concurrency scenarios and real-world Spring Boot applications."
    }
  ]
}
```
## Backend Feedback Evalation res .
```aiignore

{
    "strengths": [
        "Structured the two-week study plan effectively with a clear progression from core fundamentals to advanced topics.",
        "Identified specific challenges related to generics and collections internal implementations and actively resolved them through practical coding.",
        "Used LeetCode strategically to practice 20 relevant backend interview coding problems and analyzed time and space complexities.",
        "Demonstrated self-awareness by recognizing the need for further practical experience in advanced concurrency and Spring Boot."
    ],
    "areasForImprovement": [
        "Practical application of advanced multithreading and concurrency scenarios beyond basic synchronization and locks.",
        "Integration of real-world Spring Boot framework knowledge into the backend interview preparation."
    ],
    "suggestions": [
        "Extend the study plan to include dedicated time for Spring Boot, dependency injection, and enterprise application patterns.",
        "Build a small multi-threaded application or simulate high-concurrency scenarios to deepen practical concurrency skills.",
        "Continue solving LeetCode medium-to-hard problems focusing on concurrency and system design fundamentals."
    ],
    "overallFeedback": """The user successfully executed the Java interview preparation plan, meeting the core acceptance criteria 
    within the two-week timeframe. They demonstrated a disciplined approach to learning, effectively addressed specific knowledge 
    gaps in collections and generics, and completed the targeted coding problems. With some additional focus on advanced concurrency 
    scenarios and Spring Boot, the user will be fully prepared for Java backend developer roles."""
}
```


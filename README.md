# AI Based Online Examination System

A small Java 17 / Maven online examination system. Many students can submit at the same time; it processes their submissions concurrently, evaluates answers asynchronously, enforces exam deadlines, blocks duplicate submissions and generates accurate results.

## 1. Module Structure (high cohesion, low coupling)

| Package | Responsibility | Key classes |
|---|---|---|
| `com.exam.student` | Student management | `Student`, `StudentService` |
| `com.exam.examination` | Examination management and deadlines | `Exam`, `Question`, `ExamService` |
| `com.exam.submission` | Submission intake, deadline checks, duplicate prevention, queue (producer side) | `SubmissionService`, `DuplicateSubmissionGuard`, `SubmissionQueue`, `Submission`, `SubmissionStatus` |
| `com.exam.evaluation` | AI-style answer evaluation (asynchronous) | `AnswerEvaluator`, `SimilarityAnswerEvaluator`, `AsyncEvaluationService` |
| `com.exam.processing` | Consumer side: takes submissions from the queue and runs the async pipeline | `SubmissionProcessor` |
| `com.exam.result` | Result generation and grading | `GradeCalculator`, `ResultCalculator`, `ResultService`, `Result`, `Grade` |
| `com.exam.app` | Composition root and demo | `ExamSystem`, `ExamSystemSettings`, `Main` |
| `com.exam.common` | Shared utilities | `NamedThreadFactory` |

Low coupling: each module depends only on what it needs. For example, `result` does not know about `submission`, `AnswerEvaluator` is an interface, so the scoring strategy can be swapped, and every dependency is passed in through a constructor (`Clock` included, which makes the deadline logic testable).

## 2. Concurrency and Asynchronous Design

```
Student threads (ExecutorService "student-*")
        │  submit()
        ▼
SubmissionService ──► deadline check ──► DuplicateSubmissionGuard (ReentrantLock)
        │ put()                                    
        ▼
SubmissionQueue (LinkedBlockingQueue, bounded)      ◄── PRODUCER / CONSUMER
        │ poll()
        ▼
SubmissionProcessor (thread pool "processor-*")
        │ evaluateAsync()
        ▼
AsyncEvaluationService (thread pool "evaluator-*", Semaphore limits AI engine calls)
        │ CompletableFuture per question → allOf → thenApply(sum)
        ▼
ResultCalculator.thenApply → ResultService.thenAccept (ConcurrentHashMap)
```

| Requirement | Where it is implemented |
|---|---|
| ExecutorService / thread pools | `SubmissionProcessor` (consumers), `AsyncEvaluationService` (evaluators), `Main` (simulated students) |
| CompletableFuture | `AsyncEvaluationService.evaluateAsync` (`supplyAsync`, `allOf`, `thenApply`) and `SubmissionProcessor.process` (`thenApply`, `thenAccept`, `exceptionally`) |
| Producer-consumer | `SubmissionService` produces into `SubmissionQueue`; `SubmissionProcessor` threads consume |
| Locks | `DuplicateSubmissionGuard` uses a `ReentrantLock` so check-and-register is atomic |
| Semaphores | `AsyncEvaluationService` uses a `Semaphore` to limit concurrent AI evaluations |
| Deadlines | `Exam.hasStartedAt / isClosedAt`, checked in `SubmissionService` using an injected `Clock` |
| Accurate results | `ResultService.recordResult` uses `putIfAbsent`, so a result can never be recorded twice |

Evaluation: `SimilarityAnswerEvaluator` normalises the text (lower case, punctuation removed) and compares the student's answer with the model answer using Jaccard similarity. A similarity of 0.8 or more earns full marks, 0.5 or more earns half marks, and anything below scores 0.

## 3. Build and Run

```bash
mvn clean compile
mvn test
mvn clean package
java -jar target/online-examination-system-1.0-SNAPSHOT.jar
```

Sample demo output is in `docs/demo-output.txt`. It shows 8 student threads submitting at the same time, duplicates and late submissions being rejected, 3 processor threads sharing the work, and 30 results being generated.

## 4. JUnit Tests (59 tests)

| Test class | What it covers |
|---|---|
| `SubmissionServiceTest` | Valid submission, duplicate submission, deadline (exactly at the deadline, after it, before the start), unknown student or exam, 50 simultaneous submissions from the same student (only 1 is accepted) |
| `DuplicateSubmissionGuardTest` | First or second registration, separate exams, release, 100 concurrent registrations (exactly 1 succeeds) |
| `ResultCalculatorTest` | Percentage, rounding, full and zero marks, invalid totals |
| `GradeCalculatorTest` | Every grade boundary and invalid percentages (built with TDD) |
| `ResultServiceTest` | Storage, lookup, double-recording protection |
| `SimilarityAnswerEvaluatorTest` | Full, partial, zero, blank and missing answers |
| `AsyncEvaluationServiceTest` | Async scoring and the Semaphore limit, which is never exceeded |
| `ExamTest`, `StudentServiceTest` | Exam windows, total marks, validation |
| `ExamSystemConcurrencyTest` | 100 students submit twice at the same time: 100 accepted, 100 duplicates, 100 correct results |

Run `mvn test`; the reports are written to `target/surefire-reports`.

## 5. TDD (Red-Green-Refactor) for GradeCalculator

The feature branch `feature/result-generation` holds the TDD cycle as separate commits (see `git log --oneline`):

1. `test(result): RED - failing test for grade A`
2. `feat(result): GREEN - return grade A to pass first test`
3. `test(result): RED - boundary tests for all grade bands`
4. `feat(result): GREEN - implement grade bands`
5. `refactor(result): REFACTOR - extract grade thresholds into constants`
6. `test(result): RED - reject percentages outside 0-100`
7. `feat(result): GREEN - validate percentage range`

## 6. Code Quality with SonarQube for IDE

1. In IntelliJ IDEA, go to File → Settings → Plugins → Marketplace, search for **SonarQube for IDE**, then install it and restart.
2. Right-click `src` and choose **SonarQube for IDE → Analyze with SonarQube for IDE**.
3. Review the issues and fix any that are reported, then run `mvn test` again.

Rules SonarQube commonly flags that this code already handles:

| Rule | How it is handled |
|---|---|
| InterruptedException must not be ignored | Every `catch (InterruptedException)` restores the interrupt flag |
| Executors must be shut down | `close()` / `shutdownAndAwait()` with `awaitTermination` and `shutdownNow` |
| Magic numbers | Thresholds and settings are named constants (`GRADE_A_THRESHOLD`, `FULL_CREDIT_SIMILARITY`, `ExamSystemSettings`) |
| Raw generic types | `new CompletableFuture<?>[0]` |
| Locks must be released | `lock.unlock()` and `semaphore.release()` are always in `finally` |
| System.out in library code | Library classes use `java.util.logging.Logger`; only `Main` prints |
| Deep nesting / long methods | Guard clauses and small methods in `SubmissionService` and `SubmissionProcessor` |

To show a finding for your screenshot, temporarily add `int unusedValue = 10;` inside `SubmissionService.submit`, analyze, take the screenshot, remove the line, then analyze again.

## 7. CI/CD

`.github/workflows/maven-ci.yml` runs on every push to any branch and on every pull request to `main`. It does the following:

1. Checks out the code.
2. Sets up Temurin JDK 17 with a Maven cache.
3. Runs `mvn -B clean package`, which compiles, tests and packages the project.
4. Uploads the test reports and the JAR as artifacts.

## 8. Git Branches

```
main
├── feature/student-management
├── feature/exam-management
├── feature/result-generation      (TDD commits)
├── feature/submission-processing
├── feature/async-evaluation
├── feature/concurrent-processing
├── ci/github-actions
└── docs/readme
```

Each branch is merged into `main` with `--no-ff`, so the history shows the branch structure (`git log --oneline --graph --all`).
